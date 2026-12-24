package com.shuaiqi.shiftpay.io

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.nio.ByteOrder

/**
 * 只干一件事：把音频文件解成一条包络（每格取这段里最响的振幅），给裁剪页画波形用。
 *
 * 不落盘、不重编码，解到 40 秒就够（提示音最多 0.5s，人也不会传一首歌来当提示音）。
 * 解不出来（格式怪、编码不支持）就返回空数组，页面照样能拉窗口试听。
 */
object AudioPeaks {

    data class Result(val durationMs: Long, val peaks: FloatArray)

    fun read(path: String, buckets: Int = 96, maxMs: Long = 40_000L): Result {
        val empty = FloatArray(buckets)
        val ex = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            ex.setDataSource(path)
            var track = -1
            var format: MediaFormat? = null
            for (i in 0 until ex.trackCount) {
                val f = ex.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    track = i
                    format = f
                    break
                }
            }
            if (track < 0 || format == null) return Result(0L, empty)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return Result(0L, empty)
            val durUs =
                if (format.containsKey(MediaFormat.KEY_DURATION)) format.getLong(MediaFormat.KEY_DURATION) else 0L
            val durationMs = durUs / 1000L

            ex.selectTrack(track)
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var channels = 1
            var sampleRate = 44100
            var frames = 0L
            val totalFrames = if (durationMs > 0) durationMs * sampleRate / 1000L else 0L
            // 先按「预计总时长」算每格多长；拿到真实采样率后再修正
            var framesPerBucket = 0.0
            var capFrame = 0L

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val buf = codec.getInputBuffer(inIdx)!!
                        val n = ex.readSampleData(buf, 0)
                        if (n < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, n, ex.sampleTime, 0)
                            ex.advance()
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(info, 10_000)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val of = codec.outputFormat
                    channels = of.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                    sampleRate = of.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                    val capMs = if (durationMs > 0) minOf(durationMs, maxMs) else maxMs
                    val total = capMs * sampleRate / 1000.0
                    framesPerBucket = (total / buckets).coerceAtLeast(1.0)
                    capFrame = capFrames(maxMs, sampleRate)
                } else if (outIdx >= 0) {
                    val buf = codec.getOutputBuffer(outIdx)
                    if (buf != null && info.size > 0) {
                        buf.position(info.offset)
                        buf.limit(info.offset + info.size)
                        val shorts = buf.order(ByteOrder.nativeOrder()).asShortBuffer()
                        val count = shorts.remaining()
                        var i = 0
                        while (i + channels <= count) {
                            var peak = 0
                            for (c in 0 until channels) {
                                val v = kotlin.math.abs(shorts.get(i + c).toInt())
                                if (v > peak) peak = v
                            }
                            i += channels
                            if (framesPerBucket > 0) {
                                val b = (frames / framesPerBucket).toInt()
                                if (b in 0 until buckets) {
                                    val f = peak / 32768f
                                    if (f > empty[b]) empty[b] = f
                                }
                                if (capFrame > 0 && frames > capFrame) {
                                    outputDone = true
                                    break
                                }
                            }
                            frames++
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                }
            }
            // 解码得到的时长远比容器写的靠谱（有的 mp3 头里时长是估的）
            val realMs = if (sampleRate > 0) frames * 1000L / sampleRate else durationMs
            return Result(if (realMs > 0) realMs else durationMs, empty)
        } catch (e: Exception) {
            return Result(0L, empty)
        } finally {
            try {
                codec?.stop()
            } catch (e: Exception) {
            }
            try {
                codec?.release()
            } catch (e: Exception) {
            }
            try {
                ex.release()
            } catch (e: Exception) {
            }
        }
    }

    private fun capFrames(maxMs: Long, sampleRate: Int): Long = maxMs * sampleRate / 1000L
}
