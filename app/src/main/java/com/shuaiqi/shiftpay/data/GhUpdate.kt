package com.shuaiqi.shiftpay.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 查新版：问一次 GitHub Releases，不登录、不带任何本机信息。
 *
 * 为什么用 Releases 而不是自己搭接口：没有服务器，也不想为了一个「看有没有新版」
 * 长期养一台机器。仓库是公开的，`/releases/latest` 匿名就能读，请求里唯一的
 * 标识是 App 自己的 User-Agent，不涉及账号、手机号、设备号。
 */
object GhUpdate {

    /** 仓库。改仓库名只改这两行 */
    const val OWNER = "LIUshuaiqi19"
    const val REPO = "shiftpay"

    /**
     * tag 后缀决定这次发布的性质（写在 tag 上的约定，App 只认这三种）：
     * - `v3.10yes` / `v3.10-yes`：强制更新，弹窗只有「立即更新」，关不掉
     * - `v3.10read`：公告，不下载安装包，弹一段说明，看过就不再弹
     * - `v3.10` / `v3.10-no`：普通更新，问一句要不要更新
     */
    enum class Kind { NORMAL, FORCE, NOTICE }

    /** 一个 release 里我们关心的东西 */
    data class Release(
        val tag: String,        // v2.84 / v3.10yes
        val version: String,    // 2.84（tag 去掉前缀和后缀，只留数字）
        val notes: String,
        val apkUrl: String,     // 直接下 apk 的地址
        val pageUrl: String,    // release 页面
        val sizeBytes: Long,
        val kind: Kind = Kind.NORMAL
    )

    private val TAG_SUFFIX = Regex("^(.*?)[\\s_-]?(yes|no|read)$", RegexOption.IGNORE_CASE)

    /** 拆 tag：「v3.10-yes」→ (v3.10, FORCE) */
    fun parseTag(raw: String): Pair<String, Kind> {
        val t = raw.trim()
        val m = TAG_SUFFIX.find(t) ?: return t to Kind.NORMAL
        val base = m.groupValues[1].trim().trimEnd('-', '_', ' ')
        if (base.isBlank()) return t to Kind.NORMAL
        val kind = when (m.groupValues[2].lowercase()) {
            "yes" -> Kind.FORCE
            "read" -> Kind.NOTICE
            else -> Kind.NORMAL
        }
        return base to kind
    }

