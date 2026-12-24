package com.shuaiqi.shiftpay.data

/**
 * 考勤表里那一格到底是「上班」还是「某种假」。
 *
 * 表格里会出现 `/`、`/8`、`/12`、`中`、`中/8`、`夜`、`休`，也会出现 `N`、`H`、`△`、`B`、`T`、`$`…
 * 前一组是出了勤，后一组是假。这里把两者分开返回，调用方各管各的：
 * 班次进 [Shift]，假期码进 [DayRecord.leave]，再用 [Settings.leaves] 决定算不算钱。
 */
object Symbols {

    /** @return (班次, 假期码)，两个都空表示这格认不出来 */
    fun parse(raw: String, leaves: List<LeaveRule>): Pair<Shift?, String> {
        val t = raw.trim()
        if (t.isEmpty()) return null to ""

        // 出了勤的写法优先：/8、/12、白、早、中/8、夜、休
        Shift.parseSymbol(t)?.let { return it to "" }

        // 假期符号：先整格精确匹配，再看前缀（有的表写成「N/8」）
        leaves.firstOrNull { it.code == t }?.let { return null to it.code }
        leaves.filter { it.code.isNotEmpty() }
            .sortedByDescending { it.code.length }
            .firstOrNull { t.startsWith(it.code) }
            ?.let { return null to it.code }

        return null to ""
    }

    /** 这一格是不是假 */
    fun isLeave(raw: String, leaves: List<LeaveRule>): Boolean = parse(raw, leaves).second.isNotEmpty()

    fun ruleOf(code: String, leaves: List<LeaveRule>): LeaveRule? =
        if (code.isEmpty()) null else leaves.firstOrNull { it.code == code }

    /** 日历上显示的两三个字：优先假期名，其次班次名 */
    fun label(shift: Shift, leave: String, leaves: List<LeaveRule>): String {
        if (leave.isNotEmpty()) return ruleOf(leave, leaves)?.name ?: leave
        return shift.cn
    }
}
