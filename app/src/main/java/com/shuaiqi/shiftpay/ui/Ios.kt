package com.shuaiqi.shiftpay.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.round

/**
 * iOS 设计语言（HIG）在这台安卓机上落地的一套组件。
 *
 * 尺寸和层级都按 iOS 的脾气来：
 *  - 大标题 34/bold，滚动 36dp 后收成 17/semibold 的居中导航标题，导航条背板跟着淡入；
 *  - 分组列表：16 外边距、14 圆角、行高 44、分隔线从文字左边缘起画出 16 的内缩；
 *  - 控件：51×31 开关、32 高的分段控件（白色滑块带投影）、50 高的填充按钮。
 */
/** 全 App 共用的动效节奏，改这里就能统一手感 */
object IosMotion {
    /** 图标弹起 */
    val pop = spring<Float>(dampingRatio = 0.34f, stiffness = 520f)
    /** 按压回弹（按钮） */
    val press = spring<Float>(dampingRatio = 0.45f, stiffness = 900f)
    /** 一般状态切换（胶囊、底色、滑块） */
    val soft = tween<Float>(180)
}

object IosType {
    val largeTitle = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
    val navTitle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val title2 = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp)
    val headline = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 17.sp)
    val callout = TextStyle(fontSize = 16.sp)
    val subhead = TextStyle(fontSize = 15.sp)
    val footnote = TextStyle(fontSize = 13.sp)
    val caption = TextStyle(fontSize = 12.sp)
    val caption2 = TextStyle(fontSize = 11.sp)
    val numHuge = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
    val sectionHeader = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
}

/** 导航条：44 高，滚动后淡入背板和居中标题；左上角是 iOS 的「‹ 返回」 */

/**
 * tab 图标：自己在 24 网格上画的 iOS 线性图标，不用 Material 的方正轮廓。
 * 选中时线宽从 1.75 涨到 2.35，配合外层胶囊和回摆，看起来是“图标活了”。
 */
enum class IosTabIcon { Calendar, Money, Pension, Person }

