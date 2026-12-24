package com.shuaiqi.shiftpay.ui

import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer

/* ---------------- 年度统计：数据 ---------------- */

/** 一年的某一个月：钱 + 出勤，全部取自真实工时与累计预扣。 */
data class YMStat(
    val month: Int,
    val active: Boolean,
    val gross: Double,      // 税前应发
    val tax: Double,        // 个税
    val deduct: Double,     // 社保公积金
    val net: Double,        // 税后到手
    val hours: Double,      // 出勤小时
    val days: Int,          // 出勤天数
    val rest: Int,          // 休息日
    val holiday: Int,       // 法定节假日
    val fixed: Double,
    val ot: Double,
    val mid: Double,
    val night: Double,
    val hot: Double,
    val subsidy: Double
)

/** 全年汇总。平均只按有数据的月份除，没录入的月份不拉低平均。 */
data class YearStat(
    val year: Int,
    val months: List<YMStat>,
    val gross: Double,
    val tax: Double,
    val deduct: Double,
    val net: Double,
    val hours: Double,
    val days: Int,
    val rest: Int,
    val holiday: Int,
    val fixed: Double,
    val ot: Double,
    val mid: Double,
    val night: Double,
    val hot: Double,
    val subsidy: Double,
    val monthsWithData: Int
) {
    val avgNet: Double get() = if (monthsWithData == 0) 0.0 else net / monthsWithData
    val avgHours: Double get() = if (monthsWithData == 0) 0.0 else hours / monthsWithData
    val avgDays: Double get() = if (monthsWithData == 0) 0.0 else days.toDouble() / monthsWithData
    val hourlyReal: Double get() = if (hours <= 0.0) 0.0 else net / hours
}

internal suspend fun loadYearStat(
    store: Store,
    settings: Settings,
    person: String,
    year: Int
): YearStat = withContext(Dispatchers.IO) {
    val out = ArrayList<YMStat>(12)
    // 累计预扣必须从 1 月顺着往后累，不能单月单独算
    val prior = ArrayList<Double>(12)
    var rest = 0
    var holiday = 0
    for (m in 1..12) {
        val ym = YearMonth.of(year, m)
        var d = 1
        val last = ym.lengthOfMonth()
        while (d <= last) {
            when (Calendar.typeOf(LocalDate.of(year, m, d), settings.modeId)) {
                DayType.REST -> rest++
                DayType.HOLIDAY -> holiday++
                else -> Unit
            }
            d++
        }
        val active = store.isActiveOf(year, m, person)
        if (!active) {
            out.add(YMStat(m, false, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0))
            prior.add(settings.fixed)
        } else {
            val s = Engine.compute(
                ym,
                store.loadMonthOf(year, m, person),
                settings,
                prior,
                store.taxOf(year, m, person)
            )
            out.add(
                YMStat(
                    month = m,
                    active = true,
                    gross = s.shouldPay,
                    tax = s.tax,
                    deduct = s.deduct,
                    net = s.realPay,
                    hours = s.attendHours,
                    days = s.workDays,
                    rest = 0,
                    holiday = 0,
                    fixed = s.fixed,
                    ot = s.otPay,
                    mid = s.midPay,
                    night = s.nightPay,
                    hot = s.hotPay,
                    subsidy = s.subsidy
                )
            )
            prior.add(s.shouldPay)
        }
    }
    val done = out.filter { it.active }
    YearStat(
        year = year,
        months = out,
        gross = done.sumOf { it.gross },
        tax = done.sumOf { it.tax },
        deduct = done.sumOf { it.deduct },
        net = done.sumOf { it.net },
        hours = done.sumOf { it.hours },
        days = done.sumOf { it.days },
        rest = rest,
        holiday = holiday,
        fixed = done.sumOf { it.fixed },
        ot = done.sumOf { it.ot },
        mid = done.sumOf { it.mid },
        night = done.sumOf { it.night },
        hot = done.sumOf { it.hot },
        subsidy = done.sumOf { it.subsidy },
        monthsWithData = done.size
    )
}

/* ---------------- 年度统计：页面 ---------------- */

