package com.shuaiqi.shiftpay.core

/**
 * 职工基本养老金测算（浙江省口径）。
 *
 * 政策依据：
 * - 基础养老金 =（养老金计发基数 × a + 本人指数化月平均缴费工资）÷ 2 × 缴费年限 × 1%
 *   本人指数化月平均缴费工资 = 计发基数 × 本人平均缴费指数
 *   平均缴费指数低于 0.6 时，a = 指数 ÷ 0.6；否则 a = 1
 * - 个人账户养老金 = 个人账户储存额 ÷ 计发月数
 *   计发月数按退休年龄查表（60 岁 139、55 岁 170、50 岁 195），
 *   2025 年起非整岁退休按月线性插值：大值 −（大值 − 小值）÷ 12 × 月数
 * - 法定退休年龄（2025-01-01 起渐进式延迟）：
 *   男职工 60 → 63，每 4 个月出生区间延迟 1 个月（1965-01 起算）
 *   原 55 岁女职工 55 → 58，每 4 个月延迟 1 个月（1970-01 起算）
 *   原 50 岁女职工 50 → 55，每 2 个月延迟 1 个月（1975-01 起算）
 * - 最低缴费年限：2030 年起每年提高 6 个月，从 15 年逐步到 20 年
 *
 * 只算「基础 + 个人账户」两块，过渡性养老金要视同缴费年限，界面上单独说明。
 */
object Pension {

    /** 整岁计发月数表：40 岁 → 70 岁 */
    private val MONTHS = intArrayOf(
        233, 230, 226, 223, 220, 216, 212, 208, 204, 199,
        195, 190, 185, 180, 175, 170, 164, 158, 152, 145,
        139, 132, 125, 117, 109, 101, 93, 84, 75, 65, 56
    )

    /** 退休年龄（岁，可带小数）→ 计发月数 */
    fun payoutMonths(age: Double): Double {
        val a = age.coerceIn(40.0, 70.0)
        val whole = a.toInt()
        if (whole >= 70) return MONTHS.last().toDouble()
        val idx = whole - 40
        val fracMonths = (a - whole) * 12.0
        val hi = MONTHS[idx].toDouble()
        val lo = MONTHS[idx + 1].toDouble()
        return hi - (hi - lo) / 12.0 * fracMonths
    }

    /**
     * 法定退休年龄（岁，带小数）。
     * @param gender male / f55（原 55 岁女干部）/ f50（原 50 岁女工人）
     */
    fun legalAge(gender: String, birthYear: Int, birthMonth: Int): Double {
        val idx = birthYear * 12 + (birthMonth - 1)
        val (startY, base, step, maxDelay) = when (gender) {
            "f50" -> Quad(1975, 50.0, 2, 60)   // 50 → 55，共 60 个月
            "f55" -> Quad(1970, 55.0, 4, 36)   // 55 → 58
            else -> Quad(1965, 60.0, 4, 36)    // 60 → 63
        }
        val startIdx = startY * 12
        val delay = if (idx < startIdx) 0 else ((idx - startIdx) / step + 1).coerceAtMost(maxDelay)
        return base + delay / 12.0
    }

    private data class Quad(val y: Int, val base: Double, val step: Int, val maxDelay: Int)

    /** 退休当年要求的最低缴费年限（2030 起每年 +0.5 年，封顶 20 年） */
    fun minYears(retireYear: Int): Double = when {
        retireYear < 2030 -> 15.0
        else -> (15.0 + (retireYear - 2029) * 0.5).coerceAtMost(20.0)
    }

    data class Result(
        val legalAge: Double,
        val retireAge: Double,
        val retireYear: Int,
        val months: Double,
        val basePension: Double,
        val accountPension: Double,
        val total: Double,
        val minYears: Double,
        val yearsEnough: Boolean,
        val indexFactor: Double
    )

    fun calc(
        gender: String,
        birthYear: Int,
        birthMonth: Int,
        paidYears: Double,
        index: Double,
        account: Double,
        point: Double,
        delayYears: Int
    ): Result {
        val legal = legalAge(gender, birthYear, birthMonth)
        val retireAge = legal + delayYears
        val retireYear = birthYear + retireAge.toInt()
        val months = payoutMonths(retireAge)

        // 指数低于 0.6 时基础养老金还要打折：a = 指数 ÷ 0.6
        val a = if (index < 0.6) index / 0.6 else 1.0
        val indexedWage = point * index
        val basePension = (point * a + indexedWage) / 2.0 * paidYears * 0.01
        val accountPension = if (months > 0) account / months else 0.0
        val minY = minYears(retireYear)

        return Result(
            legalAge = legal,
            retireAge = retireAge,
            retireYear = retireYear,
            months = months,
            basePension = basePension,
            accountPension = accountPension,
            total = basePension + accountPension,
            minYears = minY,
            yearsEnough = paidYears + 0.0001 >= minY,
            indexFactor = a
        )
    }
}
