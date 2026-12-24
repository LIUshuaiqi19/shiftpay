package com.shuaiqi.shiftpay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.composed
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.sp
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.LeaveRule
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.Shift
import java.time.LocalDate
import java.time.YearMonth

/**
 * 班次色块颜色可以在「主题设置 → 班次色块」里改。
 * 这里做成状态对象：日历、图例、班次管理都读它，改完自动重画。
 */
object ShiftTint {
    var day by mutableStateOf(Color(0xFF0A84FF))
    var mid by mutableStateOf(Color(0xFFFFD60A))
    var night by mutableStateOf(Color(0xFF7B5B47))
    var rest by mutableStateOf(Color(0xFF30D158))

    fun apply(day: Long, mid: Long, night: Long, rest: Long) {
        this.day = if (day == 0L) Color(0xFF0A84FF) else Color(day)
        this.mid = if (mid == 0L) Color(0xFFFFD60A) else Color(mid)
        this.night = if (night == 0L) Color(0xFF7B5B47) else Color(night)
        this.rest = if (rest == 0L) Color(0xFF30D158) else Color(rest)
    }
}

fun shiftColor(s: Shift): Color = when (s) {
    Shift.DAY -> ShiftTint.day
    Shift.MID -> ShiftTint.mid
    Shift.NIGHT -> ShiftTint.night
    Shift.REST -> ShiftTint.rest
    else -> Color(0xFFFF453A)
}

/** 单元里的固定尺寸：色块撑满格宽、32dp 高，字放大到看得清班次名 */
private val CELL_PAD_V = 2.dp
private val CELL_PAD_H = 0.5.dp
/** 计薪假：紫（年假 / 婚假 / 调休 / 出差） */
val LEAVE_PAID = Color(0xFF7C5CD6)
/** 不计薪假：陶土色（事假 / 病假） */
val LEAVE_UNPAID = Color(0xFFB27A5C)

/**
 * 一格的高度。
 *
 * 以前是「日期一行 + 色块一块」上下两段（26 + 2 + 32 = 60dp 才放一天），
 * 六行就吃掉半屏，首页五行排下来小屏直接装不下。现在日期写进色块里，
 * 一格只有一块的高度：上面日期、下面班次名。
 */
private val CELL_H = 39.dp

/** 节日段下面那条双红线要占的高度（没有节日的格子留白，保证每行一样高） */
private val UNDER_H = 3.dp

/**
 * iOS 日历式月历。
 * 节假日不再套外框，也不单独占一条名字槽：
 * 节日当天的色块里直接写节日名（班次靠色块颜色区分），段下方压一条双红线把整段连起来。
 */
/**
 * 一页月历的派生数据：42 个格子共用的东西一次算完。
 *
 * 以前每个格子自己算一遍 `Calendar.typeOf`（内部 `date.toString()` 再查三个 Set）
 * 和节日归属（每个节日再扫一遍区间），一页 42 次、开屏要铺三页就是 126 次。
 */
private class MonthMeta(
    val type: Array<DayType?>,
    val festName: Array<String?>,
    val inFest: BooleanArray,
    val segStart: Array<BooleanArray>,
    val segEnd: Array<BooleanArray>
)

/**
 * 哪些星期几在淡色显示（「周末灰」）。
 *
 * 单休、大小周这些模式里周六是正常上班日，不能跟着变灰。
 * 月历和年视图的小历必须共用这一条规则，否则会出现「月历里周六是黑的、年视图里是灰的」。
 */
fun dimWeekendOf(modeId: String): List<Int> =
    if (modeId == "six_one" || modeId == "big_small") listOf(6) else listOf(5, 6)

/**
 * 每格前面空几格（周一起始）。月历和小历都必须走这里，别再各自算一遍。
 * 返回值是「第 1 号前面有几个空格」，0..6。
 */
fun monthLead(ym: YearMonth): Int = ym.atDay(1).dayOfWeek.value - 1

/**
 * 一个月占几行。**固定 6 行**：两个视图同一天必须落在同一行，
 * 短月底部留白而不是把块压矮（年视图靠固定高度才敢用 LazyColumn 直接滚）。
 */
const val MONTH_ROWS = 6

/** 今天那根下划线：占格宽的比例（两个视图共用） */
const val TODAY_UNDER_RATIO = 0.62f

