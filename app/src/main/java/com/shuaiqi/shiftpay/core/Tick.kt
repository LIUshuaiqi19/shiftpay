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
 * 年份轮盘滑过一年时那一下「咔哒」——按左轮手枪转轮（cylinder）的声音做的。
 *
 * 真左轮转一格是两个动作叠在一起：棘爪从齿槽里刮过去（高频、带金属摩擦的嘶声），
 * 紧接着定位销落进下一个凹槽（闷一点、更实的第二下）。所以这里不是单个 click，
 * 是一组「嘶 + 叮 + 咔 + 嗒」的复合短音：
 *  - **金属嘶声**：白噪声过一阶高通，只在开头 3.5ms，模拟钢件相互刮擦；
 *  - **金属泛音**：3120 / 4680 / 6210 Hz 三条不谐和正弦（钟与钢片就是这种非整数倍泛音），
 *    衰减 4—7ms，这是「金属」两个字的主要来源；
 *  - **转轮本体**：320Hz 的闷响加一点 760Hz，给一点「有分量的铁疙瘩」的重心；
 *  - **定位销落位**：9ms 处再来一下 1740Hz + 一点噪声，比第一下轻，让声音有「哒-嗒」的层次。
 *
 * 全长 48ms（以前 12ms 太短，金属泛音根本来不及出来）。手划得快时后一下会压住前一下，
 * 连起来就是转轮越转越快那种「咔咔咔咔」。
 *
 * 播放通道两条都踩过坑，这里固定下来：
 *  1. **走媒体音量**（USAGE_MEDIA）。以前用 USAGE_ASSISTANCE_SONIFICATION，那是「系统音效」通道，
 *     很多手机把它关了，App 里开关开到最大也一声不响；
 *  2. **不用 SoundPool + 临时文件**。load 是异步的，短音很容易在装好之前就被 play；这里用
 *     AudioTrack 静态缓冲，一次写进内存，之后每次只把播放头拨回 0 再播。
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

    /** 48ms、44.1kHz、单声道、16bit 的一小段 WAV */
    private fun build(): ByteArray {
        val n = (SR * 0.048).toInt()
        val rnd = Random(20261224)
        val pcm = ShortArray(n)
        // 一阶高通的状态：白噪声推过去就剩「钢件刮擦」的高频嘶
        var hp = 0.0
        var prev = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SR

            val w = rnd.nextDouble() * 2 - 1
            hp = 0.92 * (hp + w - prev)
            prev = w
            // 第一下：棘爪刮过齿槽
            val grit = hp * exp(-t / 0.0035) * 0.60

            // 金属泛音：三条不谐和正弦，钢件那种「叮」的金属味
            val metal =
                sin(2 * PI * 3120.0 * t) * exp(-t / 0.0075) * 0.34 +
                    sin(2 * PI * 4680.0 * t) * exp(-t / 0.0058) * 0.22 +
                    sin(2 * PI * 6210.0 * t) * exp(-t / 0.0042) * 0.14

            // 转轮本体：有分量的铁疙瘩
            val body =
                sin(2 * PI * 320.0 * t) * exp(-t / 0.0090) * 0.30 +
                    sin(2 * PI * 760.0 * t) * exp(-t / 0.0050) * 0.12

            // 定位销在 9ms 落进下一个凹槽：轻一点的第二下，做出「哒-嗒」
            val t2 = t - 0.009
            val lock = if (t2 > 0)
                sin(2 * PI * 1740.0 * t2) * exp(-t2 / 0.0038) * 0.22 +
                    (rnd.nextDouble() * 2 - 1) * exp(-t2 / 0.0022) * 0.09
            else 0.0

            val v = ((grit + metal + body + lock) * 0.72).coerceIn(-1.0, 1.0)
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
