package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.io.AttendanceIo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.YearMonth

class EngineTest {

    private val dir = File("/home/user/.doubao/agent_mode/workspace/.sessions/22621523889907970/attachments")

    /** 每个月都要把表里所有姓名行读到：班组名不进人，无名字但有班次的行占位收进来 */
    @Test
    fun everyMonth_readsAllPeople() {
        val expect = mapOf(3 to 10, 4 to 8, 5 to 11, 6 to 11, 7 to 12, 8 to 12, 9 to 12, 10 to 12, 11 to 12, 12 to 12)
        for ((m, n) in expect) {
            val f = File(dir, "${m}月CMM倒班考勤.xlsx")
            if (!f.exists()) { println("== 跳过 $m 月（文件不在）"); continue }
            val s = Settings(myName = "刘帅崎")
            val res = f.inputStream().use { AttendanceIo.import(it, s) }
            println("== $m 月: ${res.people.size} 人 -> ${res.names}")
            assertEquals("$m 月人数", n, res.people.size)
            assertTrue("$m 月不该出现班组名: ${res.names}", res.names.none { it.endsWith("班") })
            assertTrue("$m 月有人没读到班次: ${res.people.map { it.name to it.records.size }}",
                res.people.all { it.records.size >= 3 })
        }
    }

    private val xlsx = File("/home/user/.doubao/agent_mode/workspace/.sessions/22621523889907970/attachments/4月CMM倒班考勤.xlsx")

    @Test
    fun april2026_workDays() {
        assertEquals(21, Calendar.workDaysInMonth(YearMonth.of(2026, 4)))
    }

    @Test
    fun importRealFile_and_settle() {
        val s = Settings(myName = "刘帅")
        val res = xlsx.inputStream().use { AttendanceIo.import(it, s) }
        assertEquals(2026, res.year)
        assertEquals(4, res.month)

        println("== 读到人员: ${res.names}")
        val one = res.people.firstOrNull { it.name.contains("刘帅") } ?: res.people.first()
        val summary = Engine.compute(YearMonth.of(2026, 4), one.records, s, emptyList())
        println("== ${one.name} 天数: ${one.records.size}, 警告: ${one.warnings}")
        println("== 工作日=${summary.workDays} 时薪=${summary.hourly}")
        println("== 池1.5=${summary.pool15} 池2=${summary.pool20} 池3=${summary.pool30}")
        println("== 缺额D=${summary.lack} 剩余1.5=${summary.remain15} 剩余2=${summary.remain20}")
        println("== 夜班=${summary.nightCount} 班次=${summary.shifts}")
        println("== 加班费=${summary.otPay} 应付=${summary.shouldPay} 实发=${summary.realPay}")

        assertEquals(18.0, summary.pool15, 0.001)
        assertEquals(73.0, summary.pool20, 0.001)
        assertEquals(48.0, summary.lack, 0.001)
        assertEquals(0.0, summary.pool30, 0.001)
    }
}
