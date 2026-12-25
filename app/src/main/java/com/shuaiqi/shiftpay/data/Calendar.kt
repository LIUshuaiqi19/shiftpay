package com.shuaiqi.shiftpay.data

import android.content.Context
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * 日期类型。
 * 法定节假日口径：2025 年修订的《全国年节及纪念日放假办法》——全体公民放假的节日共 13 天：
 * 元旦 1 天、春节 4 天（除夕 + 初一至初三）、清明 1 天、劳动节 2 天、端午 1 天、中秋 1 天、国庆 3 天。
 */
enum class DayType { WORK, REST, HOLIDAY }

object Calendar {

    /** 一个假期：名称 + 放假区间 + 区间里哪几天是「法定 3 倍日」 */
    private data class Fest(val name: String, val from: String, val to: String, val legal: Set<String>)

    /**
     * 内置兜底表。正常走 assets/holidays/YYYY.json（放假段 + 调休 + 法定日都在里面，
     * 每年国务院通知发布后替换一个 JSON 就行，不用改代码）；
     * assets 读不到时退回这张表，内容和 assets 一致。
     */
    private val builtinFests = listOf(
        // ——— 2026（国办发明电〔2025〕7 号）———
        Fest("元旦", "2026-01-01", "2026-01-03", setOf("2026-01-01")),
        Fest(
            "春节", "2026-02-15", "2026-02-23",
            setOf("2026-02-16", "2026-02-17", "2026-02-18", "2026-02-19")
        ),
        Fest("清明", "2026-04-04", "2026-04-06", setOf("2026-04-05")),
        Fest("劳动", "2026-05-01", "2026-05-05", setOf("2026-05-01", "2026-05-02")),
        Fest("端午", "2026-06-19", "2026-06-21", setOf("2026-06-19")),
        Fest("中秋", "2026-09-25", "2026-09-27", setOf("2026-09-25")),
        Fest("国庆", "2026-10-01", "2026-10-07", setOf("2026-10-01", "2026-10-02", "2026-10-03")),

    )

    /** 调休上班日（周末但要上班） */
    private val builtinMakeup = setOf(
        "2026-01-04", "2026-02-14", "2026-02-28", "2026-05-09", "2026-09-20", "2026-10-10"
    )

    /**
     * 节假日快照：一次性算好所有派生数据（放假日、法定日、调休日、每天的节日名），
     * 查询时只做一次 epochDay 哈希。整体不可变、用 @Volatile 换引用，
     * 这样以后把联网载入挪到后台线程也不会读到「换了一半」的表。
     */
    private data class Snap(
        val fests: List<Fest>,
        /** 节日区间：名称 + 起止（解析好的 LocalDate，省掉每次 festsIn 都 parse） */
        val ranges: List<Triple<String, LocalDate, LocalDate>>,
        /** 法定 3 倍日（epochDay） */
        val legal: Set<Long>,
        /** 放假区间里的每一天（epochDay，含法定日） */
        val span: Set<Long>,
        /** 调休上班日（epochDay） */
        val makeup: Set<Long>,
        /** 这一天属于哪个节日，给日历格子上的名字用 */
        val nameByDay: Map<Long, String>
    )

    private fun buildSnap(fests: List<Fest>, makeup: Set<String>): Snap {
        val legal = HashSet<Long>(256)
        val span = HashSet<Long>(1024)
        val nameByDay = HashMap<Long, String>(1024)
        val ranges = ArrayList<Triple<String, LocalDate, LocalDate>>(fests.size)
        for (f in fests) {
            val a = runCatching { LocalDate.parse(f.from) }.getOrNull() ?: continue
            val b = runCatching { LocalDate.parse(f.to) }.getOrNull() ?: continue
            if (b.isBefore(a)) continue
            ranges.add(Triple(f.name, a, b))
            var d = a
            while (!d.isAfter(b)) {
                val k = d.toEpochDay()
                span.add(k)
                if (!nameByDay.containsKey(k)) nameByDay[k] = f.name
                d = d.plusDays(1)
            }
            for (l in f.legal) {
                runCatching { legal.add(LocalDate.parse(l).toEpochDay()) }
            }
        }
        val mk = HashSet<Long>(makeup.size)
        for (m in makeup) runCatching { mk.add(LocalDate.parse(m).toEpochDay()) }
        return Snap(fests, ranges, legal, span, mk, nameByDay)
    }

    @Volatile
    private var snap: Snap = buildSnap(builtinFests, builtinMakeup)

    private var installed = false

    /**
     * 从 assets/holidays/ 下的年份 JSON 载入节假日与调休；读不到就保持内置表。
     * 只做一次，Activity 启动时调用（几十 KB，几毫秒）。
     */
    /** 数据版本：联网更新后 +1，UI 用它当 remember 的 key */
    var version: Int = 0
        private set

