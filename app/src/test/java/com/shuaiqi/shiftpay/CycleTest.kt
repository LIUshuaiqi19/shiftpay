package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Shift
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CycleTest {

    @Test
    fun cycleWords_allRecognized() {
        assertEquals(Shift.REST, Shift.parseSymbol("休"))
        assertEquals(Shift.DAY, Shift.parseSymbol("白"))
        assertEquals(Shift.MID, Shift.parseSymbol("中"))
        assertEquals(Shift.NIGHT, Shift.parseSymbol("夜"))
        assertEquals(Shift.DAY, Shift.parseSymbol("/"))
    }

    @Test
    fun generateNovember2026_hasAllFourShifts() {
        val ym = YearMonth.of(2026, 11)
        val map: MutableMap<LocalDate, DayRecord> = mutableMapOf()
        Engine.ensureMonth(ym, Settings(), map)
        val c = map.values.groupingBy { it.shift }.eachCount()
        println("== 2026-11 分布: $c")
        assertEquals(30, map.size)
        // 30 天按 4 天一循环，每种班次 7~8 天
        listOf(Shift.DAY, Shift.MID, Shift.NIGHT, Shift.REST).forEach { s ->
            val n = c[s] ?: 0
            assertTrue("$s 数量异常: $n", n in 7..8)
        }
    }

    @Test
    fun anchorIsRest() {
        val ym = YearMonth.of(2026, 4)
        val map: MutableMap<LocalDate, DayRecord> = mutableMapOf()
        Engine.ensureMonth(ym, Settings(), map)
        assertEquals(Shift.REST, map[LocalDate.of(2026, 4, 1)]?.shift)
        assertEquals(Shift.DAY, map[LocalDate.of(2026, 4, 2)]?.shift)
        assertEquals(Shift.MID, map[LocalDate.of(2026, 4, 3)]?.shift)
        assertEquals(Shift.NIGHT, map[LocalDate.of(2026, 4, 4)]?.shift)
    }
}
