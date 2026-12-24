package com.shuaiqi.shiftpay.io

import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Shift
import com.shuaiqi.shiftpay.data.Symbols
import java.io.InputStream
import java.time.LocalDate
import java.time.YearMonth

/** 与「考勤 / 加班 / 补贴」三张表对接 */
object AttendanceIo {

    /** 一个人的一个月 */
    data class PersonMonth(
        val name: String,
        val records: MutableMap<LocalDate, DayRecord>,
        val warnings: List<String>
    )

    data class ImportResult(
        val year: Int,
        val month: Int,
        val people: List<PersonMonth>
    ) {
        val totalDays: Int get() = people.sumOf { it.records.size }
        val names: List<String> get() = people.map { it.name }
    }

    // ---------------- 导入 ----------------

    fun import(input: InputStream, s: Settings): ImportResult {
        val sheets = Xlsx.read(input)
        if (sheets.isEmpty()) throw IllegalStateException("文件里没有读到工作表")

        var year = 0
        var month = 0
        val re = Regex("(20\\d{2})\\s*年\\s*(\\d{1,2})\\s*月")

        for (sh in sheets) {
            outer@ for (row in sh.rows.take(4)) {
                for ((_, cell) in row) {
                    val m = re.find(cell.text)
                    if (m != null) {
                        year = m.groupValues[1].toInt()
                        month = m.groupValues[2].toInt()
                        break@outer
                    }
                }
            }
            if (year > 0) break
        }
        if (year == 0) throw IllegalStateException("没找到「2026年4月」这样的月份标题")

        val ym = YearMonth.of(year, month)
        val common = mutableListOf<String>()

        val plan = sheets.firstOrNull { it.name.contains("补贴") }
        val attend = sheets.firstOrNull { it.name.contains("考勤") }
        val overtime = sheets.firstOrNull { it.name.contains("加班") }

        // 三张表都扫一遍：姓名行 + 日期表头。班组标题行（A班 / B班 …）只当分段标记，不算人。
        val planScan = plan?.let { scan(it) }
        val attendScan = attend?.let { scan(it) }
        val otScan = overtime?.let { scan(it) }

        if (plan == null || planScan == null || planScan.rows.isEmpty()) {
            common.add("没读到「补贴」表里的逐日班次，只能按考勤表识别；空白日会按加班小时推断，请核对")
        }

        // 同一个人在不同表里可能写成「刘帅琦 / 刘帅崎」：
        // 先用姓名精确合并，名字不一致时再用「第几段 + 第几号」这条账对齐。
        val nameOfKey = HashMap<String, String>()
        val peopleMap = LinkedHashMap<String, Agg>()
        val order = mutableListOf<String>()

        fun aggFor(seg: Int, seq: Int, rawName: String): Agg {
            val key = "$seg:$seq"
            val canon = when {
                peopleMap.containsKey(rawName) -> rawName
                nameOfKey.containsKey(key) -> nameOfKey[key]!!
                else -> rawName
            }
            nameOfKey[key] = canon
            val existed = peopleMap.containsKey(canon)
            val a = peopleMap.getOrPut(canon) { Agg() }
            if (!existed) order.add(canon)
            return a
        }

        planScan?.let { sc ->
            for (nr in sc.rows) {
                val agg = aggFor(nr.seg, nr.seq, nr.name)
                for ((col, day) in sc.header.second) {
                    if (day > ym.lengthOfMonth()) continue
                    val txt = sc.sheet.cell(nr.row, col)?.text ?: ""
                    val (sh, lv) = Symbols.parse(txt, s.leaves)
                    if (sh == null && lv.isEmpty()) continue
                    val date = ym.atDay(day)
                    agg.shifts[date] = sh ?: Shift.REST
                    agg.leaves[date] = lv
                    agg.raws[date] = txt.trim()
                    if (sh != null && sh.worked) agg.fromPlan++
                }
            }
        }
        attendScan?.let { sc ->
            for (nr in sc.rows) {
                val agg = aggFor(nr.seg, nr.seq, nr.name)
                for ((col, day) in sc.header.second) {
                    if (day > ym.lengthOfMonth()) continue
                    val date = ym.atDay(day)
                    if (agg.shifts.containsKey(date)) continue
                    val txt = sc.sheet.cell(nr.row, col)?.text ?: ""
                    val (sh, lv) = Symbols.parse(txt, s.leaves)
                    if (sh == null && lv.isEmpty()) continue
                    agg.shifts[date] = sh ?: Shift.REST
                    agg.leaves[date] = lv
                    agg.raws[date] = txt.trim()
                    if (sh != null && sh.worked) agg.fromAttend++
                }
            }
        }
        otScan?.let { sc ->
            for (nr in sc.rows) {
                val agg = aggFor(nr.seg, nr.seq, nr.name)
                for ((col, day) in sc.header.second) {
                    if (day > ym.lengthOfMonth()) continue
                    val num = sc.sheet.cell(nr.row, col)?.num ?: continue
                    if (num > 0) agg.ot[ym.atDay(day)] = num
                }
            }
        }

        if (peopleMap.isEmpty()) throw IllegalStateException("没有读到姓名行，检查「姓名」列是否存在")

        val people = mutableListOf<PersonMonth>()
        for (name in order) {
            val agg = peopleMap[name] ?: continue
            val warns = mutableListOf<String>()
            if (agg.fromPlan > 0 && agg.fromAttend > 0) {
                warns.add("班次以「补贴」表为准（${agg.fromPlan} 天），另有 ${agg.fromAttend} 天按考勤表补")
            }

            val records = mutableMapOf<LocalDate, DayRecord>()
            val days = (agg.shifts.keys + agg.ot.keys).toSortedSet()
            for (date in days) {
                val ot = agg.ot[date] ?: 0.0
                val leave = agg.leaves[date] ?: ""
                var shift = agg.shifts[date]
                if (shift == null && ot > 0.0 && leave.isEmpty()) {
                    // 考勤表周末留空，只能按当日计时长度反推班次
                    shift = when {
                        ot >= 11.4 -> Shift.DAY
                        ot >= 10.8 -> Shift.NIGHT
                        else -> Shift.MID
                    }
                    warns.add("${date.monthValue}/${date.dayOfMonth} 表里没写班次、加班 ${ot}h，已按 ${shift.cn} 推断")
                }
                if (shift == null && leave.isEmpty()) continue
                records[date] = DayRecord(
                    shift = shift ?: Shift.REST,
                    ot = ot,
                    imported = true,
                    leave = leave,
                    raw = agg.raws[date] ?: ""
                )
            }
            if (records.isEmpty()) continue
            people.add(PersonMonth(name, records, warns))
        }

        if (people.isEmpty()) throw IllegalStateException("表里没读到任何有班次的人")

        return ImportResult(year, month, people)
    }

