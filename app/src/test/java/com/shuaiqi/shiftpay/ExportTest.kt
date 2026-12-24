package com.shuaiqi.shiftpay

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.io.AttendanceIo
import org.junit.Test
import java.io.File
import java.time.YearMonth

class ExportTest {
    @Test
    fun exportApril_isReadable() {
        val s = Settings(myName = "刘帅")
        val xlsx = File("/home/user/.doubao/agent_mode/workspace/.sessions/22621523889907970/attachments/4月CMM倒班考勤.xlsx")
        val res = xlsx.inputStream().use { AttendanceIo.import(it, s) }
        val one = res.people.firstOrNull { it.name.contains("刘帅") } ?: res.people.first()
        println("== 读到人员: ${res.names}, 导出: ${one.name} / ${one.records.size} 天")
        val bytes = AttendanceIo.export(YearMonth.of(2026, 4), one.records, s, emptyList(), one.name)
        val out = File("/tmp/export_test.xlsx")
        out.writeBytes(bytes)
        println("== 导出字节数: ${bytes.size}")
        // 导出后再读回来，确认结构完整
        val back = out.inputStream().use { com.shuaiqi.shiftpay.io.Xlsx.read(it) }
        println("== 回读工作表: ${back.map { it.name }}")
    }
}
