package com.shuaiqi.shiftpay.core

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 极简运行日志。
 *
 * 目的只有一个：出问题的时候用户能把「刚才发生了什么」原样发过来，而不是靠嘴描述。
 * 所以它要满足三条：
 *  1. 常驻内存环形缓冲，任何时候打开日志页都能看到最近 800 条；
 *  2. 同时落一份到 SharedPreferences，闪退之后日志还在（崩溃堆栈也写进来）；
 *  3. 写入不许阻塞 UI：内存里 synchronized 追加，落盘合并到后台线程。
 *
 * v2.79 改的落盘方式：以前每写一行就「读 4 万字符 → 拼接 → 写回」，年视图快滚时
 * 每秒几十次 40KB 的字符串拷贝（[YSCROLL] 一个格子一条），本身就是卡顿源。
 * 现在只在内存追加，攒够 40 行或隔 2 秒才合并落盘一次，写盘还挪到独立线程。
 * 滚动/触摸这类高频埋点改走 [detail]，默认关（实验室里可以打开）。
 */
object Dbg {

    private const val MAX = 800
    private const val PERSIST_MAX = 40000
    private const val FLUSH_LINES = 40
    private const val FLUSH_MS = 2000L

    /** 详细日志（滚动、按下、每帧位移这类）。默认关，实验室里可开 */
    @Volatile
    var verbose: Boolean = false

    private val buf = ArrayDeque<String>()
    private val fmt = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)

    @Volatile private var sp: android.content.SharedPreferences? = null
    @Volatile private var started = false

    /** 已落盘内容的尾巴（内存镜像，避免每次落盘都回读 SP） */
    private var persisted: String = ""
    /** 还没落盘的行 */
    private val pending = StringBuilder()
    private var pendingLines = 0
    private var ioHandler: Handler? = null

    private val flushTask = Runnable { flushAsync() }

    /** App 启动时调一次：接上持久化并回读上次的尾巴 */
    fun init(ctx: Context) {
        if (started) return
        synchronized(this) {
            if (started) return
            started = true
            val p = runCatching {
                ctx.applicationContext.getSharedPreferences("shiftpay_dbg", Context.MODE_PRIVATE)
            }.getOrNull()
            sp = p
            persisted = runCatching { p?.getString("log", "").orEmpty() }.getOrDefault("")
            runCatching {
                persisted.split('\n')
                    .filter { it.isNotBlank() }
                    .takeLast(MAX)
                    .forEach { buf.addLast(it) }
            }
            // 落盘放独立线程：主线程只碰内存
            val t = runCatching { HandlerThread("dbg-io").apply { start() } }.getOrNull()
            ioHandler = t?.let { Handler(it.looper) }
            val ver = runCatching {
                ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
            }.getOrNull() ?: "?"
            appendLine("${fmt.format(Date())} [APP] 启动 v$ver")
        }
    }

    fun log(tag: String, msg: String) {
        val line = "${fmt.format(Date())} [$tag] $msg"
        synchronized(this) { appendLine(line) }
    }

    /** 高频埋点：只在实验室打开详细日志时才记，不进默认运行日志 */
    fun detail(tag: String, msg: String) {
        if (verbose) log(tag, msg)
    }

    /** 带耗时的便捷写法：内部用 nanoTime 差值 */
    inline fun timed(tag: String, label: String, block: () -> Unit) {
        val t0 = System.nanoTime()
        block()
        log(tag, "$label ${(System.nanoTime() - t0) / 1_000_000}ms")
    }

    fun dump(): String = synchronized(this) { buf.joinToString("\n") }

    /** 崩溃前同步落盘：异步队列来不及，这里直接 commit 全量 */
    fun flushSync() {
        synchronized(this) {
            val p = sp ?: return
            if (pending.isNotEmpty()) {
                persisted = merge(persisted, pending.toString())
                pending.setLength(0)
                pendingLines = 0
            }
            runCatching { p.edit().putString("log", persisted).commit() }
        }
    }

    fun count(): Int = synchronized(this) { buf.size }

    fun clear() {
        synchronized(this) {
            buf.clear()
            persisted = ""
            pending.setLength(0)
            pendingLines = 0
            ioHandler?.removeCallbacks(flushTask)
            runCatching { sp?.edit()?.remove("log")?.apply() }
        }
    }

    // ---------------- 内部（下面几个都在 this 锁里） ----------------

    private fun appendLine(line: String) {
        buf.addLast(line)
        while (buf.size > MAX) buf.removeFirst()
        if (pending.isNotEmpty()) pending.append('\n')
        pending.append(line)
        pendingLines++
        val h = ioHandler
        if (h == null) {
            // 没有后台线程（极少见）：当场合并一次，别丢日志
            flushAsync()
            return
        }
        h.removeCallbacks(flushTask)
        if (pendingLines >= FLUSH_LINES) h.post(flushTask) else h.postDelayed(flushTask, FLUSH_MS)
    }

    /** 把 pending 交给后台线程合并落盘；主线程只做一次 toString */
    private fun flushAsync() {
        val p = sp ?: return
        // 这个函数既会被主线程（攒满 40 行）调，也会被 dbg-io 线程（定时）调，取 pending 必须进锁
        val text = synchronized(this) {
            if (pending.isEmpty()) return
            pending.toString().also {
                pending.setLength(0)
                pendingLines = 0
            }
        }
        val run = Runnable {
            val out = synchronized(this@Dbg) {
                persisted = merge(persisted, text)
                persisted
            }
            runCatching { p.edit().putString("log", out).apply() }
        }
        val h = ioHandler
        if (h == null || h.looper == Looper.myLooper()) run.run() else h.post(run)
    }

    /** 旧尾巴 + 新行，超长就只留最后 PERSIST_MAX 个字符 */
    private fun merge(old: String, add: String): String {
        val merged = when {
            old.isEmpty() -> add
            add.isEmpty() -> old
            else -> old + "\n" + add
        }
        return if (merged.length > PERSIST_MAX) merged.substring(merged.length - PERSIST_MAX) else merged
    }
}
