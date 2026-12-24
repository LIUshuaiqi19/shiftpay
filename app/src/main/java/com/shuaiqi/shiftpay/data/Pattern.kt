package com.shuaiqi.shiftpay.data

/**
 * 工作模式（排班制）。
 * cycle = 每天一个字符的循环序列；null 表示按月切半（两班半月倒）。
 * shifts / timeXxx = 这个模式用到哪些班次、每个班的默认时段（班次管理里可以改）。
 * 只有三班倒支持导入考勤表，其余模式只能日历手改 + 导出。
 */
enum class WorkMode(
    val id: String,
    val label: String,
    val summary: String,
    val detail: String,
    val cycle: String?,
    val anchor: String,
    val importable: Boolean,
    val periodText: String,
    val shifts: List<Shift>,
    val timeDay: String,
    val timeMid: String,
    val timeNight: String
) {
    THREE_SHIFT(
        "cycle3", "三班倒", "白班 / 中班 / 夜班 + 休，四天一循环",
        "现在的排法：第 1 天休、第 2 天白、第 3 天中、第 4 天夜，四天转一圈。只有这个模式能导入公司考勤表。",
        "休白中夜", "2026-04-01", true, "4 天循环",
        listOf(Shift.DAY, Shift.MID, Shift.NIGHT, Shift.REST),
        "08:30 — 21:00", "13:00 — 次日 01:30", "21:00 — 次日 08:00"
    ),
    FIVE_TWO(
        "five_two", "双休", "周一到周五白班，周末双休",
        "互联网最常见的做五休二。周六周日算休息日，如果那天上班按休息日工时进 2 倍池。",
        "白白白白白休休", "2026-04-06", false, "7 天循环",
        listOf(Shift.DAY, Shift.REST),
        "09:00 — 18:00", "", ""
    ),
    SIX_ONE(
        "six_one", "单休", "周一到周六白班，只休周日",
        "做六休一。周六按正常出勤算，不按休息日给 2 倍，工作日基数也跟着变。",
        "白白白白白白休", "2026-04-06", false, "7 天循环",
        listOf(Shift.DAY, Shift.REST),
        "09:00 — 18:00", "", ""
    ),
    BIG_SMALL(
        "big_small", "大小休", "一周双休、一周单休交替",
        "互联网的大小周。双休那周的周六算休息日，单休那周的周六算正常出勤，两周一轮。",
        "白白白白白休休白白白白白白休", "2026-04-06", false, "14 天循环",
        listOf(Shift.DAY, Shift.REST),
        "09:00 — 18:00", "", ""
    ),
    WEEK_FLIP(
        "week_flip", "一周一倒", "一周白班、一周夜班，各带一天休",
        "两班倒里的常见排法：白班六天加一天休，接着夜班六天加一天休，两周一轮。",
        "白白白白白白休夜夜夜夜夜夜休", "2026-04-06", false, "14 天循环",
        listOf(Shift.DAY, Shift.NIGHT, Shift.REST),
        "08:00 — 20:00", "", "20:00 — 次日 08:00"
    ),
    HALF_MONTH(
        "half_month", "两班半月倒", "每月 1—15 白班、16—月底夜班，下月反过来",
        "工厂最常见的两班倒：1 号和 16 号左右倒班，一个月倒两次，不分周末。",
        null, "2026-04-01", false, "按月切半",
        listOf(Shift.DAY, Shift.NIGHT, Shift.REST),
        "08:00 — 20:00", "", "20:00 — 次日 08:00"
    ),
    DAY_NIGHT_REST(
        "dnrr", "白夜休休", "白、夜、休、休，四天一循环",
        "两天班两天休，12 小时两班制常见排法，四天一轮。",
        "白夜休休", "2026-04-01", false, "4 天循环",
        listOf(Shift.DAY, Shift.NIGHT, Shift.REST),
        "08:00 — 20:00", "", "20:00 — 次日 08:00"
    ),
    SELF(
        "self", "自签到", "不预排班，日历上点哪天上了就哪天算",
        "适合排班不固定的人：日历上默认没有班次色块，点一天就是签到，选白/中/夜和加班时长。没点的那天算休息，不会按模板硬塞班次。",
        null, "2026-04-01", false, "手动签到",
        listOf(Shift.DAY, Shift.MID, Shift.NIGHT, Shift.REST),
        "08:30 — 21:00", "13:00 — 次日 01:30", "21:00 — 次日 08:00"
    ),
    CUSTOM(
        "custom", "自定义轮班", "自己写循环序列",
        "序列按天循环，一个字一天：白 / 中 / 夜 / 休。比如「白白夜夜休」就是两天白、两天夜、一天休。",
        null, "2026-04-01", false, "自定义",
        listOf(Shift.DAY, Shift.MID, Shift.NIGHT, Shift.REST),
        "08:30 — 21:00", "13:00 — 次日 01:30", "21:00 — 次日 08:00"
    );

    /** 这些模式的休息日不是自然周末，工作日基数要按模式算 */
    val fixedWeek: Boolean get() = id == FIVE_TWO.id || id == SIX_ONE.id || id == BIG_SMALL.id

    /** 两班倒（12 小时班）：切换时把计薪小时压到 11h */
    val twoShift: Boolean get() = id == WEEK_FLIP.id || id == HALF_MONTH.id || id == DAY_NIGHT_REST.id

    /** 自签到：日历上不预排班，只能手动点 */
    val manualOnly: Boolean get() = id == SELF.id

    /** 序列可以手改的模式 */
    val editableCycle: Boolean get() = id == THREE_SHIFT.id || id == CUSTOM.id

    /** 该模式的默认计薪小时：固定周 8h，两班倒 11h，三班倒沿用 11.5 / 11.5 / 11 */
    val defDayHours: Double get() = if (twoShift) 11.0 else if (fixedWeek) 8.0 else 11.5
    val defMidHours: Double get() = if (twoShift) 11.0 else if (fixedWeek) 8.0 else 11.5
    val defNightHours: Double get() = if (twoShift) 11.0 else if (fixedWeek) 8.0 else 11.0

    /** 这个模式用到中班吗 */
    val hasMid: Boolean get() = shifts.contains(Shift.MID)
}

object Pattern {
    val all: List<WorkMode> = WorkMode.values().toList()

    fun of(id: String): WorkMode = all.firstOrNull { it.id == id } ?: WorkMode.THREE_SHIFT

    /** 实际用于生成班次的循环序列 */
    fun cycleOf(s: Settings): String {
        val m = of(s.modeId)
        return when {
            m.editableCycle -> s.cycle.ifBlank { m.cycle ?: "休白中夜" }
            m.cycle != null -> m.cycle
            else -> s.cycle.ifBlank { "休白中夜" }
        }
    }

    /** 班次时段：设置里改过就用改过的，否则用模式默认 */
    fun timeOf(s: Settings, shift: Shift): String {
        val m = of(s.modeId)
        return when (shift) {
            Shift.DAY -> s.tDay.ifBlank { m.timeDay }
            Shift.MID -> s.tMid.ifBlank { m.timeMid }
            Shift.NIGHT -> s.tNight.ifBlank { m.timeNight }
            else -> "不排班"
        }
    }
}
