package com.shuaiqi.shiftpay.core

import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Shift
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class MonthSummary(
    val ym: YearMonth,
    val workDays: Int,          // 当月工作日数
    val hourly: Double,         // 动态时薪
    val pool15: Double,         // 原始 1.5 倍池
    val pool20: Double,         // 原始 2 倍池
    val pool30: Double,         // 法定 3 倍池
    val lack: Double,           // 缺勤缺额 D
    val lackLeft: Double,       // 抵扣后仍未覆盖的缺额
    val remain15: Double,
    val remain20: Double,
    val otPay: Double,
    val midCount: Int,
    val midPay: Double,
    val nightCount: Int,
    val nightPay: Double,
    val hotPay: Double,
    val fixed: Double,
    val subsidy: Double,
    val shouldPay: Double,
    val deduct: Double,
    val tax: Double,
    val realPay: Double,
    val shifts: Int,
    val attendHours: Double,
    val requiredHours: Double,
    // 个税演算过程（累计预扣法）
    val cumIncome: Double = 0.0,
    val cumBase: Double = 0.0,
    val cumTaxable: Double = 0.0,
    val taxRate: Double = 0.0,
    val taxQuick: Double = 0.0,
    val prevTax: Double = 0.0,
    val months: Int = 1,
    val taxManual: Boolean = false
) {
    val ot15Pay get() = remain15 * 1.5 * hourly
    val ot20Pay get() = remain20 * 2.0 * hourly
    val ot30Pay get() = pool30 * 3.0 * hourly
}

object Engine {

    /** 按循环排班补全整月（已存在的日期不覆盖，保护手工修改与导入数据） */
    fun ensureMonth(
        ym: YearMonth,
        s: Settings,
        existing: MutableMap<LocalDate, DayRecord>,
        withOt: Boolean = true
    ): MutableMap<LocalDate, DayRecord> {
        val anchor = try {
            LocalDate.parse(s.anchor)
        } catch (e: Exception) {
            LocalDate.of(2026, 4, 1)
        }
        val mode = com.shuaiqi.shiftpay.data.Pattern.of(s.modeId)
        // 自签到：不预排班，日历上点哪天就是哪天
        if (mode.manualOnly) return existing
        val cycle = com.shuaiqi.shiftpay.data.Pattern.cycleOf(s)
        // 两班半月倒：1—15 一个班，16—月底另一个班，下月对调
        val halfFlip = Math.floorMod(ym.year * 12 + ym.monthValue, 2) == 0
        // 轮班模板的结束日期：过了这天就不再按模板排，一律休息
        val endDate = s.patternEnd.takeIf { it.isNotBlank() }?.let {
            runCatching { java.time.LocalDate.parse(it) }.getOrNull()
        }
        for (d in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(d)
            if (existing.containsKey(date)) continue
            if (endDate != null && date.isAfter(endDate)) {
                existing[date] = DayRecord(shift = Shift.REST, ot = 0.0)
                continue
            }
            val shift = if (mode.id == "half_month") {
                val dayShift = (d <= 15) == halfFlip
                if (dayShift) Shift.DAY else Shift.NIGHT
            } else {
                val gap = ChronoUnit.DAYS.between(anchor, date)
                val idx = Math.floorMod(gap, cycle.length.toLong()).toInt()
                Shift.parseSymbol(cycle[idx].toString()) ?: Shift.REST
            }
            existing[date] = DayRecord(
                shift = shift,
                ot = if (withOt) defaultOt(shift, Calendar.typeOf(date, s.modeId), s) else 0.0
            )
        }
        return existing
    }

    fun defaultOt(shift: Shift, t: DayType, s: Settings): Double {
        val h = s.hoursOf(shift)
        return when {
            h <= 0.0 -> 0.0
            t == DayType.WORK -> (h - 8.0).coerceAtLeast(0.0)
            else -> h
        }
    }