@Composable
fun IosTabGlyph(
    kind: IosTabIcon,
    selected: Boolean,
    tint: Color,
    size: Dp = 22.dp,
    halo: Float = 0f
) {
    val w by animateFloatAsState(if (selected) 2.35f else 1.75f, tween(160), label = "glyphW")
    val sw = w
    Canvas(Modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = sw.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val parts = tabGlyphPaths(kind, u)
        // 一道白色柔光：dock 没有底板时，图标压在日历色块上也看得清
        if (halo > 0f) {
            val haloStroke = Stroke(
                width = sw.dp.toPx() + 3.2f.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            parts.forEach { drawPath(it, Color.White.copy(alpha = 0.55f * halo), style = haloStroke) }
        }
        parts.forEach { drawPath(it, tint, style = stroke) }
    }
}

private fun tabGlyphPaths(kind: IosTabIcon, u: Float): List<Path> {
    fun box(l: Float, t: Float, r: Float, b: Float, cr: Float) = Path().apply {
        addRoundRect(
            RoundRect(l * u, t * u, r * u, b * u, CornerRadius(cr * u, cr * u))
        )
    }
    fun seg(x1: Float, y1: Float, x2: Float, y2: Float) = Path().apply {
        moveTo(x1 * u, y1 * u)
        lineTo(x2 * u, y2 * u)
    }
    return when (kind) {
        IosTabIcon.Calendar -> listOf(
            box(3.6f, 5.2f, 20.4f, 20.2f, 4.4f),
            seg(7.6f, 10.4f, 16.4f, 10.4f)
        )
        IosTabIcon.Money -> listOf(
            box(2.8f, 6.4f, 21.2f, 18.4f, 3.4f),
            seg(12f, 9.6f, 12f, 15.2f)
        )
        IosTabIcon.Pension -> listOf(
            // 一把伞：伞面 + 伞骨竖钩
            Path().apply {
                moveTo(3.6f * u, 12.2f * u)
                cubicTo(3.6f * u, 6.0f * u, 20.4f * u, 6.0f * u, 20.4f * u, 12.2f * u)
                close()
            },
            seg(12f, 12.2f, 12f, 19.4f),
            Path().apply {
                moveTo(12f * u, 19.4f * u)
                cubicTo(12f * u, 21.4f * u, 9.4f * u, 21.4f * u, 9.4f * u, 19.8f * u)
            }
        )
        IosTabIcon.Person -> listOf(
            Path().apply { addOval(Rect(8.3f * u, 4.8f * u, 15.7f * u, 12.2f * u)) },
            Path().apply {
                moveTo(4.6f * u, 20.4f * u)
                cubicTo(6.2f * u, 15.6f * u, 9.0f * u, 14.3f * u, 12f * u, 14.3f * u)
                cubicTo(15f * u, 14.3f * u, 17.8f * u, 15.6f * u, 19.4f * u, 20.4f * u)
            }
        )
    }
}

/**
 * 44 圆玻璃按钮：返回用 dir = -1，翻月用 ±1。
 * 按下只缩到 0.92 靠 spring 弹回，不再叠白色水滴。
 */
@Composable
fun IosRoundButton(
    size: Dp = 44.dp,
    dir: Int = -1,
    tint: Color = Blue,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, IosMotion.press, label = "roundBtn")
    // 圆钮要的是「一眼看清」，不是玻璃：实底圆片 + 一圈细边，
    // 压在插画、照片、深色背景上都一样清楚。按下只轻微缩放
    val rp = LocalPalette.current
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                6.dp,
                CircleShape,
                ambientColor = Color.Black.copy(alpha = if (rp.dark) 0.30f else 0.05f),
                spotColor = Color.Black.copy(alpha = if (rp.dark) 0.36f else 0.10f)
            )
            .clip(CircleShape)
            .background(if (rp.dark) rp.card2 else Color.White)
            .border(0.7.dp, if (rp.dark) rp.line else Color.White.copy(alpha = 0.85f), CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(10.dp, 17.dp)) {
                val stroke = 2.0.dp.toPx()
                val w = this.size.width
                val h = this.size.height
                val path = Path().apply {
                    if (dir < 0) {
                        moveTo(w - stroke / 2, stroke / 2)
                        lineTo(stroke / 2, h / 2)
                        lineTo(w - stroke / 2, h - stroke / 2)
                    } else {
                        moveTo(stroke / 2, stroke / 2)
                        lineTo(w - stroke / 2, h / 2)
                        lineTo(stroke / 2, h - stroke / 2)
                    }
                }
                drawPath(
                    path = path,
                    color = tint,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun IosBackButton(onClick: () -> Unit) = IosRoundButton(44.dp, -1, Blue, true, onClick)

/**
 * 水滴玻璃：按下时长出来的一小片液态玻璃，上尖下圆，带高光和描边。
 * alpha 0 时完全不画，省掉每帧的无用绘制。
 */
@Composable
fun IosDroplet(alpha: Float, modifier: Modifier = Modifier, tint: Color = Color.White) {
    if (alpha <= 0.01f) return
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) / 2f * 0.86f
        val top = cy - r * 1.14f
        val path = Path().apply {
            moveTo(cx, top)
            cubicTo(cx + r * 0.54f, cy - r * 0.84f, cx + r, cy - r * 0.32f, cx + r, cy + r * 0.06f)
            arcTo(
                Rect(cx - r, cy - r * 0.88f, cx + r, cy + r * 1.0f),
                0f, 180f, false
            )
            cubicTo(cx - r, cy - r * 0.32f, cx - r * 0.54f, cy - r * 0.84f, cx, top)
            close()
        }
        drawPath(path, tint.copy(alpha = 0.40f * alpha))
        drawPath(
            path,
            tint.copy(alpha = 0.80f * alpha),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f * alpha),
            radius = r * 0.26f,
            center = Offset(cx - r * 0.28f, cy - r * 0.34f)
        )
    }
}

/**
 * 顶部区：无容器——没有色块、没有分隔线。
 * 左侧是 44dp 圆形玻璃返回按钮（二级页），右边放操作；下面直接排大标题。
 * 页面的滚动内容会从它下面穿过，被 [IosPage] 顶部那层背景色渐变吃掉。
 */
@Composable
fun IosHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) IosBackButton(onBack)
            Spacer(Modifier.weight(1f))
            trailing?.let { it() }
        }
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 10.dp)) {
            Text(
                title,
                color = TextMain,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                maxLines = 1
            )
            subtitle?.let {
                Spacer(Modifier.height(3.dp))
                Text(it, color = TextDim, style = IosType.footnote, maxLines = 1)
            }
        }
    }
}

/** 顶部一层雾：背景色里掺一点蓝，从顶部不容置疑地过渡到透明，没有边界 */
@Composable
fun IosTopHaze(height: Dp) {
    val p = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0f to lerp(p.bg, p.blue, if (p.dark) 0.24f else 0.18f),
                    0.45f to lerp(p.bg, p.blue, if (p.dark) 0.14f else 0.10f),
                    1f to Color.Transparent
                )
            )
    )
}

/** header 本体高度（不含状态栏），页面内容据此下移 */
fun IosHeaderHeight(hasSubtitle: Boolean): Dp = if (hasSubtitle) 114.dp else 94.dp

/**
 * 一页：顶部固定 header + 无容器渐变蒙版 + 可滚动内容。
 * 内容往上滚时会被背景渐变淡掉，看不到硬边，也不需要一条实色导航栏。
 */
