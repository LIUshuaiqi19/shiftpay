package com.shuaiqi.shiftpay.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.YearMonth

/**
 * 节假日联网更新。
 *
 * 数据来自 timor.tech 的公开接口（https://timor.tech/api/holiday/year/2027），
 * 它把国务院办公厅每年的放假通知整理成 json，接口免费、无需注册。
 *
 * 拉回来以后转成和 assets 里一样的结构（{year, days:[{name,date,isOffDay,legal}]}），
 * 存到 filesDir/holidays/2027.json。Calendar 载入时优先用这份，assets 那份只当兜底。
 * 这样即使某天接口挂了、或者没网，日历也不会空掉。
 */
object HolidaySync {

    private const val BASE = "https://timor.tech/api/holiday/year/"
    private const val UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 ShiftPay/2.25"

    /** 缓存目录：应用私有，卸载即清 */
    private fun dir(ctx: Context): File = File(ctx.filesDir, "holidays").apply { mkdirs() }

    fun cacheFile(ctx: Context, year: Int): File = File(dir(ctx), "$year.json")

    fun lastCheck(ctx: Context): Long =
        ctx.getSharedPreferences("shiftpay", Context.MODE_PRIVATE)
            .getLong("holiday_checked", 0L)

    private fun markChecked(ctx: Context, at: Long) {
        ctx.getSharedPreferences("shiftpay", Context.MODE_PRIVATE)
            .edit().putLong("holiday_checked", at).apply()
    }

    /**
     * 自动更新：联网拉今年和明年的数据。
     * @return 是否有年份被更新（true 时调用方应让日历重算）
     */
    fun autoUpdate(ctx: Context): Boolean {
        val now = System.currentTimeMillis()
        val thisYear = YearMonth.now().year
        val missingNext = !cacheFile(ctx, thisYear + 1).exists()
        // 正常一周查一次；跨年缺明年数据时立刻补
        val stale = now - lastCheck(ctx) > 7L * 24 * 3600 * 1000
        if (!stale && !missingNext) return false

        var changed = false
        for (y in listOf(thisYear, thisYear + 1)) {
            if (y > OFFICIAL_LAST) continue
            val file = cacheFile(ctx, y)
            if (file.exists() && !stale && y == thisYear) continue
            val json = runCatching { fetchYear(y) }.getOrNull() ?: continue
            if (json == null) continue
            runCatching { file.writeText(json) }.onSuccess { changed = true }
        }
        // 无论成功与否都记一次时间，避免没网时每次启动都去试
        markChecked(ctx, now)
        return changed
    }

    /** 强制刷新（用户手动点「更新节假日」时用） */
    fun refresh(ctx: Context, years: List<Int> = listOf(YearMonth.now().year, YearMonth.now().year + 1)): Int {
        var n = 0
        for (y in years) {
            val json = runCatching { fetchYear(y) }.getOrNull() ?: continue
            runCatching { cacheFile(ctx, y).writeText(json) }.onSuccess { n++ }
        }
        markChecked(ctx, System.currentTimeMillis())
        return n
    }

    /**
     * 请求一年并转成本地格式。返回 null 表示接口没给可用数据。
     */
    fun fetchYear(year: Int): String? {
        val conn = (URL(BASE + year).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 8000
            setRequestProperty("User-Agent", UA)
            setRequestProperty("Accept", "application/json")
        }
        val text = try {
            if (conn.responseCode != 200) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }

        val root = JSONObject(text)
        if (root.optInt("code", -1) != 0) return null
        val holiday = root.optJSONObject("holiday") ?: return null

        val days = JSONArray()
        for (k in holiday.keys()) {
            val o = holiday.optJSONObject(k) ?: continue
            val date = o.optString("date").ifBlank { "$year-$k" }
            val off = o.optBoolean("holiday", false)
            val wage = o.optInt("wage", 0)
            val rawName = o.optString("name")
            if (off) {
                val name = normalize(rawName)
                if (name.isBlank()) continue
                days.put(
                    JSONObject().apply {
                        put("name", name)
                        put("date", date)
                        put("isOffDay", true)
                        put("legal", wage >= 3)
                    }
                )
            } else {
                // holiday=false 就是调休上班的周末
                days.put(
                    JSONObject().apply {
                        put("name", "调休")
                        put("date", date)
                        put("isOffDay", false)
                        put("legal", false)
                    }
                )
            }
        }
        if (days.length() == 0) return null

        return JSONObject().apply {
            put("year", year)
            put("source", JSONArray().put("timor.tech").put("国务院办公厅放假通知"))
            put("days", days)
        }.toString()
    }

