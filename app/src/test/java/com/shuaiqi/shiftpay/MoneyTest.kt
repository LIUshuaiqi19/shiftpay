package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Shift
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * 钱的四舍五入 + 日期类型边界。
 *
 * 这两块以前完全靠真机肉眼看，改了 `Engine.compute` 谁也不知道工资条会不会差一分钱。
 */
class MoneyTest {

    private fun isCent(v: Double) = Math.abs(v * 100.0 - Math.round(v * 100.0)) < 1e-6

    /** 2026-04 全勤白班、不带加班：应付就是固定工资那一坨，不许出现 .9999 的尾巴 */
    @Test
    fun fullAttendance_noOt_shouldPayIsClean() {
        val ym = YearMonth.of(2026, 4)
        val s = Settings(myName = "测试")
        val recs = HashMap<LocalDate, DayRecord>()
        for (d in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(d)
            if (Calendar.typeOf(date, s.modeId) == DayType.WORK) {
                recs[date] = DayRecord(shift = Shift.DAY, imported = true)
            }
        }
        val sum = Engine.compute(ym, recs, s, emptyList())
        println("== 工作日=${sum.workDays} 出勤=${sum.shifts} 池1.5=${sum.pool15} 池2=${sum.pool20}")
        println("== 加班费=${sum.otPay} 应付=${sum.shouldPay} 税=${sum.tax} 实发=${sum.realPay}")
        assertEquals(21, sum.workDays)
        // 该进的池子进了、加班费为 0，应付就是固定部分
        assertEquals(s.fixed + s.subsidyFixed, sum.shouldPay, 1e-9)
        assertTrue("应付必须是整分: ${sum.shouldPay}", isCent(sum.shouldPay))
        assertTrue("实发必须是整分: ${sum.realPay}", isCent(sum.realPay))
    }

    /** 有加班时：应付 = 各项（都取整到分）相加，工资条上能对得上 */
    @Test
    fun withOt_partsSumToTotal() {
        val ym = YearMonth.of(2026, 4)
        val s = Settings(myName = "测试")
        val recs = HashMap<LocalDate, DayRecord>()
        var i = 0
        for (d in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(d)
            if (Calendar.typeOf(date, s.modeId) == DayType.WORK) {
                // 每三天塞一个 2 小时加班，让 1.5 倍池里有零头
                recs[date] = DayRecord(shift = Shift.DAY, ot = if (i % 3 == 0) 2.0 else 0.0, imported = true)
                i++
            }
        }
        val sum = Engine.compute(ym, recs, s, emptyList())
        println("== 池1.5=${sum.pool15} 缺额=${sum.lack} 剩余=${sum.remain15} 加班费=${sum.otPay}")
        println("== 中班=${sum.midPay} 夜班=${sum.nightPay} 高温=${sum.hotPay} 应付=${sum.shouldPay}")
        val parts = s.fixed + s.subsidyFixed + sum.midPay + sum.nightPay + sum.hotPay + sum.otPay
        assertEquals(Engine.cents(parts), sum.shouldPay, 1e-9)
        assertTrue(isCent(sum.otPay) && isCent(sum.midPay) && isCent(sum.nightPay))
        assertEquals(Engine.cents(sum.shouldPay - sum.deduct - sum.tax), sum.realPay, 1e-9)
    }

    /** 取整函数本身：一分以内不乱跑，异常值兜成 0 */
    @Test
    fun cents_roundsToTwoDecimals() {
        assertEquals(0.0, Engine.cents(0.0), 0.0)
        assertEquals(1.23, Engine.cents(1.2349), 1e-9)
        assertEquals(1.24, Engine.cents(1.2351), 1e-9)
        assertEquals(-1.24, Engine.cents(-1.2351), 1e-9)
        assertEquals(0.0, Engine.cents(Double.NaN), 0.0)
        assertEquals(0.0, Engine.cents(Double.POSITIVE_INFINITY), 0.0)
        // 大量随机相加不积漂移
        var v = 0.0
        repeat(1000) { v = Engine.cents(v + 0.01) }
        assertEquals(10.0, v, 1e-9)
    }

    /** 法定日 / 调休补班：改 Calendar 快照后这两条最容易错位 */
    @Test
    fun typeOf_legalAndMakeupDays() {
        // 2026 国庆：10-01 至 10-03 是法定 3 倍日（HOLIDAY），10-07 是放假但不是法定日（REST）
        assertEquals(DayType.HOLIDAY, Calendar.typeOf(LocalDate.of(2026, 10, 1), "cycle3"))
        assertEquals(DayType.HOLIDAY, Calendar.typeOf(LocalDate.of(2026, 10, 3), "cycle3"))
        assertEquals(DayType.REST, Calendar.typeOf(LocalDate.of(2026, 10, 7), "cycle3"))
        assertTrue(Calendar.isHolidaySpan(LocalDate.of(2026, 10, 7)))
        assertTrue(!Calendar.isHolidaySpan(LocalDate.of(2026, 10, 8)))
        // 2026 春节 02-16 起算法定；02-15 是放假但非法定
        assertEquals(DayType.HOLIDAY, Calendar.typeOf(LocalDate.of(2026, 2, 16), "cycle3"))
        assertEquals(DayType.REST, Calendar.typeOf(LocalDate.of(2026, 2, 15), "cycle3"))
        // 普通工作日 / 普通周末
        assertEquals(DayType.WORK, Calendar.typeOf(LocalDate.of(2026, 4, 15), "cycle3"))
        assertEquals(DayType.REST, Calendar.typeOf(LocalDate.of(2026, 4, 12), "cycle3"))
        // 月历与年视图共用的周末规则
        assertEquals(listOf(6), com.shuaiqi.shiftpay.ui.dimWeekendOf("six_one"))
        assertEquals(listOf(6), com.shuaiqi.shiftpay.ui.dimWeekendOf("big_small"))
        assertEquals(listOf(5, 6), com.shuaiqi.shiftpay.ui.dimWeekendOf("cycle3"))
    }

    /**
     * 月历与年视图的行列必须同源：两边都取 monthLead/MONTH_ROWS 就不会再错开。
     * 顺带守住「固定 6 行」的容量前提——任何一个月的最末日都得落在第 5 行以内。
     */
    @Test
    fun monthGridIsSharedBetweenViews() {
        assertEquals(6, com.shuaiqi.shiftpay.ui.MONTH_ROWS)
        for (m in 1..12) {
            val ym = YearMonth.of(2026, m)
            val lead = com.shuaiqi.shiftpay.ui.monthLead(ym)
            assertEquals(ym.atDay(1).dayOfWeek.value - 1, lead)
            val lastRow = (lead + ym.lengthOfMonth() - 1) / 7
            assertTrue("2026-$m 超出 6 行: row=$lastRow", lastRow <= 5)
            // 列位置：两个视图都按 (lead + d - 1) % 7 放格子，必须等于这天的星期（周一=0）
            for (d in 1..ym.lengthOfMonth()) {
                val col = (lead + d - 1) % 7
                assertEquals(
                    "2026-$m-$d 列错位",
                    ym.atDay(d).dayOfWeek.value - 1,
                    col
                )
            }
        }
    }
}
