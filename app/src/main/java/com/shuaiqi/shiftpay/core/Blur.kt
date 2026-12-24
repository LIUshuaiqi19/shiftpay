package com.shuaiqi.shiftpay.core

import android.graphics.Bitmap

/**
 * 真模糊：盒式模糊跑两轮（水平一遍、垂直一遍算一轮）——近似高斯，边缘平滑过渡。
 *
 * 为什么不继续用「把图缩到 190 再放大」：那只是降采样，放大时每个源像素摊成
 * 一大块，看着就是像素画。要「糊」，得先真的把像素混起来，再放大。
 * 只在滑杆跨档时算一次，尺寸压在 520 长边以内，几十毫秒。
 */
object Blur {

    fun soft(src: Bitmap, radius: Int): Bitmap {
        val r = radius.coerceIn(1, 48)
        val w = src.width
        val h = src.height
        if (w < 3 || h < 3) return src
        val pix = IntArray(w * h)
        src.getPixels(pix, 0, w, 0, 0, w, h)
        var a = pix
        repeat(2) {
            a = vertical(horizontal(a, w, h, r), w, h, r)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(a, 0, w, 0, 0, w, h)
        return out
    }

    private fun horizontal(src: IntArray, w: Int, h: Int, r: Int): IntArray {
        val out = IntArray(w * h)
        val win = 2 * r + 1
        for (y in 0 until h) {
            val base = y * w
            var sr = 0
            var sg = 0
            var sb = 0
            for (i in -r..r) {
                val c = src[base + i.coerceIn(0, w - 1)]
                sr += (c shr 16) and 0xFF
                sg += (c shr 8) and 0xFF
                sb += c and 0xFF
            }
            for (x in 0 until w) {
                out[base + x] = (0xFF shl 24) or ((sr / win) shl 16) or ((sg / win) shl 8) or (sb / win)
                val co = src[base + (x - r).coerceIn(0, w - 1)]
                val ci = src[base + (x + r + 1).coerceIn(0, w - 1)]
                sr += ((ci shr 16) and 0xFF) - ((co shr 16) and 0xFF)
                sg += ((ci shr 8) and 0xFF) - ((co shr 8) and 0xFF)
                sb += (ci and 0xFF) - (co and 0xFF)
            }
        }
        return out
    }

    private fun vertical(src: IntArray, w: Int, h: Int, r: Int): IntArray {
        val out = IntArray(w * h)
        val win = 2 * r + 1
        for (x in 0 until w) {
            var sr = 0
            var sg = 0
            var sb = 0
            for (i in -r..r) {
                val c = src[i.coerceIn(0, h - 1) * w + x]
                sr += (c shr 16) and 0xFF
                sg += (c shr 8) and 0xFF
                sb += c and 0xFF
            }
            for (y in 0 until h) {
                out[y * w + x] = (0xFF shl 24) or ((sr / win) shl 16) or ((sg / win) shl 8) or (sb / win)
                val co = src[(y - r).coerceIn(0, h - 1) * w + x]
                val ci = src[(y + r + 1).coerceIn(0, h - 1) * w + x]
                sr += ((ci shr 16) and 0xFF) - ((co shr 16) and 0xFF)
                sg += ((ci shr 8) and 0xFF) - ((co shr 8) and 0xFF)
                sb += (ci and 0xFF) - (co and 0xFF)
            }
        }
        return out
    }
}
