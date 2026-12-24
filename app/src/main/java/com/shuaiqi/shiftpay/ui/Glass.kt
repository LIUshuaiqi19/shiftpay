package com.shuaiqi.shiftpay.ui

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 组件外壳：按「外观」设置换材质。
 * - 液态玻璃：双层投影 + 上浅下深半透明填充 + 顶部高光带 + 底部内阴影 + 边缘冷/暖折射 + 1px 渐变高光边
 * - 磨砂：一层雾面底（高不透明度）+ 顶部一层极淡的霜 + 0.8px 白边，不折射、不透影
 * - 扁平：纯色卡片 + 1px 细边，没有投影、没有高光，圆角收一档
 */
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
    content: @Composable BoxScope.() -> Unit
) {
    when (LocalLook.current) {
        Look.FLAT -> FlatPanel(modifier, radius, circle, content)
        Look.FROST -> FrostPanel(modifier, radius, elevation, shadow, fill, content)
        Look.GLASS -> if (sample) {
            LumiGlassPanel(modifier, radius, elevation, shadow, fill, circle, content)
        } else {
            LiquidPanel(modifier, radius, refraction, elevation, shadow, fill, circle, content)
        }
    }
}

/** 扁平：纯色卡片，一根细边，圆角收到一半 */
@Composable
private fun FlatPanel(
    modifier: Modifier,
    radius: Int,
    circle: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val r = (radius * 0.55f).toInt().coerceAtLeast(6)
    // 圆形按钮（翻月、返回）在扁平外观下也得是圆的，不能变成圆角方块
    val shape = if (circle) CircleShape else RoundedCornerShape(r.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(p.card)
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
                .background(
                    Brush.verticalGradient(
                        listOf(
                            top.copy(alpha = ((if (p.dark) 0.93f else 0.90f) * fill + (1f - fill) * 0.2f).coerceIn(0f, 1f)),
                            bottom.copy(alpha = ((if (p.dark) 0.95f else 0.86f) * fill + (1f - fill) * 0.2f).coerceIn(0f, 1f))
                        )
                    )
                )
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
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val diffract = LocalGlassDiffraction.current
    val glass = LocalGlassBackdrop.current
    val strength = glass.strength
    val tint = glass.tint
    val shape = if (circle) CircleShape else RoundedCornerShape(radius.dp)
    // 承托层：更远的投影，制造“悬在背景上方”的高度差
    Box(
        modifier = if (shadow) modifier.shadow(
            // 浅色主题下投影压得很轻：底色是纯色，影子一重就成一圈灰方框
            elevation = (if (p.dark) elevation.toFloat() else elevation * 0.40f).dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (p.dark) 0.55f else 0.045f),
            spotColor = Color.Black.copy(alpha = if (p.dark) 0.50f else 0.06f)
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
                    // 通透度对分层玻璃也松一档（幅度很小）：滑杆拉到最透时大卡片也别太像白瓷
                    val airy = (1.22f - tint * 0.42f).coerceIn(0.85f, 1.10f)
                    val topAlpha = (p.glassTop.alpha * fill * airy).coerceIn(0f, 1f)
                    val botAlpha = (p.glassBottom.alpha * fill * airy).coerceIn(0f, 1f)
                    val body = Brush.verticalGradient(
                        listOf(
                            p.glassTop.copy(alpha = topAlpha),
                            p.glassBottom.copy(alpha = botAlpha)
                        )
                    )
                    // 厚度：顶部一层白，越亮的主题越明显
                    val thick = radiusPx * 0.5f + 8.dp.toPx()
                    val topGlow = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = ((if (p.dark) 0.10f else 0.58f) * (0.30f + 0.70f * fill)).coerceIn(0f, 1f)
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
                            Color.Black.copy(alpha = if (p.dark) 0.18f else 0.022f)
                        ),
                        startY = h - thick * 0.55f,
                        endY = h
                    )
                    // 左上受光 → 右下背光，一圈斜向明暗
                    val rim = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = ((if (p.dark) 0.34f else if (diffract) 0.82f else 0.64f) * strength)
                                    .coerceIn(0f, 1f)
                            ),
                            Color.White.copy(alpha = if (p.dark) 0.07f else 0.13f),
                            p.specular.copy(alpha = if (p.dark) 0.05f else 0.10f),
                            Color.White.copy(alpha = if (p.dark) 0.22f else 0.44f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    // 上沿细亮线（折射收边），下沿冷光细线
                    val hairTop = Color.White.copy(alpha = if (p.dark) 0.20f else 0.52f)
                    val hairBottom = lerp(p.blob1, Color.White, 0.42f)
                        .copy(alpha = if (p.dark) 0.12f else 0.18f)
                    val rimStroke = 0.9.dp.toPx()
                    val hairStroke = 1.1.dp.toPx()
                    val inset = hairStroke * 1.25f
                    onDrawBehind {
                        // 1 玻璃本体（染色）
                        drawRoundRect(brush = body, cornerRadius = corner)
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
                        // 3.5 衍射：沿边缘一圈彩色扫掠（青→洋红→金），玻璃把光拆开的那层彩虹
                        if (diffract && w > 12f && h > 12f) {
                            val a = (if (p.dark) 0.26f else 0.34f) * strength
                            val sweep = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF6FD8FF).copy(alpha = a),
                                    Color(0xFFFF86DC).copy(alpha = a * 0.82f),
                                    Color.Transparent,
                                    Color(0xFFFFD86A).copy(alpha = a * 0.70f),
                                    Color(0xFF6FD8FF).copy(alpha = a)
                                ),
                                center = Offset(w / 2f, h / 2f)
                            )
                            val outStroke = 1.7.dp.toPx()
                            drawRoundRect(
                                brush = sweep,
                                topLeft = Offset(outStroke / 2f, outStroke / 2f),
                                size = Size(w - outStroke, h - outStroke),
                                cornerRadius = CornerRadius(
                                    (radiusPx - outStroke / 2f).coerceAtLeast(0f),
                                    (radiusPx - outStroke / 2f).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = outStroke)
                            )
                            // 内圈再收一档，颜色反过来，制造两层色散
                            val inStroke = 1.0.dp.toPx()
                            val inset2 = outStroke + inStroke * 1.4f
                            if (w - inset2 * 2f > 4f && h - inset2 * 2f > 4f) {
                                drawRoundRect(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(
                                            Color(0xFFFFC46A).copy(alpha = a * 0.55f),
                                            Color(0xFF7BE0FF).copy(alpha = a * 0.45f),
                                            Color.Transparent,
                                            Color(0xFFE58CFF).copy(alpha = a * 0.48f),
                                            Color(0xFFFFC46A).copy(alpha = a * 0.55f)
                                        ),
                                        center = Offset(w / 2f, h / 2f)
                                    ),
                                    topLeft = Offset(inset2, inset2),
                                    size = Size(w - inset2 * 2f, h - inset2 * 2f),
                                    cornerRadius = CornerRadius(
                                        (radiusPx - inset2).coerceAtLeast(0f),
                                        (radiusPx - inset2).coerceAtLeast(0f)
                                    ),
                                    style = Stroke(width = inStroke)
                                )
                            }
                        }
                        // 4 折射收边：上沿亮线 + 下沿冷线（只在中间一段，不顶到圆角）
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
                                // 色散：同一道光被拆成青（偏上）与洋红（偏下）两条
                                if (diffract) {
                                    val d = 0.9.dp.toPx()
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF6FD8FF).copy(alpha = if (p.dark) 0.20f else 0.28f),
                                                Color.Transparent
                                            ),
                                            startY = inset - d,
                                            endY = inset - d + hairStroke * 1.8f
                                        ),
                                        topLeft = Offset(sidePad, inset - d),
                                        size = Size(lineW, hairStroke),
                                        cornerRadius = CornerRadius(hairStroke / 2f, hairStroke / 2f)
                                    )
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFFFF86DC).copy(alpha = if (p.dark) 0.16f else 0.22f)
                                            ),
                                            startY = inset + d,
                                            endY = inset + d + hairStroke * 1.8f
                                        ),
                                        topLeft = Offset(sidePad, inset + d),
                                        size = Size(lineW, hairStroke),
                                        cornerRadius = CornerRadius(hairStroke / 2f, hairStroke / 2f)
                                    )
                                }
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
                            // 角落两点极淡色散（比原来 40dp 的大光斑轻得多）
                            val blob = radiusPx * 1.5f + 24.dp.toPx()
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        p.blob1.copy(alpha = if (p.dark) 0.16f else 0.20f),
                                        Color.Transparent
                                    ),
                                    center = Offset(0f, 0f),
                                    radius = blob * 1.6f
                                ),
                                size = Size(blob, blob)
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        p.blob2.copy(alpha = if (p.dark) 0.13f else 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(w, h),
                                    radius = blob * 1.4f
                                ),
                                topLeft = Offset(w - blob, h - blob),
                                size = Size(blob, blob)
                            )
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
 * - 染色按 Lumi 的公式给得很淡：白 alpha ≈ 0.32 − 0.28 × 通透度，45% 通透只有 0.19
 * - 模糊只有 3.5dp 左右，背景的明暗走向还看得清；糊到 10dp 就成一片灰雾了
 * - 边缘一圈 1px 轮廓光（左上亮、右下淡），底部一道 4dp 内阴影，外面 20dp 投影
 */