    /** 一个人的聚合：补贴表班次 + 考勤表补的班次 + 加班小时 */
    private class Agg {
        val shifts = HashMap<LocalDate, Shift>()
        val leaves = HashMap<LocalDate, String>()
        val raws = HashMap<LocalDate, String>()
        val ot = HashMap<LocalDate, Double>()
        var fromPlan = 0
        var fromAttend = 0
    }

    /** 姓名行：第几段（班组）、段内第几号、姓名、行号 */
    private data class NameRow(val seg: Int, val seq: Int, val name: String, val row: Int)

    private class Scan(
        val sheet: Xlsx.Sheet,
        val header: Pair<Int, LinkedHashMap<Int, Int>>,
        val rows: List<NameRow>
    )

    private fun scan(sheet: Xlsx.Sheet): Scan? {
        val header = findDateHeader(sheet) ?: return null
        return Scan(sheet, header, nameRows(sheet, header.first, header.second.keys))
    }

    /** 返回 (表头行号, LinkedHashMap<列号, 日>) */
    private fun findDateHeader(sheet: Xlsx.Sheet): Pair<Int, LinkedHashMap<Int, Int>>? {
        for (idx in sheet.rows.indices.take(12)) {
            val row = sheet.rows[idx]
            val map = LinkedHashMap<Int, Int>()
            var expect = 1
            for ((col, cell) in row.entries.sortedBy { it.key }) {
                if (col < 3) continue
                val v = cell.num?.toInt()
                if (v != null && v == expect) {
                    map[col] = v
                    expect++
                }
            }
            if (map.size >= 10) return (idx + 1) to map
        }
        return null
    }