    /**
     * 月度结算。
     * @param priorPayables 当年 1 月至上月的应付工资，用于个税累计预扣
     */
    /** 标准月计薪天数：底薪 ÷ 8 ÷ 21.75 */
    const val MONTH_DAYS = 21.75

    /** 四舍五入到「分」：工资所有对外金额都过这一道 */
    fun cents(v: Double): Double = if (v.isNaN() || v.isInfinite()) 0.0 else Math.round(v * 100.0) / 100.0

    fun autoHourly(base: Double, days: Double = MONTH_DAYS): Double {
        val d = if (days > 0.0) days else MONTH_DAYS
        return if (base <= 0.0) 0.0 else base / 8.0 / d
    }

    fun compute(
        ym: YearMonth,
        records: Map<LocalDate, DayRecord>,
        s: Settings,
        priorPayables: List<Double> = emptyList(),
        taxOverride: Double? = null
    ): MonthSummary {
        val workDays = Calendar.workDaysInMonth(ym, s.modeId)
        // 自己填了固定时薪就用它，否则按 底薪 ÷ 8 ÷ 21.75（标准月计薪天数）算
        val hourly = if (s.fixedHourly > 0.0) s.fixedHourly else autoHourly(s.hourlyBase, s.monthDays)

        var pool15 = 0.0
        var pool20 = 0.0
        var pool30 = 0.0
        var lack = 0.0
        var midCount = 0
        var nightCount = 0
        var shifts = 0
        var attend = 0.0

        for (d in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(d)
            val rec = records[date] ?: continue
            val type = Calendar.typeOf(date, s.modeId)

            if (rec.shift == Shift.MID && rec.shift.worked) midCount++
            if (rec.shift == Shift.NIGHT && rec.shift.worked) nightCount++

            // 计薪假（年假 / 婚假 / 调休 …）当天按 8 小时的出勤算，不扣缺勤；
            // 事假、病假这种不计薪的，按没上班处理（缺勤照扣）。
            val leaveRule = if (rec.leave.isEmpty()) null else s.leaves.firstOrNull { it.code == rec.leave }
            val leaveHours = if (leaveRule?.paid == true) 8.0 * leaveRule.ratio.coerceIn(0.0, 1.5) else 0.0

            when (type) {
                DayType.WORK -> {
                    val actual = when {
                        leaveHours > 0.0 -> leaveHours + rec.ot
                        rec.shift.worked -> 8.0 + rec.ot
                        else -> 0.0
                    }
                    lack += (8.0 - actual).coerceAtLeast(0.0)
                    pool15 += rec.ot
                    if (actual > 0.0) {
                        shifts++
                        attend += actual
                    }
                }
                DayType.REST -> {
                    pool20 += rec.ot
                    if (rec.shift.worked) {
                        shifts++
                        attend += rec.ot
                    }
                }
                DayType.HOLIDAY -> {
                    pool30 += rec.ot
                    if (rec.shift.worked) {
                        shifts++
                        attend += rec.ot
                    }
                }
            }
        }

        // 缺勤抵扣：先吃 1.5 倍池，不够再吃 2 倍池，3 倍池不动
        var remainLack = lack
        val use15 = minOf(pool15, remainLack)
        remainLack -= use15
        val remain15 = pool15 - use15

        val use20 = minOf(pool20, remainLack)
        remainLack -= use20
        val remain20 = pool20 - use20

        // 钱一律四舍五入到分：小时数是 Double，乘上时薪之后会有 0.0000001 级别的尾巴，
        // 一路累加到最后就跟工资条对不上了。先各自取整到分，再加总，保证
        // 「各项相加 = 应付」在显示的两位小数上是真的成立
        val otPay = cents(remain15 * 1.5 * hourly + remain20 * 2.0 * hourly + pool30 * 3.0 * hourly)
        val midPay = cents(midCount * s.midSub)
        val nightPay = cents(nightCount * s.nightSub)
        val hotPay = cents(if (ym.monthValue in 6..9) s.hotSub else 0.0)
        val shouldPay = cents(s.fixed + s.subsidyFixed + midPay + nightPay + hotPay + otPay)

        val calc = taxCalc(shouldPay, priorPayables, s)
        val tax = cents((taxOverride ?: calc.tax).coerceIn(0.0, 1_000_000.0))
        val deduct = cents(s.deductTotal)
        val realPay = cents(shouldPay - deduct - tax)

        return MonthSummary(
            ym = ym,
            workDays = workDays,
            hourly = hourly,
            pool15 = pool15,
            pool20 = pool20,
            pool30 = pool30,
            lack = lack,
            lackLeft = remainLack,
            remain15 = remain15,
            remain20 = remain20,
            otPay = otPay,
            midCount = midCount,
            midPay = midPay,
            nightCount = nightCount,
            nightPay = nightPay,
            hotPay = hotPay,
            fixed = s.fixed,
            subsidy = s.subsidyFixed,
            shouldPay = shouldPay,
            deduct = deduct,
            tax = tax,
            realPay = realPay,
            shifts = shifts,
            attendHours = attend,
            requiredHours = workDays * 8.0,
            cumIncome = calc.cumIncome,
            cumBase = calc.cumBase,
            cumTaxable = calc.cumTaxable,
            taxRate = calc.rate,
            taxQuick = calc.quick,
            prevTax = calc.prevTax,
            months = calc.months,
            taxManual = taxOverride != null
        )
    }