@Composable
private fun LumiGlassPanel(
    modifier: Modifier,
    radius: Int,
    elevation: Int,
    shadow: Boolean,
    fill: Float,
    circle: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val backdrop = LocalGlassBackdrop.current
    val tint = backdrop.tint.coerceIn(0f, 1f)
    var posInWindow by remember { mutableStateOf(Offset.Zero) }
    val shape = if (circle) CircleShape else RoundedCornerShape(radius.dp)
    // Lumi 的表面染色：越透白越少，玻璃靠透出来的背景撑
    val veil = ((if (p.dark) 0.34f - tint * 0.24f else 0.32f - tint * 0.28f) * fill).coerceIn(0f, 0.55f)
    val surface = if (p.dark) Color(0xFF101012).copy(alpha = veil) else Color.White.copy(alpha = veil)

    Box(
        modifier = if (shadow) modifier.shadow(
            // Lumi 的投影 24dp（按下再 +4），这里按传进来的高度放一档
            elevation = (elevation * 1.7f).coerceIn(10f, 24f).dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (p.dark) 0.20f else 0.03f),
            spotColor = Color.Black.copy(alpha = if (p.dark) 0.34f else 0.09f)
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
                    val topHl = 6.dp.toPx()
                    val innerA = if (p.dark) 0.07f else 0.045f
                    onDrawBehind {
                        // 采样：放大一点，边缘有透镜感
                        drawGlassSample(backdrop, posInWindow, zoom = 1.06f)
                        // 表面染色（很淡）
                        drawRoundRect(color = surface, cornerRadius = corner)
                        // 上沿一层很薄的厚度光
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (p.dark) 0.07f else 0.16f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = topHl
                            ),
                            size = Size(w, topHl)
                        )
                        // 底部内阴影（Lumi innerShadow 4dp / 0.04）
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
                        // 1px 轮廓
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
