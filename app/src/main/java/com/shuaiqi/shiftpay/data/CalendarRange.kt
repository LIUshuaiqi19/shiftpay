package com.shuaiqi.shiftpay.data

import java.time.LocalDate
import java.time.YearMonth

/**
 * 日历时间窗——整个 App 唯一的年份范围来源。
 *
 * 分两段：
 *  - **默认窗口**：[yearFirst] ～ [yearLast]（当前年 −40 ～ 当前年 +20）。
 *    这一段是日常滚动区，年视图、月历分页正常预加载、预排班，不打扰用户。
 *  - **早年区**：[earlyFirst] ～ [yearFirst]−1（1970 ～ 分界线前一年）。
 *    这一段是历史数据，默认**不**预加载：第一次翻到要问一句「按需加载」，
 *    用户确认后才跑这一年，本次运行内记住，重启再问。
 *
 * 为什么要分：年视图原来是「今年 ±40/20」，月历硬编码 2000—2150，
 * 结果年视图能滚到 1986、点下去却静默跳到 2000 年 1 月。现在两边都从这里取，
 * 而且早年区统一走「确认 + 加载」，滚动手感不受影响。
 */
object CalendarRange {

    /** 默认窗口往前多少年 */
    const val BEFORE = 40

    /** 默认窗口往后多少年 */
    const val AFTER = 20

    /** 再早也不会早过这一年（早年区的最早一年） */
    const val FLOOR_YEAR = 1970

    /** 最早能翻到的年份：比它更早的一概没有 */
    const val earlyFirst: Int = FLOOR_YEAR

    /**
     * 有内置放假数据的起始年。
     * `assets/holidays/` 从 2000 年那一份开始，更早的年份日历上不会有
     * 「元旦/春节/国庆」这些名字，只看周末和排班。
     */
    const val HOLIDAY_FROM = 2000

    /** 默认窗口的第一年（= 分界线：这一年及以后免确认） */
    val yearFirst: Int = (LocalDate.now().year - BEFORE).coerceAtLeast(FLOOR_YEAR)

    /** 默认窗口的最后一年 */
    val yearLast: Int = LocalDate.now().year + AFTER

    /** 分界线那一年的一月 */
    val boundary: YearMonth = YearMonth.of(yearFirst, 1)

    /** 能翻到的最早一个月 */
    val first: YearMonth = YearMonth.of(earlyFirst, 1)

    /** 能翻到的最晚一个月 */
    val last: YearMonth = YearMonth.of(yearLast, 12)

    /** 这一年的数据要不要先问一句「按需加载」 */
    fun isEarly(year: Int): Boolean = year < yearFirst

    /** 这一年在不在可翻范围内 */
    fun inWindow(year: Int): Boolean = year in earlyFirst..yearLast

    /** 月历分页用的完整月份列表：早年区也在里面，只是没确认前不跑数据 */
    val months: List<YearMonth> by lazy {
        val out = ArrayList<YearMonth>((yearLast - earlyFirst + 1) * 12)
        var m = first
        while (!m.isAfter(last)) {
            out.add(m)
            m = m.plusMonths(1)
        }
        out
    }
}
