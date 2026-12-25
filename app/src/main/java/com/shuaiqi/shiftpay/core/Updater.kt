package com.shuaiqi.shiftpay.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * 应用内更新：下载 → 校验 → 唤起系统安装器。
 *
 * 为什么校验两样东西：
 * - MD5 / SHA-256 只回答「文件有没有坏、有没有传错」，它不能证明包是谁做的；
 * - 签名证书指纹才回答「这个包是不是我发的」。系统安装时也会验一遍签名，
 *   但那时用户已经等完整个下载，早点验、早点删，别让人白等。
 *
 * 安装这一步绕不过系统：Android 8 起「安装未知应用」是按 App 单独授权的，
 * 我们只能把自己声明的来源打开，最终还是用户在系统弹窗里点「安装」。
 */
object Updater {

    /**
     * 自己发布的包用的签名证书指纹（SHA-256，小写、不带冒号）。
     * 换 keystore 必须同步改这里，否则更新永远校验不过——这是故意的，防止别人的包冒充。
     */
    const val SIGNER_SHA256 = "afc6a084f07988997fb82fa8b65c04f86c5b3b2da0818674cf3ebf93b250d06d"

    private const val CHANNEL = "update"
    private const val NOTI_ID = 4311

    fun md5(f: File): String = digest(f, "MD5")

    private fun digest(f: File, alg: String): String {
        val md = MessageDigest.getInstance(alg)
        f.inputStream().use { ins ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = ins.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    /** 读 APK 里签名证书的 SHA-256；不是合法 APK、或者没签名，返回 null */
    fun signerSha256(ctx: Context, apk: File): String? = runCatching {
        val pm = ctx.packageManager
        @Suppress("DEPRECATION")
        val info = pm.getPackageArchiveInfo(
            apk.absolutePath,
            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES or
                android.content.pm.PackageManager.GET_SIGNATURES
        ) ?: return null
        // 不设 sourceDir，部分 ROM 上读出来的证书是 null
        info.applicationInfo?.sourceDir = apk.absolutePath
        val bytes: ByteArray? = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.toByteArray()
        }
        bytes ?: return null
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }.getOrNull()

    /**
     * 下载到 cacheDir，边下边回报百分比。
     * 放缓存目录的原因：不用申请存储权限，系统扛不住空间时也能自己清掉。
     */
    suspend fun download(
        ctx: Context,
        url: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val out = File(ctx.cacheDir, "update.apk")
            if (out.exists()) out.delete()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "jibanle-android")
            }
            try {
                if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                val total = conn.contentLengthLong
                conn.inputStream.use { ins ->
                    out.outputStream().use { os ->
                        val buf = ByteArray(64 * 1024)
                        var got = 0L
                        var lastPct = -1
                        while (true) {
                            val n = ins.read(buf)
                            if (n <= 0) break
                            os.write(buf, 0, n)
                            got += n
                            if (total > 0) {
                                val pct = (got * 100 / total).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                    progressNote(ctx, pct)
                                }
                            }
                        }
                        os.flush()
                    }
                }
                if (out.length() <= 0) error("下到 0 字节")
                out
            } finally {
                conn.disconnect()
            }
        }
    }

    /**
     * 下载 + 校验，两个入口（启动弹窗、检查更新页）共用同一份逻辑。
     * @return Pair(文件, 错误文案)：成功时错误为 null；失败时文件为 null，文案可以直接显示给用户。
     */
    suspend fun prepare(ctx: Context, url: String, onProgress: (Int) -> Unit): Pair<File?, String?> {
        if (url.isBlank()) return null to "这个 release 没挂安装包，只能去浏览器里下"
        if (!canInstall(ctx)) {
            openInstallSetting(ctx)
            return null to "先去打开「允许安装未知应用」，回来再点一次"
        }
        val f = download(ctx, url, onProgress).getOrElse { e ->
            clearNote(ctx)
            return null to "下载失败：${e.message ?: "网络不通"}"
        }
        val sha = signerSha256(ctx, f)
        if (sha == null) {
            f.delete(); clearNote(ctx)
            return null to "这个包读不出来，可能下坏了，重下一次"
        }
        if (!sha.equals(SIGNER_SHA256, ignoreCase = true)) {
            f.delete(); clearNote(ctx)
            return null to "签名对不上，不是官方包，已经删掉了"
        }
        clearNote(ctx)
        return f to null
    }

    /** 通知栏进度：没给通知权限就静默失败，弹窗里还有一份进度 */
    private fun progressNote(ctx: Context, pct: Int) {
        if (pct % 5 != 0 && pct != 100) return
        runCatching {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL, "更新下载", NotificationManager.IMPORTANCE_LOW)
                )
            }
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("记班了 · 正在下载新版")
                .setProgress(100, pct, false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build()
            nm.notify(NOTI_ID, n)
        }
    }

    fun clearNote(ctx: Context) {
        runCatching {
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTI_ID)
        }
    }

    /** 有没有「安装来自此来源的应用」的权限（Android 8+ 按 App 单独授权） */
    fun canInstall(ctx: Context): Boolean = runCatching {
        ctx.packageManager.canRequestPackageInstalls()
    }.getOrDefault(true)

    /** 跳到本 App 的「安装未知应用」开关页；厂商 ROM 可能改名，但入口一般都在 */
    fun openInstallSetting(ctx: Context) {
        runCatching {
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            runCatching {
                ctx.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    /** 唤起系统安装器。必须用 FileProvider 给一个 content:// 地址，直接给 file:// 在 7.0+ 会崩 */
    fun install(ctx: Context, apk: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.file", apk)
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
