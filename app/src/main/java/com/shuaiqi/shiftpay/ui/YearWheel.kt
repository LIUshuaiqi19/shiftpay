package com.shuaiqi.shiftpay.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuaiqi.shiftpay.core.Tick
import kotlinx.coroutines.delay
import java.time.YearMonth
import kotlin.math.abs

/**
 * 年份轮盘：像行李密码锁那样左右滑年份。
 *
 * 设计取舍：
 *  - **不去掉左右箭头**（用户明确要求）。箭头还是一格一格地翻，轮盘是「翻十几年」的快路；
 *  - 手指停下 260ms 才算落定：滑动中一路识别年份会一路跳月份页，页面上像在抽；
 *  - 阻尼：fling 速度乘 0.42 再交给 snap，划一下走三四格就停。
 *    不乘的话一次快划能从 2026 飞到 2046，那跟「随机跳」没区别；
 *  - 咔哒声跟着「中间那一格变了没有」响：手划得快，格子过得快，声就自然变密；
 *    不额外做定时器，慢速拖动时也不会出现「没动也在响」。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YearWheelSheet(
    current: YearMonth,
    firstYear: Int,
    lastYear: Int,
    // 每年都要过的开关：早年限没加载时，选过去要先问一句（调用方处理）
    onPick: (year: Int, month: Int) -> Unit,
    onDismiss: () -> Unit,
    enabled: Boolean = true,
    // 音效设置里的「轮盘咔哒声」关掉时就不响
    tick: Boolean = true
) {
    val ctx = LocalContext.current
    // 轮盘一开就把咔哒声装好，别等第一下滑出去才 load
    LaunchedEffect(tick) { if (tick) runCatching { Tick.warm(ctx) } }

    val minY = minOf(firstYear, lastYear)
    val maxY = maxOf(firstYear, lastYear)
    val years = remember(minY, maxY) { (minY..maxY).toList() }
    val startIndex = (current.year - minY).coerceIn(0, years.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)

    // 轮盘中间那一格 = 当前高亮的年份
    var hiYear by remember { mutableIntStateOf(years[startIndex]) }
    var dragging by remember { mutableStateOf(false) }
    var settled by remember { mutableStateOf(false) }

    // 咔哒：高亮年份一变就响一下，声音随速度叠加
    LaunchedEffect(hiYear) {
        if (settled && tick) Tick.play(ctx)
    }

    // 落定：手停 260ms 之后才算数，滑动中不认
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress to listState.firstVisibleItemIndex }
            .collect { (run, idx) ->
                dragging = run
                val y = years.getOrNull(idx) ?: return@collect
                if (y != hiYear) hiYear = y
                if (run) settled = true
            }
    }
    // 只有「真滑过」才落定：否则一打开弹窗，260ms 后就被这一条自己跳走并关掉了
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && settled) {
            delay(260)
            if (!listState.isScrollInProgress && settled) onPick(hiYear, current.monthValue)
        }
    }

    val p = LocalPalette.current
    val itemW = 74.dp
    val damped = rememberDampedSnapFling(listState, 0.42f)

    IosSheet(onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("跳到", color = TextMain, style = IosType.title2)
            Spacer(Modifier.weight(1f))
            Text("$minY—$maxY", color = TextDim, style = IosType.caption2)
        }
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            val pad = ((maxWidth - itemW) / 2).coerceAtLeast(0.dp)
            // 中间那条指示框：轮盘对准的年份就落在这
            Box(
                Modifier
                    .width(itemW + 16.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.fill.copy(alpha = if (p.dark) 0.5f else 0.7f))
                    .border(BorderStroke(0.8.dp, p.blue.copy(alpha = 0.35f)), RoundedCornerShape(14.dp))
            )
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = pad),
                flingBehavior = damped,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(years.size, key = { years[it] }) { i ->
                    val y = years[i]
                    val sel = y == hiYear
                    // 离中间越远越淡越小：滚动时像一排年份从透镜后面过去
                    val d = abs(y - hiYear).coerceAtMost(4)
                    Box(
                        Modifier
                            .width(itemW)
                            .height(56.dp)
                            .graphicsLayer {
                                alpha = 1f - d * 0.22f
                                scaleX = 1f - d * 0.06f
                                scaleY = scaleX
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$y",
                            color = if (sel) p.blue else p.text.copy(alpha = 0.8f),
                            fontSize = if (sel) 26.sp else 19.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            // 左右渐隐：让轮盘两头「化进背景」，不是硬切开
            Row(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .width(56.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Surface1, Surface1.copy(alpha = 0f))
                            )
                        )
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .width(56.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Surface1.copy(alpha = 0f), Surface1)
                            )
                        )
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "左右滑选年份，停手就跳过去 · 点箭头一格一格翻",
            color = TextDim, style = IosType.caption2,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))

        // 月份：轮盘只换年，落点还是「同一个月」。这里给一排月份，
        // 想连月一起换就点一下——原来的「跳到」面板里那 12 个格子没丢，只是缩成一行
        val monthsScroll = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(monthsScroll),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (m in 1..12) {
                val on = m == current.monthValue
                Box(
                    Modifier
                        .width(46.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (on) p.blue.copy(alpha = 0.18f)
                            else p.fill.copy(alpha = if (p.dark) 0.45f else 0.62f)
                        )
                        .clickable(enabled = enabled) { onPick(hiYear, m) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$m 月",
                        color = if (on) p.blue else p.text,
                        fontSize = 12.5.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 返回当前：不管轮盘停在哪一年、月份点成了什么，直接回「今天」那个月
        val now = YearMonth.now()
        IosButton("返回当前（${now.year} 年 ${now.monthValue} 月）", IosButtonStyle.Tinted, Modifier.fillMaxWidth()) {
            onPick(now.year.coerceIn(minY, maxY), now.monthValue)
        }
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * 带阻尼的 snap fling：把速度乘一个系数再交给系统的 snap。
 *
 * 0.42 是实机调出来的比例：2026 年快速一划大约停到 2029—2032，
 * 慢划就是一格一格地过。不乘系数时同样一划能冲到 2046 之后，跟随机跳没区别。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun rememberDampedSnapFling(state: LazyListState, factor: Float): FlingBehavior {
    val snap = rememberSnapFlingBehavior(state)
    return remember(snap, factor) {
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float =
                with(snap) { performFling(initialVelocity * factor) }
        }
    }
}
