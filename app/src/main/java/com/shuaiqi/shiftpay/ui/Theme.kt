package com.shuaiqi.shiftpay.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 一套配色：深色 / 浅色各一份，界面里统一从 LocalPalette 取 */
data class Palette(
    val dark: Boolean,
    val bg: Color,
    val card: Color,
    val card2: Color,
    val line: Color,
    val text: Color,
    val dim: Color,
    val blue: Color,
    val orange: Color,
    val red: Color,
    val green: Color,
    val purple: Color,
    val fill: Color,
    // 液态玻璃：上浅下深的半透明色调
    val glassTop: Color,
    val glassBottom: Color,
    val specular: Color,       // 边缘高光
    val blob1: Color,            // 背景光斑（蓝）
    val blob2: Color,           // 背景光斑（紫）
    val blob3: Color,           // 背景光斑（暖）
    val hairline: Color,        // 列表分隔线（0.5dp）
    val thumb: Color,           // 分段控件滑块
    val chrome: Color           // 导航条 / tab 栏背板
)

val DarkPalette = Palette(
    dark = true,
    bg = Color(0xFF050507),
    card = Color(0xFF1C1C1E),
    card2 = Color(0xFF2C2C2E),
    line = Color(0xFF38383A),
    text = Color(0xFFFFFFFF),
    dim = Color(0xFFA6A6AC),
    blue = Color(0xFF0A84FF),
    orange = Color(0xFFFF9F0A),
    red = Color(0xFFFF453A),
    green = Color(0xFF30D158),
    purple = Color(0xFFBF5AF2),
    fill = Color(0xFF3A3A3C),
    glassTop = Color(0x2AFFFFFF),
    glassBottom = Color(0x14FFFFFF),
    specular = Color(0x2EFFFFFF),
    blob1 = Color(0xFF0A84FF).copy(alpha = 0.30f),
    blob2 = Color(0xFFBF5AF2).copy(alpha = 0.22f),
    blob3 = Color(0xFFFF9F0A).copy(alpha = 0.16f),
    hairline = Color(0x24FFFFFF),
    thumb = Color(0xFF636366),
    chrome = Color(0xFF0A0A0C)
)

val LightPalette = Palette(
    dark = false,
    bg = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    card2 = Color(0xFFEFEFF4),
    line = Color(0xFFD9D9DE),
    text = Color(0xFF000000),
    dim = Color(0xFF6A6A70),
    blue = Color(0xFF007AFF),
    orange = Color(0xFFFF9500),
    red = Color(0xFFFF3B30),
    green = Color(0xFF34C759),
    purple = Color(0xFFAF52DE),
    fill = Color(0xFFE5E5EA),
    glassTop = Color(0x8CFFFFFF),
    glassBottom = Color(0x5EFFFFFF),
    specular = Color(0x3DFFFFFF),
    blob1 = Color(0xFF007AFF).copy(alpha = 0.18f),
    blob2 = Color(0xFFAF52DE).copy(alpha = 0.15f),
    blob3 = Color(0xFFFF9500).copy(alpha = 0.12f),
    hairline = Color(0x1F000000),
    thumb = Color(0xFFFFFFFF),
    chrome = Color(0xFFF2F2F7)
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }

/** 主题色：浅色 / 深色各一档，深色档更亮更饱和，压在近黑底上不脏 */
data class Accent(val id: String, val name: String, val light: Color, val dark: Color)

val AccentList = listOf(
    Accent("blue", "蓝", Color(0xFF007AFF), Color(0xFF0A84FF)),
    Accent("indigo", "靛", Color(0xFF5157D8), Color(0xFF6E74FF)),
    Accent("purple", "紫", Color(0xFFA54FD6), Color(0xFFC077F5)),
    Accent("pink", "粉", Color(0xFFE0447F), Color(0xFFFF5C96)),
    Accent("red", "红", Color(0xFFE93B32), Color(0xFFFF5B52)),
    Accent("orange", "橙", Color(0xFFE87A0C), Color(0xFFFFA02E)),
    Accent("gold", "金", Color(0xFFA8791A), Color(0xFFD9AE4A)),
    Accent("green", "绿", Color(0xFF009A63), Color(0xFF32D57F)),
    Accent("teal", "青", Color(0xFF008F92), Color(0xFF35C9CC))
)

/**
 * 自定义主题色：id 写成 "c:RRGGBB"（轮盘取色存的就是这个）。
 * 深色档自动提亮一档，压在近黑底上才亮得起来；浅色档用原色。
 */
fun customAccent(id: String): Accent? {
    if (!id.startsWith("c:")) return null
    val hex = id.removePrefix("c:")
    val v = hex.toLongOrNull(16) ?: return null
    val c = Color(0xFF000000L or (v and 0xFFFFFFL))
    return Accent(id, "自定义", c, brightenForDark(c))
}