    /**
     * 同一个版本号的 Compose 镜像。
     *
     * 节假日表现在是**后台**载入的（28 个 JSON 在主线程解析是冷启动最贵的一步），
     * 载完得让日历自己重画一遍。普通 Int 读在组合里不会订阅，必须走 State 才会触发重组。
     */
    val versionState = androidx.compose.runtime.mutableStateOf(0)

    /**
     * 载入节假日：先读 assets 里的年份 JSON，再用 filesDir 里联网下载的覆盖同一年
     * （联网那份更新，assets 那份只当兜底）。只做一次。
     */
    fun install(ctx: Context) {
        if (installed) return
        installed = true
        applyFrom(loadAll(ctx))
    }

    /** 联网更新完成后重新载入，让日历立刻用上新数据 */
    fun reload(ctx: Context) {
        applyFrom(loadAll(ctx))
    }

    private fun applyFrom(loaded: Pair<List<Fest>, Set<String>>?) {
        if (loaded == null || loaded.first.isEmpty()) return
        // 先在局部算完整张表，再一次性换引用：读取方永远看到一份自洽的数据
        val next = buildSnap(loaded.first, loaded.second)
        snap = next
        version++
        versionState.value = version
    }

    private fun loadAll(ctx: Context): Pair<List<Fest>, Set<String>>? {
        // 文件名 → 文本；同名时 filesDir 覆盖 assets
        val texts = LinkedHashMap<String, String>()

        // statutory.json 是「只有法定日」的兜底表，结构不一样，不能当成年份文件解析
        ctx.assets.list("holidays")?.filter { it.endsWith(".json") && it != STATUTORY_FILE }?.sorted()?.forEach { f ->
            runCatching { ctx.assets.open("holidays/$f").bufferedReader().use { it.readText() } }
                .getOrNull()?.let { texts[f] = it }
        }
        runCatching {
            java.io.File(ctx.filesDir, "holidays")
                .listFiles()
                ?.filter { it.name.endsWith(".json") && it.name != STATUTORY_FILE }
                ?.sortedBy { it.name }
                ?.forEach { f ->
                    runCatching { f.readText() }.getOrNull()?.let { texts[f.name] = it }
                }
        }
        if (texts.isEmpty()) return null

        val out = mutableListOf<Fest>()
        val makeupOut = mutableSetOf<String>()
        for (txt in texts.values) runCatching { parseInto(txt, out, makeupOut) }

        // 有年份文件的年份就按文件来（放假段 + 调休 + 法定日）；
        // 没有文件的年份（2027 及以后）只给 13 天法定日，不合并、不设调休。
        val covered = mutableSetOf<Int>()
        for (f in out) {
            covered.add(LocalDate.parse(f.from).year)
            covered.add(LocalDate.parse(f.to).year)
        }
        for (k in makeupOut) covered.add(LocalDate.parse(k).year)
        statutory(ctx).forEach { (y, list) -> if (y !in covered) out.addAll(list) }
        return out to makeupOut
    }

    /**
     * 2027 起的法定日（assets/holidays/statutory.json）。
     * 官方放假通知还没发的年份，只标 13 天法定假日，不硬凑连休和调休。
     */
    private const val STATUTORY_FILE = "statutory.json"

