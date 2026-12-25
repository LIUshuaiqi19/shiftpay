package com.shuaiqi.shiftpay.ui

import com.shuaiqi.shiftpay.R

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 组件外壳：按「外观」设置换材质。
 * - 液态玻璃：双层投影 + 上浅下深半透明填充 + 顶部高光带 + 底部内阴影 + 边缘冷/暖折射 + 1px 渐变高光边
 * - 磨砂：一层雾面底（高不透明度）+ 顶部一层极淡的霜 + 0.8px 白边，不折射、不透影
 * - 扁平：纯色卡片 + 1px 细边，没有投影、没有高光，圆角收一档
 */
/**
 * 过渡动画期间的玻璃降级开关。
 *
 * 捏合进来的那 200~480ms 里，两张层同时在画、每帧都在变透明度：玻璃的多段渐变、
 * 上下内暗、一圈 rim、折射收边全是逐帧开销。这段时间只留「本体 + 一圈细边」，
 * 动画一停立刻恢复。日志里掉帧最密的就是这一段。
 */
object GlassPerf {
    var fast by mutableStateOf(false)
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    radius: Int = 22,
    refraction: Boolean = true,
    elevation: Int = 18,
    shadow: Boolean = true,
    fill: Float = 1f,
    circle: Boolean = false,
    /** 只有按钮、胶囊、dock 这类小元件才真采样背景；大卡片、面板仍走老的分层玻璃 */
    sample: Boolean = false,
    /** 给染色掺一点色（返回圆钮用主题色），避免压在背景图上整块透下去 */
    washTint: Color? = null,
    /** 卡片里的照片（月历卡、其它卡各一份）；null = 不铺，走原来的纯色纸面 */
    bg: CardArt? = LocalCardBackdrop.current,
    content: @Composable BoxScope.() -> Unit
) {
    when (LocalLook.current) {
        Look.FLAT -> FlatPanel(modifier, radius, circle, bg, content)
        Look.FROST -> FrostPanel(modifier, radius, elevation, shadow, fill, bg, content)
        Look.GLASS -> if (sample) {
            LumiGlassPanel(modifier, radius, elevation, shadow, fill, circle, washTint, content)
        } else {
            LiquidPanel(modifier, radius, refraction, elevation, shadow, fill, circle, bg, content)
        }
    }
}

/** 扁平：纯色卡片，一根细边，圆角收到一半 */
@Composable
private fun FlatPanel(
    modifier: Modifier,
    radius: Int,
    circle: Boolean,
    bg: CardArt?,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val r = (radius * 0.55f).toInt().coerceAtLeast(6)
    // 圆形按钮（翻月、返回）在扁平外观下也得是圆的，不能变成圆角方块
    val shape = if (circle) CircleShape else RoundedCornerShape(r.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                onDrawBehind {
                    if (bg != null) drawBgCover(bg.bmp, size.width, size.height, bg.fx, bg.fy, bg.zoom)
                    drawRect(p.card.copy(alpha = bg?.veil ?: 1f))
                }
            }
            .border(1.dp, p.line, shape)
    ) { content() }
}

/** 磨砂：雾面柔光，不透影 */
@Composable
private fun FrostPanel(
    modifier: Modifier,
    radius: Int,
    elevation: Int,
    shadow: Boolean,
    fill: Float,
    bg: CardArt?,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(radius.dp)
    val top = if (p.dark) lerp(p.card, Color.White, 0.07f) else lerp(p.card, p.bg, 0.06f)
    val bottom = if (p.dark) lerp(p.card, p.bg, 0.30f) else lerp(p.card, p.bg, 0.16f)
    Box(
        modifier = if (shadow) modifier.shadow(
            elevation = (elevation * 0.34f).dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (p.dark) 0.42f else 0.06f),
            spotColor = Color.Black.copy(alpha = if (p.dark) 0.36f else 0.08f)
        ) else modifier
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .drawWithCache {
                    val veil = bg?.veil ?: 1f
                    onDrawBehind {
                        if (bg != null) drawBgCover(bg.bmp, size.width, size.height, bg.fx, bg.fy, bg.zoom)
                        drawRect(
                            Brush.verticalGradient(
                                listOf(
                                    top.copy(alpha = (((if (p.dark) 0.93f else 0.90f) * fill + (1f - fill) * 0.2f) * veil).coerceIn(0f, 1f)),
                                    bottom.copy(alpha = (((if (p.dark) 0.95f else 0.86f) * fill + (1f - fill) * 0.2f) * veil).coerceIn(0f, 1f))
                                )
                            )
                        )
                    }
                }
                .border(
                    1.dp,
                    if (p.dark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.70f),
                    shape
                )
        ) {
            // 顶部一层霜：磨砂面上那点被光打亮的感觉，非常淡
            Box(
                Modifier
                    .fillMaxWidth()
                    .height((radius * 0.7f).dp + 6.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (p.dark) 0.05f else 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
            content()
        }
    }
}

