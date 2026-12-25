package com.shuaiqi.shiftpay.core

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat

/**
 * 把打进包里的图（现在的用处是两张收款码）存进系统相册。
 *
 * Android 10 起走 MediaStore，不用申请任何权限：文件落在
 * Pictures/记班了 下，相册 App 自己就能扫到，删图也归用户自己管。
 * Android 8/9 只能写公共目录，才需要 WRITE_EXTERNAL_STORAGE。
 */
object Saver {

    /** 相册里的子目录名，截图发人时也好认。 */
    const val ALBUM = "记班了"

    /** 只有 8/9 需要，10 以后一律 false。 */
    fun needsPerm(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 29 &&
            ContextCompat.checkSelfPermission(
                ctx,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED

    /**
     * 存一张 drawable 到相册，返回存到哪儿了（给界面显示用）。
     * 失败一律走 Result.failure，消息尽量是人话。
     */
    fun saveDrawable(ctx: Context, @DrawableRes id: Int, name: String): Result<String> = runCatching {
        val bmp: Bitmap = BitmapFactory.decodeResource(ctx.resources, id)
            ?: error("图读不出来")
        // 文件名带上时间戳：连存两次不会互相覆盖
        val fileName = "${ALBUM}-${name}-${System.currentTimeMillis()}.png"
        val resolver = ctx.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/$ALBUM"
                )
                // 写完才让它可见，免得相册里闪出一个半张图
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("系统没给写入位置")
        try {
            resolver.openOutputStream(uri)?.use { out ->
                if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) error("写不完整")
            } ?: error("打不开输出流")
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
        } catch (e: Throwable) {
            // 半截文件不要留在相册里
            runCatching { resolver.delete(uri, null, null) }
            throw e
        } finally {
            bmp.recycle()
        }
        if (Build.VERSION.SDK_INT >= 29) "Pictures/$ALBUM" else "相册"
    }
}