    /**
     * timor 的春节段里 name 会逐天变成「除夕」「初一」「初二」…，
     * 这里统一收敛成日历上要显示的两三个字。
     */
    private fun normalize(raw: String): String {
        val s = raw.trim()
        if (s.isEmpty()) return ""
        return when {
            s.contains("春节") || s.contains("除夕") ||
                Regex("初[一二三四五六七八九十]").containsMatchIn(s) -> "春节"
            s.contains("元旦") -> "元旦"
            s.contains("清明") -> "清明"
            s.contains("劳动") -> "劳动"
            s.contains("端午") -> "端午"
            s.contains("中秋") -> "中秋"
            s.contains("国庆") -> "国庆"
            else -> s.removeSuffix("节").take(3)
        }
    }

    // ————— 年假期的读改写：给「我的 → 年假期」用 —————

    /** 国务院已经发过放假通知的最后一年，之后的年份只有法定日、没有调休 */
    const val OFFICIAL_LAST = 2026

    /**
     * 能查 / 能改的年份范围，跟日历能翻到的范围一模一样（CalendarRange）：
     * 下界是月历最早那一格，上界是时间窗最后一年。
     * 以前这里是写死的 2000—2099：比 2000 早的翻得到却改不了，2099 那种翻不到的年份又白列着。
     */
    val FIRST_YEAR: Int get() = CalendarRange.earlyFirst
    val LAST_YEAR: Int get() = CalendarRange.yearLast

    /** 一天假：日期 + 名字 + 是否放假 + 是否 3 倍（法定） */
    data class Day(val date: String, val name: String, val off: Boolean, val legal: Boolean)

    /** 这一年现在用的到底是哪份数据：本地改过 / 内置整套 / 只有法定日 / 空 */
    fun sourceOf(ctx: Context, y: Int): String = when {
        cacheFile(ctx, y).exists() -> "本地数据"
        runCatching { ctx.assets.open("holidays/$y.json").close() }.isSuccess -> "内置整套"
        statutoryOf(ctx, y).isNotEmpty() -> "只有法定日"
        else -> "未收录"
    }

    /** 读这一年生效的数据（本地覆盖 > assets > 法定日推算） */
    fun readYear(ctx: Context, y: Int): List<Day> {
        cacheFile(ctx, y).takeIf { it.exists() }?.let { f ->
            runCatching { f.readText() }.getOrNull()?.let { return parse(it) }
        }
        runCatching { ctx.assets.open("holidays/$y.json").bufferedReader().use { it.readText() } }
            .getOrNull()?.let { return parse(it) }
        return statutoryOf(ctx, y)
    }

    private fun parse(txt: String): List<Day> {
        val arr = runCatching { JSONObject(txt).getJSONArray("days") }.getOrNull() ?: return emptyList()
        val out = mutableListOf<Day>()
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            val d = e.optString("date")
            val n = e.optString("name")
            if (d.isBlank() || n.isBlank()) continue
            out.add(Day(d, n, e.optBoolean("isOffDay", true), e.optBoolean("legal", false)))
        }
        return out.sortedWith(compareBy({ it.date }, { if (it.off) 0 else 1 }))
    }

    private fun statutoryOf(ctx: Context, y: Int): List<Day> {
        val txt = runCatching {
            ctx.assets.open("holidays/statutory.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()
        val arr = runCatching {
            JSONObject(txt).getJSONObject("years").optJSONArray(y.toString())
        }.getOrNull() ?: return emptyList()
        val out = mutableListOf<Day>()
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            val d = e.optString("date")
            val n = e.optString("name")
            if (d.isBlank() || n.isBlank()) continue
            out.add(Day(d, n, true, true))
        }
        return out
    }

    /** 写成本地数据（会盖住内置那份）；改完要 Calendar.reload 才会上日历 */
    fun writeYear(ctx: Context, y: Int, days: List<Day>) {
        val arr = JSONArray()
        days.sortedWith(compareBy({ it.date }, { if (it.off) 0 else 1 })).forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("name", d.name)
                    put("date", d.date)
                    put("isOffDay", d.off)
                    put("legal", d.legal)
                }
            )
        }
        val root = JSONObject().apply {
            put("year", y)
            put("source", JSONArray().put("用户在 App 内编辑"))
            put("days", arr)
        }
        runCatching { cacheFile(ctx, y).writeText(root.toString()) }
    }

    /** 删掉本地那份，回到内置 / 法定日 */
    fun clearYear(ctx: Context, y: Int) {
        runCatching { cacheFile(ctx, y).delete() }
    }
}
