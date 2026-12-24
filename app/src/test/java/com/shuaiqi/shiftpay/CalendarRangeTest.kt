package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.data.CalendarRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * 时间窗边界：这套数字被年视图、月历分页、「跳到」面板、渲染年份开关共用，
 * 改错了不会崩，但会出现「能滚到却点不过去」这种最烦的问题。
 */
class CalendarRangeTest {

    private val nowYear = LocalDate.now().year

    @Test
    fun windowFollowsCurrentYear() {
        assertEquals((nowYear - 40).coerceAtLeast(1970), CalendarRange.yearFirst)
        assertEquals(nowYear + 20, CalendarRange.yearLast)
        assertEquals(1970, CalendarRange.earlyFirst)
        assertEquals(YearMonth.of(CalendarRange.yearFirst, 1), CalendarRange.boundary)
    }

    /** 分界线之前 = 早年区，要走「按需加载」；分界线那年及以后直接看 */
    @Test
    fun earlyRegionIsStrictlyBeforeBoundary() {
        assertTrue(CalendarRange.isEarly(CalendarRange.yearFirst - 1))
        assertFalse(CalendarRange.isEarly(CalendarRange.yearFirst))
        assertFalse(CalendarRange.isEarly(CalendarRange.yearLast))
        assertTrue(CalendarRange.inWindow(CalendarRange.yearFirst - 1))
        assertFalse(CalendarRange.inWindow(CalendarRange.earlyFirst - 1))
        assertFalse(CalendarRange.inWindow(CalendarRange.yearLast + 1))
    }

    @Test
    fun monthsCoverWholeWindow() {
        val expect = (CalendarRange.yearLast - CalendarRange.earlyFirst + 1) * 12
        assertEquals(expect, CalendarRange.months.size)
        assertEquals(YearMonth.of(CalendarRange.earlyFirst, 1), CalendarRange.months.first())
        assertEquals(YearMonth.of(CalendarRange.yearLast, 12), CalendarRange.months.last())
        assertEquals(CalendarRange.first, CalendarRange.months.first())
        assertEquals(CalendarRange.last, CalendarRange.months.last())
        // 连续、不重不漏
        CalendarRange.months.zipWithNext().forEach { (a, b) ->
            assertEquals(a.plusMonths(1), b)
        }
    }
}