/**
 * 液态玻璃（默认外观）。
 *
 * 参照 Lumi_Books 的分层光学思路重做：不再用「多层 Box 叠渐变」去凑质感，改成一块画布一次画完——
 * 玻璃本体（上浅下深）→ 顶部厚度光 → 底部内暗 → 沿形状走一圈明暗 rim（左上受光、右下背光）
 * → 上沿一条细亮线、下沿一条冷光细线（折射收边）→ 角落两点极淡色散。
 * 好处：绘制指令从七八个图层降到一次 draw，滑动时不会被大块径向渐变拖慢；
 * 视觉上边缘是「厚度」而不是一条均匀描边。
 */
@Composable
private fun LiquidPanel(
    modifier: Modifier,
    radius: Int,
    refraction: Boolean,
    elevation: Int,
    shadow: Boolean,
    fill: Float,
    circle: Boolean,
    bg: CardArt?,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val glass = LocalGlassBackdrop.current
    // 动画期间走精简绘制：只画本体和一圈细边
    val fast = GlassPerf.fast
    val strength = glass.strength.coerceIn(0.5f, 1.5f)
    val tint = glass.tint.coerceIn(0f, 1f)
    val shape = if (circle) CircleShape else RoundedCornerShape(radius.dp)
    // 承托层：更远的投影，制造“悬在背景上方”的高度差
    Box(
        modifier = if (shadow) modifier.shadow(
            // 浅色主题下投影压得很轻：底色是纯色，影子一重就成一圈灰方框
            elevation = (if (p.dark) elevation.toFloat() else elevation * 0.34f).dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (p.dark) 0.55f else 0.035f),
            spotColor = Color.Black.copy(alpha = if (p.dark) 0.50f else 0.05f)
        ) else modifier
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val radiusPx = if (circle) size.minDimension / 2f
                    else radius.dp.toPx().coerceAtMost(size.minDimension / 2f)
                    val corner = CornerRadius(radiusPx, radiusPx)
                    // 纯色底上没有东西值得透：透出来的只是一片底色，整张卡从顶到底都发灰。
                    // 所以没图的时候大卡片当「纸」用（近白不透明），有图才当「玻璃」用。
                    // 卡里铺了照片：照片自己就是底，纸面压薄一点透出来，但必须够厚，字还要看清
                    val photo = bg != null
                    val veil = bg?.veil ?: 1f
                    val solid = !glass.hasImage || photo
                    val airy = (1.06f - tint * 0.26f).coerceIn(0.78f, 1.10f)
                    val topAlpha = if (solid) ((0.94f - tint * 0.10f) * veil).coerceIn(0f, 1f)
                    else (p.glassTop.alpha * fill * airy).coerceIn(0f, 1f)
                    // 上下两头贴得很近：差得多的时候卡片就是「上半白、下半灰」，
                    // 矮卡片上尤其明显——那正是「卡片上的灰色条纹」
                    val botAlpha = if (solid) (topAlpha * 0.965f)
                    else (lerp(p.glassBottom, p.glassTop, 0.86f).alpha * fill * airy).coerceIn(0f, 1f)
                    // 纸面不能都用白色：深色主题下把白拉到 94% 就是一张白板，
                    // 白字压上去直接看不清。所以昼夜各取各的底色。
                    val paperTop = if (p.dark) p.card else Color.White
                    val paperBot = if (p.dark) p.card2 else Color.White
                    val body = if (solid) Brush.verticalGradient(
                        listOf(
                            paperTop.copy(alpha = topAlpha),
                            paperBot.copy(alpha = botAlpha)
                        )
                    ) else Brush.verticalGradient(
                        listOf(
                            p.glassTop.copy(alpha = topAlpha),
                            p.glassBottom.copy(alpha = botAlpha)
                        )
                    )
                    // 厚度：顶部一层白，但只占卡片最上面一小条，而且不能盖过矮卡片的一半
                    val thick = (radiusPx * 0.30f + 4.dp.toPx()).coerceAtMost(h * 0.16f)
                    val topGlow = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = ((if (p.dark) 0.05f else 0.30f) * (0.30f + 0.70f * fill)).coerceIn(0f, 1f)
                            ),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = thick
                    )
                    // 底部内暗：下沿“凹”进去
                    val bottomShade = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = if (p.dark) 0.18f else 0.018f)
                        ),
                        startY = h - thick * 0.55f,
                        endY = h
                    )
                    // 左上受光 → 右下背光，一圈斜向明暗（纯白，不再混彩色）
                    val rim = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = ((if (p.dark) 0.14f else 0.74f) * strength).coerceIn(0f, 1f)
                            ),
                            Color.White.copy(alpha = if (p.dark) 0.04f else 0.12f),
                            p.specular.copy(alpha = if (p.dark) 0.05f else 0.09f),
                            Color.White.copy(alpha = if (p.dark) 0.09f else 0.40f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    // 上沿细亮线（折射收边），下沿冷光细线
                    val hairTop = Color.White.copy(alpha = if (p.dark) 0.10f else 0.50f)
                    val hairBottom = lerp(p.blob1, Color.White, 0.72f)
                        .copy(alpha = if (p.dark) 0.10f else 0.12f)
                    val rimStroke = 0.9.dp.toPx()
                    val hairStroke = 1.1.dp.toPx()
                    val inset = hairStroke * 1.25f
                    onDrawBehind {
                        // 0 卡里的照片（有才画）：铺满裁剪区，上面再压纸面
                        if (bg != null) drawBgCover(bg.bmp, w, h, bg.fx, bg.fy, bg.zoom)
                        // 1 玻璃本体（染色）
                        drawRoundRect(brush = body, cornerRadius = corner)
                        // 动画期间到此为止：下面那几层是氛围，不是结构，掉帧时先舍它们
                        if (fast) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = if (p.dark) 0.07f else 0.30f),
                                topLeft = Offset(0.5f, 0.5f),
                                size = Size((w - 1f).coerceAtLeast(0f), (h - 1f).coerceAtLeast(0f)),
                                cornerRadius = corner,
                                style = Stroke(width = 1f)
                            )
                            return@onDrawBehind
                        }
                        // 2 厚度与内暗
                        drawRect(brush = topGlow, size = Size(w, thick))
                        drawRect(
                            brush = bottomShade,
                            topLeft = Offset(0f, h - thick * 0.55f),
                            size = Size(w, thick * 0.55f)
                        )
                        // 3 一圈明暗 rim
                        if (w > 1f && h > 1f) {
                            drawRoundRect(
                                brush = rim,
                                topLeft = Offset(rimStroke / 2f, rimStroke / 2f),
                                size = Size(w - rimStroke, h - rimStroke),
                                cornerRadius = CornerRadius(
                                    (radiusPx - rimStroke / 2f).coerceAtLeast(0f),
                                    (radiusPx - rimStroke / 2f).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = rimStroke)
                            )
                        }
                        // 4 折射收边：上沿亮线 + 下沿冷线（只在中间一段，不顶到圆角）
                        // 大卡片这里不画任何彩虹/色散：面积一大，彩色边反而像一圈描边，很脏
                        if (refraction && w > 8f && h > 8f) {
                            val sidePad = (radiusPx * 0.85f).coerceAtMost(w * 0.28f)
                            val lineW = w - sidePad * 2f
                            if (lineW > 4f) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(hairTop, hairTop.copy(alpha = hairTop.alpha * 0.15f)),
                                        startY = inset,
                                        endY = inset + hairStroke * 2.2f
                                    ),
                                    topLeft = Offset(sidePad, inset),
                                    size = Size(lineW, hairStroke),
                                    cornerRadius = CornerRadius(hairStroke / 2f, hairStroke / 2f)
                                )
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            hairBottom
                                        ),
                                        startY = h - inset - hairStroke * 2.2f,
                                        endY = h - inset
                                    ),
                                    topLeft = Offset(sidePad, h - inset - hairStroke),
                                    size = Size(lineW, hairStroke),
                                    cornerRadius = CornerRadius(hairStroke / 2f, hairStroke / 2f)
                                )
                            }
                        }
                    }
                }
        ) { content() }
    }
}

