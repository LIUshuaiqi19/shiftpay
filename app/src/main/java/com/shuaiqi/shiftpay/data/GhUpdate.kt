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

    /** 一个 release 里我们关心的东西 */
    data class Release(
        val tag: String,        // v2.84
        val version: String,    // 2.84（tag 去掉前缀）
        val notes: String,
        val apkUrl: String,     // 直接下 apk 的地址
        val pageUrl: String,    // release 页面
        val sizeBytes: Long
    )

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
    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        if (OWNER.isBlank()) return@withContext null
        runCatching { byRedirect() }.getOrNull()
            ?: runCatching { byApi() }.getOrNull()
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
            Release(
                tag = tag,
                version = tag.trimStart('v', 'V'),
                notes = "",
                // 资产名固定成 jibanle-<tag>.apk（发版脚本按这个命名）
                apkUrl = "$PAGE/releases/download/$tag/jibanle-$tag.apk",
                pageUrl = "$PAGE/releases/tag/$tag",
                sizeBytes = 0L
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
            Release(
                tag = tag,
                version = tag.trimStart('v', 'V'),
                notes = o.optString("body", ""),
                apkUrl = apkUrl,
                pageUrl = o.optString("html_url", ""),
                sizeBytes = size
            )
        } finally {
            conn.disconnect()
        }
    }
}
