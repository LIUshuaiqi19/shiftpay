package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.data.Lunar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * 农历表的正确性。数据是离线导出的，一旦表错位，日历上每一格都会错一天。
 */
class LunarTest {

    private fun check(y: Int, m: Int, d: Int, ly: Int, lm: Int, ld: Int, leap: Boolean = false) {
        val r = Lunar.of(LocalDate.of(y, m, d))
        assertTrue("$y-$m-$d 没算出农历", r != null)
        assertEquals("$y-$m-$d 年", ly, r!!.year)
        assertEquals("$y-$m-$d 月", lm, r.month)
        assertEquals("$y-$m-$d 日", ld, r.day)
        assertEquals("$y-$m-$d 闰月", leap, r.leap)
    }

    /** 各年春节：农历正月初一必须落在公历这一天 */
    @Test
    fun springFestivals() {
        check(2000, 2, 5, 2000, 1, 1)
        check(2024, 2, 10, 2024, 1, 1)
        check(2025, 1, 29, 2025, 1, 1)
        check(2026, 2, 17, 2026, 1, 1)
        check(2033, 1, 31, 2033, 1, 1)
    }

    /** 闰月：2023 闰二月，闰月初一 = 3/22，正月/二月/三月都要对得上 */
    @Test
    fun leapMonth2023() {
        check(2023, 3, 22, 2023, 2, 1, leap = true)
        check(2023, 4, 20, 2023, 3, 1)
        val d = Lunar.of(LocalDate.of(2023, 3, 22))!!
        assertEquals("闰二月" + "初一", d.text)
    }

    /** 年尾与跨年：春节前算上一农历年 */
    @Test
    fun yearBoundary() {
        check(2026, 12, 24, 2026, 11, 16)
        check(2098, 12, 31, 2098, 12, 10)
        // 2026 春节前一天，还算 2025 年腊月
        val before = Lunar.of(LocalDate.of(2026, 2, 16))!!
        assertEquals(2025, before.year)
        assertEquals(12, before.month)
    }

    /** 干支、生肖：2026 是丙午马年 */
    @Test
    fun ganZhiAndZodiac() {
        val d = Lunar.of(LocalDate.of(2026, 6, 15))!!
        assertEquals("丙午", d.ganZhi)
        assertEquals("马", d.zodiac)
        assertEquals("五月初一", d.text)
        // 2025 乙巳蛇年
        val e = Lunar.of(LocalDate.of(2025, 1, 29))!!
        assertEquals("乙巳", e.ganZhi)
        assertEquals("蛇", e.zodiac)
        // 2000 庚辰龙年
        val f = Lunar.of(LocalDate.of(2000, 2, 5))!!
        assertEquals("庚辰", f.ganZhi)
        assertEquals("龙", f.zodiac)
    }

    /** 短名：初一显示月名，其余显示日名 */
    @Test
    fun shortText() {
        assertEquals("正月", Lunar.shortDay(LocalDate.of(2026, 2, 17)))
        assertEquals("初二", Lunar.shortDay(LocalDate.of(2026, 2, 18)))
        // 表范围外不瞎猜
        assertNull(Lunar.of(LocalDate.of(1999, 12, 31)))
        assertNull(Lunar.of(LocalDate.of(2099, 6, 1)))
    }
}