/**
 * Lumi 配方的玻璃：只给按钮、胶囊、dock 这类小元件用。
 *
 * 跟 [LiquidPanel] 的区别在于——它是真透镜，不是一块白玻璃：
 * - 背景真采样进来，而且放大 6%（边缘能看到「更外圈」的背景，像透过有厚度的玻璃）
 * - 染色按 Lumi 的公式：Action 档基准 0.34，通透度走 0.96→0.46→0.22 那条分段曲线
 * - 模糊只有 3.5dp 左右，背景的明暗走向还看得清；糊到 10dp 就成一片灰雾了
 * - 边缘一圈 1px 轮廓光（左上亮、右下淡），底部一道 4dp 内阴影，外面 20dp 投影
 */
/**
 * 玻璃染色，公式逐字照 Lumi 的 FloatingGlass（lumibooks/ui/components/FloatingGlass.kt）。
 *
 * [tint] 是那一档玻璃自己的基准值：Lumi 里 Action(圆钮) 0.34、Filter 0.38、Search 0.44、
 * Navigation(dock) 0.46。[t] 是用户拖的「通透度」。
 *
 * 不透明度不是线性的：0→0.55 段从 0.96 一路降到中间值，0.55→1 段再降到 0.22。
 * 之前这里写成 `0.40 - 0.38×t`，推到头就只剩 0.077，圆钮基本透明——所以看着"太透"。
 */