@Composable
fun YearStatsPage(
    store: Store,
    settings: Settings,
    person: String,
    startYear: Int,
    onBack: () -> Unit
) {
    val years = remember { store.yearsWithData() }.ifEmpty { listOf(startYear) }
    val minYear = minOf(years.minOrNull() ?: startYear, startYear)
    val maxYear = maxOf(years.maxOrNull() ?: startYear, startYear)
    var year by remember(startYear) { mutableStateOf(startYear.coerceIn(minYear, maxYear)) }
    var stat by remember { mutableStateOf<YearStat?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var pickYear by remember { mutableStateOf(false) }

    LaunchedEffect(year, person, settings) {
        stat = null
        err = null
        // 某一年的数据坏了（比如某月的记录是半截 JSON）不该整页崩掉，
        // 出错就退到「只有钱、没有图」的最小视图，并告诉用户错在哪
        runCatching { loadYearStat(store, settings, person, year) }
            .onSuccess { stat = it }
            .onFailure { err = it.message ?: it.javaClass.simpleName }
    }

    IosPage(
        title = "年度统计",
        subtitle = if (person.isBlank()) "$year 年" else "$person · $year 年",
        onBack = onBack
    ) {
        Spacer(Modifier.height(2.dp))

        // 年份：‹ 2026 ›，点中间直接选年
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IosRoundButton(36.dp, -1, TextMain, onClick = { if (year > minYear) year-- })
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { pickYear = true }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$year", color = TextMain, style = IosType.title2)
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Outlined.ExpandMore, contentDescription = null,
                    tint = TextDim, modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            IosRoundButton(36.dp, 1, TextMain, onClick = { if (year < maxYear) year++ })
        }
        Spacer(Modifier.height(12.dp))

        val s = stat
        if (s == null) {
            Spacer(Modifier.height(60.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Blue, strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else if (err != null) {
            GlassCard {
                Text("这一年读不出来", color = TextMain, style = IosType.headline)
                Spacer(Modifier.height(6.dp))
                Text(err ?: "", color = TextDim, style = IosType.caption)
            }
        } else if (s.monthsWithData == 0) {
            GlassCard {
                Text("$year 年还没有录过工时", color = TextMain, style = IosType.headline)
                Spacer(Modifier.height(6.dp))
                Text(
                    "先到日历里导入考勤表，或者手动录一天，这里才有数可算。",
                    color = TextDim, style = IosType.footnote
                )
            }
            Spacer(Modifier.height(12.dp))
            IosSection(header = "全年作息") {
                IosRow("休息日", "${s.rest} 天")
                IosRow("法定节假日", "${s.holiday} 天", last = true)
            }
        } else {
            HeroCard(s)
            Spacer(Modifier.height(12.dp))
            KpiGrid(s)
            Spacer(Modifier.height(12.dp))
            ChartCard(
                title = "月度税前 / 税后",
                subtitle = "蓝线应发、绿线到手，空月份不画点",
                legend = listOf("税前" to Blue, "税后" to Green)
            ) {
                if (s.monthsWithData > 0) LineTrend(s.months, Blue, Green)
            }
            Spacer(Modifier.height(12.dp))
            ChartCard(
                title = "月度工时",
                subtitle = "每月实际出勤小时",
                legend = listOf("小时" to Purple)
            ) {
                if (s.monthsWithData > 0) HourBars(s.months, Purple)
            }
            Spacer(Modifier.height(12.dp))
            CompositionCard(s)
            Spacer(Modifier.height(12.dp))
            DetailTable(s)
        }
    }

    if (pickYear) {
        YearPickSheet(
            years = (minYear..maxYear).toList(),
            current = year,
            onPick = { year = it; pickYear = false },
            onDismiss = { pickYear = false }
        )
    }
}

/* ---------------- 顶部大卡 ---------------- */

@Composable
private fun HeroCard(s: YearStat) {
    GlassCard(radius = 28) {
        Text("全年到手", color = TextDim, style = IosType.caption)
        Spacer(Modifier.height(2.dp))
        Text(
            statsMoney(s.net),
            color = TextMain,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1).sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${s.monthsWithData} 个月数据 · 平均每小时 ${statsMoney(s.hourlyReal)}",
            color = TextDim, style = IosType.caption2
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            MiniStat("税前合计", statsMoney0(s.gross), Blue)
            MiniStat("扣个税", "−" + statsMoney0(s.tax), Red)
            MiniStat("社保公积金", "−" + statsMoney0(s.deduct), Red)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MiniStat(label: String, value: String, c: Color) {
    Column(Modifier.weight(1f)) {
        Text(label, color = TextDim, style = IosType.caption2, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(
            value, color = c, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, softWrap = false
        )
    }
}

@Composable
private fun KpiGrid(s: YearStat) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCell("出勤天数", "${s.days}", "天", Blue, Modifier.weight(1f))
            KpiCell("月均天数", statsNum(s.avgDays), "天/月", Blue, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCell("出勤小时", statsNum(s.hours), "h", Purple, Modifier.weight(1f))
            KpiCell("月均工时", statsNum(s.avgHours), "h/月", Purple, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCell("休息日", "${s.rest}", "天", Green, Modifier.weight(1f))
            KpiCell("法定节假日", "${s.holiday}", "天", Amber, Modifier.weight(1f))
        }
    }
}

@Composable
private fun KpiCell(label: String, value: String, unit: String, c: Color, modifier: Modifier) {
    GlassPanel(modifier = modifier, radius = 20, refraction = false, elevation = 10, fill = 0.8f) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp)) {
            Text(label, color = TextDim, style = IosType.caption2, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value, color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, softWrap = false
                )
                Spacer(Modifier.width(3.dp))
                Text(unit, color = c, style = IosType.caption2, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}

/* ---------------- 图表容器 ---------------- */

@Composable
private fun ChartCard(
    title: String,
    subtitle: String? = null,
    legend: List<Pair<String, Color>> = emptyList(),
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(radius = 24) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, style = IosType.subhead, fontWeight = FontWeight.SemiBold)
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, color = TextDim, style = IosType.caption2)
                }
            }
            legend.forEach { (name, c) ->
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(6.dp).clip(CircleShape).background(c))
                Spacer(Modifier.width(4.dp))
                Text(name, color = TextDim, style = IosType.caption2)
            }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun LineTrend(months: List<YMStat>, c1: Color, c2: Color) {
    val p = LocalPalette.current
    val gridColor = p.line.copy(alpha = 0.45f)
    val dimColor = p.dim
    val measurer = rememberTextMeasurer(cacheSize = 64)
    var w by remember { mutableStateOf(0) }
    var h by remember { mutableStateOf(0) }

    val gross = remember(months) { months.map { it.gross.safe() } }
    val net = remember(months) { months.map { it.net.safe() } }
    val maxV = remember(gross, net) {
        maxOf(gross.maxOrNull() ?: 0f, net.maxOrNull() ?: 0f).coerceAtLeast(1f)
    }
    val labelStyle = remember(dimColor) { TextStyle(fontSize = 9.sp, color = dimColor) }
    // 标签一次性排好版：滚动时只画不算，跟年视图里的小月历一个道理
    val glyphs = remember(w, h, months, c1, c2, maxV, dimColor) {
        val out = ArrayList<YearGlyph>(20)
        if (w > 0 && h > 0) {
            val left = 30f
            val right = w - 6f
            val top = 8f
            val bottom = h - 16f
            for (i in 0..3) {
                val v = maxV * (1f - i / 3f)
                val txt = shortMoney(v.toDouble())
                val lay = measurer.measure(txt, labelStyle)
                out.add(YearGlyph(lay, left - lay.size.width - 5f, top + (bottom - top) * i / 3f - lay.size.height / 2f))
            }
            for (i in 0 until 12) {
                val lay = measurer.measure("${i + 1}", labelStyle)
                val cxp = left + (right - left) * (i / 11f)
                out.add(YearGlyph(lay, cxp - lay.size.width / 2f, bottom + 4f))
            }
        }
        out
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .onSizeChanged { if (it.width != w) w = it.width; if (it.height != h) h = it.height }
    ) {
        val left = 30f
        val right = size.width - 6f
        val top = 8f
        val bottom = size.height - 16f
        val plotW = right - left
        val plotH = bottom - top
        fun xAt(i: Int) = left + plotW * (i / 11f)
        fun yAt(v: Float) = bottom - plotH * (v / maxV).coerceIn(0f, 1f)

        // 极淡横网格
        for (i in 0..3) {
            val y = top + plotH * i / 3f
            drawLine(gridColor, Offset(left, y), Offset(right, y), 0.8f)
        }

        // 双折线：无数据的月份断开，不硬连
        fun polyline(vals: List<Float>, color: Color, fill: Boolean) {
            var i = 0
            while (i < vals.size) {
                if (!months[i].active) { i++; continue }
                val pts = ArrayList<Offset>(12)
                while (i < vals.size && months[i].active) {
                    pts.add(Offset(xAt(i), yAt(vals[i]))); i++
                }
                if (pts.size == 1) {
                    pts.add(Offset(pts[0].x + 0.5f, pts[0].y))
                }
                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    for (k in 1 until pts.size) lineTo(pts[k].x, pts[k].y)
                }
                if (fill) {
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(pts.last().x, bottom)
                        lineTo(pts.first().x, bottom)
                        close()
                    }
                    drawPath(
                        fillPath,
                        brush = Brush.verticalGradient(
                            0f to color.copy(alpha = 0.22f),
                            1f to color.copy(alpha = 0.02f),
                            startY = top, endY = bottom
                        )
                    )
                }
                drawPath(path, color, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                pts.forEach { drawCircle(color, radius = 2.2.dp.toPx(), center = it) }
            }
        }
        polyline(gross, c1, fill = true)
        polyline(net, c2, fill = false)

        glyphs.forEach { drawText(it.lay, topLeft = Offset(it.x, it.y)) }
    }
}