    private data class TaxCalc(
        val tax: Double,
        val cumIncome: Double,
        val cumBase: Double,
        val cumTaxable: Double,
        val rate: Double,
        val quick: Double,
        val prevTax: Double,
        val months: Int
    )

    /** 累计预扣：本月应缴 = 累计应缴 − 之前各月累计已缴 */
    private fun taxCalc(current: Double, prior: List<Double>, s: Settings): TaxCalc {
        fun deduction(months: Int) = months * (5000.0 + s.deductTotal + s.specialDeduct)

        val months = prior.size + 1
        val cumIncome = prior.sum() + current
        val cumBase = deduction(months)
        val cumTaxable = (cumIncome - cumBase).coerceAtLeast(0.0)
        val (rate, quick) = rateOf(cumTaxable)

        val prevTaxable = (prior.sum() - deduction(prior.size)).coerceAtLeast(0.0)
        val prevTax = bracket(prevTaxable)
        return TaxCalc(
            tax = (bracket(cumTaxable) - prevTax).coerceAtLeast(0.0),
            cumIncome = cumIncome,
            cumBase = cumBase,
            cumTaxable = cumTaxable,
            rate = rate,
            quick = quick,
            prevTax = prevTax,
            months = months
        )
    }

    /** 税率表：返回（税率, 速算扣除数），给界面演示算给用户看 */
    fun rateOf(taxable: Double): Pair<Double, Double> = when {
        taxable <= 0.0 -> 0.0 to 0.0
        taxable <= 36000.0 -> 0.03 to 0.0
        taxable <= 144000.0 -> 0.10 to 2520.0
        taxable <= 300000.0 -> 0.20 to 16920.0
        taxable <= 420000.0 -> 0.25 to 31920.0
        taxable <= 660000.0 -> 0.30 to 52920.0
        taxable <= 960000.0 -> 0.35 to 85920.0
        else -> 0.45 to 181920.0
    }

    private fun bracket(taxable: Double): Double = when {
        taxable <= 0.0 -> 0.0
        taxable <= 36000.0 -> taxable * 0.03
        taxable <= 144000.0 -> taxable * 0.10 - 2520.0
        taxable <= 300000.0 -> taxable * 0.20 - 16920.0
        taxable <= 420000.0 -> taxable * 0.25 - 31920.0
        taxable <= 660000.0 -> taxable * 0.30 - 52920.0
        taxable <= 960000.0 -> taxable * 0.35 - 85920.0
        else -> taxable * 0.45 - 181920.0
    }
}