    /** 版本名比大小：2.84 vs 2.9 → 逐段按整数比，不看字符串 */
    fun newer(remote: String, local: String): Boolean {
        fun parts(s: String) = s.trim().trimStart('v', 'V')
            .split('.', '-', '+')
            .map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private const val PAGE = "https://github.com/$OWNER/$REPO"

    /**
     * 取最新版本。
     *
     * 先走网页 `/releases/latest` 的 302：`Location` 里就带着最新 tag，**不吃 API 配额**。
     * 匿名调 api.github.com 是每个 IP 每小时 60 次，国内运营商出口常常是成百上千人
     * 共用一个 IP，随随便便就被打满——那时 App 里会一直显示「连不上」，
     * 但网页这条路基本不会限。拿不到再退回去问 API。
     *
     * 断网、被墙、仓库没建、还没发过 release：一律返回 null，页面按「查不到」处理。
     */
    suspend fun latest(preview: Boolean = false): Release? = withContext(Dispatchers.IO) {
        if (OWNER.isBlank()) return@withContext null
        // 预览版渠道先看 Atom：它把预发布也算在里面，正式版渠道只认 latest
        if (preview) runCatching { byAtom() }.getOrNull()?.let { return@withContext it }
        runCatching { byRedirect() }.getOrNull()
            ?: runCatching { byApi() }.getOrNull()
            ?: runCatching { byStatic() }.getOrNull()
    }

    /**
     * 最后一条退路：仓库根目录里手写的 version.json，走 jsDelivr 的 CDN。
     *
     * Releases 页面和 api.github.com 在国内都不稳（限速、限配额、DNS 污染都可能），
     * 这个文件是纯静态的，CDN 上缓存几分钟，没有配额概念。发版脚本顺手改一下就行。
     * 读不到就返回 null，界面照旧显示「查不到」。
     */
    private fun byStatic(): Release? {
        val urls = listOf(
            "https://cdn.jsdelivr.net/gh/$OWNER/$REPO@main/version.json",
            "https://raw.githubusercontent.com/$OWNER/$REPO/main/version.json"
        )
        for (u in urls) {
            val got = runCatching {
                val conn = (URL(u).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("User-Agent", "jibanle-android")
                }
                try {
                    if (conn.responseCode != 200) return@runCatching null
                    JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                } finally {
                    conn.disconnect()
                }
            }.getOrNull() ?: continue
            val tag = got.optString("tag", "").trim()
            if (tag.isBlank()) continue
            val (base, kindByTag) = parseTag(tag)
            val kind = when (got.optString("kind").uppercase()) {
                "FORCE" -> Kind.FORCE
                "NOTICE" -> Kind.NOTICE
                "NORMAL" -> Kind.NORMAL
                else -> kindByTag
            }
            return Release(
                tag = tag,
                version = got.optString("version").ifBlank { base.trimStart('v', 'V') },
                notes = got.optString("notes", ""),
                apkUrl = got.optString("apk").ifBlank { "$PAGE/releases/download/$tag/jibanle-$tag.apk" },
                pageUrl = got.optString("page", "$PAGE/releases/tag/$tag"),
                sizeBytes = got.optLong("size", 0L),
                kind = kind
            )
        }
        return null
    }

    /**
     * 预览版渠道：Releases 的 Atom 订阅。
     *
     * 为什么不问 API：匿名调 api.github.com 是每 IP 每小时 60 次，国内出口 IP 常常几十上百人
     * 共用，很容易被打满；Atom 是静态文件，不限次数，而且列表里连预发布一起列。
     */
    private fun byAtom(): Release? {
        val conn = (URL("$PAGE/releases.atom").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "jibanle-android")
        }
        return try {
            if (conn.responseCode != 200) return null
            val txt = conn.inputStream.bufferedReader().use { it.readText() }
            val tag = Regex("""$PAGE/releases/tag/([^"<\s]+)""").find(txt)?.groupValues?.get(1)
                ?: return null
            val (base, kind) = parseTag(tag)
            Release(
                tag = tag,
                version = base.trimStart('v', 'V'),
                notes = "",
                apkUrl = "$PAGE/releases/download/$tag/jibanle-$tag.apk",
                pageUrl = "$PAGE/releases/tag/$tag",
                sizeBytes = 0L,
                kind = kind
            )
        } finally {
            conn.disconnect()
        }
    }

    /** 网页 302：Location 形如 /LIUshuaiqi19/shiftpay/releases/tag/v2.85 */
    private fun byRedirect(): Release? {
        val conn = (URL("$PAGE/releases/latest").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", "jibanle-android")
        }
        return try {
            val code = conn.responseCode
            val loc = conn.getHeaderField("Location").orEmpty()
            if (code !in 300..399 || loc.isBlank()) return null
            val tag = loc.substringAfterLast("/releases/tag/", "").trim()
            if (tag.isBlank()) return null
            val (base, kind) = parseTag(tag)
            Release(
                tag = tag,
                version = base.trimStart('v', 'V'),
                notes = "",
                // 资产名固定成 jibanle-<tag>.apk（发版脚本按这个命名）
                apkUrl = "$PAGE/releases/download/$tag/jibanle-$tag.apk",
                pageUrl = "$PAGE/releases/tag/$tag",
                sizeBytes = 0L,
                kind = kind
            )
        } finally {
            conn.disconnect()
        }
    }

    /** 退路：问 API，能拿到准确的文件名和体积 */
    private fun byApi(): Release? {
        val conn = (URL("https://api.github.com/repos/$OWNER/$REPO/releases/latest")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "jibanle-android")
        }
        return try {
            if (conn.responseCode != 200) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val o = JSONObject(body)
            val assets = o.optJSONArray("assets")
            var apkUrl = ""
            var size = 0L
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.optJSONObject(i) ?: continue
                    if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = a.optString("browser_download_url")
                        size = a.optLong("size")
                        break
                    }
                }
            }
            val tag = o.optString("tag_name", "")
            val (base, kind) = parseTag(tag)
            Release(
                tag = tag,
                version = base.trimStart('v', 'V'),
                notes = o.optString("body", ""),
                apkUrl = apkUrl,
                pageUrl = o.optString("html_url", ""),
                sizeBytes = size,
                kind = kind
            )
        } finally {
            conn.disconnect()
        }
    }
}
