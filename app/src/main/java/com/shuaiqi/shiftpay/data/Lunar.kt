package com.shuaiqi.shiftpay.data

import java.time.LocalDate

/**
 * 农历：只做「这一天是农历几月初几、什么干支、什么生肖」。
 *
 * 数据是离线表（2000—2098），由 lunardate 的历年数据导出，不联网、不查库：
 * 每次打开日历要画 42 天，实时换算也只是一串减法，比查表查询快。
 * 不做宜忌黄历——那要另一套表，而且跟「记班」没关系。
 */
object Lunar {

    /** 表覆盖的第一年 */
    const val FROM = 2000

    /** 表覆盖的最后一年（2099 那份数据被年份边界截断了，不做更远） */
    const val TO = 2098
// 由 lunardate 生成的农历数据（2000—2098），每年一个 Int：
//   bit0..12  = 13 个月的大小（1 = 30 天、0 = 29 天），按「1 月 … 闰月 … 12 月」的顺序
//   bit13..16 = 闰月号，0 表示没有闰月
// 春节的公历日期单独一张表，month*100+day
    val INFO = intArrayOf(
        1683, 38187, 1323, 2651, 21850, 1386, 64341, 2980, 2889, 47763,
        2709, 1325, 35501, 2741, 79274, 1490, 3493, 56650, 3402, 3221,
        38190, 1366, 2741, 21938, 1746, 52901, 1829, 1611, 44183, 3243,
        1370, 27350, 2921, 96082, 2898, 2853, 55883, 2635, 1195, 42331,
        1453, 2922, 23378, 3474, 64805, 3365, 2645, 46253, 1206, 1461,
        28074, 3785, 73362, 3730, 3366, 51798, 2647, 1366, 34517, 1877,
        1865, 28307, 1683, 62763, 1323, 2651, 46426, 1386, 2917, 38730,
        2890, 72341, 2709, 1325, 51885, 2741, 1450, 35749, 3493, 3402,
        31893, 3222, 63822, 1366, 2741, 46514, 1746, 3749, 36426, 1675,
        68759, 1195, 1371, 51926, 2922, 1874, 38693, 2885, 2699,
    )
    val SPRING = intArrayOf(
        205, 124, 212, 201, 122, 209, 129, 218, 207, 126,
        214, 203, 123, 210, 131, 219, 208, 128, 216, 205,
        125, 212, 201, 122, 210, 129, 217, 206, 126, 213,
        203, 123, 211, 131, 219, 208, 128, 215, 204, 124,
        212, 201, 122, 210, 130, 217, 206, 126, 214, 202,
        123, 211, 201, 219, 208, 128, 215, 204, 124, 212,
        202, 121, 209, 129, 217, 205, 126, 214, 203, 123,
        211, 131, 219, 207, 127, 215, 205, 124, 212, 202,
        122, 209, 129, 217, 206, 126, 214, 203, 124, 210,
        130, 218, 207, 127, 215, 205, 125, 212, 201,
    )


    private const val GAN = "甲乙丙丁戊己庚辛壬癸"
    private const val ZHI = "子丑寅卯辰巳午未申酉戌亥"
    private const val ZODIAC = "鼠牛虎兔龙蛇马羊猴鸡狗猪"
    private val MONTH_CN = arrayOf("正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊")
    private val DAY_CN = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    /** 某一天对应的农历；超出表范围返回 null */
    data class Day(
        val year: Int,
        val month: Int,
        val day: Int,
        val leap: Boolean,
        /** 例如「正月初一」「闰六月廿三」 */
        val text: String,
        /** 年干支，例如「丙午」 */
        val ganZhi: String,
        /** 生肖，例如「马」 */
        val zodiac: String
    )

    private fun springOf(year: Int): LocalDate {
        val v = SPRING[year - FROM]
        return LocalDate.of(year, v / 100, v % 100)
    }

    /** 这一年一共有几个农历月（有闰月就是 13） */
    private fun monthCount(year: Int): Int = if (leapMonth(year) > 0) 13 else 12

    private fun leapMonth(year: Int): Int = (INFO[year - FROM] shr 13) and 0xF

    private fun monthDays(year: Int, index: Int): Int =
        if ((INFO[year - FROM] shr index) and 1 == 1) 30 else 29

    /** 第 index 个月（0 起）是农历几月、是不是闰月 */
    private fun monthAt(year: Int, index: Int): Pair<Int, Boolean> {
        val leap = leapMonth(year)
        if (leap == 0) return (index + 1) to false
        return when {
            index < leap -> (index + 1) to false
            index == leap -> leap to true
            else -> index to false
        }
    }

    fun of(date: LocalDate): Day? {
        if (date.year < FROM || date.year > TO) return null
        // 春节前还算上一农历年
        var year = date.year
        while (year >= FROM && date < springOf(year)) year--
        if (year < FROM) return null
        var left = (date.toEpochDay() - springOf(year).toEpochDay()).toInt()
        if (left < 0) return null
        for (i in 0 until monthCount(year)) {
            val len = monthDays(year, i)
            if (left < len) {
                val (m, leap) = monthAt(year, i)
                val d = left + 1
                val text = (if (leap) "闰" else "") + MONTH_CN[m - 1] + "月" + DAY_CN[d - 1]
                val gz = GAN[Math.floorMod(year - 4, 10)].toString() +
                    ZHI[Math.floorMod(year - 4, 12)]
                return Day(
                    year = year,
                    month = m,
                    day = d,
                    leap = leap,
                    text = text,
                    ganZhi = gz,
                    zodiac = ZODIAC[Math.floorMod(year - 4, 12)].toString()
                )
            }
            left -= len
        }
        return null
    }

    /** 只取「初几」这种短名，日历格子里放得下 */
    fun shortDay(date: LocalDate): String? {
        val d = of(date) ?: return null
        return if (d.day == 1) (if (d.leap) "闰" else "") + MONTH_CN[d.month - 1] + "月" else DAY_CN[d.day - 1]
    }
}