@Composable
fun IosPage(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    bottomSpace: Dp = 150.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerH = IosHeaderHeight(subtitle != null)
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(topInset + headerH))
            content()
            Spacer(Modifier.height(bottomSpace))
        }
        // 顶部渐变：header 区的背景色慢慢透到透明，内容钻进来就被吃掉
        Box(
            Modifier
                .fillMaxWidth()
                .height(topInset + headerH + 40.dp)
                .background(
                    Brush.verticalGradient(
                        0f to lerp(p.bg, p.blue, if (p.dark) 0.24f else 0.18f),
                        0.42f to lerp(p.bg, p.blue, if (p.dark) 0.15f else 0.11f),
                        0.72f to p.bg.copy(alpha = 0.86f),
                        0.90f to p.bg.copy(alpha = 0.42f),
                        1f to Color.Transparent
                    )
                )
        )
        IosHeader(title, subtitle, onBack, trailing)
        // 轻提示浮在内容上面，不占布局：底部深色胶囊，响一下就自己走
        FlashPill(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
        )
    }
}

/**
 * 一闪而过的提示条（iOS 那种深色胶囊）。
 *
 * 为什么不用 Snackbar：Snackbar 挂在根 Scaffold 上，二级页拿不到；
 * 而且它会把内容顶起来。这里做成浮层，任何页面调一行 Flash.show("已复制") 就行，
 * 状态放在对象里，页面重组不会把它弄丢。
 */
object Flash {
    var text by mutableStateOf<String?>(null)
        private set

    /** 每次 show 都加一，同一条消息连按两次也能重新弹出。 */
    var token by mutableStateOf(0)
        private set

    fun show(msg: String) {
        text = msg
        token++
    }

    fun hide() {
        text = null
    }
}

@Composable
fun FlashPill(modifier: Modifier = Modifier) {
    val msg = Flash.text
    val tok = Flash.token
    LaunchedEffect(tok) {
        if (msg != null) {
            delay(1900)
            Flash.hide()
        }
    }
    AnimatedVisibility(
        visible = msg != null,
        enter = fadeIn(tween(150)) + slideInVertically(tween(220)) { it / 2 },
        exit = fadeOut(tween(130)) + slideOutVertically(tween(150)) { it / 2 },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .shadow(14.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(Color(0xF01C1C1E))
                .padding(start = 14.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = Color(0xFF30D158),
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                msg ?: "",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/** 分组列表的容器：可选标题 + 圆角玻璃卡 + 可选脚注 */
@Composable
fun IosSection(
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var help by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        GlassPanel(modifier = Modifier.fillMaxWidth(), radius = 14, refraction = false, shadow = false) {
            Column(Modifier.fillMaxWidth()) {
                // 栏目标题放进卡片里，行尾一个小问号：说明文字平时不占地方，点了才在卡片下面展开
                if (header != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 12.dp, top = 11.dp, bottom = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            header,
                            color = TextDim,
                            style = IosType.sectionHeader,
                            modifier = Modifier.weight(1f)
                        )
                        if (footer != null) {
                            SectionHelpDot(active = help) { help = !help }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) { content() }
            }
        }
    }
    if (help && footer != null) {
        SectionHelpDialog(title = header.orEmpty(), body = footer) { help = false }
    }
}

/** 问号点出来的居中说明弹窗：标题 + 一段小字 + 一个「知道了」，点外面也能关 */
@Composable
private fun SectionHelpDialog(title: String, body: String, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onDismiss() } },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .padding(horizontal = 32.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (p.dark) p.card2 else Color.White)
                    // 吃掉卡内的点击，别穿透到遮罩去关窗
                    .pointerInput(Unit) { detectTapGestures { } },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (title.isNotBlank()) {
                    Text(
                        title,
                        color = TextMain,
                        style = IosType.headline,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)
                    )
                }
                Text(
                    body,
                    color = TextDim,
                    style = IosType.footnote,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 18.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(p.hairline)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("知道了", color = Blue, fontSize = 17.sp)
                }
            }
        }
    }
}

/** 栏目里那个小问号：平时只是描边，点开成实心，说明文字随之在卡片下面出现 */
@Composable
private fun SectionHelpDot(active: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .size(17.dp)
            .clip(CircleShape)
            .background(if (active) p.text.copy(alpha = 0.14f) else Color.Transparent)
            .border(
                0.9.dp,
                p.text.copy(alpha = if (active) 0.40f else 0.22f),
                CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "?",
            color = TextDim,
            style = IosType.caption2,
            modifier = Modifier.padding(top = 0.5.dp)
        )
    }
}

