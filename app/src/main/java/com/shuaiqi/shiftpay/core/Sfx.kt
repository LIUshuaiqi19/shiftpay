package com.shuaiqi.shiftpay.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.shuaiqi.shiftpay.R
import java.io.File

/**
 * 保存一天时的提示音。
 *
 * 内置那条是把经典马里奥金币音（两个音：B5 → E6）剪到 0.5s 存的，放在 res/raw/coin.mp3。
 * 自定义音效只存「从第几毫秒开始、放 500ms」，不重新编码整段音频——
 * 所以裁剪页本质是挪一个 0.5s 的窗口，省得在手机上做转码。
 */
object Sfx {
    const val DURATION_MS = 800L

    private val main = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var stopTask: Runnable? = null

    /** 试听 / 保存时调用；path 为空走内置金币音 */
    fun play(ctx: Context, path: String, startMs: Long, volume: Float = 1f) {
        stopQuietly()
        val isDefault = path.isBlank() || !File(path).exists()
        val mp = try {
            if (isDefault) {
                MediaPlayer.create(ctx, R.raw.coin) ?: return
            } else {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            // 走媒体音量：系统音效通道被关掉时，这里也还能听见
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(path)
                    prepare()
                    seekTo(startMs.coerceAtLeast(0L).toInt())
                }
            }
        } catch (e: Exception) {
            return
        }
        try {
            mp.setVolume(volume, volume)
            mp.start()
        } catch (e: Exception) {
            mp.release()
            return
        }
        player = mp
        mp.setOnCompletionListener { stopQuietly() }
        // 自定义音效只放 500ms：到点就停，不管源文件有多长；内置那条本来就只有 0.5 秒，让它自己放完
        if (!isDefault) {
            val task = Runnable { stopQuietly() }
            stopTask = task
            main.postDelayed(task, DURATION_MS + 20L)
        }
    }

    fun stopQuietly() {
        stopTask?.let { main.removeCallbacks(it) }
        stopTask = null
        try {
            player?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (e: Exception) {
            // 已经释放过就算了
        }
        player = null
    }
}
