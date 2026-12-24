package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.Settings
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class GenTest {
    @Test
    fun november2026_generated() {
        val s = Settings()
        val m = Engine.ensureMonth(YearMonth.of(2026, 11), s, mutableMapOf<LocalDate, DayRecord>())
        val list = m.entries.sortedBy { it.key }
        list.forEach { (d, r) ->
            println("${d} ${r.shift.cn} ot=${r.ot}")
        }
        val white = list.count { it.value.shift.name == "DAY" }
        println("== 白班天数=$white 中=${list.count { it.value.shift.name == "MID" }} 夜=${list.count { it.value.shift.name == "NIGHT" }}")
        val sum = Engine.compute(YearMonth.of(2026, 11), m, s, emptyList())
        println("== 池1.5=${sum.pool15} 池2=${sum.pool20} 缺额=${sum.lack} 夜班=${sum.nightCount} 应付=${sum.shouldPay} 实发=${sum.realPay}")
    }
}