@Composable
fun IosDivider(inset: Dp = 16.dp) {
    val p = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = inset)
            .height(0.5.dp)
            .background(p.hairline)
    )
}

/** 自绘细线 chevron：2dp 圆头，比字体里的 › 更薄更接近 iOS */
@Composable
fun IosChevron(tint: Color = TextDim.copy(alpha = 0.70f)) {
    Canvas(Modifier.size(width = 9.dp, height = 15.dp)) {
        val stroke = 1.8.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.18f, size.height * 0.12f),
            end = Offset(size.width * 0.82f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.82f, size.height * 0.5f),
            end = Offset(size.width * 0.18f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/** 设置行左侧的彩色图标徽章：28dp 圆角块 + 16dp 图标 */
@Composable
fun IosIconBadge(icon: ImageVector, tint: Color, box: Int = 28, iconSize: Int = 16) {
    Box(
        modifier = Modifier
            .size(box.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize.dp))
    }
}

/** 列表行：标签 + 右侧值 / 开关 / 自定义尾部件 + 可选箭头 */
@Composable
fun IosRow(
    label: String,
    value: String? = null,
    valueColor: Color = TextDim,
    labelColor: Color = TextMain,
    chevron: Boolean = false,
    last: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    dividerInset: Dp? = null,
    height: Dp = 44.dp,
    onClick: (() -> Unit)? = null,
    tail: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .heightIn(min = height)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading?.let {
            it()
            Spacer(Modifier.width(12.dp))
        }
        Text(label, color = labelColor, style = IosType.body)
        Spacer(Modifier.weight(1f))
        value?.let {
            Text(it, color = valueColor, style = IosType.body.copy(fontSize = 16.sp))
            if (chevron) Spacer(Modifier.width(5.dp))
        }
        tail?.let { it() }
        if (chevron) IosChevron()
    }
    if (!last) IosDivider(inset = dividerInset ?: if (leading != null) 44.dp else 16.dp)
}

/** 可编辑的数字/文本行，输入的字是 iOS 蓝、右对齐 */
@Composable
fun IosFieldRow(
    label: String,
    value: String,
    decimal: Boolean = true,
    last: Boolean = false,
    suffix: String? = null,
    onChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextMain, style = IosType.body)
        Spacer(Modifier.weight(1f))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(color = Blue, fontSize = 16.sp, textAlign = TextAlign.End),
            keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Text),
            modifier = Modifier.widthIn(min = 60.dp, max = 170.dp)
        )
        suffix?.let {
            Text(it, color = TextDim, style = IosType.body)
        }
    }
    if (!last) IosDivider()
}

