package com.shuaiqi.shiftpay.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuaiqi.shiftpay.R
import kotlinx.coroutines.delay

/**
 * 开屏：窗口背景（XML 里那张底色）→ 这张开屏 → 首页，三层的底色完全一致，
 * 所以从点图标到首页只有一次淡出，看不到白屏或黑屏闪一下。
 *
 * 时序：图标/文字 520ms 缓动入场，最短只停 360ms，
 * 数据一就绪就淡出（240ms）——冷启动总时长约 0.6s，不是固定等 1—2 秒。
 */
@Composable
fun SplashHost(ready: Boolean, content: @Composable () -> Unit) {
    var minElapsed by remember { mutableStateOf(false) }
    var gone by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(1f) }
    val enter = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        enter.animateTo(1f, tween(420, easing = CubicBezierEasing(0.16f, 1f, 0.30f, 1f)))
    }
    LaunchedEffect(Unit) {
        delay(360)
        minElapsed = true
    }
    LaunchedEffect(ready, minElapsed) {
        if (ready && minElapsed && !gone) {
            alpha.animateTo(0f, tween(240))
            gone = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        // 内容先组合、先布局，只是先不画——淡出时不会等第一帧
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = if (ready) 1f else 0f }
        ) { content() }

        if (!gone) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.alpha = alpha.value }
                    .background(Bg)
            ) {
                SplashArt(Enter = enter.value)
            }
        }
    }
}

@Composable
private fun SplashArt(Enter: Float) {
    val p = LocalPalette.current
    val t = Enter.coerceIn(0f, 1f)

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to lerp(p.bg, p.blue, if (p.dark) 0.16f else 0.10f),
                    0.55f to p.bg,
                    1f to lerp(p.bg, p.blue, if (p.dark) 0.08f else 0.04f)
                )
            )
    ) {
        // 两团光斑，和首页背景同一套做法（径向渐变软边，不用模糊）
        Blob(align = Alignment.TopStart, color = p.blue.copy(alpha = 0.22f), size = 380.dp, dx = (-140).dp, dy = (-170).dp, t = t)
        Blob(align = Alignment.BottomEnd, color = p.purple.copy(alpha = 0.16f), size = 340.dp, dx = 150.dp, dy = 160.dp, t = t)

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = t
                    scaleX = 0.88f + 0.12f * t
                    scaleY = 0.88f + 0.12f * t
                    translationY = (1f - t) * 26.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            if (p.dark) listOf(Color(0xFF2A2A2E), Color(0xFF141416))
                            else listOf(Color.White, Color(0xFFEFF1F7))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(22.dp))
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                "记班了",
                color = TextMain,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "排班 · 工时 · 到手工资",
                color = TextDim,
                fontSize = 13.sp
            )
        }

        Text(
            "数据只在本机 · 节假日自动更新",
            color = TextDim.copy(alpha = 0.75f * t),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}

@Composable
private fun Blob(
    align: Alignment,
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    dx: androidx.compose.ui.unit.Dp,
    dy: androidx.compose.ui.unit.Dp,
    t: Float
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = t }
    ) {
        Box(
            Modifier
                .align(align)
                .graphicsLayer {
                    translationX = dx.toPx()
                    translationY = dy.toPx()
                }
                .size(size)
                .background(
                    Brush.radialGradient(
                        0f to color,
                        0.5f to color.copy(alpha = color.alpha * 0.40f),
                        0.78f to color.copy(alpha = color.alpha * 0.10f),
                        1f to Color.Transparent
                    )
                )
        )
    }
}