internal fun lumiGlassOpacity(t: Float, dark: Boolean, tint: Float): Float {
    val v = t.coerceIn(0f, 1f)
    val middle = tint + if (dark) 0.075f else 0f
    return if (v < 0.55f) 0.96f + (middle - 0.96f) * (v / 0.55f)
    else middle + (middle - 0.22f) * (0.55f - v) / 0.45f
}

/**
 * Lumi 的 wash：顶上一档更亮、0.42 处是本色、底边回一点光，三段搞定「玻璃有厚度」。
 *
 * [washTint] 给了颜色就把本色朝它靠一点——返回圆钮这类压在插画上的小件需要这一层，
 * 不然玻璃真的全透下去，深色笔画和花叶混在一起。不给就是 Lumi 原来的中性色。
 */
internal fun lumiGlassWash(t: Float, dark: Boolean, tint: Float, washTint: Color? = null): Brush {
    val a = lumiGlassOpacity(t, dark, tint)
    if (washTint == null) {
        val base = if (dark) Color(0xFF252528) else Color.White
        return Brush.verticalGradient(
            0f to (if (dark) Color(0xFF38383C) else base).copy(alpha = (a + 0.055f).coerceAtMost(1f)),
            0.42f to base.copy(alpha = a),
            1f to base.copy(alpha = (a + 0.025f).coerceAtMost(1f))
        )
    }
    val base = lerp(if (dark) Color(0xFF252528) else Color.White, washTint, if (dark) 0.30f else 0.24f)
    val top = lerp(if (dark) Color(0xFF38383C) else Color.White, washTint, if (dark) 0.22f else 0.16f)
    return Brush.verticalGradient(
        0f to top.copy(alpha = (a + 0.055f).coerceAtMost(1f)),
        0.42f to base.copy(alpha = a),
        1f to base.copy(alpha = (a + 0.025f).coerceAtMost(1f))
    )
}

