package com.shuaiqi.shiftpay

import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.ui.App
import com.shuaiqi.shiftpay.ui.paletteFor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 边到边：键盘只顶起内容，底部 tab 位置固定
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // 关键：在 setContent 之前就把窗口底色定成和 Compose 首帧背景完全相同的颜色。
        // 从点图标到第一帧之间，系统画的就是这块底色，所以没有白屏、也没有黑屏闪一下。
        applyWindowBackground()
        hookCrashLog()
        // 节假日/调休数据从 assets/holidays/*.json 载入，读不到就用内置表。
        // 这一步以前卡在 onCreate 里同步做（28 个文件解码 + JSON 解析），是冷启动最贵的一段；
        // 现在甩到后台线程：日历先按星期规则画出来，装完 Calendar.versionState 一变自动重画。
        // 兜一层：假期表再有问题也不能把启动打断（v2.75 就是 statutory.json 被当成年份文件解析，直接白屏闪退）
        Thread {
            runCatching { Calendar.install(applicationContext) }
        }.start()
        setContent { App() }
    }

    /**
     * 把最近一次崩溃的堆栈留在 pref 里。
     * 这台机器没有可用的模拟器，UI 崩了只能靠真机反馈；有了这条记录，
     * 「我的 → 关于」里能直接看到崩在哪个类哪一行，不用每次都靠猜。
     */
    private fun hookCrashLog() {
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                val trace = android.util.Log.getStackTraceString(e)
                // 必须 commit：进程马上要死，apply 的落盘任务排在线程池里，
                // 来不及写就没了（之前「上次闪退」一直是空的，就是这里用了 apply）
                getSharedPreferences("shiftpay", MODE_PRIVATE).edit()
                    .putString("crash_last", trace.take(3000))
                    .putLong("crash_at", System.currentTimeMillis())
                    .commit()
                // 同一条崩溃也进运行日志，用户复制日志时能带上崩溃前的上下文
                com.shuaiqi.shiftpay.core.Dbg.log(
                    "CRASH",
                    (e.javaClass.simpleName + ": " + (e.message ?: "")) + "\n" + trace.take(1200)
                )
                com.shuaiqi.shiftpay.core.Dbg.flushSync()
            }
            prev?.uncaughtException(t, e)
        }
    }

    /**
     * 把窗口底色先刷成和 Compose 首帧一致的颜色，避免开屏闪白/闪黑。
     *
     * 以前为了「不做 JSON 解析」用正则从原始字符串里抠 themeMode / accent，
     * 字段一改名（或者以后改成嵌套结构）就会静默回落到系统主题。这里直接走模型解析：
     * 一份设置 JSON 只有几 KB，冷启动多花的这点时间远小于一次错误的代价。
     */
    private fun applyWindowBackground() {
        val sp = getSharedPreferences("shiftpay", MODE_PRIVATE)
        val st = runCatching { Settings.fromJson(sp.getString("settings", null)) }
            .getOrElse { Settings() }
        val dark = when (st.themeMode) {
            "light" -> false
            "dark" -> true
            else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        }
        val accent = st.accent
        runCatching {
            window.setBackgroundDrawable(ColorDrawable(paletteFor(dark, accent).bg.toArgb()))
        }
    }
}