/** iOS 开关：51×31，轨道绿、白色圆钮带投影 */
@Composable
fun IosSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    val t by animateFloatAsState(if (checked) 1f else 0f, tween(180), label = "switch")
    Box(
        modifier = Modifier
            .width(51.dp)
            .height(31.dp)
            .clip(CircleShape)
            .background(lerp(p.fill, p.green, t))
            .clickable { onChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .padding(2.dp)
                .offset(x = 20.dp * t)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** 分段控件：32 高、浅底槽、白色滑块，切换时滑块滑过去 */
@Composable
fun IosSegmented(
    options: List<Pair<String, String>>,
    selected: String,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    val p = LocalPalette.current
    val idx = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    val shape = RoundedCornerShape(9.dp)
    BoxWithConstraints(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .background(p.fill.copy(alpha = if (p.dark) 0.55f else 0.9f))
    ) {
        val segW = maxWidth / options.size
        val x by animateDpAsState(segW * idx, tween(180), label = "segX")
        Box(
            Modifier
                .offset(x = x)
                .padding(2.dp)
                .width(segW - 4.dp)
                .fillMaxHeight()
                .shadow(1.5.dp, RoundedCornerShape(7.dp))
                .clip(RoundedCornerShape(7.dp))
                .background(p.thumb)
        )
        Row(Modifier.fillMaxSize()) {
            options.forEach { (key, label) ->
                val on = key == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(key) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (on) TextMain else TextDim,
                        fontSize = 13.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

enum class IosButtonStyle { Filled, Tinted, Gray }

@Composable
fun IosButton(
    text: String,
    style: IosButtonStyle = IosButtonStyle.Filled,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(12.dp)
    val bg = when (style) {
        IosButtonStyle.Filled -> if (enabled) p.blue else p.fill
        IosButtonStyle.Tinted -> p.blue.copy(alpha = 0.16f)
        IosButtonStyle.Gray -> p.fill.copy(alpha = if (p.dark) 0.75f else 0.95f)
    }
    val fg = when (style) {
        IosButtonStyle.Filled -> Color.White
        IosButtonStyle.Tinted -> p.blue
        IosButtonStyle.Gray -> p.text
    }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "btnPress"
    )
    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = press
                scaleY = press
            }
            .clip(shape)
            .background(bg)
            .clickable(
                interactionSource = src,
                indication = null,
                enabled = enabled
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** 小号文字按钮（列表内「按模板重排」这类） */
@Composable
fun IosTextButton(text: String, modifier: Modifier = Modifier, color: Color = Blue, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontSize = 15.sp,
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 5.dp)
    )
}

@Composable
fun IosGrabber() {
    val p = LocalPalette.current
    Box(
        Modifier
            .padding(top = 8.dp, bottom = 10.dp)
            .width(36.dp)
            .height(5.dp)
            .clip(CircleShape)
            .background(p.text.copy(alpha = 0.22f))
    )
}

/**
 * 就地浮层版底部面板：内容和主界面在同一棵树里，不新建 Dialog 窗口。
 *
 * ModalBottomSheet 第一次弹要新开一个窗口、再从零组合里面几十个节点，
 * 表现就是「第一次点某一天卡一下，之后就好了」。这里改成根布局里的一层：
 * 组合、动画都在原来那棵树上，第一次开也不额外掏窗口。
 */
@Composable
fun IosInlineSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    var appeared by remember { mutableStateOf(false) }
    // 首帧只画「壳」：白底 + 把手。真正的几十个按钮、色板、文本测量留到下一帧再组合，
    // 于是那次掉帧发生在动画途中，而不是手指刚点下去那一下（之前"第一次弹出卡一下"就是这个）
    var bodyReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
        withFrameNanos { }
        bodyReady = true
    }
    val prog by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        // 起手快、收尾稳：比线性 tween 更像「整块玻璃片弹上来」
        animationSpec = spring(dampingRatio = 1f, stiffness = 620f),
        label = "inlineSheet"
    )
    // 下拉关闭：跟手位移，松手过半就关，否则弹回去。
    // dragY 用普通 State 直接写，跟手没有一帧延迟；回弹才走 Animatable
    var dragY by remember { mutableFloatStateOf(0f) }
    val settle = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissAt = with(density) { 88.dp.toPx() }
    Box(Modifier.fillMaxSize()) {
        // 遮罩：吃点击，点外面就关
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.46f * prog))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .graphicsLayer { translationY = (1f - prog) * size.height + dragY }
                .heightIn(max = (cfg.screenHeightDp * 0.88f).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Surface1)
                .navigationBarsPadding()
                .imePadding()
                // 把手 + 标题区一起当「可以拉的地方」：内容本身是竖向滚动的，
                // 手势只挂在顶这一条上，才不会和滚动抢
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 14.dp),
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = { },
                                onVerticalDrag = { change, dy ->
                                    change.consume()
                                    // 只允许往下拉，往上不理
                                    dragY = (dragY + dy).coerceAtLeast(0f)
                                },
                                onDragEnd = {
                                    if (dragY > dismissAt) onDismiss()
                                    else scope.launch {
                                        settle.snapTo(dragY)
                                        settle.animateTo(
                                            0f,
                                            spring(dampingRatio = 0.85f, stiffness = 520f)
                                        ) { dragY = value }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        settle.snapTo(dragY)
                                        settle.animateTo(
                                            0f,
                                            spring(dampingRatio = 0.85f, stiffness = 520f)
                                        ) { dragY = value }
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    IosGrabber()
                }
                Spacer(Modifier.height(10.dp))
                if (bodyReady) content() else Spacer(Modifier.height(1.dp))
            }
        )
    }
}

/** iOS 底部弹出的面板：顶部小把手、28 圆角、内容左右 20 内缩 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surface1,
        contentColor = TextMain,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { IosGrabber() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 14.dp),
            content = content
        )
    }
}

/** 圆角玻璃小卡（放预览、提示） */
@Composable
fun IosCard(radius: Int = 14, content: @Composable BoxScope.() -> Unit) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), radius = radius, refraction = false, shadow = false, content = content)
}

/** 一条彩色竖条，用在列表行左侧做色标 */
@Composable
fun IosSwatch(color: Color, size: Dp = 12.dp) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
    )
}

// ---------------- 数值 / 时间的编辑件 ----------------
// 统一套路：行上只给你看结果，点开才编辑；数值用滑块 + 一个空输入框，
// 时间用系统时间选择器。都不预填旧值，免得进来先删一遍。

fun fmtNum(v: Double, decimals: Int = 2): String =
    if (decimals <= 0) v.toLong().toString() else String.format("%." + decimals + "f", v)

