package com.shuaiqi.shiftpay.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 年份轮盘滑过一年时那一下「咔哒」。
 *
 * 两件事按实机反馈改过：
 *  1. **走媒体音量**（USAGE_MEDIA）。以前用 USAGE_ASSISTANCE_SONIFICATION，那是「系统音效」通道，
 *     很多手机把它关了（或者根本没开过触摸音效），App 里声音设置开到最大也一声不响；
 *  2. **不用 SoundPool + 临时文件**。SoundPool 的 load 是异步的，12ms 的短音很容易在第一下、
 *     甚至前几下都还没装好就 play 了；这里改成 AudioTrack 静态缓冲，一次写进内存，之后每次只把
 *     播放头拨回 0 再 play，没有文件、没有异步、没有「第一次没声」。
 *
 * 波形还是自己合成——网上的 click 音要么太长（像敲桌子）要么带混响，链接还会挂。
 * 12ms：一小段噪声当塑料件相碰的摩擦、2.6kHz 极短正弦当「咔」的脆声、760Hz 闷响垫底，
 * 都在 4ms 内衰干净，所以一秒能连响十几次也不糊。拨得太密时后一声盖前一声，
 * 正是密码锁那种快要连成一片的感觉。
 */
object Tick {

    private const val SR = 44100

    @Volatile
    private var track: AudioTrack? = null

    private val lock = Any()

    /** 把波形装进一个静态 AudioTrack；失败（极少数机型不给这么小的 buffer）就静默放弃 */
    private fun ensure(): AudioTrack? {
        track?.let { return it }
        synchronized(lock) {
            track?.let { return it }
            val pcm = build()
            val t = runCatching {
                AudioTrack(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SR)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                    pcm.size * 2,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                ).also { it.write(pcm, 0, pcm.size) }
            }.getOrNull()
            track = t
            return t
        }
    }

    /** 进轮盘前先把它装好，别等第一下滑出去才建 */
    fun warm(ctx: Context) {
        ensure()
    }

    /** 响一下。volume 留给「滑得越快越轻」用 */
    fun play(ctx: Context, volume: Float = 0.9f) {
        val t = ensure() ?: return
        runCatching {
            when (t.playState) {
                AudioTrack.PLAYSTATE_PLAYING, AudioTrack.PLAYSTATE_PAUSED -> {
                    t.stop()
                    t.reloadStaticData()
                }
                else -> runCatching { t.reloadStaticData() }
            }
            t.setVolume(volume)
            t.play()
        }
    }

    /** 12ms、44.1kHz、单声道、16bit 的极小 WAV */
    private fun build(): ByteArray {
        val n = (SR * 0.012).toInt()
        val rnd = Random(20261224)
        val pcm = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SR
            // 噪声：30 个采样点里平均一次，听起来不会像白噪声那么「沙」
            val noise = (rnd.nextDouble() * 2 - 1) * 0.5 +
                (rnd.nextDouble() * 2 - 1) * 0.3
            val body = noise * exp(-t / 0.0022) * 0.55
            val click = sin(2 * PI * 2600.0 * t) * exp(-t / 0.0014) * 0.45
            val thump = sin(2 * PI * 760.0 * t) * exp(-t / 0.0030) * 0.22
            val v = ((body + click + thump) * 0.8).coerceIn(-1.0, 1.0)
            pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        val bytes = ByteArray(44 + n * 2)
        fun putInt(off: Int, v: Int) {
            bytes[off] = (v and 0xFF).toByte()
            bytes[off + 1] = (v shr 8 and 0xFF).toByte()
            bytes[off + 2] = (v shr 16 and 0xFF).toByte()
            bytes[off + 3] = (v shr 24 and 0xFF).toByte()
        }
        fun putShort(off: Int, v: Int) {
            bytes[off] = (v and 0xFF).toByte()
            bytes[off + 1] = (v shr 8 and 0xFF).toByte()
        }
        "RIFF".forEachIndexed { i, c -> bytes[i] = c.code.toByte() }
        putInt(4, 36 + n * 2)
        "WAVE".forEachIndexed { i, c -> bytes[8 + i] = c.code.toByte() }
        "fmt ".forEachIndexed { i, c -> bytes[12 + i] = c.code.toByte() }
        putInt(16, 16)
        putShort(20, 1)          // PCM
        putShort(22, 1)          // 单声道
        putInt(24, SR)
        putInt(28, SR * 2)       // 每秒字节数
        putShort(32, 2)          // 每帧字节
        putShort(34, 16)         // 位深
        "data".forEachIndexed { i, c -> bytes[36 + i] = c.code.toByte() }
        putInt(40, n * 2)
        for (i in 0 until n) putShort(44 + i * 2, pcm[i].toInt())
        return bytes
    }
}
