package com.shuaiqi.shiftpay.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** 班次定义：计时小时数内含加班 */
enum class Shift(val code: String, val cn: String, val hours: Double) {
    DAY("/", "白班", 11.5),
    MID("中", "中班", 11.5),
    NIGHT("夜", "夜班", 11.0),
    REST("休", "休息", 0.0),
    ANNUAL("N", "年假", 0.0),
    PERSONAL("△", "事假", 0.0),
    SICK("B", "病假", 0.0),
    COMP("T", "调休", 0.0);

    val worked: Boolean get() = hours > 0.0

    companion object {
        /**
         * 表里的符号 -> 班次。
         * 只认真正的出勤：/8、/12、白、早、中、中/8、中/12、夜、休。
         * 假期符号（N / H / △ / B / T …）交给 LeaveRule 认，见 [Symbols]。
         */
        fun parseSymbol(raw: String): Shift? {
            val t = raw.trim()
            if (t.isEmpty()) return null
            return when {
                t == "/" || t.startsWith("/") -> DAY
                t.startsWith("白") || t.startsWith("早") -> DAY
                t.startsWith("中") -> MID
                t.startsWith("夜") -> NIGHT
                t.startsWith("休") -> REST
                else -> null
            }
        }

        fun byName(name: String): Shift =
            values().firstOrNull { it.name == name } ?: REST
    }
}

/** 一天的实际记录 */
data class DayRecord(
    val shift: Shift = Shift.REST,
    val ot: Double = 0.0,      // 当日计入加班的小时数
    val note: String = "",
    val imported: Boolean = false,
    /** 假期符号（N 年假 / H 婚假 / △ 事假 …），空 = 普通班 */
    val leave: String = "",
    /** 表格里那一格的原文，改假期规则后靠它重算，不用重新导入 */
    val raw: String = ""
)

/**
 * 假期符号规则。
 *
 * 公司考勤表那一行「考勤符号：…」里的每个符号都对应一类假，
 * 这里把「认不认识」和「算不算钱」分开：认符号靠 code，算钱靠 paid / ratio。
 *
 * @param code 表里那一个字符，如 N、H、△
 * @param name 日历上显示的名字，两到三个字
 * @param paid 是否计薪（计薪时当天按 8 小时出勤算，不再扣缺勤）
 * @param ratio 计薪比例，病假想按 0.8 就给 0.8
 */
data class LeaveRule(
    val code: String,
    val name: String,
    val paid: Boolean = true,
    val ratio: Double = 1.0,
    val builtin: Boolean = false
)

/** 考勤表那行符号的默认解释，可在「假期符号」页改 */
fun defaultLeaves(): List<LeaveRule> = listOf(
    LeaveRule("T", "调休", true, 1.0, true),
    LeaveRule("$", "出差", true, 1.0, true),
    LeaveRule("N", "年假", true, 1.0, true),
    LeaveRule("H", "婚假", true, 1.0, true),
    LeaveRule("F", "法定假", true, 1.0, true),
    LeaveRule("C", "产假", true, 1.0, true),
    LeaveRule("P", "哺乳假", true, 1.0, true),
    LeaveRule("G", "工伤假", true, 1.0, true),
    LeaveRule("S", "丧假", true, 1.0, true),
    LeaveRule("Z", "迟到早退", true, 1.0, true),
    LeaveRule("△", "事假", false, 0.0, true),
    LeaveRule("B", "病假", false, 0.0, true)
)

/** 社保公积金的一个子项（养老 / 医疗 / 失业 / 工伤 / 生育 / 公积金，也可自己加） */
data class SocialItem(
    val id: String,
    val name: String,
    val amount: Double = 0.0
)

/** 社保公积金默认子项：养老、医疗、失业、工伤、生育、公积金，金额都能拆开改 */
fun defaultSocial(
    pension: Double = 0.0,
    medical: Double = 0.0,
    unemp: Double = 0.0,
    injury: Double = 0.0,
    birth: Double = 0.0,
    fund: Double = 0.0
): List<SocialItem> = listOf(
    SocialItem("pension", "养老", pension),
    SocialItem("medical", "医疗", medical),
    SocialItem("unemp", "失业", unemp),
    SocialItem("injury", "工伤", injury),
    SocialItem("birth", "生育", birth),
    SocialItem("fund", "公积金", fund)
)

/** 薪资架构里的一项：kind = in 固定收入 / out 扣款 */
data class PayItem(
    val id: String,
    val name: String,
    val amount: Double,
    val kind: String = "in"
)

