package com.shuaiqi.shiftpay.core

import android.os.Handler
import android.os.Looper
import android.view.Choreographer

/**
 * 掉帧观测：只统计、不参与绘制。
 *
 * 为什么要有它：这台机器没有可用的模拟器，卡顿只能靠用户说「卡」——说不清卡在哪一页、
 * 卡多少毫秒。这里挂一个 Choreographer 回调，把超过阈值的帧连同耗时写进运行日志，
 * 用户从「我的 → 运行日志」复制出来，就知道是首页翻月、年视图滚动还是二级页进场在掉。
 *
 * 开关跟着「实验室 → 详细日志」走，默认关：观测本身也要一点开销，而且日志会被刷满。
 */
object Jank {

    /** 超过这个时长算掉帧（60Hz 的预算是 16.6ms，留一点余量给 vsync 抖动） */
    private const val SLOW_MS = 22.0

    /** 超过这个间隔就当「App 不在前台」：正常一帧再卡也卡不到一秒半 */
    private const val PAUSE_MS = 1500.0

    /** 一秒最多写这么多条，避免真卡死的时候日志自己把主线程拖住 */
    private const val MAX_PER_SEC = 12

    @Volatile private var enabled = false
    private var started = false
    private var lastFrame = 0L
    private var lastWindow = 0L
    private var inWindow = 0
    private val main = Handler(Looper.getMainLooper())

    private val cb = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!enabled) {
                started = false
                return
            }
            val prev = lastFrame
            lastFrame = frameTimeNanos
            if (prev != 0L) {
                val ms = (frameTimeNanos - prev) / 1_000_000.0
                // 切后台、锁屏、分屏挂起时不出帧，这一段间隔会被算成「一帧卡了几十秒」——
                // 日志里那些 13475ms、449862ms 全是这么来的，混在里面会把真掉帧的判断带偏。
                // 超过 1.5 秒一律当成「App 不在前台」，单独记一行，不进掉帧统计
                if (ms >= PAUSE_MS) {
                    Dbg.log("JANK", "后台 ${"%.1f".format(ms / 1000.0)}s 无帧（不计）")
                    return
                }
                if (ms >= SLOW_MS) {
                    val now = System.currentTimeMillis()
                    if (now - lastWindow > 1000L) {
                        lastWindow = now
                        inWindow = 0
                    }
                    if (inWindow < MAX_PER_SEC) {
                        inWindow++
                        Dbg.log("JANK", "%.1fms".format(ms))
                    }
                }
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    /** 主线程调用；重复开只挂一次 */
    fun setEnabled(on: Boolean) {
        if (enabled == on) return
        enabled = on
        lastFrame = 0L
        if (on && !started) {
            started = true
            main.post { Choreographer.getInstance().postFrameCallback(cb) }
        }
    }
}