    /**
     * 表头以下逐行读姓名。
     *
     * 公司表的实际结构（8 月往后）：
     *   第7行  A列「A班」  B列「单伟杰」   ← 班组名和第一个人的名字在同一行！
     *   第8行  A列空       B列「刘帅崎」
     *   第10行 A列「B班」  B列「周洪俊」
     * 所以 A 列的「X班」只当换段标记，这一行仍然要读 B 列的人；班组名本身绝不当成人。
     *
     * 另外有的行 B 列名字被漏填（11、12 月的 C班第三个人就是这样），但班次是有数据的，
     * 按「C班·未署名」占位收进来，免得整行班次都不算。
     */
    private fun nameRows(
        sheet: Xlsx.Sheet,
        headerRow: Int,
        dateCols: Set<Int>
    ): List<NameRow> {
        val out = mutableListOf<NameRow>()
        var seg = 0
        var idxInSeg = 0
        var segLabel = ""
        val used = HashSet<String>()

        for (idx in headerRow until sheet.rows.size) {
            val r = idx + 1
            val a = (sheet.cell(r, 1)?.text ?: "").trim()
            val b = (sheet.cell(r, 2)?.text ?: "").trim()

            // A 列是班组名：换段，但这一行还要继续读人
            if (isGroupLabel(a)) {
                seg++
                idxInSeg = 0
                segLabel = a
            }
            // B 列是班组名（姓名写在 A 列的表）：同样换段
            if (isGroupLabel(b)) {
                seg++
                idxInSeg = 0
                segLabel = b
            }

            val name = when {
                looksLikeName(b) && !isGroupLabel(b) -> b
                looksLikeName(a) && !isGroupLabel(a) -> a
                else -> ""
            }

            if (name.isEmpty()) {
                // 没名字但有数据：占位一个人，别把这一行班次丢掉
                if (a.isNotEmpty() && !a.trim().matches(Regex("\\d{1,3}"))) continue
                if (!rowHasShift(sheet, r, dateCols)) continue
                val base = segLabel.ifBlank { "未署名" }.trim()
                var ph = if (base.contains("未署名")) base else "$base·未署名"
                var n = 2
                while (used.contains(ph)) { ph = "$base·未署名${n}"; n++ }
                used.add(ph)
                idxInSeg++
                out.add(NameRow(seg, idxInSeg, ph, r))
                continue
            }

            used.add(name)
            idxInSeg++
            out.add(NameRow(seg, idxInSeg, name, r))
        }
        return out
    }

    /** 这一行在「日期列」里到底有没有班次/加班（合计列不算，避免空行被当成一个人） */
    private fun rowHasShift(sheet: Xlsx.Sheet, row: Int, dateCols: Set<Int>): Boolean {
        val map = sheet.rows.getOrNull(row - 1) ?: return false
        return map.entries.any { it.key in dateCols && it.value.text.isNotBlank() }
    }

    /** 「A班」「二组」「夜班」「包装线」这种，是分组标题不是人 */
    private fun isGroupLabel(t: String): Boolean {
        val core = t.replace(" ", "")
        if (core.isEmpty() || core.length > 6) return false
        if (core.any { it.isDigit() }) return false
        return core.contains("班") || core.contains("组") || core.contains("队") || core.contains("线")
    }