/** 数值行：点一下弹出滑块面板 */
@Composable
fun NumRow(
    label: String,
    value: Double,
    suffix: String = "元",
    decimals: Int = 2,
    min: Double = 0.0,
    max: Double = 10000.0,
    step: Double = 10.0,
    hint: String = "",
    valueColor: Color = TextDim,
    last: Boolean = false,
    prefix: String = "",
    leading: (@Composable () -> Unit)? = null,
    onValue: (Double) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    IosRow(
        label = label,
        value = prefix + fmtNum(value, decimals) + suffix,
        valueColor = valueColor,
        last = last,
        leading = leading,
        dividerInset = if (leading != null) 56.dp else 16.dp,
        onClick = { open = true },
        tail = {
            Spacer(Modifier.width(7.dp))
            Icon(
                Icons.Outlined.Edit, contentDescription = "可修改",
                tint = TextDim.copy(alpha = 0.70f), modifier = Modifier.size(14.dp)
            )
        }
    )
    if (open) {
        NumSheet(
            title = label, hint = hint, current = value,
            min = min, max = max, step = step, suffix = suffix, decimals = decimals,
            onDismiss = { open = false },
            onConfirm = { onValue(it); open = false }
        )
    }
}

/** 滑块数值面板：拖动是粗调，手输是精调，输入框一律从空开始 */
@Composable
fun NumSheet(
    title: String,
    hint: String,
    current: Double,
    min: Double,
    max: Double,
    step: Double,
    suffix: String,
    decimals: Int = 2,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val hi = if (max > min + step) max else min + step
    fun snap(v: Double): Double {
        val n = round((v - min) / step)
        return (min + n * step).coerceIn(min, hi)
    }
    var slider by remember { mutableStateOf(current.coerceIn(min, hi).toFloat()) }
    var typed by remember { mutableStateOf("") }
    val typedVal = typed.trim().replace(",", ".").toDoubleOrNull()
    // 拖滑块按步进取整，手输的按你输的来
    val value = (typedVal ?: snap(slider.toDouble())).coerceIn(min, hi)
    val rawSteps = (((hi - min) / step).toInt() - 1)
    val steps = if (rawSteps in 0..150) rawSteps else 0
    val p = LocalPalette.current

    IosSheet(onDismiss) {
        Text(title, color = TextMain, style = IosType.title2)
        if (hint.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(hint, color = TextDim, style = IosType.footnote)
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                fmtNum(value, decimals), color = TextMain,
                fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp, maxLines = 1
            )
            Text(
                " $suffix", color = TextDim, style = IosType.subhead,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = slider,
            onValueChange = { slider = it; typed = "" },
            valueRange = min.toFloat()..hi.toFloat(),
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = p.blue,
                activeTrackColor = p.blue,
                inactiveTrackColor = p.fill.copy(alpha = if (p.dark) 0.8f else 1f)
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(fmtNum(min, decimals), color = TextDim, style = IosType.caption2)
            Text(fmtNum(hi, decimals), color = TextDim, style = IosType.caption2)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(p.fill.copy(alpha = if (p.dark) 0.75f else 0.95f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepButton("−") {
                slider = snap(slider.toDouble() - step).toFloat()
                typed = ""
            }
            BasicTextField(
                value = typed,
                onValueChange = {
                    typed = it
                    it.trim().replace(",", ".").toDoubleOrNull()?.let { v ->
                        slider = v.coerceIn(min, hi).toFloat()
                    }
                },
                singleLine = true,
                textStyle = TextStyle(
                    color = Blue, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(Blue),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterEnd) {
                        if (typed.isEmpty()) {
                            Text(
                                "直接输入 $suffix",
                                color = TextDim.copy(alpha = 0.74f), fontSize = 15.sp, maxLines = 1
                            )
                        }
                        inner()
                    }
                }
            )
            StepButton("＋") {
                slider = snap(slider.toDouble() + step).toFloat()
                typed = ""
            }
        }

        Spacer(Modifier.height(16.dp))
        IosButton("保存", IosButtonStyle.Filled, Modifier.fillMaxWidth()) { onConfirm(value) }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
private fun StepButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(54.dp)
            .fillMaxHeight()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Blue, fontSize = 24.sp, fontWeight = FontWeight.Medium)
    }
}