@Composable
private fun LumiGlassPanel(
    modifier: Modifier,
    radius: Int,
    elevation: Int,
    shadow: Boolean,
    fill: Float,
    circle: Boolean,
    washTint: Color?,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val backdrop = LocalGlassBackdrop.current
    val tint = backdrop.tint.coerceIn(0f, 1f)
    val boost = backdrop.strength.coerceIn(0.5f, 1.5f)
    var posInWindow by remember { mutableStateOf(Offset.Zero) }
    val shape = if (circle) CircleShape else RoundedCornerShape(radius.dp)
    // 表面染色：小件（圆钮、胶囊、开关）用 Lumi 的 Action 档基准 0.34，
    // 再按「通透度」走它那条分段曲线。填充系数只在这里微调，不再靠减到 0.077 去"更透"
    val wash = lumiGlassWash(tint, p.dark, 0.34f, washTint)

    Box(
        modifier = if (shadow) modifier.shadow(
            // Lumi 的投影 24dp（按下再 +4），这里按传进来的高度放一档
            elevation = (elevation * 1.7f).coerceIn(10f, 24f).dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (p.dark) 0.20f else 0.03f),
            spotColor = Color.Black.copy(alpha = if (p.dark) 0.34f else 0.08f)
        ) else modifier
    ) {
        Box(
            modifier = Modifier
                .onGloballyPositioned { posInWindow = it.positionInWindow() }
                .clip(shape)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val rPx = if (circle) size.minDimension / 2f
                    else radius.dp.toPx().coerceAtMost(size.minDimension / 2f)
                    val corner = CornerRadius(rPx, rPx)
                    val edge = 1.dp.toPx()
                    // 1px 轮廓光：左上受光 0.62（Lumi 的 outline alpha），右下淡下去
                    val outline = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (p.dark) 0.44f else 0.62f),
                            Color.White.copy(alpha = 0.05f),
                            Color.White.copy(alpha = if (p.dark) 0.20f else 0.34f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val innerA = if (p.dark) 0.07f else 0.045f
                    // 边沿折射带：外圈两三 dp 用更大的放大率再采一次背景，做出「玻璃有厚度」的位移。
                    // 带子太宽、放大率差太大，就会变成一圈硬邦邦的「双影」，所以这里刻意收窄，
                    // 并且分三层（zoom 递增）过渡，断点不那么扎眼。
                    val ring = (1.8f + 1.1f * boost).dp.toPx().coerceAtMost(minOf(w, h) * 0.16f)
                    val ringB = ring * 1.7f
                    fun ringPath(inset: Float) = Path().apply {
                        addRoundRect(
                            RoundRect(
                                Rect(inset, inset, w - inset, h - inset),
                                CornerRadius(
                                    (rPx - inset).coerceAtLeast(0.5f),
                                    (rPx - inset).coerceAtLeast(0.5f)
                                )
                            )
                        )
                    }
                    val outerPath = Path().apply {
                        addRoundRect(RoundRect(Rect(0f, 0f, w, h), corner))
                    }
                    onDrawBehind {
                        // 1 整块采样：放大一点点，边沿能看到「更外圈」的背景
                        drawGlassSample(backdrop, posInWindow, zoom = 1.05f + 0.04f * boost)
                        // 2 边沿折射：三层带子，靠外放大少、靠内放大到最大，过渡自然一点
                        if (w > ringB * 2.2f && h > ringB * 2.2f && ring > 0.4f) {
                            val z0 = 1.05f + 0.04f * boost
                            clipPath(outerPath) {
                                clipPath(ringPath(ringB), ClipOp.Difference) {
                                    drawGlassSample(backdrop, posInWindow, zoom = z0 + 0.05f)
                                }
                                clipPath(ringPath(ring * 0.85f)) {
                                    clipPath(ringPath(ring * 0.30f), ClipOp.Difference) {
                                        drawGlassSample(backdrop, posInWindow, zoom = z0 + 0.11f)
                                    }
                                }
                            }
                            // 带子的外沿一道极淡白线，把折射位移收干净（不再过彩虹，彩边在小件上像脏边）
                            drawRoundRect(
                                color = Color.White.copy(alpha = if (p.dark) 0.10f else 0.16f),
                                topLeft = Offset(edge / 2f, edge / 2f),
                                size = Size(w - edge, h - edge),
                                cornerRadius = CornerRadius(
                                    (rPx - edge / 2f).coerceAtLeast(0f),
                                    (rPx - edge / 2f).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = edge * 1.6f)
                            )
                        }
                        // 3 表面染色：Lumi 的三段 wash，顶上那一段已经比中间亮 0.055，
                        //   所以不再额外叠一层厚度光，叠了就是一块白斑
                        drawRoundRect(brush = wash, cornerRadius = corner)
                        // 再压一层薄色：光靠掺色还不够，花叶的高光会顺着采样透上来
                        if (washTint != null) {
                            drawRoundRect(
                                color = washTint.copy(alpha = if (p.dark) 0.14f else 0.11f),
                                cornerRadius = corner
                            )
                        }
                        // 4 底部内阴影（Lumi innerShadow 4dp / 0.04）
                        val shade = 5.dp.toPx()
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = innerA)),
                                startY = h - shade,
                                endY = h
                            ),
                            topLeft = Offset(0f, h - shade),
                            size = Size(w, shade)
                        )
                        // 5 1px 轮廓
                        if (w > 2f && h > 2f) {
                            drawRoundRect(
                                brush = outline,
                                topLeft = Offset(edge / 2f, edge / 2f),
                                size = Size(w - edge, h - edge),
                                cornerRadius = CornerRadius(
                                    (rPx - edge / 2f).coerceAtLeast(0f),
                                    (rPx - edge / 2f).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = edge)
                            )
                        }
                    }
                }
        ) { content() }
    }
}