    private fun statutory(ctx: Context): Map<Int, List<Fest>> {
        val txt = runCatching {
            ctx.assets.open("holidays/statutory.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyMap()
        val years = runCatching { JSONObject(txt).getJSONObject("years") }.getOrNull() ?: return emptyMap()
        val out = LinkedHashMap<Int, List<Fest>>()
        for (k in years.keys()) {
            val y = k.toIntOrNull() ?: continue
            val arr = years.optJSONArray(k) ?: continue
            val list = mutableListOf<Fest>()
            for (i in 0 until arr.length()) {
                val e = arr.optJSONObject(i) ?: continue
                val d = e.optString("date")
                val n = e.optString("name")
                if (d.isBlank() || n.isBlank()) continue
                list.add(Fest(n, d, d, setOf(d)))
            }
            if (list.isNotEmpty()) out[y] = list
        }
        return out
    }

    private fun parseInto(txt: String, out: MutableList<Fest>, makeupOut: MutableSet<String>) {
        val arr = JSONObject(txt).getJSONArray("days")
        val offByName = LinkedHashMap<String, MutableList<Pair<String, Boolean>>>()
        for (i in 0 until arr.length()) {
            val e = arr.getJSONObject(i)
            val name = e.optString("name")
            val date = e.optString("date")
            if (name.isBlank() || date.isBlank()) continue
            if (e.optBoolean("isOffDay", false)) {
                offByName.getOrPut(name) { mutableListOf() }.add(date to e.optBoolean("legal", false))
            } else {
                makeupOut.add(date)
            }
        }
        offByName.forEach { (name, list) ->
            // 同一假期按日期连续性切段：哪天断开就另起一段，不会连成一大块
            val sorted = list.sortedBy { it.first }
            var segStart = 0
            for (i in 1..sorted.size) {
                val broken = i == sorted.size || run {
                    val prev = LocalDate.parse(sorted[i - 1].first)
                    val cur = LocalDate.parse(sorted[i].first)
                    cur != prev.plusDays(1)
                }
                if (broken) {
                    val seg = sorted.subList(segStart, i)
                    out.add(
                        Fest(
                            name,
                            seg.first().first,
                            seg.last().first,
                            seg.filter { it.second }.map { it.first }.toSet()
                        )
                    )
                    segStart = i
                }
            }
        }
    }

    fun typeOf(date: LocalDate, modeId: String = "cycle3"): DayType {
        val day = date.toEpochDay()
        val s = snap
        if (day in s.makeup) return DayType.WORK
        if (day in s.legal) return DayType.HOLIDAY
        if (day in s.span) return DayType.REST
        val sat = date.dayOfWeek == DayOfWeek.SATURDAY
        val sun = date.dayOfWeek == DayOfWeek.SUNDAY
        return when (modeId) {
            // 单休：只有周日算休息
            "six_one" -> if (sun) DayType.REST else DayType.WORK
            // 大小周：周日固定休，周六看这周是双休还是单休
            "big_small" -> when {
                sun -> DayType.REST
                sat && isBigWeek(date) -> DayType.REST
                else -> DayType.WORK
            }
            else -> if (sat || sun) DayType.REST else DayType.WORK
        }
    }

    /** 大小周：以 2026-04-06（周一）为第一周，双休周 / 单休周交替 */
    fun isBigWeek(date: LocalDate): Boolean {
        val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
        val weeks = java.time.temporal.ChronoUnit.WEEKS.between(LocalDate.of(2026, 4, 6), monday)
        return Math.floorMod(weeks, 2L) == 0L
    }

    fun workDaysInMonth(ym: YearMonth, modeId: String = "cycle3"): Int {
        var n = 0
        for (d in 1..ym.lengthOfMonth()) {
            if (typeOf(ym.atDay(d), modeId) == DayType.WORK) n++
        }
        return n
    }

    /** 节假日期间的非三倍日 */
    fun isHolidaySpan(date: LocalDate): Boolean {
        val s = snap
        val d = date.toEpochDay()
        return d in s.span && d !in s.legal
    }

    /** 节假日名称（元旦 / 春节 / 清明 / 劳动 / 端午 / 中秋 / 国庆）：一次哈希命中 */
    fun festName(date: LocalDate): String? = snap.nameByDay[date.toEpochDay()]

    fun isMacupDay(date: LocalDate): Boolean = date.toEpochDay() in snap.makeup

    /** 当月涉及的节假日，给日历底下那行说明用 */
    data class FestSpan(
        val name: String,
        val from: LocalDate,
        val to: LocalDate,
        val legal: List<LocalDate>,
        val estimated: Boolean = false
    )

    fun festsIn(ym: YearMonth): List<FestSpan> {
        val s = snap
        val first = ym.atDay(1)
        val last = ym.atEndOfMonth()
        val out = mutableListOf<FestSpan>()
        for ((name, a, b) in s.ranges) {
            val from = maxOf(a, first)
            val to = minOf(b, last)
            if (from.isAfter(to)) continue
            // 只取落在本月区间里的法定日：直接按 epochDay 过滤，不再逐条 parse
            val legalDays = ArrayList<LocalDate>(4)
            var d = from
            while (!d.isAfter(to)) {
                if (d.toEpochDay() in s.legal) legalDays.add(d)
                d = d.plusDays(1)
            }
            out.add(FestSpan(name, from, to, legalDays))
        }
        return out
    }

    /** 日历上给某一天用的中文说明 */
    fun labelOf(date: LocalDate, modeId: String = "cycle3"): String = when (typeOf(date, modeId)) {
        DayType.WORK -> "工作日"
        DayType.HOLIDAY -> "法定节假日（3 倍）"
        DayType.REST -> if (isHolidaySpan(date)) "节假日（2 倍）" else "休息日（2 倍）"
    }

    fun typeLabel(t: DayType) = when (t) {
        DayType.WORK -> "工作日"
        DayType.REST -> "休息日"
        DayType.HOLIDAY -> "法定节假日"
    }
}
