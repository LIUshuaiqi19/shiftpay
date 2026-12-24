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

    /**
     * 取最新 release。仓库还没配好、断网、被墙、GitHub 限流都返回 null，
     * 调用方按「查不到」处理，不弹错误页。
     */
    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        if (OWNER.isBlank()) return@withContext null
        runCatching {
            val conn = (URL("https://api.github.com/repos/$OWNER/$REPO/releases/latest")
                .openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "jibanle-android")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val o = JSONObject(body)
                val assets = o.optJSONArray("assets")
                var apkUrl = ""
                var size = 0L
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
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
        }.getOrNull()
    }
}