@Composable
private fun HourBars(months: List<YMStat>, c: Color) {
    val p = LocalPalette.current
    val gridColor = p.line.copy(alpha = 0.45f)
    val dimColor = p.dim
    val measurer = rememberTextMeasurer(cacheSize = 64)
    var w by remember { mutableStateOf(0) }
    var h by remember { mutableStateOf(0) }
    val hours = remember(months) { months.map { it.hours.safe() } }
    val maxV = remember(hours) { (hours.maxOrNull() ?: 0f).coerceAtLeast(1f) }
    val labelStyle = remember(dimColor) { TextStyle(fontSize = 9.sp, color = dimColor) }
    val glyphs = remember(w, h, months, c, maxV, dimColor) {
        val out = ArrayList<YearGlyph>(20)
        if (w > 0 && h > 0) {
            val left = 30f
            val right = w - 6f
            val top = 8f
            val bottom = h - 16f
            for (i in 0..3) {
                val v = (maxV * (1f - i / 3f)).toDouble()
                val lay = measurer.measure("${Math.round(v)}", labelStyle)
                out.add(YearGlyph(lay, left - lay.size.width - 5f, top + (bottom - top) * i / 3f - lay.size.height / 2f))
            }
            for (i in 0 until 12) {
                val lay = measurer.measure("${i + 1}", labelStyle)
                val cxp = left + (right - left) * (i / 11f)
                out.add(YearGlyph(lay, cxp - lay.size.width / 2f, bottom + 4f))
            }
        }
        out
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .onSizeChanged { if (it.width != w) w = it.width; if (it.height != h) h = it.height }
    ) {
        val left = 30f
        val right = size.width - 6f
        val top = 8f
        val bottom = size.height - 16f
        val plotW = right - left
        val plotH = bottom - top
        for (i in 0..3) {
            val y = top + plotH * i / 3f
            drawLine(gridColor, Offset(left, y), Offset(right, y), 0.8f)
        }
        val step = plotW / 12f
        val barW = step * 0.52f
        months.forEachIndexed { i, m ->
            if (!m.active) return@forEachIndexed
            val v = hours[i]
            val cx = left + step * (i + 0.5f)
            val bh = plotH * (v / maxV).coerceIn(0f, 1f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0f to c.copy(alpha = 0.95f),
                    1f to c.copy(alpha = 0.45f),
                    startY = bottom - bh, endY = bottom
                ),
                topLeft = Offset(cx - barW / 2f, bottom - bh),
                size = Size(barW, bh.coerceAtLeast(1f)),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
        glyphs.forEach { drawText(it.lay, topLeft = Offset(it.x, it.y)) }
    }
}

private data class YearGlyph(val lay: TextLayoutResult, val x: Float, val y: Float)

/** 钱在轴上的短写：1.2万 / 3.5k。 */
private fun shortMoney(v: Double): String = when {
    v >= 10000.0 -> String.format("%.0f万", v / 10000.0)
    v >= 1000.0 -> String.format("%.1fk", v / 1000.0)
    else -> Math.round(v).toString()
}

@Composable
private fun ChartEmpty() {
    Box(
        modifier = Modifier.fillMaxWidth().height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("这个月没有工时，画不出线", color = TextDim, style = IosType.caption)
    }
}

/** 非有限值（NaN / Infinity）会让纵轴范围失效，先兜成 0。 */
private fun Double.safe(): Float = if (isFinite()) toFloat() else 0f

/* ---------------- 收入构成 ---------------- */

@Composable
private fun CompositionCard(s: YearStat) {
    val parts = listOf(
        Triple("固定工资", s.fixed, Blue),
        Triple("加班费", s.ot, Purple),
        Triple("中班补贴", s.mid, Blue),
        Triple("夜班补贴", s.night, Green),
        Triple("高温补贴", s.hot, Amber),
        Triple("其他补贴", s.subsidy, TextDim)
    ).filter { it.second > 0.0 }

    GlassCard(radius = 24) {
        Text("收入构成", color = TextMain, style = IosType.subhead, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RatioDonut(
                parts = parts.map { it.second },
                colors = parts.map { it.third },
                center = statsMoney0(s.gross)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                parts.forEach { (name, v, c) ->
                    val pct = if (s.gross <= 0.0) 0.0 else v / s.gross * 100
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(c))
                        Spacer(Modifier.width(6.dp))
                        Text(name, color = TextDim, style = IosType.caption2, maxLines = 1)
                        Spacer(Modifier.weight(1f))
                        Text(
                            statsMoney0(v), color = TextMain, fontSize = 12.sp,
                            fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            String.format("%.0f%%", pct), color = TextDim,
                            style = IosType.caption2, maxLines = 1, softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RatioDonut(parts: List<Double>, colors: List<Color>, center: String) {
    val sum = parts.sum().takeIf { it > 0.0 } ?: 1.0
    // 颜色必须在 composable 里先取出来：Line/TextDim 这类是 @Composable 属性，进不了绘制 lambda
    val trackColor = Line.copy(alpha = 0.35f)
    Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
            val w = size.width
            val stroke = w * 0.13f
            val inset = stroke / 2f
            val arcSize = Size(w - stroke, w - stroke)
            drawArc(
                color = trackColor,
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            var start = -90f
            parts.forEachIndexed { i, v ->
                val sweep = (v / sum * 360.0).toFloat()
                drawArc(
                    color = colors[i],
                    startAngle = start, sweepAngle = sweep - 1.2f, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                )
                start += sweep
            }
                }
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(center, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("税前", color = TextDim, style = IosType.caption2)
        }
    }
}

/* ---------------- 每月明细 ---------------- */

@Composable
private fun DetailTable(s: YearStat) {
    IosSection(
        header = "每月明细",
        footer = "税前 = 应发合计；税后 = 扣掉个税与社保公积金后的到手。"
    ) {
        val list = s.months
        list.forEachIndexed { i, m ->
            IosRow(
                label = "${m.month} 月",
                value = if (m.active) statsMoney(m.net) else "未录入",
                valueColor = if (m.active) Green else TextDim.copy(alpha = 0.70f),
                labelColor = if (m.active) TextMain else TextDim.copy(alpha = 0.78f),
                height = 52.dp,
                last = i == list.lastIndex,
                tail = {
                    if (m.active) {
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "税前 " + statsMoney0(m.gross),
                                color = TextDim, style = IosType.caption2,
                                maxLines = 1, softWrap = false
                            )
                            Text(
                                "${statsNum(m.hours)}h · ${m.days}天",
                                color = TextDim.copy(alpha = 0.75f), style = IosType.caption2,
                                maxLines = 1, softWrap = false
                            )
                        }
                    }
                }
            )
        }
    }
}

/* ---------------- 年份选择 ---------------- */

@Composable
private fun YearPickSheet(
    years: List<Int>,
    current: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    IosSheet(onDismiss = onDismiss) {
        Text("选择年份", color = TextMain, style = IosType.headline)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            years.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { y ->
                        val on = y == current
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (on) Blue.copy(alpha = 0.16f) else IosFill)
                                .clickable { onPick(y) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$y",
                                color = if (on) Blue else TextMain,
                                fontSize = 15.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/* ---------------- 通用：玻璃卡 / 圆角图标按钮 / 数字格式 ---------------- */

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Int = 22,
    content: @Composable ColumnScope.() -> Unit
) {
    // 折射很贵：它要给整块做离屏模糊再采样。年度页一屏七八张卡同时开折射，
    // 中低端机直接掉帧甚至被系统杀掉，所以这里只保留底色渐变 + 高光 + 描边这层「玻璃感」。
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        radius = radius,
        refraction = false,
        elevation = 12,
        fill = 0.85f
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), content = content)
    }
}

/** 结算页右上角的圆形玻璃按钮：和返回键同尺寸同材质，只是换成任意图标。 */
@Composable
fun GlassRoundIcon(
    size: Dp = 38.dp,
    tint: Color = TextMain,
    icon: ImageVector,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "dotBtn"
    )
    GlassPanel(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, onClick = onClick),
        radius = (size.value / 2f).toInt(),
        elevation = 10,
        // 扁平外观下也必须保持正圆，否则圆角矩形和圆形裁剪相交会切出一个八角形
        circle = true,
        // 按钮走 Lumi 的真采样玻璃：背景透进来、边缘一圈轮廓光
        sample = true
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.44f))
        }
    }
}

/** 千分位 + 两位小数。 */
fun statsMoney(v: Double): String = "¥" + String.format("%,.2f", v)

/** 千分位、不带小数，用在拥挤的位置。 */
fun statsMoney0(v: Double): String = "¥" + String.format("%,.0f", v)

/** 小时/天数：整数就不带小数 */
fun statsNum(v: Double): String =
    if (kotlin.math.abs(v - Math.round(v).toDouble()) < 0.005) "${Math.round(v)}"
    else String.format("%.1f", v)