/**
 * 按压弹簧：按下快速收紧、松手弹性回位（曲线参照 Lumi 的玻璃按钮）。
 * 只给出 0..1 的进度，具体怎么用（缩放、亮度）交给调用方。
 */
@Composable
private fun pressProgress(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val spec = if (pressed) spring<Float>(dampingRatio = 0.72f, stiffness = 1500f)
    else spring<Float>(dampingRatio = 0.40f, stiffness = 520f)
    val v by animateFloatAsState(if (pressed) 1f else 0f, spec, label = "glassPress")
    return v
}

/** 玻璃按钮：primary 为实心蓝，其余为半透明玻璃 */
@Composable
fun GlassButton(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    height: Int = 40,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember { MutableInteractionSource() }
    val press = pressProgress(interaction)
    Box(
        modifier = modifier
            .height(height.dp)
            .graphicsLayer {
                scaleX = 1f - 0.035f * press
                scaleY = 1f - 0.035f * press
            }
            .clip(shape)
            .background(
                if (primary)
                    Brush.verticalGradient(
                        listOf(p.blue.copy(alpha = 0.92f), p.blue.copy(alpha = 0.68f))
                    )
                else
                    Brush.verticalGradient(listOf(p.glassTop, p.glassBottom))
            )
            .border(
                1.dp,
                if (primary) Color.White.copy(alpha = 0.28f + 0.10f * press)
                else p.specular.copy(alpha = 0.70f + 0.20f * press),
                shape
            )
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (primary) Color.White else p.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** 玻璃胶囊分组（外观切换等） */
@Composable
fun GlassSegmented(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val p = LocalPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(p.glassBottom)
            .border(1.dp, p.specular.copy(alpha = 0.45f), RoundedCornerShape(11.dp))
            .padding(2.dp)
    ) {
        options.forEach { (key, label) ->
            val on = key == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (on)
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = if (p.dark) 0.22f else 0.95f), Color.White.copy(alpha = if (p.dark) 0.10f else 0.75f))
                            )
                        else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    label,
                    color = if (on) p.text else p.dim,
                    fontSize = 12.sp,
                    fontWeight = if (on) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

/** 玻璃色块：班次块 / 环形底衬，顶部一层薄高光 */
@Composable
fun glassBlockModifier(color: Color, radius: Int = 11): Modifier {
    val p = LocalPalette.current
    return Modifier
        .clip(RoundedCornerShape(radius.dp))
        .background(color)
        .background(
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (p.dark) 0.18f else 0.32f),
                    Color.Transparent,
                    Color.Black.copy(alpha = if (p.dark) 0.10f else 0.04f)
                )
            )
        )
        .border(
            0.8.dp,
            Color.White.copy(alpha = if (p.dark) 0.10f else 0.35f),
            RoundedCornerShape(radius.dp)
        )
}

/** 圆形玻璃图标容器 */
@Composable
fun GlassCircle(modifier: Modifier = Modifier, size: Int = 30, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(p.glassTop, p.glassBottom)))
            .border(0.8.dp, p.specular.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) { content() }
}