/** 规则参数，全部可在设置页改 */
data class Settings(
    val base: Double = 2660.0,
    val perf: Double = 1500.0,
    val skill: Double = 840.0,
    val rent: Double = 150.0,           // 房租补贴（每月都发）
    // 中班、夜班分开补：中班少一点，夜班多一点
    val midSub: Double = 15.0,
    val nightSub: Double = 30.0,
    val hotSub: Double = 200.0,
    val social: Double = 637.77,
    val fund: Double = 133.0,
    val specialDeduct: Double = 1500.0,   // 个税专项附加扣除（月）
    val anchor: String = "2026-04-01",
    val cycle: String = "休白中夜",
    val myName: String = "",
    val themeMode: String = "auto",       // auto / light / dark
    val look: String = "glass",           // 组件外观：glass / frost / flat
    val accent: String = "blue",          // 主题色
    val modeId: String = "cycle3",        // 工作量模式（排班制）
    val workStartYear: Int = 2026,
    val workStartMonth: Int = 1,
    val items: List<PayItem> = emptyList(),   // 薪资架构（空 = 用下面的默认）
    val hDay: Double = 11.5,                  // 白班计薪小时
    val hMid: Double = 11.5,                  // 中班计薪小时
    val hNight: Double = 11.0,                // 夜班计薪小时
    val fixedHourly: Double = 0.0,             // 固定计薪时薪（>0 时加班全按它算，0 = 按底薪自动算）
    val tDay: String = "",                     // 白班时段（空 = 用模式的默认）
    val tMid: String = "",
    val tNight: String = "",
    val leaves: List<LeaveRule> = defaultLeaves(),  // 假期符号规则
    // 社保公积金拆成子项，合计随子项走
    val socialItems: List<SocialItem> = defaultSocial(pension = social, fund = fund),
    // 补贴单独一栏，不再混进薪资架构
    val subsidies: List<PayItem> = listOf(PayItem("rent", "房租补贴", rent, "in")),
    // 背景图与外观
    val bgImage: String = "",          // 相册选中的图（content:// 或 file://）
    val monthBg: String = "builtin:month",  // 只铺在月历卡里的图（空 = 不铺）；builtin:month 是内置那张
    val cardBg: String = "builtin:card",    // 铺在其它卡片里的图（空 = 不铺）；builtin:card 是内置那张
    val cardArtOn: Boolean = true,     // 卡片图总开关：关掉恢复主题背景，照片还留着
    val cardVeil: Float = 0.72f,       // 纸面遮盖（可见度越低越厚，字越清楚）
    // 每张卡的取景：中心点 0..1 + 放大倍数
    val monthFx: Float = 0.5f,
    val monthFy: Float = 0.5f,
    val monthZoom: Float = 1f,
    val cardFx: Float = 0.5f,
    val cardFy: Float = 0.5f,
    val cardZoom: Float = 1f,
    val bgBlur: Float = 6f,           // 背景模糊 0..24（越大底图缩得越小、越糊）
    val bgDim: Float = 0.30f,          // 遮罩浓度 0—0.8
    val desat: Float = 0f,             // 主题色去色 0—1
    val cDay: Long = 0L,               // 班次色块自定义（0 = 用内置色）
    val cMid: Long = 0L,
    val cNight: Long = 0L,
    val cRest: Long = 0L,
    // 养老金测算
    val pGender: String = "male",      // male / f55 / f50
    val pBirthY: Int = 1998,
    val pBirthM: Int = 1,
    val pYears: Double = 0.0,          // 已缴年限
    val pIndex: Double = 0.6,          // 平均缴费指数
    val pAccount: Double = 0.0,        // 个人账户储存额
    val pPoint: Double = 8433.0,       // 退休时计发基数（浙江 2025 口径）
    val pFlex: Int = 0,                // 弹性退休：-3 提前 / +3 延迟（年）
    // 小时薪资口径：只用来算时薪，跟上面的薪资架构互不影响
    val calcBase: Double = 0.0,        // 计算用底薪，0 = 跟随薪资架构里的「底薪」
    val monthDays: Double = 21.75,     // 月计薪天数，默认 21.75
    // 保存音效
    val sfxOn: Boolean = true,         // 改一天、存一天的时候放不放
    val sfxPath: String = "",          // 自定义音效文件（空 = 内置金币）
    val sfxStart: Long = 0L,           // 自定义音效从第几毫秒开始放，固定 500ms
    // 年份轮盘滑过一年响一下的「咔哒」（像密码锁）。跟上面那个保存音效分开管：
    // 有人要保存音但对滑动咔哒声烦，就单独关这一条
    val wheelTick: Boolean = true,
    // 实验室：默认全开，出问题可以在「我的 → 实验室」单独关掉
    val labPredictiveBack: Boolean = true,   // 二级页返回手势跟手（Android 13+）
    val labOneShot: Boolean = true,          // 月历 ↔ 年视图一镜到底
    val labDetailLog: Boolean = false,       // 详细日志：滚动/按下这类高频埋点（排障时才开）
    val glassSample: String = "mid",         // 玻璃采样质量：off / low / mid / high
    val glassTint: Int = 45,                 // 玻璃通透度 %（越大越透）
    val glassStrength: Int = 100,            // 光学强度 %（rim 与彩虹衍射的倍率）
    // 第一次进来先让用户自己选排班方式，不默认三班倒
    val modeChosen: Boolean = false,
    // 轮班模板的结束日期（空 = 一直循环下去）
    val patternEnd: String = ""
) {
    /** 薪资架构（只放工资性收入，补贴走下面的 subsidies） */
    val payItems: List<PayItem> get() = if (items.isEmpty()) defaultItems(base, perf, skill) else items

    /** 固定收入合计（薪资架构里的 in） */
    val fixed: Double get() = payItems.filter { it.kind == "in" }.sumOf { it.amount }

    /** 固定补贴合计（房租、交通、餐补…每月都发） */
    val subsidyFixed: Double get() = subsidies.filter { it.kind == "in" }.sumOf { it.amount }

    /** 社保公积金合计：由子项加起来的，改子项它就变 */
    val socialTotal: Double get() = socialItems.sumOf { it.amount }

    /** 扣款合计 = 社保公积金 + 架构里自己加的扣款项 */
    val deductTotal: Double get() = socialTotal + payItems.filter { it.kind == "out" }.sumOf { it.amount }

    /** 动态时薪的基准：架构里叫「底薪」的那项 */
    val hourlyBase: Double
        get() = if (calcBase > 0.0) calcBase else (payItems.firstOrNull { it.id == "base" }?.amount ?: base)

    private val modeDef: com.shuaiqi.shiftpay.data.WorkMode
        get() = com.shuaiqi.shiftpay.data.Pattern.of(modeId)

    /** 当前模式用得到的班次（含休息） */
    fun modeShifts(): List<Shift> = com.shuaiqi.shiftpay.data.Pattern.of(modeId).shifts

    fun hoursOf(shift: Shift): Double = when (shift) {
        Shift.DAY -> if (hDay > 0.0) hDay else modeDef.defDayHours
        Shift.MID -> if (hMid > 0.0) hMid else modeDef.defMidHours
        Shift.NIGHT -> if (hNight > 0.0) hNight else modeDef.defNightHours
        else -> 0.0
    }

    fun toJson(): String = JSONObject().apply {
        put("v", 12)
        put("base", base); put("perf", perf); put("skill", skill); put("rent", rent)
        put("midSub", midSub); put("nightSub", nightSub); put("hotSub", hotSub)
        put("social", social); put("fund", fund); put("specialDeduct", specialDeduct)
        put("anchor", anchor); put("cycle", cycle); put("myName", myName)
        put("themeMode", themeMode)
        put("look", look)
        put("accent", accent); put("modeId", modeId)
        put("workStartYear", workStartYear); put("workStartMonth", workStartMonth)
        put("hDay", hDay); put("hMid", hMid); put("hNight", hNight)
        put("tDay", tDay); put("tMid", tMid); put("tNight", tNight)
        put("fixedHourly", fixedHourly)
        put("leaves", JSONArray().apply {
            leaves.forEach {
                put(JSONObject().apply {
                    put("c", it.code); put("n", it.name)
                    put("p", it.paid); put("r", it.ratio)
                })
            }
        })
        put("items", JSONArray().apply {
            payItems.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("n", it.name); put("a", it.amount); put("k", it.kind)
                })
            }
        })
        put("socialItems", JSONArray().apply {
            socialItems.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("n", it.name); put("a", it.amount)
                })
            }
        })
        put("subsidies", JSONArray().apply {
            subsidies.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("n", it.name); put("a", it.amount); put("k", it.kind)
                })
            }
        })
        put("bgImage", bgImage); put("bgBlur", bgBlur.toDouble())
        put("monthBg", monthBg); put("cardBg", cardBg)
        put("cardArtOn", cardArtOn); put("cardVeil", cardVeil.toDouble())
        put("monthFx", monthFx.toDouble()); put("monthFy", monthFy.toDouble()); put("monthZoom", monthZoom.toDouble())
        put("cardFx", cardFx.toDouble()); put("cardFy", cardFy.toDouble()); put("cardZoom", cardZoom.toDouble())
        put("bgDim", bgDim.toDouble()); put("desat", desat.toDouble())
        put("cDay", cDay); put("cMid", cMid); put("cNight", cNight); put("cRest", cRest)
        put("pGender", pGender); put("pBirthY", pBirthY); put("pBirthM", pBirthM)
        put("pYears", pYears); put("pIndex", pIndex); put("pAccount", pAccount)
        put("pPoint", pPoint); put("pFlex", pFlex)
        put("sfxOn", sfxOn); put("sfxPath", sfxPath); put("sfxStart", sfxStart)
        put("wheelTick", wheelTick)
        put("calcBase", calcBase); put("monthDays", monthDays)
        put("labPBack", labPredictiveBack); put("labOneShot", labOneShot)
        put("labDetailLog", labDetailLog)
        put("modeChosen", modeChosen); put("patternEnd", patternEnd)
    }.toString()

    companion object {
        fun fromJson(s: String?): Settings {
            if (s.isNullOrBlank()) return Settings()
            return try {
                val o = JSONObject(s)
                val d = Settings()
                val ver = o.optInt("v", 1)
                val rawItems = if (ver < 7) defaultItems() else parseItems(o).ifEmpty {
                    defaultItems(
                        o.optDouble("base", 0.0),
                        o.optDouble("perf", 0.0),
                        o.optDouble("skill", 0.0)
                    )
                }
                // v10：社保、公积金从「扣款」里拆出来做手风琴子项，房租从架构里挪到「补贴」
                val pSocial = rawItems.firstOrNull { it.id == "social" }?.amount ?: o.optDouble("social", 0.0)
                val pFund = rawItems.firstOrNull { it.id == "fund" }?.amount ?: o.optDouble("fund", 0.0)
                val pRent = rawItems.firstOrNull { it.id == "rent" }?.amount
                    ?: if (ver < 2) 150.0 else o.optDouble("rent", 0.0)
                val cleanItems = rawItems.filterNot { it.id == "social" || it.id == "fund" || it.id == "rent" }
                Settings(
                    base = o.optDouble("base", d.base),
                    perf = o.optDouble("perf", d.perf),
                    skill = o.optDouble("skill", d.skill),
                    // v<2 是老版本（房租 200），统一迁到 150
                    rent = if (o.optInt("v", 1) < 2) 150.0 else o.optDouble("rent", d.rent),
                    // 老版本只有一个「夜班补贴 45」的框：那时存的 45 是老默认值，
                    // 拆成中 15 / 夜 30 之后要按新价走，别让旧内存里那份 45 继续生效
                    midSub = o.optDouble("midSub", d.midSub),
                    nightSub = run {
                        val old = o.optDouble("nightSub", d.nightSub)
                        val hadMid = o.has("midSub")
                        if (!hadMid && kotlin.math.abs(old - 45.0) < 1e-9) d.nightSub else old
                    },
                    hotSub = o.optDouble("hotSub", d.hotSub),
                    social = o.optDouble("social", d.social),
                    fund = o.optDouble("fund", d.fund),
                    specialDeduct = o.optDouble("specialDeduct", d.specialDeduct),
                    anchor = o.optString("anchor", d.anchor),
                    cycle = o.optString("cycle", d.cycle),
                    myName = o.optString("myName", ""),
                    themeMode = o.optString("themeMode", d.themeMode),
                    look = o.optString("look", d.look),
                    accent = o.optString("accent", d.accent),
                    modeId = o.optString("modeId", d.modeId),
                    workStartYear = o.optInt("workStartYear", d.workStartYear),
                    workStartMonth = o.optInt("workStartMonth", d.workStartMonth),
                    items = cleanItems,
                    hDay = if (o.optInt("v", 1) < 7) 0.0 else o.optDouble("hDay", d.hDay),
                    hMid = if (o.optInt("v", 1) < 7) 0.0 else o.optDouble("hMid", d.hMid),
                    hNight = if (o.optInt("v", 1) < 7) 0.0 else o.optDouble("hNight", d.hNight),
                    fixedHourly = o.optDouble("fixedHourly", 0.0),
                    tDay = o.optString("tDay", ""),
                    tMid = o.optString("tMid", ""),
                    tNight = o.optString("tNight", ""),
                    leaves = parseLeaves(o),
                    socialItems = if (ver < 10) defaultSocial(pension = pSocial, fund = pFund)
                    else parseSocial(o).ifEmpty { defaultSocial(pension = pSocial, fund = pFund) },
                    subsidies = if (ver < 10) listOf(PayItem("rent", "房租补贴", pRent, "in"))
                    else parseSubsidies(o).ifEmpty { listOf(PayItem("rent", "房租补贴", pRent, "in")) },
                    bgImage = o.optString("bgImage", ""),
                    monthBg = o.optString("monthBg", "builtin:month"),
                    cardBg = o.optString("cardBg", "builtin:card"),
                    cardArtOn = o.optBoolean("cardArtOn", true),
                    cardVeil = o.optDouble("cardVeil", 0.72).toFloat(),
                    monthFx = o.optDouble("monthFx", 0.5).toFloat(),
                    monthFy = o.optDouble("monthFy", 0.5).toFloat(),
                    monthZoom = o.optDouble("monthZoom", 1.0).toFloat(),
                    cardFx = o.optDouble("cardFx", 0.5).toFloat(),
                    cardFy = o.optDouble("cardFy", 0.5).toFloat(),
                    cardZoom = o.optDouble("cardZoom", 1.0).toFloat(),
                    bgBlur = o.optDouble("bgBlur", 6.0).toFloat(),
                    bgDim = o.optDouble("bgDim", 0.30).toFloat(),
                    desat = o.optDouble("desat", 0.0).toFloat(),
                    cDay = o.optLong("cDay", 0L), cMid = o.optLong("cMid", 0L),
                    cNight = o.optLong("cNight", 0L), cRest = o.optLong("cRest", 0L),
                    pGender = o.optString("pGender", "male"),
                    pBirthY = o.optInt("pBirthY", 1998),
                    pBirthM = o.optInt("pBirthM", 1),
                    pYears = o.optDouble("pYears", 0.0),
                    pIndex = o.optDouble("pIndex", 0.6),
                    pAccount = o.optDouble("pAccount", 0.0),
                    pPoint = o.optDouble("pPoint", 8433.0),
                    pFlex = o.optInt("pFlex", 0),
                    sfxOn = o.optBoolean("sfxOn", true),
                    sfxPath = o.optString("sfxPath", ""),
                    sfxStart = o.optLong("sfxStart", 0L),
                    wheelTick = o.optBoolean("wheelTick", true),
                    calcBase = o.optDouble("calcBase", 0.0),
                    monthDays = o.optDouble("monthDays", 21.75),
                    labPredictiveBack = o.optBoolean("labPBack", true),
                    labOneShot = o.optBoolean("labOneShot", true),
                    labDetailLog = o.optBoolean("labDetailLog", false),
                    modeChosen = o.optBoolean("modeChosen", false),
                    patternEnd = o.optString("patternEnd", "")
                )
            } catch (e: Exception) {
                Settings()
            }
        }

        private fun parseSocial(o: JSONObject): List<SocialItem> {
            val arr = o.optJSONArray("socialItems") ?: return emptyList()
            val out = ArrayList<SocialItem>()
            for (i in 0 until arr.length()) {
                val it = arr.optJSONObject(i) ?: continue
                val id = it.optString("id", "")
                if (id.isBlank()) continue
                out.add(SocialItem(id, it.optString("n", "项目"), it.optDouble("a", 0.0)))
            }
            return out
        }

        private fun parseSubsidies(o: JSONObject): List<PayItem> {
            val arr = o.optJSONArray("subsidies") ?: return emptyList()
            val out = ArrayList<PayItem>()
            for (i in 0 until arr.length()) {
                val it = arr.optJSONObject(i) ?: continue
                val id = it.optString("id", "")
                if (id.isBlank()) continue
                out.add(
                    PayItem(
                        id = id,
                        name = it.optString("n", "补贴"),
                        amount = it.optDouble("a", 0.0),
                        kind = it.optString("k", "in")
                    )
                )
            }
            return out
        }

        private fun parseLeaves(o: JSONObject): List<LeaveRule> {
            val arr = o.optJSONArray("leaves") ?: return defaultLeaves()
            if (arr.length() == 0) return defaultLeaves()
            val out = ArrayList<LeaveRule>()
            for (i in 0 until arr.length()) {
                val it = arr.optJSONObject(i) ?: continue
                val code = it.optString("c", "")
                if (code.isBlank()) continue
                out.add(
                    LeaveRule(
                        code = code,
                        name = it.optString("n", code),
                        paid = it.optBoolean("p", true),
                        ratio = it.optDouble("r", 1.0),
                        builtin = false
                    )
                )
            }
            return if (out.isEmpty()) defaultLeaves() else out
        }

        /** 老版本没有 items，就用当时的四项固定项 + 社保公积金补一份 */
        private fun parseItems(o: JSONObject): List<PayItem> {
            val arr = o.optJSONArray("items") ?: return emptyList()
            val out = ArrayList<PayItem>()
            for (i in 0 until arr.length()) {
                val it = arr.optJSONObject(i) ?: continue
                out.add(
                    PayItem(
                        id = it.optString("id", "u$i"),
                        name = it.optString("n", "项目"),
                        amount = it.optDouble("a", 0.0),
                        kind = it.optString("k", "in")
                    )
                )
            }
            return out
        }

        /** 首次安装给一个随机占位姓名，自己改成考勤表里的名字 */
        fun randomName(): String = "员工" + (1000..9999).random()

        /** 默认架构：项名照旧，金额全 0，等你自己按工资条填 */
        fun defaultItems(
            base: Double = 0.0, perf: Double = 0.0, skill: Double = 0.0
        ): List<PayItem> = listOf(
            PayItem("base", "底薪", base, "in"),
            PayItem("perf", "绩效", perf, "in"),
            PayItem("skill", "技能补充", skill, "in")
        )
    }
}

