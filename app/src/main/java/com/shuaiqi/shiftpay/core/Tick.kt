package com.shuaiqi.shiftpay.core

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 年份轮盘滑过一年时那一下「咔哒」。
 *
 * 像行李箱密码锁：不是音乐，是一次极短的撞击声，连着响就成了「咔咔咔」。
 * 素材不去网上找——网上的 click 音要么太长（听着像敲桌子）、要么带混响，
 * 而且链接随时会挂。这里直接合成一段 12ms 的波形写进 cache 交给 SoundPool：
 *  - 一小段带通噪声当「塑料件碰塑料件」的摩擦感；
 *  - 一个 2.6kHz 的极短正弦当「咔」的那一下脆的；
 *  - 两条指数衰减，尾巴在 4ms 内收干净，所以一秒能连着响十几次也不糊。
 *
 * 同时拨很多次时用 maxStreams=6：密到一定程度时后一声会盖掉前一声，
 * 这也正好是密码锁那种「快要连成一片嗡嗡声」的感觉。
 */
object Tick {

    private const val SR = 44100

    @Volatile
    private var soundId = 0

    private val pool: SoundPool by lazy {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }

    /** 提前把音效装进 SoundPool：第一次 load 是异步的，等真滑的时候再装就漏掉头几下 */
    fun warm(ctx: Context) {
        if (soundId > 0) return
        synchronized(this) {
            if (soundId > 0) return
            val f = File(ctx.cacheDir, "wheel_tick.wav")
            if (!f.exists() || f.length() < 100) runCatching { f.writeBytes(build()) }
            if (f.exists()) soundId = runCatching { pool.load(f.absolutePath, 1) }.getOrDefault(0)
        }
    }

    /** 响一下。volume 留给「滑得越快越轻」用 */
    fun play(ctx: Context, volume: Float = 0.85f) {
        warm(ctx)
        val id = soundId
        if (id > 0) runCatching { pool.play(id, volume, volume, 1, 0, 1f) }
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