/**
 * 卡片里那张照片：按月历卡 / 其它卡分开存，谁用谁取。
 * 默认 null（不铺图），需要的那一层用 CompositionLocalProvider 盖上去。
 */
/** 一张卡片底图：解出来的位图 + 取景（中心点、放大倍数）+ 纸面遮盖 */
data class CardArt(
    val bmp: ImageBitmap,
    val fx: Float = 0.5f,
    val fy: Float = 0.5f,
    val zoom: Float = 1f,
    val veil: Float = 0.86f
)

val LocalCardBackdrop = compositionLocalOf<CardArt?> { null }

/**
 * 解码一张当卡片底的照片：长边压到 [longSide] 就够（卡片本身没多大），
 * 太大的图铺进小圆角里只会白占内存。读不出来就是 null，卡片退回纯色纸面。
 */
@Composable
fun rememberCardArt(
    path: String,
    fx: Float,
    fy: Float,
    zoom: Float,
    veil: Float,
    enabled: Boolean = true,
    longSide: Int = 900
): CardArt? {
    if (path.isBlank() || !enabled) return null
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, path, longSide) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val o = android.graphics.BitmapFactory.Options()
                // 内置那两张在 res 里，不再读文件
                if (path.startsWith("builtin:")) {
                    val id = when (path.removePrefix("builtin:")) {
                        "month" -> R.drawable.art_month
                        else -> R.drawable.art_card
                    }
                    android.graphics.BitmapFactory.decodeResource(ctx.resources, id, o)?.asImageBitmap()
                } else {
                    val probe = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeFile(path, probe)
                    if (probe.outWidth <= 0 || probe.outHeight <= 0) return@runCatching null
                    var sample = 1
                    while (maxOf(probe.outWidth, probe.outHeight) / sample > longSide * 2) sample *= 2
                    android.graphics.BitmapFactory.decodeFile(
                        path,
                        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    )?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    val b = bmp ?: return null
    return CardArt(b, fx.coerceIn(0f, 1f), fy.coerceIn(0f, 1f), zoom.coerceIn(1f, 2.6f), veil.coerceIn(0f, 1f))
}

/** 把图按「铺满裁中间」画进给定矩形——不用 Image 组件，直接落在卡片自己的画布上 */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBgCover(
    img: ImageBitmap,
    w: Float,
    h: Float,
    fx: Float = 0.5f,
    fy: Float = 0.5f,
    zoom: Float = 1f,
    alpha: Float = 1f
) {
    val iw = img.width.toFloat()
    val ih = img.height.toFloat()
    if (iw <= 0f || ih <= 0f || w <= 0f || h <= 0f) return
    val k = maxOf(w / iw, h / ih) * zoom.coerceIn(1f, 2.6f)
    val sw = (w / k).coerceAtMost(iw)
    val sh = (h / k).coerceAtMost(ih)
    drawImage(
        image = img,
        srcOffset = IntOffset(
            ((iw - sw) * fx.coerceIn(0f, 1f)).roundToInt(),
            ((ih - sh) * fy.coerceIn(0f, 1f)).roundToInt()
        ),
        srcSize = IntSize(sw.roundToInt().coerceAtLeast(1), sh.roundToInt().coerceAtLeast(1)),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha,
        filterQuality = FilterQuality.Medium
    )
}

/** 卡片底图的缩略预览：跟真卡同一套取景和遮罩，列表里看到什么，首页就是什么 */
@Composable
fun CardThumb(
    path: String,
    fx: Float,
    fy: Float,
    zoom: Float,
    veil: Float,
    modifier: Modifier = Modifier,
    radius: Int = 12,
    emptyHint: String = "未设置"
) {
    val p = LocalPalette.current
    val art = rememberCardArt(path, fx, fy, zoom, veil, enabled = true, longSide = 420)
    Box(
        modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(p.fill),
        contentAlignment = Alignment.Center
    ) {
        val a = art
        if (a == null) {
            Text(emptyHint, color = p.dim, fontSize = 11.sp)
        } else {
            Canvas(Modifier.fillMaxSize()) {
                drawBgCover(a.bmp, size.width, size.height, a.fx, a.fy, a.zoom)
                drawRect(p.card.copy(alpha = a.veil))
            }
        }
    }
}