@Composable
fun MonthCalendar(
    ym: YearMonth,
    records: Map<LocalDate, DayRecord>,
    showOt: Boolean,
    onPick: (LocalDate) -> Unit,
    modeId: String = "cycle3",
    leaves: List<LeaveRule> = emptyList(),
    // 年视图打开时月历还叠在下面（alpha=0），要能真的点不到
    enabled: Boolean = true,
    // 冷月（常用范围以外）：只摆日期，不带班次色块、不带加班
    bare: Boolean = false,
    // 卡里还要不要带节假日清单：首页把它挪到第 4 行，卡片才能定高
    festList: Boolean = true
) {
    val today = LocalDate.now()
    val fests = remember(ym, Calendar.version) { Calendar.festsIn(ym) }

    val leading = monthLead(ym)
    val days = ym.lengthOfMonth()
    // 固定 6 行：年视图的小历也是 6 行，两个视图同一天必须落在同一行同一列；
    // 顺带解决左右翻月时卡片高度跳动（以前 4/5/6 行来回变，整块往下窜一格）
    val rows = MONTH_ROWS
    val dimWeekend = remember(modeId) { dimWeekendOf(modeId) }
    val manualOnly = modeId == "self"

    val meta = remember(ym, modeId, fests) {
        val type = arrayOfNulls<DayType>(days + 1)
        val festName = arrayOfNulls<String>(days + 1)
        val inFest = BooleanArray(days + 1)
        for (d in 1..days) {
            val date = ym.atDay(d)
            type[d] = Calendar.typeOf(date, modeId)
            // 一天可能落在多个节日里：取列表里第一个，和以前 firstOrNull 一致
            festName[d] = fests.firstOrNull { !date.isBefore(it.from) && !date.isAfter(it.to) }?.name
            inFest[d] = fests.any { !date.isBefore(it.from) && !date.isAfter(it.to) }
        }
        // 段首段尾：每行里连续的节日日算一段，只给段头和段尾收圆角
        val segStart = Array(rows) { BooleanArray(7) }
        val segEnd = Array(rows) { BooleanArray(7) }
        for (r in 0 until rows) {
            var c = 0
            while (c <= 6) {
                val d = r * 7 + c - leading + 1
                if (d in 1..days && inFest[d]) {
                    var e = c
                    while (e + 1 <= 6) {
                        val d2 = r * 7 + (e + 1) - leading + 1
                        if (d2 in 1..days && inFest[d2]) e++ else break
                    }
                    segStart[r][c] = true
                    segEnd[r][e] = true
                    c = e + 1
                } else {
                    c++
                }
            }
        }
        MonthMeta(type, festName, inFest, segStart, segEnd)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)) {
            val headWeek = LocalPalette.current.blue.copy(alpha = 0.55f)
            listOf("一", "二", "三", "四", "五", "六", "日").forEachIndexed { i, w ->
                Text(
                    w,
                    // 和年视图的小历统一：周末表头用主题色，其余用描边灰（以前这里是「更淡的灰」）
                    color = if (i in dimWeekend) headWeek else TextDim,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        CanvasGrid(
            ym = ym, meta = meta, records = records, leaves = leaves,
            showOt = showOt, manualOnly = manualOnly, enabled = enabled, onPick = onPick,
            bare = bare, dimWeekend = dimWeekend
        )

        if (!festList) {
            // 首页把节假日挪到第 4 行了，这里什么都不画
        } else if (fests.isEmpty() && ym.year < com.shuaiqi.shiftpay.data.CalendarRange.HOLIDAY_FROM) {
            // 时间窗往前放到 40 年，但放假安排只有 2000 年起的那几份 JSON。
            // 不写一句的话，这类年份看着像「节假日全丢了」
            Spacer(Modifier.height(5.dp))
            Text(
                "${ym.year} 年没有内置放假安排（" +
                    "${com.shuaiqi.shiftpay.data.CalendarRange.HOLIDAY_FROM} 年起才有），周末按 2 倍算",
                color = TextDim.copy(alpha = 0.7f),
                fontSize = 11.sp,
                maxLines = 2
            )
        }
        if (festList && fests.isNotEmpty()) {
            Spacer(Modifier.height(5.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                fests.forEach { f ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Red))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${f.from.monthValue}/${f.from.dayOfMonth}—${f.to.monthValue}/${f.to.dayOfMonth}  ${f.name}" +
                                if (f.estimated) "（推定）" else "",
                            color = TextDim, fontSize = 11.sp, maxLines = 1
                        )
                        if (f.legal.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "法定 " + f.legal.joinToString("、") { "${it.monthValue}/${it.dayOfMonth}" },
                                color = Red.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private val ROW_H = CELL_PAD_V * 2 + CELL_H + 2.dp + UNDER_H + 4.dp

/** 月历表头（一二三四五六日）那一行的高度：12sp 字行高 + 7dp 下留白 */
private val MONTH_HEAD_H = 25.dp

/** 卡片底部那条图例（白/中/夜/休）的高度 */
private val MONTH_LEGEND_H = 16.dp

/**
 * 月历卡（玻璃卡内：上下 12dp 内边距 + 表头 + 固定 6 行网格 + 图例）的固定高度。
 * 一格 52dp（39 的色块 + 上下留白 + 节日红线），六行 330dp，比「日期 + 色块」两段式少一半。
 *
 * 首页第 3 行按它定高：翻月时卡片不跳、第 4/5 行也不会被挤上去。
 * 节假日列表已经挪到第 4 行（原本在卡里，条目多少会让卡高天天变）。
 */
val MONTH_CARD_H: Dp = 12.dp + MONTH_HEAD_H + (ROW_H + 3.dp) * MONTH_ROWS + 8.dp + MONTH_LEGEND_H + 12.dp

/** 自绘用的常量：样式和「1」~「31」都不在 draw 里现场 new，省掉每帧 40+ 次分配 */
// 日期现在写在色块里，字号跟着降一档：一格 39dp 要塞「日期 + 班次名」两行
private val ST_DATE = TextStyle(fontSize = 13.sp)
private val ST_DATE_BOLD = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
private val ST_LABEL_12 = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
private val ST_LABEL_10 = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
private val ST_LABEL_9 = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
private val ST_BADGE = TextStyle(fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
private val FACTOR2 = Color(0xFFF3C544)
private val FACTOR2_INK = Color(0xFF4A3608)
private val FACTOR3 = Color(0xFFD97614)
private val ST_OT = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
/** 色块里的加班小时数：块宽只有 45dp，得比外面小一号 */
private val ST_OT_SMALL = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Medium)
private val DAY_TXT = Array(32) { if (it == 0) "" else it.toString() }

/**
 * 自绘月历：整张网格一个 Canvas。
 *
 * 组合版一页是 42 个格子、约 300 个节点、100 段文字，冷启动第一次铺三页的时候
 * 全都要过一遍 measure + 文字排版。这里把 42 格压成一次 draw：
 *  - 文字用 TextMeasurer 排，内部有 LRU 缓存，1~31 这些日期数字跨月直接命中；
 *  - 点击不再靠 42 个 clickable，而是一层 pointerInput 按格子算坐标（格子是自己画的，边界就是精确的）；
 *  - 圆角色块、节日双红线、今天下划线全是 drawRoundRect / drawLine。
 */
@Composable
private fun CanvasGrid(
    ym: YearMonth,
    meta: MonthMeta,
    records: Map<LocalDate, DayRecord>,
    leaves: List<LeaveRule>,
    showOt: Boolean,
    manualOnly: Boolean,
    enabled: Boolean,
    onPick: (LocalDate) -> Unit,
    bare: Boolean = false,
    dimWeekend: List<Int> = listOf(5, 6)
) {
    val today = LocalDate.now()
    val p = LocalPalette.current
    val red = Red
    val measurer = rememberTextMeasurer(cacheSize = 512)
    val leading = monthLead(ym)
    val days = ym.lengthOfMonth()
    // 这条是「固定 6 行」真正生效的地方：高度、命中区、循环边界全看它。
    // 之前只改了外层常量，这里还按实际周数算，所以月历高度仍然是 4—6 行在跳
    val rows = MONTH_ROWS
    val rowGap = 3.dp
    val totalH = (ROW_H + rowGap) * rows

    val ink = p.text
    val dimInk = p.text.copy(alpha = 0.42f)
    val holidayInk = red
    val todayInk = p.blue
    val weekendInk = p.blue
    val workInk = TextMain
    val restInk = TextDim
    val emptyFill = p.fill.copy(alpha = if (p.dark) 0.45f else 0.7f)
    val amber = Amber

    // 今天改成「整格呼吸」：外面套一层，叠一块跟着心跳明暗的描边，
    // 不再在日期底下画小横杠（那个太细，一眼扫不到）。呼吸只改图层的 alpha，
    // 不会让这 42 格每帧重绘。
    Box(Modifier.fillMaxWidth().height(totalH)) {
    Canvas(
        modifier = Modifier
            .matchParentSize()
            // 一格一个命中区，直接按坐标反算行列；格子是这里画的，边界不会错
            .pointerInput(ym, days, leading, rows, enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { off ->
                    val cw = size.width / 7f
                    val rh = (ROW_H + rowGap).toPx()
                    val c = (off.x / cw).toInt().coerceIn(0, 6)
                    val r = (off.y / rh).toInt().coerceIn(0, rows - 1)
                    val d = r * 7 + c - leading + 1
                    if (d in 1..days) onPick(ym.atDay(d))
                }
            }
    ) {
        val cw = size.width / 7f
        val rh = (ROW_H + rowGap).toPx()
        val padV = CELL_PAD_V.toPx()
        val padH = CELL_PAD_H.toPx()
        val cellH = CELL_H.toPx()
        val ink = p.text
        val edge = 4.dp.toPx()      // 块内文字离左右边的距离
        val rowPad = 2.5.dp.toPx()

        for (r in 0 until rows) {
            for (c in 0..6) {
                val d = r * 7 + c - leading + 1
                if (d !in 1..days) continue
                val date = ym.atDay(d)
                val rec = records[date]
                val type = meta.type[d] ?: DayType.WORK
                val inFest = meta.inFest[d]
                val shift = rec?.shift

                val left = c * cw
                val top = r * rh
                // 节日段要连成一片：段内格子不留左右缝，段首段尾才收圆角
                val inset = if (inFest) 0f else padH
                val blockLeft = left + inset
                val blockRight = left + cw - inset
                val blockTop = top + padV
                val isHoliday = type == DayType.HOLIDAY

                val leaveCode = rec?.leave.orEmpty()
                val leaveRule = if (leaveCode.isEmpty()) null else leaves.firstOrNull { it.code == leaveCode }
                val label = when {
                    leaveRule != null -> leaveRule.name
                    meta.festName[d] != null -> meta.festName[d]
                    shift != null -> shift.cn
                    else -> null
                }
                // 只有真排了班 / 记了假才有底色；别的日子不铺淡块，日期自己占满这一格
                val hasBlock = !bare && (shift != null || leaveRule != null)

                val dayColor = when {
                    today == date -> todayInk
                    isHoliday -> holidayInk
                    // 按模式判断「哪天算周末」：单休/大小周里周六是上班日，不能跟着变蓝
                    (date.dayOfWeek.value - 1) in dimWeekend -> weekendInk
                    type == DayType.WORK -> workInk
                    else -> restInk
                }

                if (hasBlock) {
                    val blockColor = when {
                        leaveRule != null && leaveRule.paid -> LEAVE_PAID
                        leaveRule != null -> LEAVE_UNPAID
                        shift != null -> shiftColor(shift)
                        else -> emptyFill
                    }
                    val radL = if (inFest && meta.segStart[r][c]) 8.dp.toPx() else if (inFest) 0f else 9.dp.toPx()
                    val radR = if (inFest && meta.segEnd[r][c]) 8.dp.toPx() else if (inFest) 0f else 9.dp.toPx()
                    if (radL == radR) {
                        drawRoundRect(
                            color = blockColor,
                            topLeft = Offset(blockLeft, blockTop),
                            size = Size(blockRight - blockLeft, cellH),
                            cornerRadius = CornerRadius(radL, radL)
                        )
                    } else {
                        drawPath(
                            path = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        Rect(blockLeft, blockTop, blockRight, blockTop + cellH),
                                        topLeft = CornerRadius(radL, radL),
                                        topRight = CornerRadius(radR, radR),
                                        bottomRight = CornerRadius(radR, radR),
                                        bottomLeft = CornerRadius(radL, radL)
                                    )
                                )
                            },
                            color = blockColor
                        )
                    }
                }

                // 块内文字颜色：有底就走 blockText（白或深），没底就用日期色
                val blockInk = when {
                    !hasBlock -> null
                    leaveRule != null && leaveRule.paid -> blockText(LEAVE_PAID)
                    leaveRule != null -> blockText(LEAVE_UNPAID)
                    shift != null -> blockText(shiftColor(shift))
                    else -> ink
                }
                val dateInk = blockInk ?: dayColor

                // 日期：有底色时写进块内左上角，没底色就垂直居中占满这一格
                val dt = measurer.measure(
                    text = DAY_TXT[d],
                    style = if (today == date || isHoliday) ST_DATE_BOLD else ST_DATE,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
                val dateY = if (hasBlock && label != null) blockTop + rowPad
                else blockTop + (cellH - dt.size.height) / 2f
                drawText(
                    textLayoutResult = dt,
                    color = dateInk,
                    topLeft = Offset(blockLeft + edge, dateY)
                )

                // 加班小时数：下到第二行右端。原来它在日期那一行的右端，
                // 正好跟新的倍数徽章抢同一块地方，只能让一个走。
                val ot = rec?.ot ?: 0.0
                val otLayout = if (!bare && showOt && ot > 0)
                    measurer.measure(text = trim1(ot), style = ST_OT_SMALL, maxLines = 1, overflow = TextOverflow.Clip)
                else null
                if (otLayout != null) {
                    drawText(
                        textLayoutResult = otLayout,
                        color = if (hasBlock) dateInk.copy(alpha = 0.9f) else amber,
                        topLeft = Offset(
                            blockRight - otLayout.size.width - 3.dp.toPx(),
                            blockTop + cellH - otLayout.size.height - rowPad - 0.5.dp.toPx()
                        )
                    )
                }

                // 第二行：班次名 / 假期名 / 节日名。改成左对齐，跟日期站成一条竖线，
                // 右边腾出来的宽度留给加班小字，两个字就不会挨在一起。
                if (label != null) {
                    val reserved = otLayout?.let { it.size.width + 4.dp.toPx() } ?: 0f
                    val avail = (blockRight - blockLeft) - edge - 2.dp.toPx() - reserved
                    var style = when {
                        shift != null && leaveRule == null && meta.festName[d] == null -> ST_LABEL_12
                        label.length >= 3 -> ST_LABEL_9
                        else -> ST_LABEL_10
                    }
                    var tl = measurer.measure(text = label, style = style, maxLines = 1, overflow = TextOverflow.Clip)
                    if (tl.size.width > avail && style != ST_LABEL_9) {
                        style = ST_LABEL_9
                        tl = measurer.measure(text = label, style = style, maxLines = 1, overflow = TextOverflow.Clip)
                    }
                    val color = when {
                        blockInk != null -> blockInk
                        meta.festName[d] != null -> holidayInk
                        else -> dimInk
                    }
                    drawText(
                        textLayoutResult = tl,
                        color = color,
                        topLeft = Offset(blockLeft + edge, blockTop + cellH - tl.size.height - rowPad)
                    )
                }

                // 2 倍 / 3 倍：色块右上角一枚小圆徽章。
                // 以前是把「2」直接贴在班次名右边，字挨着字看着堵；现在挪进右上角这块空地里，
                // 位置固定、颜色跳出来，几个月里哪几天翻倍一眼就能扫到。3 倍用深金+白字，2 倍用亮金+深字。
                val factor = when {
                    leaveRule != null -> null
                    isHoliday -> "3"
                    type == DayType.REST -> "2"
                    else -> null
                }
                if (factor != null) {
                    val ft = measurer.measure(text = factor, style = ST_BADGE, maxLines = 1, overflow = TextOverflow.Clip)
                    val bh = if (factor == "3") 11.dp.toPx() else 10.dp.toPx()
                    val bx = blockRight - bh - 2.dp.toPx()
                    val by = blockTop + 2.dp.toPx()
                    // 一圈白边：中班是黄块，金徽章直接压上去会糊成一片
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.92f),
                        topLeft = Offset(bx - 1.dp.toPx(), by - 1.dp.toPx()),
                        size = Size(bh + 2.dp.toPx(), bh + 2.dp.toPx()),
                        cornerRadius = CornerRadius(bh, bh)
                    )
                    drawRoundRect(
                        color = if (factor == "3") FACTOR3 else FACTOR2,
                        topLeft = Offset(bx, by),
                        size = Size(bh, bh),
                        cornerRadius = CornerRadius(bh / 2f, bh / 2f)
                    )
                    drawText(
                        textLayoutResult = ft,
                        color = if (factor == "3") Color.White else FACTOR2_INK,
                        topLeft = Offset(bx + (bh - ft.size.width) / 2f, by + (bh - ft.size.height) / 2f)
                    )
                }

                // 节日段下面那条双红线
                if (inFest) {
                    val y = blockTop + cellH + 1.5.dp.toPx()
                    val h = 1.dp.toPx()
                    val rad = CornerRadius(h / 2f, h / 2f)
                    drawRoundRect(
                        color = red,
                        topLeft = Offset(blockLeft, y),
                        size = Size(blockRight - blockLeft, h),
                        cornerRadius = rad
                    )
                    drawRoundRect(
                        color = red.copy(alpha = 0.72f),
                        topLeft = Offset(blockLeft, y + 2.dp.toPx()),
                        size = Size(blockRight - blockLeft, h),
                        cornerRadius = rad
                    )
                }
            }
        }
    }
        TodayGlass(ym, today, leading, rows, CELL_H, rowGap, enabled)
    }
}


fun trim1(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else String.format("%.1f", v)


/** 两位、去尾零：21.75 → "21.75"，21.0 → "21" */
fun trim2(v: Double): String = trim1(v).let { if (it.contains(".")) it else it }

// ---------------- 年视图（双指捏合切换） ----------------

/**
 * 月→年过渡的显影进度（0=还没显，1=全显）。
 * 每一格按自己的位置错开淡入，所以只能给「读取器」而不是值：
 * 在 graphicsLayer 里读它，动画每帧只重建图层，不会把整面年历重组一遍。
 */
val LocalYearReveal: androidx.compose.runtime.ProvidableCompositionLocal<
    androidx.compose.runtime.State<Float>> =
    androidx.compose.runtime.compositionLocalOf { androidx.compose.runtime.mutableStateOf(1f) }

/**
 * 一年一张：3 列 × 4 行的小月历，只放日期数字。
 * 不画班次色块、不写加班时长——缩到这么小全是碎块就看不清了，
 * 选好月份回到月历再看细节。
 */
@Composable
fun YearGrid(
    year: Int,
    current: YearMonth,
    onPick: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    row: Int? = null,
    measurer: TextMeasurer? = null,
    today: LocalDate? = null,
    enabled: Boolean = true,
    modeId: String = "cycle3",
    // 一行小历的真实高度：一镜到底要按月历卡精确缩到这一格，不能靠 dp 估
    onRowH: ((Int) -> Unit)? = null
) {
    // 量字器整个年视图共用一个：1—31 号 × 三种样式，全局就 90 来个组合，
    // 滑到新年份时全部命中缓存，不用再一遍遍 measure（之前滚到新一年会顿一下就是这里）
    val m = measurer ?: rememberTextMeasurer(cacheSize = 320)
    val t = today ?: remember { LocalDate.now() }
    val rows = if (row == null) 0 until 4 else row..row
    Column(modifier.fillMaxWidth()) {
        for (r in rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .onSizeChanged { onRowH?.invoke(it.height) },
                verticalAlignment = Alignment.Top
            ) {
                for (c in 0 until 3) {
                    val mm = r * 3 + c + 1
                    MiniMonth(
                        year = year, month = mm,
                        isCurrent = year == current.year && mm == current.monthValue,
                        onClick = { onPick(YearMonth.of(year, mm)) },
                        modifier = Modifier.weight(1f),
                        measurer = m,
                        today = t,
                        enabled = enabled,
                        dimWeekend = dimWeekendOf(modeId),
                        staggerIdx = r * 3 + c
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniMonth(
    year: Int,
    month: Int,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    measurer: TextMeasurer = rememberTextMeasurer(cacheSize = 320),
    today: LocalDate = LocalDate.now(),
    enabled: Boolean = true,
    // 和月历共用一条「周末灰」规则：单休/大小周只把周日画成蓝色
    dimWeekend: List<Int> = listOf(5, 6),
    // 它在年历墙上的格位（0..11）：月→年过渡时按这个顺序错开浮出来
    staggerIdx: Int = -1
) {
    val p = LocalPalette.current
    val first = remember(year, month) { LocalDate.of(year, month, 1) }
    val ym0 = remember(year, month) { YearMonth.of(year, month) }
    val lead = monthLead(ym0)                     // 周一开头，和月历同一个函数
    val len = first.lengthOfMonth()
    // 和月历同样固定 6 行：多的行里没有日期，循环里直接跳过
    val weeks = MONTH_ROWS

    // 一个月的日期全部画在一张画布上：节点从一百多个降到几个，年视图滚起来才不卡。
    // 更关键的是「量字」只做一次：以前每次重绘都 measure 一百多次，滚动时就是它拖慢的。
    val headColor = p.dim.copy(alpha = 0.72f)
    val headWeekColor = p.blue.copy(alpha = 0.55f)
    val dayColor = p.text.copy(alpha = 0.88f)
    val weekendColor = p.blue.copy(alpha = 0.92f)
    val todayColor = p.blue
    val dayStyle = remember(dayColor) { TextStyle(fontSize = 9.5.sp, color = dayColor) }
    val weekStyle = remember(weekendColor) { TextStyle(fontSize = 9.5.sp, color = weekendColor) }
    val todayStyle = remember(todayColor) {
        TextStyle(fontSize = 9.5.sp, color = todayColor, fontWeight = FontWeight.SemiBold)
    }
    val headStyle = remember(headColor) { TextStyle(fontSize = 8.sp, color = headColor) }
    val headWeekStyle = remember(headWeekColor) { TextStyle(fontSize = 8.sp, color = headWeekColor) }
    val heads = remember { listOf("一", "二", "三", "四", "五", "六", "日") }

    // 固定按 6 行占高（最多就是 6 周），这样每月每块一样高：
    // LazyColumn 不用边滚边量高度，滚起来才顺，也不会因为 2 月矮一点就抖一下
    val rowH = 15.dp
    val headH = 12.dp
    val rowsFixed = MONTH_ROWS
    var canvasW by remember { mutableStateOf(0) }
    val headPx = with(LocalDensity.current) { headH.toPx() }
    val rowPx = with(LocalDensity.current) { rowH.toPx() }

    // 排版缓存：只在宽度 / 月份 / 配色变化时重算，滚动和重绘时一次 measure 都不用
    data class Glyph(val lay: androidx.compose.ui.text.TextLayoutResult, val x: Float, val y: Float)
    val glyphs = remember(canvasW, year, month, weeks, dayColor, weekendColor, todayColor, headColor, headPx, rowPx, dimWeekend) {
        val out = ArrayList<Glyph>(140)
        val colW = if (canvasW > 0) canvasW / 7f else 0f
        if (colW > 0f) {
            heads.forEachIndexed { i, w ->
                val lay = measurer.measure(w, if (i in dimWeekend) headWeekStyle else headStyle)
                out.add(Glyph(lay, i * colW + (colW - lay.size.width) / 2f, (headPx - lay.size.height) / 2f))
            }
            for (w in 0 until weeks) {
                for (d in 0 until 7) {
                    val day = w * 7 + d - lead + 1
                    if (day !in 1..len) continue
                    val isToday = year == today.year && month == today.monthValue && day == today.dayOfMonth
                    val style = when {
                        isToday -> todayStyle
                        d in dimWeekend -> weekStyle
                        else -> dayStyle
                    }
                    val lay = measurer.measure(day.toString(), style)
                    out.add(
                        Glyph(
                            lay,
                            d * colW + (colW - lay.size.width) / 2f,
                            headPx + w * rowPx + (rowPx - lay.size.height) / 2f
                        )
                    )
                }
            }
        }
        out
    }
    val revealState = LocalYearReveal.current
    Column(
        modifier = modifier
            // 只在图层里读进度：每帧重建的是图层，不是这 12 块 Canvas
            .graphicsLayer {
                if (staggerIdx >= 0) {
                    val pv = revealState.value
                    if (pv < 1f) {
                        alpha = ((pv - 0.05f - staggerIdx * 0.022f) / 0.42f).coerceIn(0f, 1f)
                    }
                }
            }
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        Text(
            "${month}月",
            color = if (isCurrent) Blue else TextMain,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
        )
        // 年视图里今天不再画一条小横杠：改成数字底下垫一块呼吸的蓝底，
        // 缩到年历大小也一眼能认出「今天在这」
        Box(Modifier.fillMaxWidth().height(headH + rowH * rowsFixed)) {
            Canvas(
                Modifier
                    .matchParentSize()
                    .onSizeChanged { if (it.width != canvasW) canvasW = it.width }
            ) {
                glyphs.forEach { drawText(it.lay, topLeft = Offset(it.x, it.y)) }
            }
            MiniTodayPulse(year, month, today, lead, headH, rowH, rowsFixed)
        }
    }
}

/**
 * 日历手势：两根手指合拢 = 缩到年视图，张开 = 回到月历。
 * 只在 Final 阶段旁观，不消费事件，所以不会跟 LazyColumn 的滚动、也不跟分页器抢手指。
 * 装在 Crossfade 外层，切换视图时手势协程不会被重建——之前「捏合回月历没反应」就是协程被重建吞了事件。
 */
fun Modifier.calendarGestures(
    onShrink: (() -> Unit)? = null,
    onSpread: (() -> Unit)? = null,
    onVerticalSwipe: ((Int) -> Unit)? = null,
    // 捏合过程中实时上报两指距离比（1f = 没动，越小＝捏得越紧），松手时回报 -1f。
    // 「一镜到底」靠这个让画面跟着手指走，而不是等过阈值才突然切。
    onPinch: ((Float) -> Unit)? = null
): Modifier = composed {
    val shrink by rememberUpdatedState(onShrink)
    val spread by rememberUpdatedState(onSpread)
    val swipe by rememberUpdatedState(onVerticalSwipe)
    val pinch by rememberUpdatedState(onPinch)
    Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            var armed = false
            var base = 0f
            var startD = 0f
            var acc = 0f
            var fired = false
            var dy = 0f
            while (true) {
                val ev = awaitPointerEvent(PointerEventPass.Final)
                val pressed = ev.changes.filter { it.pressed }
                if (pressed.size >= 2) {
                    val d = (pressed[0].position - pressed[1].position).getDistance()
                    if (!armed) {
                        armed = true; base = d; startD = d; acc = 0f; fired = false
                    } else {
                        acc += d - base; base = d
                    }
                    dy = 0f
                    // 实时比率：给一镜到底用，捏到 0.7 左右就算基本到位
                    if (startD > 1f) pinch?.invoke((d / startD).coerceIn(0.2f, 2.5f))
                    if (!fired && acc <= -58f) {
                        fired = true; shrink?.invoke()
                    } else if (!fired && acc >= 58f) {
                        fired = true; spread?.invoke()
                    }
                } else {
                    armed = false
                    if (pressed.size == 1 && !fired) {
                        dy += pressed[0].position.y - pressed[0].previousPosition.y
                    }
                    if (pressed.isEmpty()) {
                        if (!fired && swipe != null && abs(dy) > 70f) {
                            swipe?.invoke(if (dy < 0f) 1 else -1)
                        }
                        if (startD > 0f) pinch?.invoke(-1f)
                        startD = 0f
                        dy = 0f; fired = false
                    }
                }
            }
        }
    }
}

/**
 * 月历里今天的「呼吸」：整格一圈蓝描边 + 一层很淡的蓝底，明暗缓慢来回（1.7s 一个来回）。
 * 只挂一层 matchParentSize 的图层，靠 graphicsLayer 的 alpha 驱动——重绘的只有这一层，
 * 42 格网格不会跟着每帧重排。
 */
@Composable
private fun BoxScope.TodayGlass(
    ym: YearMonth,
    today: LocalDate,
    leading: Int,
    rows: Int,
    cellH: Dp,
    rowGap: Dp,
    enabled: Boolean
) {
    if (today.year != ym.year || today.monthValue != ym.monthValue) return
    val idx = leading + today.dayOfMonth - 1
    val row = idx / 7
    if (row < 0 || row >= rows) return
    val col = idx % 7
    val p = LocalPalette.current
    val trans = rememberInfiniteTransition(label = "todayPulse")
    val a by trans.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "todayPulseA"
    )
    val blue = p.blue
    val tintA = if (p.dark) 0.16f else 0.10f
    val lineA = if (p.dark) 0.80f else 0.90f
    Box(
        Modifier
            .matchParentSize()
            .graphicsLayer { alpha = a }
            .drawBehind {
                val cw = size.width / 7f
                val rh = (ROW_H + rowGap).toPx()
                val padV = CELL_PAD_V.toPx()
                val padH = CELL_PAD_H.toPx()
                val h = cellH.toPx()
                val left = col * cw + padH
                val top = row * rh + padV
                val w = cw - padH * 2f
                if (w <= 2f || h <= 2f) return@drawBehind
                val r9 = 9.dp.toPx()
                drawRoundRect(
                    color = blue.copy(alpha = tintA),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r9, r9)
                )
                // 先一道白边把「今天」和底色块隔开（白班是蓝块、中班是黄块，直接压蓝边会糊在一起），
                // 再一道蓝边压在白边上，明暗一呼一吸
                val white = 2.8.dp.toPx()
                drawRoundRect(
                    color = Color.White.copy(alpha = if (p.dark) 0.55f else 0.88f),
                    topLeft = Offset(left + white / 2f, top + white / 2f),
                    size = Size(w - white, h - white),
                    cornerRadius = CornerRadius((r9 - white / 2f).coerceAtLeast(0f), (r9 - white / 2f).coerceAtLeast(0f)),
                    style = Stroke(width = white)
                )
                val stroke = 1.7.dp.toPx()
                drawRoundRect(
                    color = blue.copy(alpha = lineA),
                    topLeft = Offset(left + stroke / 2f, top + stroke / 2f),
                    size = Size(w - stroke, h - stroke),
                    cornerRadius = CornerRadius((r9 - stroke / 2f).coerceAtLeast(0f), (r9 - stroke / 2f).coerceAtLeast(0f)),
                    style = Stroke(width = stroke)
                )
            }
    )
}

/** 年视图小历里今天的呼吸：数字底下那块蓝底。同一时刻只有今天所在的那一个月会跑动画 */
@Composable
private fun BoxScope.MiniTodayPulse(
    year: Int,
    month: Int,
    today: LocalDate,
    leading: Int,
    headH: Dp,
    rowH: Dp,
    rows: Int
) {
    if (today.year != year || today.monthValue != month) return
    val idx = leading + today.dayOfMonth - 1
    val row = idx / 7
    if (row < 0 || row >= rows) return
    val col = idx % 7
    val p = LocalPalette.current
    val trans = rememberInfiniteTransition(label = "miniToday")
    val a by trans.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "miniTodayA"
    )
    val blue = p.blue
    Box(
        Modifier
            .matchParentSize()
            .graphicsLayer { alpha = a }
            .drawBehind {
                val colW = size.width / 7f
                val hp = headH.toPx()
                val rp = rowH.toPx()
                val insetX = 0.8.dp.toPx()
                val left = col * colW + insetX
                val top = hp + row * rp + 0.6.dp.toPx()
                val w = colW - insetX * 2f
                val h = rp - 1.2.dp.toPx()
                if (w <= 2f || h <= 2f) return@drawBehind
                val r4 = 3.5.dp.toPx()
                drawRoundRect(
                    color = blue.copy(alpha = if (p.dark) 0.26f else 0.16f),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r4, r4)
                )
                val stroke = 1.dp.toPx()
                drawRoundRect(
                    color = blue.copy(alpha = if (p.dark) 0.60f else 0.70f),
                    topLeft = Offset(left + stroke / 2f, top + stroke / 2f),
                    size = Size(w - stroke, h - stroke),
                    cornerRadius = CornerRadius((r4 - stroke / 2f).coerceAtLeast(0f), (r4 - stroke / 2f).coerceAtLeast(0f)),
                    style = Stroke(width = stroke)
                )
            }
    )
}