/** 时间选择器：系统 Material TimePicker，手机表盘那种 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickDialog(
    title: String,
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onPick: (Int, Int) -> Unit
) {
    val st = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    val p = LocalPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Surface1)
                    .padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, color = TextMain, style = IosType.headline)
                Spacer(Modifier.height(6.dp))
                TimePicker(
                    state = st,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = p.fill.copy(alpha = if (p.dark) 0.75f else 1f),
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = TextMain,
                        selectorColor = p.blue,
                        containerColor = Color.Transparent,
                        timeSelectorSelectedContainerColor = p.blue.copy(alpha = 0.18f),
                        timeSelectorSelectedContentColor = TextMain,
                        timeSelectorUnselectedContainerColor = Color.Transparent,
                        timeSelectorUnselectedContentColor = TextDim
                    )
                )
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
                    IosButton("取消", IosButtonStyle.Gray, Modifier.weight(1f)) { onDismiss() }
                    Spacer(Modifier.width(10.dp))
                    IosButton("确定", IosButtonStyle.Filled, Modifier.weight(1f)) {
                        onPick(st.hour, st.minute)
                    }
                }
            }
        }
    }
}

/** 时间段：解析 / 拼装 "08:30 — 21:00" 与 "21:00 — 次日 08:00" */
data class TimeSpan(val startH: Int, val startM: Int, val endH: Int, val endM: Int, val nextDay: Boolean)

fun parseSpan(raw: String): TimeSpan? {
    val m = Regex("""(\d{1,2}):(\d{2})\s*[—\-–]\s*(次日\s*)?(\d{1,2}):(\d{2})""").find(raw) ?: return null
    val g = m.groupValues
    return TimeSpan(
        g[1].toIntOrNull() ?: return null,
        g[2].toIntOrNull() ?: return null,
        g[4].toIntOrNull() ?: return null,
        g[5].toIntOrNull() ?: return null,
        g[3].isNotBlank()
    )
}

fun spanText(s: TimeSpan): String =
    "%02d:%02d — %s%02d:%02d".format(s.startH, s.startM, if (s.nextDay) "次日 " else "", s.endH, s.endM)

/** 一个班次的时段设置面板：开始 / 结束各点一次，跨天自动认 */
@Composable
fun ShiftTimeSheet(
    shiftName: String,
    raw: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val init = parseSpan(raw) ?: TimeSpan(8, 30, 21, 0, false)
    var startH by remember { mutableStateOf(init.startH) }
    var startM by remember { mutableStateOf(init.startM) }
    var endH by remember { mutableStateOf(init.endH) }
    var endM by remember { mutableStateOf(init.endM) }
    val next = endH * 60 + endM <= startH * 60 + startM
    var picking by remember { mutableStateOf<String?>(null) }
    val span = TimeSpan(startH, startM, endH, endM, next)
    val mins = ((endH * 60 + endM) - (startH * 60 + startM) + 1440) % 1440

    IosSheet(onDismiss) {
        Text("$shiftName 时段", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text("点开始和结束各选一次，跨过零点会自动算次日。", color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.8f else 0.95f))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("开始", color = TextDim, style = IosType.caption2)
                Spacer(Modifier.height(2.dp))
                Text(
                    "%02d:%02d".format(startH, startM),
                    color = Blue, fontSize = 26.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { picking = "start" }.padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }
            Text("→", color = TextDim, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 14.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (next) "结束（次日）" else "结束", color = TextDim, style = IosType.caption2)
                Spacer(Modifier.height(2.dp))
                Text(
                    "%02d:%02d".format(endH, endM),
                    color = Blue, fontSize = 26.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { picking = "end" }.padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "这一班跨度 ${mins / 60} 小时${if (mins % 60 > 0) " ${mins % 60} 分" else ""}",
            color = TextDim, style = IosType.footnote
        )
        Spacer(Modifier.height(16.dp))
        IosButton("保存时段", IosButtonStyle.Filled, Modifier.fillMaxWidth()) { onConfirm(spanText(span)) }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }

    picking?.let { who ->
        val h = if (who == "start") startH else endH
        val mi = if (who == "start") startM else endM
        TimePickDialog(
            title = if (who == "start") "$shiftName 开始" else "$shiftName 结束",
            hour = h, minute = mi,
            onDismiss = { picking = null },
            onPick = { nh, nm ->
                if (who == "start") { startH = nh; startM = nm } else { endH = nh; endM = nm }
                picking = null
            }
        )
    }
}

/** 改文字用的面板：输入框永远从空开始，旧值只写在提示里 */
@Composable
fun TextSheet(
    title: String,
    hint: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    IosSheet(onDismiss) {
        Text(title, color = TextMain, style = IosType.title2)
        if (hint.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(hint, color = TextDim, style = IosType.footnote)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.8f else 0.95f))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = Blue, fontSize = 18.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(Blue),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) {
                            Text(placeholder, color = TextDim.copy(alpha = 0.74f), fontSize = 15.sp, maxLines = 1)
                        }
                        inner()
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
        IosButton("保存", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            if (text.isNotBlank()) onConfirm(text.trim())
        }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }
}

/**
 * 时薪写法：两个独立的输入框
 *   时薪 = 计算用底薪 ÷ 8 ÷ 月计薪天数
 * 这个「计算用底薪」跟薪资架构里的底薪互不相干，只在这里用于折算时薪；
 * 月计薪天数默认 21.75，想按公司的天数算直接改。
 */