/** 本地存储：全部落在应用私有目录，不联网 */
/** 结算页自填的一条收支：只影响「最终到手」，不动按规则算出来的工资 */
data class ExtraItem(
    val id: Long = 0L,
    val name: String = "",
    val amount: Double = 0.0,
    val income: Boolean = true
)

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("shiftpay", Context.MODE_PRIVATE)

    /**
     * 设置的内存缓存。
     *
     * 以前每次读 settings 都要把整段 JSON 解析一遍（`Settings` 有六十多个字段），
     * 组合期随手一读就是零点几毫秒起。现在读走缓存，写的时候同时更新缓存和 SP。
     * 注意：任何绕过这个 setter 直接改 "settings" 键的地方（恢复备份）必须调 [invalidateSettings]。
     */
    @Volatile private var cachedSettings: Settings? = null

    var settings: Settings
        get() = cachedSettings ?: Settings.fromJson(sp.getString("settings", null)).also {
            cachedSettings = it
        }
        set(value) {
            cachedSettings = value
            sp.edit().putString("settings", value.toJson()).apply()
        }

    /** 外部直接写过 SP 之后让缓存失效（恢复备份、清数据） */
    fun invalidateSettings() {
        cachedSettings = null
    }

    fun hasSettings(): Boolean = sp.contains("settings")

    /** 当前查看的人；所有月份数据都按这个人取，切换它等于切换整套日历/工资 */
    var curPerson: String
        get() = sp.getString("cur_person", "").orEmpty()
        set(value) {
            sp.edit().putString("cur_person", value).apply()
        }

    /** 2026-04@张三 */
    private fun mk(year: Int, month: Int, person: String) =
        "%04d-%02d@%s".format(year, month, person)

    private fun mk(year: Int, month: Int) = mk(year, month, curPerson)

    // ---------------- 按当前人员 ----------------

    /** 该月这个人是否已录入实际工时（只有录入过的月份才结算金额） */
    fun isActive(year: Int, month: Int): Boolean = isActiveOf(year, month, curPerson)

    fun setActive(year: Int, month: Int, value: Boolean) = setActiveOf(year, month, curPerson, value)

    fun loadMonth(year: Int, month: Int): MutableMap<LocalDate, DayRecord> =
        loadMonthOf(year, month, curPerson)

    fun saveMonth(year: Int, month: Int, map: Map<LocalDate, DayRecord>) =
        saveMonthOf(year, month, curPerson, map)

    /** 本月个税手动改写过没有：null = 按公式自动算 */
    fun taxOf(year: Int, month: Int): Double? = taxOf(year, month, curPerson)

    fun taxOf(year: Int, month: Int, person: String): Double? {
        val k = "t_" + mk(year, month, person)
        if (!sp.contains(k)) return null
        return sp.getFloat(k, -1f).toDouble().takeIf { it >= 0.0 }
    }

    fun setTax(year: Int, month: Int, value: Double?) {
        val k = "t_" + mk(year, month, curPerson)
        if (value == null) sp.edit().remove(k).apply()
        else sp.edit().putFloat(k, value.toFloat()).apply()
    }

    fun loadExtras(year: Int, month: Int): List<ExtraItem> = loadExtrasOf(year, month, curPerson)

    fun saveExtras(year: Int, month: Int, list: List<ExtraItem>) =
        saveExtrasOf(year, month, curPerson, list)

    // ---------------- 指派人 ----------------

    fun isActiveOf(year: Int, month: Int, person: String): Boolean =
        sp.getBoolean("a_" + mk(year, month, person), false)

    /**
     * 这个月是不是「按模板铺出来的月份」：导入考勤、自动全勤、按模板重排，都会置 true。
     *
     * 为什么单独记一笔：以前手点某一天改班次，保存时只会把这个月「启用」，
     * 而日历和结算看到「已启用」就顺手用循环把整月没排的日子补满、还写进盘里，
     * 于是用户只想改一天，结果整月都被渲染成了当前模式的轮班。
     *
     * 老数据没有这个标记：按记录密度猜一次再落盘 —— 被导入或铺过的月份一般 20 天以上，
     * 只点过一两天的月份只有一两条。
     */
    fun isPatternMonth(year: Int, month: Int): Boolean = isPatternMonthOf(year, month, curPerson)

    fun isPatternMonthOf(year: Int, month: Int, person: String): Boolean {
        val k = "p_" + mk(year, month, person)
        if (sp.contains(k)) return sp.getBoolean(k, false)
        val dense = loadMonthOf(year, month, person).size >= 20
        sp.edit().putBoolean(k, dense).apply()
        return dense
    }

    fun setPatternMonth(year: Int, month: Int, value: Boolean) =
        setPatternMonthOf(year, month, curPerson, value)

    fun setPatternMonthOf(year: Int, month: Int, person: String, value: Boolean) {
        sp.edit().putBoolean("p_" + mk(year, month, person), value).apply()
    }

    fun setActiveOf(year: Int, month: Int, person: String, value: Boolean) {
        sp.edit().putBoolean("a_" + mk(year, month, person), value).apply()
    }

    fun loadMonthOf(year: Int, month: Int, person: String): MutableMap<LocalDate, DayRecord> {
        val raw = sp.getString("m_" + mk(year, month, person), null) ?: return mutableMapOf()
        return try {
            val o = JSONObject(raw)
            val out = mutableMapOf<LocalDate, DayRecord>()
            for (k in o.keys()) {
                val v = o.getJSONObject(k)
                out[LocalDate.parse(k)] = DayRecord(
                    shift = Shift.byName(v.optString("s", "REST")),
                    ot = v.optDouble("o", 0.0),
                    note = v.optString("n", ""),
                    imported = v.optBoolean("i", false),
                    leave = v.optString("l", ""),
                    raw = v.optString("r", "")
                )
            }
            out
        } catch (_: Exception) {
            mutableMapOf()
        }
    }

    fun saveMonthOf(year: Int, month: Int, person: String, map: Map<LocalDate, DayRecord>) {
        val o = JSONObject()
        map.forEach { (d, r) ->
            o.put(d.toString(), JSONObject().apply {
                put("s", r.shift.name); put("o", r.ot); put("n", r.note); put("i", r.imported)
                put("l", r.leave); put("r", r.raw)
            })
        }
        sp.edit().putString("m_" + mk(year, month, person), o.toString()).apply()
    }

    fun loadExtrasOf(year: Int, month: Int, person: String): List<ExtraItem> {
        val raw = sp.getString("x_" + mk(year, month, person), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ExtraItem(
                    id = o.optLong("id"),
                    name = o.optString("n"),
                    amount = o.optDouble("a", 0.0),
                    income = o.optBoolean("i", true)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveExtrasOf(year: Int, month: Int, person: String, list: List<ExtraItem>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id); put("n", e.name); put("a", e.amount); put("i", e.income)
            })
        }
        sp.edit().putString("x_" + mk(year, month, person), arr.toString()).apply()
    }

    /**
     * 按当前的假期规则，把所有导入过的月份重算一遍（不用重新选文件）。
     *
     * 只动「有原始符号」的记录：你手动改过的天、自己加的班，raw 是空的，一律不动。
     * @return 被改动的月份数
     */
    fun refreshAllMonths(settings: Settings): Int {
        var months = 0
        sp.all.keys.filter { it.startsWith("m_") }.toList().forEach { key ->
            val text = sp.getString(key, null) ?: return@forEach
            val obj = runCatching { JSONObject(text) }.getOrNull() ?: return@forEach
            var changed = false
            obj.keys().asSequence().toList().forEach { dk ->
                val day = obj.optJSONObject(dk) ?: return@forEach
                val raw = day.optString("r", "")
                if (raw.isBlank()) return@forEach
                val (sh, lv) = Symbols.parse(raw, settings.leaves)
                if (sh == null && lv.isEmpty()) return@forEach
                val newShift = (sh ?: Shift.REST).name
                if (day.optString("s") != newShift || day.optString("l", "") != lv) {
                    day.put("s", newShift)
                    day.put("l", lv)
                    changed = true
                }
            }
            if (changed) {
                sp.edit().putString(key, obj.toString()).apply()
                months++
            }
        }
        return months
    }

    // ---------------- 人员与月份 -----------------

    /** 全部出现过的人名（任何月份里有记录或标记过的都算） */
    fun allPeople(): List<String> {
        val out = LinkedHashSet<String>()
        sp.all.keys.forEach { k ->
            val at = k.indexOf('@')
            if (at > 0 && (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_"))) {
                val name = k.substring(at + 1)
                if (name.isNotBlank()) out.add(name)
            }
        }
        return out.toList()
    }

    /** 某月有数据的人 */
    fun peopleOfMonth(year: Int, month: Int): List<String> {
        val stamp = "%04d-%02d".format(year, month)
        val out = LinkedHashSet<String>()
        sp.all.keys.forEach { k ->
            val at = k.indexOf('@')
            if (at > 0 && (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_"))) {
                if (k.substring(k.indexOf('_') + 1, at) == stamp) {
                    val name = k.substring(at + 1)
                    if (name.isNotBlank()) out.add(name)
                }
            }
        }
        return out.toList()
    }

    /** 某人有哪些月份有数据：「2026-04,2026-05」 */
    fun monthsOf(person: String): List<String> {
        val out = sortedSetOf<String>()
        sp.all.keys.forEach { k ->
            val at = k.indexOf('@')
            if (at > 0 && k.substring(at + 1) == person &&
                (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_"))
            ) out.add(k.substring(2, at))
        }
        return out.toList()
    }

    // ---------------- 清除 -----------------

    /** 删掉某年某月所有人的班次/工时/收支 */
    fun clearMonth(year: Int, month: Int) {
        val tail = "%04d-%02d@".format(year, month)
        val ed = sp.edit()
        sp.all.keys.filter { k ->
            (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_")) &&
                k.substring(2).startsWith(tail)
        }.forEach { ed.remove(it) }
        ed.apply()
    }

    /** 删掉某一年的全部月份 */
    fun clearYear(year: Int) {
        val tail = "%04d-".format(year)
        val ed = sp.edit()
        sp.all.keys.filter { k ->
            (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_")) &&
                k.substring(2).startsWith(tail)
        }.forEach { ed.remove(it) }
        ed.apply()
    }

    // ---------------- 轮班渲染年份 ----------------

    /**
     * 哪些年份要按模板画班次色块。
     * 不在这个集合里的年份，日历只画日期（不跑轮班推演、不画色块、不写加班）。
     */
    var renderYears: Set<Int>
        get() = sp.getString("render_years", "").orEmpty()
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        set(value) {
            sp.edit().putString("render_years", value.sorted().joinToString(",")).apply()
        }

    fun addRenderYear(y: Int) {
        val s = renderYears
        if (y !in s) renderYears = s + y
    }

    fun removeRenderYear(y: Int) {
        val s = renderYears
        if (y in s) renderYears = s - y
    }

    /** 冷启动兜底：今年和明年总是在渲染集合里，明年一到就有色块 */
    fun ensureRenderYears() {
        val y = java.time.LocalDate.now().year
        val s = renderYears
        val add = setOf(y, y + 1) - s
        if (add.isNotEmpty()) renderYears = s + add
    }

    /** 这一年有没有存过记录（本人）：关渲染前拿它判断要不要提醒 */
    fun hasYearRecord(y: Int): Boolean {
        for (m in 1..12) {
            val k = mk(y, m, curPerson)
            if (sp.contains("m_$k") || sp.contains("a_$k") || sp.contains("x_$k")) return true
        }
        return false
    }

    /** 存过记录的年份（本人）：升级上来时这些年份要自动接着画色块 */
    fun yearsWithRecords(): Set<Int> =
        monthsOf(curPerson).mapNotNull { it.take(4).toIntOrNull() }.toSet()

    /** 「今天不再提示」（全局）：记的是日期，跨天自动失效 */
    var yearTipDay: String
        get() = sp.getString("year_tip_day", "").orEmpty()
        set(v) = sp.edit().putString("year_tip_day", v).apply()

    /** 某一年「今天别再问了」：点过取消就记在这一年上，跨天失效 */
    fun tipDayOfYear(y: Int): String = sp.getString("year_tip_$y", "").orEmpty()

    fun suppressTipForYear(y: Int) {
        sp.edit().putString("year_tip_$y", java.time.LocalDate.now().toString()).apply()
    }

    fun clearAllMonths() {
        val ed = sp.edit()
        sp.all.keys.filter { k ->
            k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_")
        }.forEach { ed.remove(it) }
        ed.apply()
    }

    /** 有数据的年份，给清除面板用 */
    fun yearsWithData(): List<Int> {
        val out = sortedSetOf<Int>()
        sp.all.keys.forEach { k ->
            if (k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_")) {
                val i = k.indexOf('_')
                if (i > 0 && k.length > i + 5) {
                    k.substring(i + 1, i + 5).toIntOrNull()?.let { out.add(it) }
                }
            }
        }
        return out.toList()
    }

    /** 清空所有月份的班次 / 考勤 / 收支，保留薪资架构与外观设置 */
    fun wipeMonths() = clearAllMonths()

    // ---------------- 备份 / 恢复 -----------------

    /** 备份：把全部键值原样导出 */
    fun snapshot(): Map<String, String> = sp.all.mapValues { it.value?.toString() ?: "" }

    /** 恢复：先清空再写回，避免残留旧月份 */
    fun restoreAll(data: Map<String, String>) {
        val ed = sp.edit().clear()
        data.forEach { (k, v) ->
            when {
                k.startsWith("a_") -> ed.putBoolean(k, v == "true")
                else -> ed.putString(k, v)
            }
        }
        ed.apply()
        // clear() 把 settings 键也清了，内存缓存必须跟着失效，否则界面还拿旧设置
        invalidateSettings()
    }

    fun allMonthKeys(): List<String> =
        sp.all.keys.filter { it.startsWith("m_") }.map { it.removePrefix("m_") }.sorted()

    /**
     * 清掉历史遗留的「班组名人员」。
     *
     * v2.25 把表格里的「A班 / B班 / C班 / D班」当成姓名存过，
     * 这些 key 会一直挂在人员列表里。这里一次性删掉（真人名里不会有班/组/队/线）。
     *
     * @return 删掉的键数量（0 表示没有脏数据）
     */
    fun dropGroupNamedPeople(): Int {
        if (sp.getBoolean("purity_v1", false)) return 0
        val ed = sp.edit()
        var n = 0
        sp.all.keys.toList().forEach { k ->
            val at = k.indexOf('@')
            if (at <= 0) return@forEach
            if (!(k.startsWith("m_") || k.startsWith("a_") || k.startsWith("x_"))) return@forEach
            val name = k.substring(at + 1)
            if (name.contains("未署名")) return@forEach
            val core = name.replace(" ", "")
            if (core.length <= 6 &&
                (core.contains("班") || core.contains("组") || core.contains("队") || core.contains("线"))
            ) {
                ed.remove(k)
                n++
            }
        }
        val cur = sp.getString("cur_person", "").orEmpty()
        val curCore = cur.replace(" ", "")
        if (cur.isNotEmpty() && !cur.contains("未署名") &&
            (curCore.contains("班") || curCore.contains("组"))
        ) {
            ed.remove("cur_person")
        }
        ed.putBoolean("purity_v1", true)
        ed.apply()
        return n
    }

    // ---------------- 旧数据升级 -----------------

    /**
     * v2.24 及以前是单人存储（m_2026-04 直接存当月记录）。
     * 这里把旧键整体改名为 m_2026-04@姓名，并把姓名设为当前人员，只做一次。
     */
    fun migrateLegacy(fallbackName: String) {
        if (sp.getBoolean("multi_v1", false)) return
        val name = fallbackName.ifBlank { "我" }
        val ed = sp.edit()
        val re = Regex("^([max])_(\\d{4}-\\d{2})$")
        var moved = 0
        sp.all.keys.toList().forEach { k ->
            val m = re.find(k) ?: return@forEach
            val v = sp.all[k]
            ed.remove(k)
            val nk = "$k@$name"
            when (k[0]) {
                'a' -> if (v == true) ed.putBoolean(nk, true)
                else -> if (v is String) ed.putString(nk, v)
            }
            moved++
        }
        // 只有确实搬过旧数据才认这个人为「当前人员」；新装用户当前人员留空，等导入后再选
        if (moved > 0 && sp.getString("cur_person", "").orEmpty().isBlank()) {
            ed.putString("cur_person", name)
        }
        ed.putBoolean("multi_v1", true)
        ed.apply()
    }
}