private fun brightenForDark(c: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (c.red * 255f).toInt().coerceIn(0, 255),
        (c.green * 255f).toInt().coerceIn(0, 255),
        (c.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    if (hsv[1] > 0.04f) hsv[1] = (hsv[1] * 1.05f).coerceAtMost(1f)
    hsv[2] = (hsv[2] * 1.16f).coerceAtMost(1f)
    // 太暗的颜色在深色底上等于看不见，兜一个下限
    if (hsv[2] < 0.55f) hsv[2] = 0.55f
    return Color(android.graphics.Color.HSVToColor(hsv))
}

fun accentOf(id: String): Accent =
    customAccent(id) ?: AccentList.firstOrNull { it.id == id } ?: AccentList[0]

/** 去色：按亮度混到灰，0 = 原色，1 = 纯灰 */
fun desatColor(c: Color, t: Float): Color {
    if (t <= 0.001f) return c
    val k = t.coerceIn(0f, 1f)
    val lum = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue
    return Color(
        red = c.red + (lum - c.red) * k,
        green = c.green + (lum - c.green) * k,
        blue = c.blue + (lum - c.blue) * k,
        alpha = c.alpha
    )
}

/** 按主题色生成一套配色；夜间版本把光斑、背板、玻璃边缘都染上主题色，避免发灰发白 */
fun paletteFor(dark: Boolean, accentId: String, desat: Float = 0f): Palette {
    val a = accentOf(accentId)
    val base = if (dark) DarkPalette else LightPalette
    val ac = desatColor(if (dark) a.dark else a.light, desat)
    return base.copy(
        blue = ac,
        bg = lerpColor(base.bg, ac, if (dark) 0.06f else 0.035f),
        chrome = lerpColor(base.chrome, ac, if (dark) 0.06f else 0.03f),
        blob1 = ac.copy(alpha = if (dark) 0.34f else 0.20f),
        blob2 = ac.copy(alpha = if (dark) 0.18f else 0.11f),
        blob3 = lerpColor(ac, base.orange, 0.55f).copy(alpha = if (dark) 0.14f else 0.09f),
        specular = if (dark) ac.copy(alpha = 0.22f) else base.specular
    )
}

private fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)

/** 加成池金：2 倍用淡金透明底，3 倍用深金底 */
val GoldSoft: Color @Composable @ReadOnlyComposable get() =
    if (LocalPalette.current.dark) Color(0x33E3B44F) else Color(0x26C99A24)

val GoldDeep: Color @Composable @ReadOnlyComposable get() =
    if (LocalPalette.current.dark) Color(0xFF8C6512) else Color(0xFFB8860B)

val GoldInk: Color @Composable @ReadOnlyComposable get() =
    if (LocalPalette.current.dark) Color(0xFFFFF4D8) else Color(0xFFFFFBF0)

val Bg: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.bg
val Surface1: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.card
val Surface2: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.card2
val Line: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.line
val TextMain: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.text
val TextDim: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.dim
val Amber: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.orange
val Red: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.red
val Green: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.green
val Blue: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.blue
val Purple: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.purple
val IosFill: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.fill

// 班次色固定（不随主题变）
val ShiftDay = Color(0xFF0A84FF)
val ShiftMid = Color(0xFFFFD60A)
val ShiftNight = Color(0xFF7B5B47)
val ShiftRest = Color(0xFF30D158)

fun blockText(c: Color): Color = when (c) {
    ShiftMid, ShiftRest -> Color(0xFF12121A)
    else -> Color.White
}

private val typo = Typography(
    titleLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 15.sp),
    bodySmall = TextStyle(fontSize = 13.sp),
    labelSmall = TextStyle(fontSize = 11.sp)
)

@Composable
fun ShiftPayTheme(
    dark: Boolean,
    accent: String = "blue",
    desat: Float = 0f,
    content: @Composable () -> Unit
) {
    val p = paletteFor(dark, accent, desat)
    val scheme = if (dark) darkColorScheme(
        primary = p.blue, onPrimary = Color.White,
        background = p.bg, onBackground = p.text,
        surface = p.card, onSurface = p.text,
        surfaceVariant = p.card2, onSurfaceVariant = p.dim,
        outline = p.line, error = p.red
    ) else lightColorScheme(
        primary = p.blue, onPrimary = Color.White,
        background = p.bg, onBackground = p.text,
        surface = p.card, onSurface = p.text,
        surfaceVariant = p.card2, onSurfaceVariant = p.dim,
        outline = p.line, error = p.red
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = typo, content = content)
    }
}

/**
 * 组件外观：决定卡片 / 面板 / dock 用什么材质。
 * - GLASS：液态玻璃，通透 + 边缘折射 + 厚度高光（iOS 26 那套）
 * - FROST：磨砂柔光，雾面不透影，只有一层淡淡的霜（iOS 18 那套）
 * - FLAT：扁平，纯色卡片 + 一根细边，不透明、没有高光，圆角也收一档
 */
enum class Look(val key: String, val label: String, val note: String) {
    GLASS("glass", "液态玻璃", "通透、有折射和厚度，能看见底下的壁纸"),
    FROST("frost", "磨砂", "雾面柔光，不透影，像一块被柔光打亮的毛玻璃"),
    FLAT("flat", "扁平", "纯色卡片 + 一根细边，不透明、无高光，圆角更小")
}

fun lookOf(key: String?): Look = when (key) {
    "frost" -> Look.FROST
    "flat" -> Look.FLAT
    else -> Look.GLASS
}

val LocalLook = staticCompositionLocalOf { Look.GLASS }

/** 玻璃强衍射（彩虹边 + 色散）：实验室可关，关掉只画基础 rim */
val LocalGlassDiffraction = staticCompositionLocalOf { true }