@Composable
fun HourlySheet(
    current: Double,
    calcBase: Double,
    baseHint: Double,
    monthDays: Double,
    onConfirm: (locked: Double, calcBase: Double, monthDays: Double) -> Unit,
    onDismiss: () -> Unit
) {
    val startBase = if (calcBase > 0.0) calcBase else baseHint
    var baseTxt by remember { mutableStateOf(if (startBase > 0.0) String.format("%.2f", startBase) else "") }
    var daysTxt by remember { mutableStateOf(String.format("%.2f", monthDays)) }
    val base = baseTxt.replace(",", ".").toDoubleOrNull()
    val days = daysTxt.replace(",", ".").toDoubleOrNull()
    val value = if (base != null && base > 0 && days != null && days > 0) base / 8.0 / days else null

    IosSheet(onDismiss) {
        Text("小时薪资", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text(
            "时薪 = 计薪底薪 ÷ 8 ÷ 月计薪天数。这里的底薪只用来算时薪，不改上面的薪资架构。",
            color = TextDim, style = IosType.footnote
        )
        Spacer(Modifier.height(14.dp))

        NumField("计薪底薪", baseTxt, "元") { baseTxt = it }
        Spacer(Modifier.height(10.dp))
        NumField("月计薪天数", daysTxt, "天") { daysTxt = it }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.6f else 0.85f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("时薪", color = TextDim, style = IosType.footnote)
            Spacer(Modifier.weight(1f))
            Text(
                if (value != null) "¥" + String.format("%.4f", value) else "—",
                color = if (value != null) TextMain else TextDim,
                fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, maxLines = 1
            )
            Text(" /h", color = TextDim, style = IosType.footnote)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            if (current > 0.0) "现在锁的是 ¥${String.format("%.4f", current)}/h；点上面的按钮会换成按公式算。"
            else "现在按公式算：¥${String.format("%.4f", value ?: 0.0)}/h。",
            color = TextDim, style = IosType.caption2
        )

        Spacer(Modifier.height(16.dp))
        IosButton("按这个公式算", IosButtonStyle.Filled, Modifier.fillMaxWidth(), enabled = value != null) {
            onConfirm(0.0, base ?: 0.0, days ?: 21.75)
        }
        Spacer(Modifier.height(8.dp))
        IosButton("锁成 ¥" + (value?.let { String.format("%.4f", it) } ?: "—") + "/h", IosButtonStyle.Tinted, Modifier.fillMaxWidth(), enabled = value != null) {
            onConfirm(value ?: 0.0, base ?: 0.0, days ?: 21.75)
        }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }
}

/** 一个方框里的数字输入：右边带单位，空着显示占位 */
@Composable
private fun NumField(label: String, value: String, unit: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.8f else 0.95f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextMain, style = IosType.body)
        Spacer(Modifier.weight(1f))
        BasicTextField(
            value = value,
            onValueChange = { t ->
                // 只留数字和一个小数点
                val cleaned = t.filter { it.isDigit() || it == '.' || it == ',' }
                onChange(cleaned)
            },
            singleLine = true,
            textStyle = TextStyle(color = Blue, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(Blue),
            modifier = Modifier.widthIn(min = 60.dp, max = 130.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(unit, color = TextDim, style = IosType.footnote)
    }
}

/**
 * iOS 式下拉选择行：右侧显示当前值，点一下贴着这一行弹出选项。
 *
 * 原来是三四个 IosRow 平铺，选项一多就变成一张清单，把别的东西全挤出屏幕。
 */
@Composable
fun IosSelectRow(
    label: String,
    value: String,
    options: List<Pair<String, String>>,
    onPick: (String) -> Unit,
    enabled: Boolean = true,
    last: Boolean = false
) {
    var open by remember { mutableStateOf(false) }
    var rowPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    val shown = options.firstOrNull { it.first == value }?.second ?: value
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { rowPx = it.size.height }
        ) {
            IosRow(
                label = label,
                value = shown,
                valueColor = if (enabled) TextDim else TextDim,
                chevron = true,
                last = last,
                labelColor = if (enabled) TextMain else TextDim,
                onClick = { if (enabled) open = true }
            )
        }
        if (open) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, rowPx),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true)
            ) {
                Column(
                    modifier = Modifier
                        .width(190.dp)
                        .shadow(14.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface1)
                        .padding(vertical = 4.dp)
                ) {
                    options.forEach { (key, text) ->
                        val on = key == value
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPick(key)
                                    open = false
                                }
                                .heightIn(min = 42.dp)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text,
                                color = if (on) Blue else TextMain,
                                style = IosType.body
                            )
                            Spacer(Modifier.weight(1f))
                            if (on) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Blue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