    private val NOT_NAME = listOf(
        "合计", "汇总", "平均", "总计", "姓名", "序号", "备注", "部门", "班组", "工号",
        "出勤", "加班", "日期", "星期", "符号", "应付", "实发"
    )

    /** 2—8 个字、没有数字、不是表头词，就当人名 */
    private fun looksLikeName(t: String): Boolean =
        t.length in 2..8 &&
            t.none { it.isDigit() } &&
            NOT_NAME.none { t.contains(it) }

    // ---------------- 导出 ----------------

    fun export(
        ym: YearMonth,
        records: Map<LocalDate, DayRecord>,
        s: Settings,
        payablesBefore: List<Double>,
        person: String = s.myName,
        taxOverride: Double? = null
    ): ByteArray {
        val summary = Engine.compute(ym, records, s, payablesBefore, taxOverride)
        val days = ym.lengthOfMonth()

        // 考勤
        val kongqin = mutableListOf<List<Any?>>()
        kongqin.add(listOf("考勤表 ${ym.year}年${ym.monthValue}月"))
        kongqin.add(listOf("姓名", person))
        kongqin.add(listOf("符号：/ 白班、中 中班、夜 夜班、休 休息、N 年假、△ 事假、B 病假、T 调休"))

        val week = mutableListOf<Any?>("星期")
        for (d in 1..days) week.add(weekName(ym.atDay(d)))
        kongqin.add(week)

        val dateRow = mutableListOf<Any?>("日期")
        for (d in 1..days) dateRow.add(d.toDouble())
        kongqin.add(dateRow)

        val headRow = mutableListOf<Any?>("序号", "姓名")
        for (d in 1..days) headRow.add(null)
        kongqin.add(headRow)

        val dataRow = mutableListOf<Any?>(1.0, person)
        var nDay = 0; var nMid = 0; var nNight = 0; var nRest = 0; var nShifts = 0
        for (d in 1..days) {
            val date = ym.atDay(d)
            val rec = records[date]
            val type = Calendar.typeOf(date, s.modeId)
            // 沿用原表习惯：工作日填符号，周末/节假日有加班只在加班表体现
            val code = when {
                rec == null -> ""
                type == DayType.WORK -> rec.shift.code
                rec.shift.worked -> ""
                else -> "休"
            }
            dataRow.add(code)
            when (rec?.shift) {
                Shift.DAY -> nDay++
                Shift.MID -> nMid++
                Shift.NIGHT -> nNight++
                Shift.REST -> nRest++
                else -> {}
            }
            if (rec?.shift?.worked == true) nShifts++
        }
        dataRow.addAll(
            listOf(
                nDay.toDouble(), nMid.toDouble(), nNight.toDouble(),
                (nDay + nMid + nNight).toDouble(),
                ((nDay + nMid + nNight) * 8).toDouble(),
                nRest.toDouble()
            )
        )
        kongqin.add(dataRow)
        kongqin.add(listOf("汇总", "白班", "中班", "夜班", "合计班次", "应出勤工时", "休息天数"))

        // 加班
        val jiaban = mutableListOf<List<Any?>>()
        jiaban.add(listOf("加班表 ${ym.year}年${ym.monthValue}月"))
        jiaban.add(listOf("姓名", person))
        jiaban.add(listOf("每日数值＝当日计入加班的小时数"))
        jiaban.add(week)
        jiaban.add(dateRow)
        jiaban.add(headRow)

        val otRow = mutableListOf<Any?>(1.0, person)
        for (d in 1..days) {
            val rec = records[ym.atDay(d)]
            val v = rec?.ot ?: 0.0
            otRow.add(if (v > 0) v else null)
        }
        otRow.addAll(
            listOf(
                (summary.pool15 + summary.pool20 + summary.pool30),
                summary.attendHours,
                summary.requiredHours,
                summary.pool15,
                summary.pool20,
                summary.pool30
            )
        )
        jiaban.add(otRow)
        jiaban.add(listOf("汇总", "合计加班", "考勤工时", "应出勤工时", "工作日加班", "休息日加班", "节假日加班"))

        // 补贴 / 月结明细
        val settle = mutableListOf<List<Any?>>()
        settle.add(listOf("工资明细 ${ym.year}年${ym.monthValue}月"))
        settle.add(listOf("项目", "数值", "说明"))
        settle.add(listOf("当月工作日天数", summary.workDays.toDouble(), "按 2026 年法定节假日安排推算"))
        settle.add(listOf("计薪时薪", round2(summary.hourly), "固定值，或底薪 ÷ 8 ÷ 21.75"))
        s.payItems.filter { it.kind == "in" }.forEach {
            settle.add(listOf(it.name, it.amount, "固定，不打折"))
        }
        settle.add(listOf("固定合计", summary.fixed, "以上各项"))
        s.subsidies.filter { it.kind == "in" }.forEach {
            settle.add(listOf(it.name, it.amount, "每月固定补贴"))
        }
        settle.add(listOf("补贴合计", summary.subsidy, "以上各项"))
        settle.add(listOf("中班个数", summary.midCount.toDouble(), "出勤中班"))
        settle.add(listOf("中班补贴", summary.midPay, "中班个数 × ${trim(s.midSub)}"))
        settle.add(listOf("夜班个数", summary.nightCount.toDouble(), "出勤夜班"))
        settle.add(listOf("夜班补贴", summary.nightPay, "夜班个数 × ${trim(s.nightSub)}"))
        settle.add(listOf("高温补贴", summary.hotPay, "6—9 月每月 ${trim(s.hotSub)}"))
        settle.add(listOf("出勤班次", summary.shifts.toDouble(), "白/中/夜合计"))
        settle.add(listOf("出勤工时", summary.attendHours, "含班次内加班"))
        settle.add(listOf("应出勤工时", summary.requiredHours, "工作日 × 8"))
        settle.add(listOf("缺勤缺额 D", summary.lack, "工作日不足 8 小时的部分"))
        settle.add(listOf("1.5 倍池（原始）", summary.pool15, "工作日加班"))
        settle.add(listOf("2 倍池（原始）", summary.pool20, "休息日加班"))
        settle.add(listOf("3 倍池（原始）", summary.pool30, "法定节假日加班，不参与抵扣"))
        settle.add(listOf("1.5 倍池（抵扣后）", summary.remain15, "缺勤优先吃这一池"))
        settle.add(listOf("2 倍池（抵扣后）", summary.remain20, "1.5 倍不够才吃这一池"))
        settle.add(listOf("加班费", summary.otPay, "1.5/2/3 倍分别计算"))
        settle.add(listOf("应付工资", summary.shouldPay, "固定 + 补贴 + 夜班 + 高温 + 加班费"))
        s.socialItems.forEach {
            settle.add(listOf("扣${it.name}", it.amount, "社保公积金子项"))
        }
        s.payItems.filter { it.kind == "out" }.forEach {
            settle.add(listOf("扣${it.name}", it.amount, ""))
        }
        settle.add(listOf("扣款合计", summary.deduct, ""))
        settle.add(listOf("个税", summary.tax, "累计预扣法"))
        settle.add(listOf("实发工资", summary.realPay, ""))

        return Xlsx.write(
            listOf(
                "考勤" to kongqin,
                "加班 " to jiaban,
                "补贴" to settle
            )
        )
    }

    private fun weekName(d: LocalDate): String = when (d.dayOfWeek.value) {
        1 -> "一"; 2 -> "二"; 3 -> "三"; 4 -> "四"; 5 -> "五"; 6 -> "六"; else -> "日"
    }

    private fun round2(v: Double) = Math.round(v * 100.0) / 100.0

    private fun trim(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}
