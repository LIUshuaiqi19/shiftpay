package com.shuaiqi.shiftpay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v2.75 白屏闪退的护栏：assets/holidays 里除了 statutory.json，
 * 其余每份都必须是「年份文件」（有 days 数组）。启动解析就是把它们当成年份文件读的，
 * 混进一份结构不同的文件就会在 setContent 之前抛异常。
 *
 * 单测里 org.json 是空壳（没 mock），所以这些断言只做文本层面检查。
 */
class HolidayAssetsTest {

    private val dir = File("src/main/assets/holidays")

    @Test
    fun everyYearFileLooksLikeAYearFile() {
        val files = dir.listFiles { f -> f.name.endsWith(".json") && f.name != "statutory.json" }!!
        assertTrue("年份文件太少：${files.size}", files.size >= 27)
        for (f in files) {
            val t = f.readText()
            assertTrue("${f.name} 缺 days", t.contains("\"days\""))
            assertTrue("${f.name} 缺 year", t.contains("\"year\""))
            val y = f.nameWithoutExtension.toInt()
            assertTrue("${f.name} 年份对不上", t.contains("\"year\": $y") || t.contains("\"year\":$y"))
            assertTrue("${f.name} 没内容", t.contains("\"date\""))
        }
    }

    @Test
    fun statutoryIsSeparateAndCoversFutureYears() {
        val t = File(dir, "statutory.json").readText()
        assertTrue("statutory 不能有 days 字段", !t.contains("\"days\""))
        assertTrue(t.contains("\"years\""))
        for (y in listOf(2027, 2050, 2099)) {
            val block = between(t, "\"$y\": [", "]")
            assertTrue("$y 缺数据", block.isNotEmpty())
            assertEquals("$y 年法定日应为 13 天", 13, block.split("\"date\"").size - 1)
        }
    }

    @Test
    fun legalDaysAreThirteenInNewRuleYears() {
        // 2025 起是 13 天：元旦1 + 春节4 + 清明1 + 劳动2 + 端午1 + 中秋1 + 国庆3
        for (y in listOf(2025, 2026)) {
            val t = File(dir, "$y.json").readText()
            assertEquals("$y 年法定日", 13, t.split("\"legal\": true").size - 1)
        }
    }

    private fun between(s: String, a: String, b: String): String {
        val i = s.indexOf(a)
        if (i < 0) return ""
        val j = s.indexOf(b, i + a.length)
        if (j < 0) return ""
        return s.substring(i + a.length, j)
    }
}
