package com.shuaiqi.shiftpay.ui

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.dp

/**
 * 玻璃采样强度（对应设置页「玻璃采样质量」）。
 *
 * 真采样做的事：把页面背景（底色 + 光斑 + 自定义背景图）录进一张 GraphicsLayer，
 * 玻璃卡片从这张图层里按自己的位置取一块、按形状裁掉、糊一下，再盖上染色与边缘光学。
 * 这样「透过玻璃看得见后面」是真的，不再是拿半透明白色糊一层。
 */
enum class GlassSample(val key: String, val cn: String, val blurDp: Float, val note: String) {
    OFF("off", "关", 0f, "不采样，只染色，最省电"),
    LOW("low", "性能", 2f, "轻模糊，老机器用"),
    MID("mid", "均衡", 3.5f, "默认，照 Lumi"),
    HIGH("high", "清晰", 6f, "最厚最糊");

    companion object {
        fun of(key: String?): GlassSample = values().firstOrNull { it.key == key } ?: MID
    }
}

/** RenderEffect 只有 API 31 起才有；更老的机器照样采样，只是不糊 */
val glassRenderEffectSupported: Boolean get() = Build.VERSION.SDK_INT >= 31

/**
 * 一页的背景图层。挂在 LiquidBackground 上录，玻璃面板从这儿取。
 *
 * 这些字段故意**不是** State：只在 draw 阶段读写，用 State 会每帧反过来触发重绘。
 */
class GlassBackdropState {
    var layer: GraphicsLayer? = null

    /** 背景图层原点在窗口里的位置（正常情况下就是 (0,0)） */
    var origin: Offset = Offset.Zero

    /** 背景参数或尺寸变了：下一帧要重录 */
    var needsRecord: Boolean = true

    // 下面三项是「读」的状态：滑杆一动要让玻璃立刻重画，所以必须是 State。
    // 上面的 layer/origin/needsRecord 只在 draw 里写，用普通字段，免得反过来触发重绘。
    var sample: GlassSample by mutableStateOf(GlassSample.MID)
    /** 通透度 0..1：越大越透（染色越淡） */
    var tint: Float by mutableStateOf(0.45f)
    /** 光学强度 0.5..1.5：rim 与边沿折射的倍率 */
    var strength: Float by mutableStateOf(1f)
    /**
     * 背景层底下有没有一张真图。
     * 没有的时候大卡片必须做「纸」而不是「玻璃」：纯色底上透出来的只是一片灰紫，
     * 卡片从顶到底都发灰，就是用户一直在说的「灰色色块」。有图才值得透。
     */
    var hasImage: Boolean by mutableStateOf(false)
}

val LocalGlassBackdrop = staticCompositionLocalOf { GlassBackdropState() }

/**
 * 背景层的录制外壳。
 *
 * 每帧都走这里，但只有 [GlassBackdropState.needsRecord] 为 true（或模糊档变了）才真的重录：
 * 背景是静态的，录一次就够，其余时候直接把那张（已挂模糊的）图贴出来。
 */
fun Modifier.glassBackdropLayer(state: GlassBackdropState): Modifier = this.drawWithContent {
    val gl = state.layer
    if (gl == null || state.sample == GlassSample.OFF) {
        drawContent()
        return@drawWithContent
    }
    if (state.needsRecord) {
        // 这里不再给整张图层挂 RenderEffect。
        // 一屏 2800px 的纹理在多数 GPU 上是分块算的，块与块的接缝就是一道横贯屏幕的灰带，
        // 之前背景图上那些「灰色方块」就是这么来的。
        // 柔化改在源头做：背景图先解码成小图再双线性放大，本身就是模糊的，玻璃直接取这块像素。
        gl.record { this@drawWithContent.drawContent() }
        state.needsRecord = false
    }
    drawLayer(gl)
}

/**
 * 玻璃面板这一侧：把背景图层按「玻璃在窗口里的位置」搬过来，由调用方的形状裁掉。
 * 采样关掉 / 图层还没录 / 压根没有背景时不画，玻璃退回纯染色。
 */
fun DrawScope.drawGlassSample(state: GlassBackdropState, posInWindow: Offset, zoom: Float = 1f) {
    val gl = state.layer ?: return
    if (state.sample == GlassSample.OFF) return
    // 太小的一块（圆按钮、小徽标）采样看不太出来，却要贴一张全屏图：直接跳过，省 GPU
    if (size.minDimension < 40.dp.toPx()) return
    val dx = state.origin.x - posInWindow.x
    val dy = state.origin.y - posInWindow.y
    // 裁到自己这一块再贴：不然每块玻璃都要光栅化一整屏，卡片一多就掉帧
    clipRect(0f, 0f, size.width, size.height) {
        // 放大要以「这块玻璃自己的中心」为轴，换算到图层坐标里就是这个 pivot
        val pivot = Offset(size.width / 2f - dx, size.height / 2f - dy)
        translate(dx, dy) {
            if (zoom == 1f) drawLayer(gl) else scale(zoom, zoom, pivot = pivot) { drawLayer(gl) }
        }
    }
}


