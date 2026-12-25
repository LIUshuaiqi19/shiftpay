@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.shuaiqi.shiftpay.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.BackEventCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.shuaiqi.shiftpay.R
import com.shuaiqi.shiftpay.core.Dbg
import com.shuaiqi.shiftpay.core.Engine
import com.shuaiqi.shiftpay.core.Pension
import com.shuaiqi.shiftpay.core.Sfx
import com.shuaiqi.shiftpay.core.MonthSummary
import com.shuaiqi.shiftpay.data.Backup
import com.shuaiqi.shiftpay.data.Calendar
import com.shuaiqi.shiftpay.data.DayRecord
import com.shuaiqi.shiftpay.data.ExtraItem
import com.shuaiqi.shiftpay.data.SocialItem
import com.shuaiqi.shiftpay.data.defaultSocial
import com.shuaiqi.shiftpay.data.LeaveRule
import com.shuaiqi.shiftpay.data.defaultLeaves
import com.shuaiqi.shiftpay.data.DayType
import com.shuaiqi.shiftpay.data.GhUpdate
import com.shuaiqi.shiftpay.data.HolidaySync
import com.shuaiqi.shiftpay.data.Lunar
import com.shuaiqi.shiftpay.data.Settings
import com.shuaiqi.shiftpay.data.Shift
import com.shuaiqi.shiftpay.data.Pattern
import com.shuaiqi.shiftpay.data.PayItem
import com.shuaiqi.shiftpay.data.Store
import com.shuaiqi.shiftpay.data.WorkMode
import com.shuaiqi.shiftpay.io.AttendanceIo
import com.shuaiqi.shiftpay.io.AudioPeaks
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAB_COUNT = 4

/** 版本名：About / 更新页 / 我的页三处显示都用它，升版只改这一行 */
private const val APP_VERSION = "3.29"

/**
 * 公告正文写死在 App 里。
 * read 版 release 走的是网页 302 那条路（不吃 API 配额），那条路只拿得到 tag、拿不到 body，
 * 所以公告文字不能指望 release 说明，必须自己带一份。
 */
private const val NOTICE_TEXT = "这个 App 免费，全部功能都能用，没有广告、没有内购、没有会员。\n\n" +
    "禁止商用：不许上架应用商店、不许卖给或打包给公司用、不许接进收费产品或订阅服务。\n\n" +
    "源码在 GitHub 公开，可以自己看、自己改、自己编译；要商用得单独授权。\n\n" +
    "这条只弹这一次，以后不再提醒。想重新打开，在我的 → 更新 → 公告提醒里开回来。"

/** 一次后台计算的结果：本月记录 + 是否启用 + 汇总 + 附加项 */
private data class Loaded(
    val records: Map<LocalDate, DayRecord>,
    val active: Boolean,
    val summary: MonthSummary?,
    val extras: List<ExtraItem>
)

/**
 * 极简路由：Tab 层 + 可叠的二级页栈。
 * 所有返回（返回键、侧滑返回、左上角 ‹）都走 pop()，栈空时才真正退出 App。
 */
private class RouterState {
    var tab by mutableStateOf(0)
    private val stack = mutableStateListOf<Sub>()

    val sub: Sub? get() = stack.lastOrNull()

    fun selectTab(i: Int) {
        while (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
        tab = i
    }

    fun push(page: Sub) {
        if (stack.lastOrNull() != page) stack.add(page)
    }

    /** @return 是否消费了这次返回 */
    fun pop(): Boolean {
        if (stack.isNotEmpty()) {
            stack.removeAt(stack.lastIndex)
            return true
        }
        return false
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    var settings by remember { mutableStateOf(store.settings) }
    LaunchedEffect(Unit) {
        if (!store.hasSettings()) {
            val s0 = settings.copy(myName = Settings.randomName())
            store.settings = s0
            settings = s0
        }
        // 旧版本是单人存储，这里整体改名为「月度数据@姓名」，只做一次
        store.migrateLegacy(settings.myName.ifBlank { "我" })
    }
    val dark = when (settings.themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    // 开屏一直盖到首屏数据算完；它和首页、窗口底色是同一套配色，切过去没有跳色
    var ready by remember { mutableStateOf(false) }

    // 班次色块颜色：进主题前先套上，日历、图例、班次管理都读同一份
    ShiftTint.apply(settings.cDay, settings.cMid, settings.cNight, settings.cRest)

    // 详细日志开关：只影响埋点密度，和算钱无关
    SideEffect {
        com.shuaiqi.shiftpay.core.Dbg.verbose = settings.labDetailLog
        // 详细日志开着的时候顺手观测掉帧：超过 22ms 的帧写一行 [JANK]，卡在哪一页有据可查
        com.shuaiqi.shiftpay.core.Jank.setEnabled(settings.labDetailLog)
    }

    // 玻璃采样的运行参数（采样质量 / 通透度 / 光学强度）：设置改一下，整页玻璃跟着变
    val backdrop = remember { GlassBackdropState() }
    SideEffect {
        backdrop.sample = GlassSample.of(settings.glassSample)
        backdrop.tint = (settings.glassTint.coerceIn(15, 85) / 100f)
        backdrop.strength = (settings.glassStrength.coerceIn(50, 150) / 100f)
    }
    // 卡片里那张图（主题设置 → 背景 → 卡片图片）：全 App 的卡片共用一份
    val cardImg = rememberCardArt(
        path = settings.cardBg,
        fx = settings.cardFx, fy = settings.cardFy, zoom = settings.cardZoom,
        veil = settings.cardVeil, enabled = settings.cardArtOn
    )

    // 启动查一次线上：tag 后缀决定行为（yes 强制 / read 公告 / 其它普通更新）
    var remote by remember { mutableStateOf<GhUpdate.Release?>(null) }
    var updateOpen by remember { mutableStateOf(false) }
    fun noticePrefs() = ctx.getSharedPreferences("app", android.content.Context.MODE_PRIVATE)
    fun noticeSeen() = noticePrefs().getString("noticeSeen", "").orEmpty()
    fun noticeMuted() = noticePrefs().getBoolean("noticeMute", false)
    LaunchedEffect(Unit) {
        val previewCh = ctx.getSharedPreferences("app", android.content.Context.MODE_PRIVATE)
            .getString("channel", "stable") == "preview"
        val r = runCatching { GhUpdate.latest(preview = previewCh) }.getOrNull() ?: return@LaunchedEffect
        val newer = GhUpdate.newer(r.version, APP_VERSION)
        when (r.kind) {
            // 公告：同一个 tag 只弹一次
            GhUpdate.Kind.NOTICE -> if (!noticeMuted() && noticeSeen() != r.tag) {
                remote = r; updateOpen = true
            }
            GhUpdate.Kind.FORCE, GhUpdate.Kind.NORMAL -> if (newer) {
                remote = r; updateOpen = true
            }
        }
    }
    ShiftPayTheme(dark, settings.accent, settings.desat) {
        // 组件材质（液态玻璃 / 磨砂 / 扁平）从这里一路往下传，GlassPanel 和 dock 都读它
        CompositionLocalProvider(
            LocalLook provides lookOf(settings.look),
            LocalGlassBackdrop provides backdrop,
            LocalCardBackdrop provides cardImg
        ) {
            Box {
                SplashHost(ready = ready) {
                    AppBody(store, settings, onReady = { ready = true }) {
                        settings = it
                        store.settings = it
                    }
                }
                val r = remote
                if (updateOpen && r != null) {
                    UpdateDialog(
                        release = r,
                        onClose = {
                            updateOpen = false
                            if (r.kind == GhUpdate.Kind.NOTICE) {
                                noticePrefs().edit()
                                    .putString("noticeSeen", r.tag)
                                    .putBoolean("noticeMute", true)
                                    .apply()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBody(
    store: Store,
    settings: Settings,
    onReady: () -> Unit,
    onSettings: (Settings) -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val router = remember { RouterState() }
    val tab = router.tab
    // 卡片样式里点进去的那张卡：month / card
    var artTarget by remember { mutableStateOf("card") }

    // 返回键 / 侧滑返回：二级页先回上一级；Android 13+ 走预测返回，手指拖的时候页面跟着退。
    // 坑：手势被取消、或被系统中途吞掉时，progress 会停在半路（比如 0.42 → 页面永久右移 46dp）。
    // 所以进度只在「手势进行中」有效，退出 collect 一律在 finally 里归零。
    // 日历页是否处在年视图：返回键要先收回月历，dock 在这个视图里也不显示
    val calZoom = remember { mutableStateOf(false) }
    val subPage = router.sub
    // 只被两处 graphicsLayer 读：用 FloatState 而不是普通 state，
    // 拖返回手势时不会让下面整块内容跟着重组
    val backProg = remember { mutableFloatStateOf(0f) }
    // 正在右滑返回：这时整页冻结，别让它一边往回退一边被上下滚
    val backActive = remember { mutableStateOf(false) }
    // 年视图也是一层「页面」：返回键 / 返回手势先把它收回月历，而不是直接把 App 关掉
    val zoomOn = calZoom.value
    // 实验室「预测返回」关掉时退回普通 BackHandler：不跟手、松手才跳页
    if (android.os.Build.VERSION.SDK_INT >= 33 && settings.labPredictiveBack) {
        PredictiveBackHandler(enabled = subPage != null || zoomOn) { progress ->
            var peak = 0f
            try {
                progress.collect { ev ->
                    val v = ev.progress.coerceIn(0f, 1f)
                    if (v > peak) peak = v
                    // 年视图和二级页一样跟手：手机往右拖，年视图就一边缩一边淡出
                    backProg.value = v
                }
                Dbg.log("PBACK", "commit peak=%.2f page=${subPage?.name ?: "year"}"
                    .format(peak))
                if (subPage != null) router.pop() else calZoom.value = false
            } catch (e: kotlinx.coroutines.CancellationException) {
                Dbg.log("PBACK", "cancel peak=%.2f".format(peak))
                throw e
            } finally {
                backProg.value = 0f
                backActive.value = false
            }
        }
    } else {
        BackHandler(enabled = subPage != null || zoomOn) {
            if (subPage != null) router.pop() else calZoom.value = false
        }
    }
    // 二级页边缘右滑弹回用
    val backScope = rememberCoroutineScope()
    val backDragging = remember { booleanArrayOf(false) }
    // 进二级页不再做平移：只要有一次动画被打断（重组、手势抢帧、系统吞事件），
    // 残留的 translationX 永远收不回来，页面就整体偏右、右边被裁掉。这里只留预测返回的跟手位移。
    // 换页/回退时把拖拽进度对齐，避免上一页的残值带到下一页
    LaunchedEffect(subPage) {
        backProg.value = 0f
        backActive.value = false
    }

    // 冷启动把文字排版的开销先付掉：字体加载、Paragraph 初始化、常见字号的排版缓存，
    // 都在开屏这一帧做完，别留给用户第一次横滑时现场做（日志里第一次 [CALC] 上百毫秒，
    // 那部分算钱现在已经在后台算，剩下的就是这些「第一次」）
    val warmMeasure = rememberTextMeasurer()
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching {
            listOf(9f, 9.5f, 10.5f, 11f, 12f, 14.5f).forEach { sz ->
                warmMeasure.measure("28", TextStyle(fontSize = sz.sp))
            }
            listOf("白", "中", "夜", "休", "年假", "国庆节", "＋1.5h", "周一").forEach { t ->
                warmMeasure.measure(t, TextStyle(fontSize = 9.sp))
                warmMeasure.measure(t, TextStyle(fontSize = 12.sp))
            }
        }
        Dbg.log("WARM", "text measure warmed")
    }

    // 状态栏 / 导航栏透明，内容画到系统栏下面
    val view = LocalView.current
    val palette = LocalPalette.current
    SideEffect {
        val w = (view.context as? Activity)?.window ?: return@SideEffect
        @Suppress("DEPRECATION")
        w.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        w.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowCompat.getInsetsController(w, view).apply {
            isAppearanceLightStatusBars = !palette.dark
            isAppearanceLightNavigationBars = !palette.dark
        }
    }
    var reloadKey by remember { mutableStateOf(0) }
    var records by remember { mutableStateOf<Map<LocalDate, DayRecord>>(emptyMap()) }
    // records 是哪个月的：翻页后它还是上个月的，不能拿去画新月份（会整片掉色发白）
    var recordsYm by remember { mutableStateOf<YearMonth?>(null) }
    var active by remember { mutableStateOf(store.isActive(YearMonth.now().year, YearMonth.now().monthValue)) }
    var editing by remember { mutableStateOf<LocalDate?>(null) }
    var askActivate by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<AttendanceIo.ImportResult?>(null) }
    var snack by remember { mutableStateOf<String?>(null) }
    var warnings by remember { mutableStateOf<List<String>>(emptyList()) }
    var jumpTo by remember { mutableStateOf<YearMonth?>(null) }
    // 底部 dock：内容往上推时收起来，往下滑或换 tab 时弹回来
    var dockHidden by remember { mutableStateOf(false) }
    // 用普通数组当累加器：每帧写进快照会白白唤醒一次快照派发，滑动时这点开销也不该有
    val dockAcc = remember { floatArrayOf(0f) }
    var pickDate by remember { mutableStateOf<String?>(null) }

    // 人员：所有月份数据都挂在当前这个人下面
    var curPerson by remember { mutableStateOf(store.curPerson) }
    var people by remember { mutableStateOf(store.allPeople()) }
    var personPick by remember { mutableStateOf<List<String>?>(null) }
    var clearOpen by remember { mutableStateOf(false) }
    var clearAsk by remember { mutableStateOf<ClearTarget?>(null) }
    var askRefresh by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf<String?>(null) }


    val snackbar = remember { SnackbarHostState() }

    // 时间窗只认 CalendarRange（往前 40 年、往后 20 年），和年视图、「跳到」面板、
    // 轮班渲染年份开关同源，翻到头就停。
    // 画不画班次色块不看「最近几年」，看这个人开了哪些年份（renderYears）；
    // 没开的年份只画日期：不跑轮班推演、不画色块、不写加班。
    val months = remember { com.shuaiqi.shiftpay.data.CalendarRange.months }
    // 早年区（分界线之前）本次运行里已经确认加载过的年份：
    // 不落到 SP，重启后重新问一次，避免历史数据被永久预加载拖慢滚动
    var earlyLoaded by remember { mutableStateOf(emptySet<Int>()) }
    // 正在问「要不要加载更早的历史」的那一年
    var askEarly by remember { mutableStateOf<Int?>(null) }
    var renderYears by remember { mutableStateOf(store.renderYears) }
    // 记录改了年份、或者从年份页开了新一年，都走这里，保证同一份集合
    fun markYear(y: Int) {
        if (y !in renderYears) {
            store.addRenderYear(y)
            renderYears = store.renderYears
            reloadKey++
        }
    }

    val startPage = remember(months) {
        months.indexOf(YearMonth.now()).let { if (it < 0) 0 else it }
    }
    val pager = rememberPagerState(initialPage = startPage, pageCount = { months.size })
    // 关键：整棵树只跟「吸附完成」的页走。之前读 pager.currentPage，
    // 手指一滑动每帧都重组整个页面（含 pager 自身），这是左右滑卡顿的主因。
    val pageIndex = pager.settledPage.coerceIn(0, months.lastIndex)
    val pageYm = months[pageIndex]
    var extras by remember { mutableStateOf<List<ExtraItem>>(emptyList()) }
    var summary by remember { mutableStateOf<MonthSummary?>(null) }

    // 切人：换 key 前缀 → 所有月份整套换掉，然后强制重算
    fun switchTo(name: String) {
        if (name.isBlank()) return
        if (name != store.curPerson) {
            store.curPerson = name
            curPerson = name
            records = emptyMap()
            recordsYm = null
            summary = null
            extras = emptyList()
        }
        reloadKey++
    }

    val tabPager = rememberPagerState(initialPage = 0, pageCount = { TAB_COUNT })
    // 首页再按返回：先回日历页，再弹「真要退出吗」，别一按就没了
    var exitAsk by remember { mutableStateOf(false) }
    BackHandler(enabled = subPage == null && !zoomOn) {
        if (tabPager.settledPage != 0) {
            backScope.launch { tabPager.animateScrollToPage(0) }
        } else {
            Dbg.log("EXIT", "back at root -> ask")
            exitAsk = true
        }
    }
    val act = ctx as? android.app.Activity

    LaunchedEffect(tab) { if (tabPager.currentPage != tab) tabPager.scrollToPage(tab) }
    LaunchedEffect(tab, router.sub) { dockHidden = false; dockAcc[0] = 0f }
    // 年视图本身不挂 dock；如果在年视图里滚过列表，dockHidden 会被记成 true，
    // 回到月历后 dock 就再也不回来了（用户反馈的「返回后 dock 消失」）。回来时强制复位。
    LaunchedEffect(calZoom.value) {
        if (!calZoom.value) { dockHidden = false; dockAcc[0] = 0f }
    }
    LaunchedEffect(tabPager.currentPage) {
        if (router.sub == null && tab != tabPager.currentPage) router.selectTab(tabPager.currentPage)
    }

    LaunchedEffect(pageIndex) {
        com.shuaiqi.shiftpay.core.Dbg.log("PAGER", "停在第 ${pageIndex + 1} 页 -> ${pageYm.year}-${pageYm.monthValue}")
    }

    LaunchedEffect(jumpTo) {
        jumpTo?.let { t ->
            val idx = months.indexOf(t)
            if (idx >= 0) pager.scrollToPage(idx)
            jumpTo = null
        }
    }

    // 之前每月重算都要把 1 月到上个月整串重算一遍（每个月都要 loadMonth + compute）。
    // 翻一页就是十几次 sp 读加十二次结算，滑动刚停时最容易抢 CPU —— 这里按年月缓存，
    // 只有设置/数据变了才整片作废。
    // 结算要「1 月到上个月」的应付：以前每翻到一个月就把前面每个月各算一遍
    // （12 月要连算 11 次，日志里 [CALC] 三四百毫秒基本都吃在这），
    // 现在按年累进缓存：算过的不再算，翻到相邻月份只补差值。
    val priorCache = remember { mutableMapOf<String, List<Double>>() }
    val priorLock = remember { Any() }
    // 邻月记录缓存：冷启动第一下翻页卡，是因为 MonthPage 里 Engine.ensureMonth 跑在主线程上
    // （第一次还要付类加载和 JIT 的钱，实测 120~190ms）。这里把当前月±1 先在后台算好放进缓存，
    // 翻页时直接命中，主线程只剩画格子。
    val monthRecCache = remember { mutableStateMapOf<String, Map<LocalDate, DayRecord>>() }
    val recSig = remember(settings, curPerson, reloadKey) {
        (settings.hashCode() * 31 + curPerson.hashCode()) * 31 + reloadKey
    }
    LaunchedEffect(settings, reloadKey, curPerson) {
        priorCache.clear()
        monthRecCache.clear()
    }
    // 预热：页面落定就把左右各一个月在后台算出来（不含当前月，当前月有专门那条链路）
    LaunchedEffect(pageIndex, recSig) {
        val sig = recSig
        val warmed = withContext(Dispatchers.Default) {
            // 先在后台算进局部表，回主线程再写 monthRecCache：
            // 它是 SnapshotStateMap，后台线程直接写会撞上 Compose 的快照读写
            val out = HashMap<String, Map<LocalDate, DayRecord>>(4)
            for (i in (pageIndex - 1)..(pageIndex + 1)) {
                if (i !in months.indices || i == pageIndex) continue
                val ym = months[i]
                // 分界线之前的年份要用户确认过才加载，别在手滑的那一帧就偷偷算完
                if (com.shuaiqi.shiftpay.data.CalendarRange.isEarly(ym.year)) continue
                val k = "$ym|$sig"
                if (monthRecCache.containsKey(k)) continue
                val act = store.isActive(ym.year, ym.monthValue)
                val m = store.loadMonth(ym.year, ym.monthValue)
                out[k] = if (!act || store.isPatternMonth(ym.year, ym.monthValue))
                    Engine.ensureMonth(ym, settings, m, act).toMap() else m.toMap()
            }
            out
        }
        // 主线程落进 state map：一次写入，订阅方只重组一次
        monthRecCache.putAll(warmed)
    }

    fun priorPayables(ym: YearMonth): List<Double> {
        val need = ym.monthValue - 1
        if (need <= 0) return emptyList()
        synchronized(priorLock) {
            val key = "${ym.year}-${store.curPerson}-$recSig"
            val had = priorCache[key].orEmpty()
            if (had.size >= need) return had.subList(0, need).toList()
            val more = (had.size + 1..need).map { m ->
                if (!store.isActive(ym.year, m)) settings.fixed
                else Engine.compute(
                    YearMonth.of(ym.year, m),
                    store.loadMonth(ym.year, m),
                    settings,
                    emptyList()
                ).shouldPay
            }
            val full = had + more
            priorCache[key] = full
            return full.subList(0, need).toList()
        }
    }

    // 本月记录 + 汇总一次算完，全部放到后台线程：
    // 以前这些在组合/主线程里同步跑（还要逐月回溯 12 个月算累计收入），首帧和翻页都要等它。
    LaunchedEffect(pageYm, settings, reloadKey) {
        // 没开的年份不排班：一页只有日期，也就没有要算的东西。
        // 但用户真在这个月点了一天（月份被启用），就得照常算出来给他看
        val earlyBlocked = com.shuaiqi.shiftpay.data.CalendarRange.isEarly(pageYm.year) &&
            pageYm.year !in earlyLoaded
        if (earlyBlocked ||
            (pageYm.year !in renderYears && !store.isActive(pageYm.year, pageYm.monthValue))
        ) {
            records = emptyMap()
            recordsYm = null
            summary = null
            onReady()
            return@LaunchedEffect
        }
        // 手指刚松开的那一下别抢 CPU：等页面彻底静止再算，宁可晚 80ms 出数
        delay(80)
        val t0 = System.nanoTime()
        // 第一段只算「画格子要的东西」：记录本身、是否启用、附加项。
        // 以前这一趟里还顺手算整月结算（含前面每个月的应付合计），
        // 结果就是色块要等钱算完才肯出来。现在拆开：格子先上屏，钱在后面补。
        val (recs, act, ex0) = withContext(Dispatchers.Default) {
            val isAct = store.isActive(pageYm.year, pageYm.monthValue)
            val ex = store.loadExtras(pageYm.year, pageYm.monthValue)
            val map: Map<LocalDate, DayRecord> = if (isAct) {
                val m = store.loadMonth(pageYm.year, pageYm.monthValue)
                val before = m.size
                // 手点一天改出来的月份不按模板补：只有导入 / 自动全勤 / 重排过的月份才铺满
                val patternMonth = store.isPatternMonth(pageYm.year, pageYm.monthValue)
                val filled = if (patternMonth) Engine.ensureMonth(pageYm, settings, m, true) else m
                // 没补出新日期就不要写一遍盘（以前每翻到已启用月份都白写一次 sp）
                if (filled.size != before) store.saveMonth(pageYm.year, pageYm.monthValue, filled)
                filled.toMap()
            } else {
                Engine.ensureMonth(pageYm, settings, mutableMapOf(), false).toMap()
            }
            Triple(map, isAct, ex)
        }
        records = recs
        recordsYm = pageYm
        active = act
        extras = ex0
        onReady()
        val gridMs = (System.nanoTime() - t0) / 1_000_000
        if (act) {
            // 第二段算钱，单独计时：以后再看到几百毫秒，能一眼分清是补月还是结算
            val t1 = System.nanoTime()
            val sum = withContext(Dispatchers.Default) {
                Engine.compute(
                    pageYm, recs, settings, priorPayables(pageYm),
                    store.taxOf(pageYm.year, pageYm.monthValue)
                )
            }
            // 这期间用户可能又翻走了，别把旧月份的钱贴到新月份上
            if (recordsYm == pageYm) summary = sum
            val moneyMs = (System.nanoTime() - t1) / 1_000_000
            com.shuaiqi.shiftpay.core.Dbg.log(
                "CALC",
                "${pageYm.year}-${pageYm.monthValue} 已启用 ${recs.size} 天 " +
                    "grid=${gridMs}ms money=${moneyMs}ms"
            )
            // 超过这个阈值单独记一条：翻月时人能感觉到的那一下基本都在这里
            if (moneyMs > 120 || gridMs > 120) {
                com.shuaiqi.shiftpay.core.Dbg.log(
                    "SLOW", "${pageYm.year}-${pageYm.monthValue} grid=${gridMs}ms money=${moneyMs}ms"
                )
            }
        } else {
            summary = null
            com.shuaiqi.shiftpay.core.Dbg.log(
                "CALC",
                "${pageYm.year}-${pageYm.monthValue} 未启用 ${recs.size} 天 grid=${gridMs}ms"
            )
        }
    }

    // 运行日志：接上持久化，闪退后还能从「我的 → 运行日志」里复制出来
    LaunchedEffect(Unit) { com.shuaiqi.shiftpay.core.Dbg.init(ctx) }

    // 跨年开 App：今年和明年一律在渲染集合里，明年一到就有色块。
    // 升级上来的老用户：存过记录的年份也自动接着画，不用一年一年去点
    LaunchedEffect(Unit) {
        store.ensureRenderYears()
        store.yearsWithRecords().forEach { store.addRenderYear(it) }
        val now = store.renderYears
        if (now != renderYears) {
            renderYears = now
            reloadKey++
        }
    }

    // 走到还没有节假日数据的年份（多半是刚跨年）：先拉一次，别让新年的假放不出来
    LaunchedEffect(pageIndex) {
        val y = pageYm.year
        if (y >= LocalDate.now().year && y <= HolidaySync.OFFICIAL_LAST &&
            HolidaySync.readYear(ctx, y).isEmpty()
        ) {
            val n = withContext(Dispatchers.IO) { HolidaySync.refresh(ctx, listOf(y)) }
            if (n > 0) {
                Calendar.reload(ctx)
                reloadKey++
            }
        }
    }

    // 翻过分界线（当前年 − 40）时先确认：这段是历史数据，不预加载
    LaunchedEffect(pageIndex, earlyLoaded) {
        val y = pageYm.year
        if (com.shuaiqi.shiftpay.data.CalendarRange.isEarly(y) && y !in earlyLoaded && askEarly != y) {
            askEarly = y
        }
    }

    // 停在没开色块的年份：问一次要不要按现在的排班把这一年铺出来
    var askYear by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(pageIndex) {
        val y = pageYm.year
        val today = LocalDate.now().toString()
        if (y !in renderYears && !store.isActive(y, pageYm.monthValue) &&
            store.yearTipDay != today &&          // 勾了「今天不再提示」：今天一个都不问
            store.tipDayOfYear(y) != today &&     // 这一年今天点过取消：这一年不再问
            askYear == null && askEarly == null    // 已经在问了就别叠第二个
        ) {
            askYear = y
        }
    }
    // 时间窗两头：翻到头给一句提示，别让人以为卡住了
    LaunchedEffect(pageIndex) {
        if (pageIndex == 0) snack = "已经是最早的月份了（${months.first().year} 年 1 月）"
        else if (pageIndex == months.lastIndex) snack = "已经是最晚的月份了（${months.last().year} 年 12 月）"
    }

    // 早年区按需加载：只把这一年算出来放进缓存，不写 SP、不进 renderYears
    fun loadEarlyYear(y: Int) {
        loading = "正在加载 $y 年…"
        scope.launch {
            // 2000 年以前没有 assets 放假数据，refresh 会白跑一次，直接跳过
            if (y >= com.shuaiqi.shiftpay.data.CalendarRange.HOLIDAY_FROM && y <= HolidaySync.OFFICIAL_LAST &&
                HolidaySync.readYear(ctx, y).isEmpty()
            ) {
                val n = withContext(Dispatchers.IO) { HolidaySync.refresh(ctx, listOf(y)) }
                if (n > 0) {
                    Calendar.reload(ctx)
                    reloadKey++
                }
            }
            val filled = withContext(Dispatchers.Default) {
                val s2 = settings
                val acc = LinkedHashMap<String, Map<LocalDate, DayRecord>>(12)
                for (m in 1..12) {
                    val ym = YearMonth.of(y, m)
                    val a2 = store.isActive(y, m)
                    val mm = store.loadMonth(y, m)
                    acc["$ym|$recSig"] =
                        (if (!a2 || store.isPatternMonth(y, m)) Engine.ensureMonth(ym, s2, mm, a2) else mm).toMap()
                }
                acc
            }
            monthRecCache.putAll(filled)
            earlyLoaded = earlyLoaded + y
            loading = null
            reloadKey++
            snack = if (y < com.shuaiqi.shiftpay.data.CalendarRange.HOLIDAY_FROM) "$y 年已加载（这一年没有内置放假安排，只按周末算）" else "$y 年已加载"
        }
    }

    // 开一年：后台把 12 个月的班次先算好塞进缓存，再进集合
    fun enableYear(y: Int) {
        loading = "正在按当前排班铺 $y 年…"
        scope.launch {
            // 先确认这一年的节假日：节假日的 2 倍/3 倍、法定假都靠它，
            // 上次用到这一年可能是好多年前，缓存里没有就得现拉
            if (y <= HolidaySync.OFFICIAL_LAST && HolidaySync.readYear(ctx, y).isEmpty()) {
                val n = withContext(Dispatchers.IO) { HolidaySync.refresh(ctx, listOf(y)) }
                if (n > 0) {
                    Calendar.reload(ctx)
                    reloadKey++
                }
            }
            val filled = withContext(Dispatchers.Default) {
                val s2 = settings
                val acc = LinkedHashMap<String, Map<LocalDate, DayRecord>>(12)
                for (m in 1..12) {
                    val ym = YearMonth.of(y, m)
                    val a2 = store.isActive(y, m)
                    val mm = store.loadMonth(y, m)
                    acc["$ym|$recSig"] =
                        (if (!a2 || store.isPatternMonth(y, m)) Engine.ensureMonth(ym, s2, mm, a2) else mm).toMap()
                }
                acc
            }
            monthRecCache.putAll(filled)
            store.addRenderYear(y)
            renderYears = store.renderYears
            loading = null
            reloadKey++
            snack = "$y 年已铺好班次，日历会显示色块了"
        }
    }

    // 旧版本把「A班/B班」当成姓名存过，这里一次性清掉，并提示重新导入
    LaunchedEffect(Unit) {
        val n = store.dropGroupNamedPeople()
        if (n > 0) {
            people = store.allPeople()
            curPerson = store.curPerson
            if (people.isNotEmpty()) switchTo(people.first())
            snack = "清掉了 $n 条旧版本存错的「班组」记录，这几月的表请重新导入一次"
        }
    }

    // 节假日：启动后后台拉一次 timor.tech（一周内不重复拉），回来就刷新日历
    LaunchedEffect(Unit) {
        val changed = withContext(Dispatchers.IO) { HolidaySync.autoUpdate(ctx) }
        if (changed) {
            Calendar.reload(ctx)
            reloadKey++
        }
    }

    LaunchedEffect(snack) {
        snack?.let {
            snackbar.showSnackbar(it)
            snack = null
        }
    }

    fun applyImport(res: AttendanceIo.ImportResult) {
        // 表里读到几个人就存几个人，各自一套数据，互不覆盖
        res.people.forEach { pm ->
            val merged = store.loadMonthOf(res.year, res.month, pm.name)
            merged.putAll(pm.records)
            store.saveMonthOf(res.year, res.month, pm.name, merged)
            store.setActiveOf(res.year, res.month, pm.name, true)
            store.setPatternMonthOf(res.year, res.month, pm.name, true)
        }
        people = store.allPeople()
        warnings = res.people.flatMap { it.warnings }.distinct()
        jumpTo = YearMonth.of(res.year, res.month)
        pending = null
        router.selectTab(0)
        val days = res.totalDays
        val head = "已导入 ${res.year}年${res.month}月 · ${res.people.size} 人 · $days 天"
        if (res.people.size > 1) {
            // 多人：先让用户挑一个，再决定日历显示谁
            personPick = res.names
            snack = "$head，选一个人查看"
        } else {
            switchTo(res.people[0].name)
            snack = head + if (warnings.isEmpty()) "" else "，${warnings.size} 处待核对"
        }
    }

    // 自动全勤 = 按当前工作模式把整月班次铺一遍，并且每个能加班的日子都把加班加满。
    // 跟旧版「手动启用本月」是同一件事：启用 + 按模板生成，加班取 defaultOt 的上限。
    fun autoFull(ym: java.time.YearMonth) {
        val mode = Pattern.of(settings.modeId)
        val map: MutableMap<LocalDate, DayRecord> = if (mode.manualOnly) {
            // 自签到没有循环可依：能上的日子给默认班次，加班同样按上限给
            val m = store.loadMonth(ym.year, ym.monthValue)
            val def = mode.shifts.firstOrNull { it != Shift.REST } ?: Shift.DAY
            for (d in 1..ym.lengthOfMonth()) {
                val date = ym.atDay(d)
                if (Calendar.typeOf(date, settings.modeId) != DayType.WORK) continue
                val old = m[date]
                if (old != null && old.imported) continue
                m[date] = DayRecord(
                    shift = def,
                    ot = Engine.defaultOt(def, Calendar.typeOf(date, settings.modeId), settings)
                )
            }
            m
        } else {
            // 覆盖式重排：按当前模式的循环从 1 号铺到月底，装不下的工时全进加班
            Engine.ensureMonth(ym, settings, mutableMapOf(), true)
        }
        store.setActive(ym.year, ym.monthValue, true)
        // 整月是按模板铺出来的：之后在日历上补改单天，也不会被判成「手点的月份」
        store.setPatternMonth(ym.year, ym.monthValue, true)
        store.saveMonth(ym.year, ym.monthValue, map)
        com.shuaiqi.shiftpay.core.Dbg.log(
            "FULL", "${ym.year}-${ym.monthValue} 自动全勤 ${mode.label} ${map.size} 天"
        )
        reloadKey++
        snack = "已按「${mode.label}」排满本月，能加班的日子都加满了"
    }

    val canImport = Pattern.of(settings.modeId).importable
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (!canImport) {
            snack = "当前是「${Pattern.of(settings.modeId).label}」，暂不支持导入考勤表；导出可以正常用"
            return@rememberLauncherForActivityResult
        }
        loading = "正在读考勤表…"
        scope.launch {
            delay(60)
            val out = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)!!.use { AttendanceIo.import(it, settings) }
                }
            }
            out.onSuccess { res ->
                loading = null
                val exist = store.peopleOfMonth(res.year, res.month).any { res.names.contains(it) }
                if (exist) pending = res else applyImport(res)
            }.onFailure { e ->
                loading = null
                snack = "导入失败：${e.message}"
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (!store.isActive(pageYm.year, pageYm.monthValue)) {
            snack = "本月还没录入考勤，没有可导出的工时"
            return@rememberLauncherForActivityResult
        }
        loading = "正在写 Excel…"
        scope.launch {
            delay(60)
            val out = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = AttendanceIo.export(
                        pageYm, records, settings, priorPayables(pageYm), curPerson,
                        store.taxOf(pageYm.year, pageYm.monthValue)
                    )
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    bytes.size
                }
            }
            loading = null
            out.onSuccess { snack = "已导出 Excel" }
                .onFailure { e -> snack = "导出失败：${e.message}" }
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val text = Backup.dump(store)
            ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
            snack = "备份已保存"
        } catch (e: Exception) {
            snack = "备份失败：${e.message}"
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val text = ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
            val n = Backup.restore(store, text)
            if (n <= 0) {
                snack = "这不是记班了的备份文件"
            } else {
                onSettings(store.settings)
                extras = store.loadExtras(pageYm.year, pageYm.monthValue)
                reloadKey++
                snack = "已恢复备份（$n 条数据）"
            }
        } catch (e: Exception) {
            snack = "恢复失败：${e.message}"
        }
    }

    // 已经在用的人不受首启引导打扰：有月份记录就当作早就选过了
    LaunchedEffect(Unit) {
        if (!settings.modeChosen && store.monthsOf(store.curPerson).isNotEmpty()) {
            onSettings(settings.copy(modeChosen = true))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackground(settings)
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                // 年视图里不挂 dock：那个视图是铺满屏幕的「年历墙」，底部再压一条 tab 栏只挡内容。
                // 收起时用同一套下滑动画，不是硬切
                val dockGone = dockHidden || calZoom.value
                val shift by animateDpAsState(
                    targetValue = if (dockGone) 120.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f),
                    label = "dockShift"
                )
                val fade by animateFloatAsState(
                    targetValue = if (dockGone) 0f else 1f,
                    animationSpec = tween(170),
                    label = "dockFade"
                )
                if (router.sub == null && fade > 0.01f) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, shift.roundToPx()) }
                            .graphicsLayer { alpha = fade }
                    ) {
                        GlassTabBar(tab, onSelect = { t -> router.selectTab(t) })
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { pad ->
            // 这里必须是 Box 不是 Column：二级页是盖在分页器上的一层，
            // 用 Column 的话第一层吃掉全部高度，第二层会被量成 0 高 —— 页面整片空白
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = pad.calculateTopPadding())
            ) {
            val s = router.sub
            // 分页器一直在场，二级页只是盖在它上面的一层：
            // 右滑返回时底下那页要跟着露出来，不能等 pop 完才突然出现
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = tabPager,
                    modifier = Modifier
                        .fillMaxSize()
                        // 这层只在二级页盖着的时候才挂：平时给分页器套一个常驻 graphicsLayer，
                        // 等于横滑时整页每帧都要重录一遍 display list，白花
                        .then(
                            if (s != null) Modifier.graphicsLayer {
                                // 二级页盖着时这层要隐掉（alpha=0），手指一拖就整层亮起来做背景
                                val pv = if (settings.labPredictiveBack) backProg.value else 0f
                                alpha = if (pv > 0.01f) 1f else 0f
                                val sc = 0.955f + 0.045f * pv
                                scaleX = sc
                                scaleY = sc
                            } else Modifier
                        ),
                    // 二级页开着的时候不许它自己滚（否则拖着返回会连带翻月）
                    userScrollEnabled = s == null && tabPager.settledPage != 0,
                    // 前后各一页提前组好、量好：冷启动第一下横滑不用再现场组页面，
                    // 「用一会就好」本质是类加载 + JIT + 首次 measure 的钱，挪到开屏那一帧付
                    beyondViewportPageCount = 1
                ) { p ->
                    when (p) {
                        0 -> CalendarTab(
                            months = months,
                            pager = pager,
                            store = store,
                            settings = settings,
                            person = curPerson,
                            onPickPerson = { personPick = people },
                            currentIndex = pageIndex,
                            renderYears = renderYears,
                            currentRecords = records,
                            currentRecordsYm = recordsYm,
                            recCache = monthRecCache,
                            recSig = recSig,
                            onPickDate = { d ->
                                // 手动签到：点哪天就记哪天，顺手把本月启用，不再先弹一次「要不要启用」
                                if (!store.isActive(d.year, d.monthValue)) {
                                    store.setActive(d.year, d.monthValue, true)
                                    reloadKey++
                                }
                                editing = d
                            },
                            onImport = { importLauncher.launch(arrayOf("*/*")) },
                            onAutoFull = { autoFull(pageYm) },
                            onScrollDy = { dy ->
                                // 年视图的列表是竖直滚的，它不该参与「上滑收 dock」
                                if (calZoom.value) {
                                    dockAcc[0] = 0f
                                } else if (pager.isScrollInProgress) {
                                    // 左右翻月时手指几乎不可能完全水平，几像素的竖直抖动
                                    // 攒够 18px 就会把 dock 收掉、而且再也没有下拖去唤回它 ——
                                    // 「有概率 dock 在首页不显示」就是这么来的
                                    dockAcc[0] = 0f
                                } else if (dy < -4f) {
                                    if (!dockHidden) {
                                        dockAcc[0] = (dockAcc[0] - dy).coerceAtMost(60f)
                                        if (dockAcc[0] > 18f) dockHidden = true
                                    }
                                } else if (dy > 1.5f && dockHidden) {
                                    dockAcc[0] = 0f
                                    dockHidden = false
                                }
                            },
                            yearView = calZoom.value,
                            onYearView = { calZoom.value = it },
                            backPull = backProg,
                            // 首页第 5 行空白区横滑 = 切 dock：只换 tab，不碰当前月的分页
                            onSwitchTab = { d ->
                                router.selectTab((router.tab + d).coerceIn(0, TAB_COUNT - 1))
                            },
                            onReset = {
                                if (Pattern.of(settings.modeId).manualOnly) {
                                    store.saveMonth(pageYm.year, pageYm.monthValue, mutableMapOf())
                                    store.setActive(pageYm.year, pageYm.monthValue, true)
                                    reloadKey++
                                    snack = "已清空本月签到"
                                } else if (!store.isActive(pageYm.year, pageYm.monthValue)) {
                                    snack = "本月还没启用，先导入考勤表或自动全勤"
                                } else {
                                    store.saveMonth(
                                        pageYm.year, pageYm.monthValue,
                                        Engine.ensureMonth(pageYm, settings, mutableMapOf(), true)
                                    )
                                    store.setPatternMonth(pageYm.year, pageYm.monthValue, true)
                                    reloadKey++
                                    snack = "已按模板重排本月"
                                }
                            }
                        )
                        1 -> SettleTab(
                            summary = summary,
                            active = active,
                            warnings = warnings,
                            extras = extras,
                            settings = settings,
                            onSettings = onSettings,
                            onExtras = { list ->
                                store.saveExtras(pageYm.year, pageYm.monthValue, list)
                                extras = list
                            },
                            onImport = { importLauncher.launch(arrayOf("*/*")) },
                            taxOverride = store.taxOf(pageYm.year, pageYm.monthValue),
                            onTax = { v ->
                                store.setTax(pageYm.year, pageYm.monthValue, v)
                                reloadKey++
                            },
                            onAutoFull = { autoFull(pageYm) },
                            onOpenYear = { router.push(Sub.YEAR) }
                        )
                        2 -> PensionTab(settings = settings, onSettings = onSettings)
                        else -> MeTab(
                            settings = settings,
                            canImport = canImport,
                            person = curPerson,
                            peopleCount = people.size,
                            onPickPerson = { personPick = people },
                            onClearData = { clearOpen = true },
                            onOpen = { router.push(it) }
                        )
                    }
                }
            }
            if (s != null) {
                // 二级页平时是透明的（壁纸照旧透上来），只有手指拖返回时才补上实底：
                // 进度前 1/4 就化满，拖起来先是一层若有若无的底，再变成一张实卡
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // 系统预测返回在这台机器上只给 commit、不给 progress（日志 peak 恒 0.00），
                        // 所以二级页自己也接一条边缘右滑：手指往右拖，页面就跟着让开，松手过三成才真回去。
                        // 这条右滑始终在：这台机器系统预测返回不给 progress，真正好用的就是它。
                        // 实验室开关只决定「跟手预览」开不开 —— 关掉是划过去直接退，不是不能划。
                        .edgeSwipeBack(
                            onBack = { router.pop() },
                            onPull = { p ->
                                backActive.value = p > 0f
                                if (p < 0f) {
                                    val v = backProg.value
                                    if (backDragging[0]) {
                                        backDragging[0] = false
                                        Dbg.log("GEST", "page back release v=%.2f".format(v))
                                    }
                                    if (v > 0.30f) {
                                        router.pop()
                                    } else {
                                        // 没过阈值：弹回原位，不是硬跳
                                        backScope.launch {
                                            animate(
                                                initialValue = v,
                                                targetValue = 0f,
                                                animationSpec = tween(210, easing = FastOutSlowInEasing)
                                            ) { value, _ -> backProg.value = value }
                                        }
                                    }
                                } else {
                                    if (!backDragging[0]) {
                                        backDragging[0] = true
                                        Dbg.log("GEST", "page back drag start")
                                    }
                                    backProg.value = p
                                }
                            }
                        )
                        .graphicsLayer {
                            // 整页跟着手指走满一屏：拖到哪儿，底下那页就露到哪儿；
                            // 实验室里关掉「跟手」就原地不动，等松手直接退
                            val pv = if (settings.labPredictiveBack) backProg.value else 0f
                            translationX = pv * size.width
                        }
                ) {
                // 左边缘那一条被系统返回手势占着，手指还没进 App 就被吃掉（日志里一条
                // [GEST] page back 都没有就是这么回事）。系统允许 App 排除最多 200dp 高的一段，
                // 就把边缘中间这 200dp 挖出来给自研右滑用，两端仍旧交给系统返回。
                // 二级页自己的实底：不再让壁纸透上来（留 0.96，还看得见一点点壁纸，不至于像一堵白墙）
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pv = if (settings.labPredictiveBack) backProg.value else 0f
                            alpha = (pv * 4f).coerceIn(0f, 1f)
                        }
                        .background(Bg)
                )
                // 左边缘投影：贴着页面边缘最深，往外 24dp 化开；页面滑走时它跟着一起走
                Box(
                    Modifier
                        .fillMaxHeight()
                        .width(26.dp)
                        .offset(x = (-26).dp)
                        .graphicsLayer {
                            val pv = if (settings.labPredictiveBack) backProg.value else 0f
                            alpha = (pv * 4f).coerceIn(0f, 1f)
                        }
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0f),
                                    Color.Black.copy(alpha = 0.20f)
                                )
                            )
                        )
                )
                // alpha=0 的分页器仍然在命中树里（v2.45 那个穿透教训）：
                // 铺一层透明但会吃点击的底，把落到二级页空处的点击全部拦住
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                )
                val hostView = LocalView.current
                val dens = LocalDensity.current
                LaunchedEffect(s) {
                    // 右滑返回常设，所以这块必须一直挖出来，否则左边缘中间一段谁都收不到
                    if (android.os.Build.VERSION.SDK_INT >= 29) {
                        withFrameNanos {
                            val w = with(dens) { 72.dp.roundToPx() }
                            val h = with(dens) { 200.dp.roundToPx() }
                            val vh = hostView.height.coerceAtLeast(h * 2)
                            val top = (vh - h) / 2
                            hostView.systemGestureExclusionRects =
                                listOf(android.graphics.Rect(0, top, w, top + h))
                        }
                    }
                }
                androidx.compose.runtime.DisposableEffect(s) {
                    onDispose {
                        if (android.os.Build.VERSION.SDK_INT >= 29) {
                            hostView.systemGestureExclusionRects = emptyList()
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    // 右滑返回途中，这一页整体停手：不吃掉的话它会跟着上下滚，
                                    // 页面一边缩一边滑，看着像两个动作在打架
                                    if (backActive.value) e.changes.forEach { it.consume() }
                                }
                            }
                        }
                ) {
                when (s) {
                    Sub.SALARY -> SubSalary(settings, onSettings) { router.pop(); Unit }
                    Sub.YEAR -> YearStatsPage(
                        store = store,
                        settings = settings,
                        person = curPerson,
                        startYear = pageYm.year,
                        onBack = { router.pop(); Unit }
                    )
                    Sub.SHIFTS -> SubShifts(
                        settings = settings,
                        onSettings = onSettings,
                        renderYearCount = renderYears.size,
                        onOpenYears = { router.push(Sub.YEARS) },
                        canImport = canImport,
                        onImport = { importLauncher.launch(arrayOf("*/*")) },
                        onExport = { exportLauncher.launch("考勤_${pageYm.year}年${pageYm.monthValue}月.xlsx") },
                        onBack = { router.pop(); Unit }
                    )
                    Sub.LEAVES -> SubLeaves(
                        settings = settings,
                        onSettings = onSettings,
                        onBack = { router.pop(); Unit },
                        onSaved = { askRefresh = true }
                    )
                    Sub.RULES -> SubRules(
                        settings = settings,
                        onSettings = onSettings,
                        onBack = { router.pop(); Unit },
                        onReset = {
                            if (!store.isActive(pageYm.year, pageYm.monthValue)) snack = "本月还没录入，先导入考勤表"
                            else {
                                store.saveMonth(
                                    pageYm.year, pageYm.monthValue,
                                    Engine.ensureMonth(pageYm, settings, mutableMapOf(), true)
                                )
                                store.setPatternMonth(pageYm.year, pageYm.monthValue, true)
                                reloadKey++
                                snack = "已重排本月班次"
                            }
                        },
                        onPickAnchor = { pickDate = "anchor" },
                        onPickWorkStart = { pickDate = "work" }
                    )
                    Sub.PATTERN -> SubPattern(
                        settings = settings,
                        onBack = { router.pop(); Unit },
                        onBackup = { backupLauncher.launch("记班了备份_${java.time.LocalDate.now()}.json") },
                        onRestore = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                        onOpenRules = { router.push(Sub.RULES) },
                        onSwitch = { m ->
                            store.wipeMonths()
                            onSettings(
                                settings.copy(
                                    modeId = m.id,
                                    modeChosen = true,
                                    cycle = m.cycle ?: settings.cycle,
                                    anchor = m.anchor,
                                    hDay = m.defDayHours,
                                    hMid = m.defMidHours,
                                    hNight = m.defNightHours,
                                    tDay = "",
                                    tMid = "",
                                    tNight = ""
                                )
                            )
                            extras = emptyList()
                            people = store.allPeople()
                            reloadKey++
                            snack = "已切到${m.label}，历史月份已清空"
                            router.pop()
                        }
                    )
                    Sub.THEME -> SubTheme(settings, onSettings, onCards = { router.push(Sub.CARDS) }) {
                        router.pop(); Unit
                    }
                    Sub.CARDS -> SubCards(
                        settings = settings,
                        onSettings = onSettings,
                        onOpen = { t -> artTarget = t; router.push(Sub.CARDART) },
                        onBack = { router.pop(); Unit }
                    )
                    Sub.CARDART -> SubCardArt(
                        target = artTarget,
                        settings = settings,
                        onSettings = onSettings,
                        onCrop = { router.push(Sub.CROP) },
                        onBack = { router.pop(); Unit }
                    )
                    Sub.CROP -> SubCrop(
                        target = artTarget,
                        settings = settings,
                        onSettings = onSettings,
                        onBack = { router.pop(); Unit }
                    )
                    Sub.SFX -> SubSfx(settings, onSettings) { router.pop(); Unit }
                    Sub.LAB -> SubLab(settings, onSettings) { router.pop(); Unit }
                    Sub.YEARS -> SubYearRender(
                        years = renderYears,
                        hasRecords = { y -> store.hasYearRecord(y) },
                        onEnable = { y -> enableYear(y) },
                        onDisable = { y ->
                            store.clearYear(y)
                            store.removeRenderYear(y)
                            // 这一年已经算好的月份缓存也一起丢掉，不留在内存里
                            monthRecCache.keys.filter { it.startsWith("$y-") }.forEach { monthRecCache.remove(it) }
                            renderYears = store.renderYears
                            reloadKey++
                            snack = "$y 年的排班记录已清掉，日历回到只显示日期"
                        },
                        onBack = { router.pop(); Unit }
                    )
                    Sub.HOLIDAYS -> SubHolidayYears(
                        onBack = { router.pop(); Unit },
                        onChanged = { reloadKey++ }
                    )
                    Sub.LOGS -> SubLogs { router.pop(); Unit }
                    Sub.GUIDE -> SubGuide({ router.pop(); Unit }, onOpen = { router.push(it) })
                    Sub.ABOUT -> SubAbout(onBack = { router.pop(); Unit }, onOpen = { router.push(it) })
                    Sub.PRIVACY -> DocPage("隐私政策", { router.pop(); Unit }, PRIVACY_BLOCKS)
                    Sub.TERMS -> DocPage("用户协议", { router.pop(); Unit }, TERMS_BLOCKS)
                    Sub.LICENSES -> DocPage("开源许可", { router.pop(); Unit }, LICENSE_BLOCKS)
                    Sub.UPDATE -> SubUpdate { router.pop(); Unit }
                    Sub.DONATE -> SubDonate { router.pop(); Unit }
                    Sub.DISCLAIMER -> SubDisclaimer { router.pop(); Unit }
                }
                }
                }
            }
            }
        }
        // 第一次进 App 不默默按三班倒排：最后盖一层，让人自己选。
        // 放在 Scaffold 之后，否则会被月历和 dock 压在上面，糊成一片。
        if (!settings.modeChosen) {
            ModeChooser(
                current = settings.modeId,
                onPick = { m ->
                    store.wipeMonths()
                    onSettings(
                        settings.copy(
                            modeId = m.id,
                            modeChosen = true,
                            cycle = m.cycle ?: (if (m.manualOnly) settings.cycle else "休白中夜"),
                            anchor = LocalDate.now().toString(),
                            hDay = m.defDayHours,
                            hMid = m.defMidHours,
                            hNight = m.defNightHours,
                            tDay = "",
                            tMid = "",
                            tNight = ""
                        )
                    )
                    extras = emptyList()
                    people = store.allPeople()
                    reloadKey++
                }
            )
        }
    }

    askEarly?.let { y ->
        IosAlert(
            title = "要加载 $y 年的数据吗",
            body = "$y 年早于日历的默认范围（${com.shuaiqi.shiftpay.data.CalendarRange.yearFirst} 年起），平时不预加载，翻过去会卡。" +
                "确认后只把这一年算出来，班次、考勤、工资记录都不会被改动；本次打开期间再翻回这一年不再询问。",
            ok = "加载",
            onOk = {
                askEarly = null
                loadEarlyYear(y)
            },
            onDismiss = {
                // 取消：退回到分界线那一月，手停在哪里就停在哪里
                askEarly = null
                val i = months.indexOf(com.shuaiqi.shiftpay.data.CalendarRange.boundary)
                if (i >= 0) scope.launch { pager.animateScrollToPage(i) }
            }
        )
    }

    askYear?.let { y ->
        ApplyYearDialog(
            year = y,
            onDismiss = {
                // 点了取消（或按返回/点外面）：这一年今天不再问，别人年照常问
                store.suppressTipForYear(y)
                askYear = null
                snack = "这一年先只显示日期。要铺班次色块，去「班次管理 → 轮班渲染年份」开启"
            },
            onConfirm = { dontAskToday ->
                // 勾了「今天不再提示」= 今天所有年份都不再问
                if (dontAskToday) store.yearTipDay = LocalDate.now().toString()
                askYear = null
                enableYear(y)
            }
        )
    }

    if (exitAsk) {
        IosAlert(
            title = "要退出记班了吗",
            body = "排班、考勤和工资明细都存在本机，退出不会丢。下次打开还在这一页。",
            ok = "退出",
            onOk = {
                exitAsk = false
                act?.finish()
            },
            onDismiss = { exitAsk = false }
        )
    }

    loading?.let { LoadingVeil(it) }

    editing?.let { date ->
        DayEditDialog(
            date = date,
            rec = records[date],
            modeId = settings.modeId,
            leaves = settings.leaves,
            onDismiss = { editing = null },
            onConfirm = { newRec ->
                if (settings.sfxOn) Sfx.play(ctx, settings.sfxPath, settings.sfxStart)
                val m = records.toMutableMap()
                m[date] = newRec
                store.saveMonth(pageYm.year, pageYm.monthValue, m)
                store.setActive(pageYm.year, pageYm.monthValue, true)
                // 这一年只要动过一天，就自动按模板铺色块
                markYear(date.year)
                records = m
                editing = null
                reloadKey++
            },
            onClear = {
                // 删掉这一天的记录，并把本月从「按模板铺出来的月份」降级：
                // 否则重算时 ensureMonth 又会照循环把这一天补回来，等于没清
                val m = records.toMutableMap()
                m.remove(date)
                store.saveMonth(pageYm.year, pageYm.monthValue, m)
                store.setPatternMonth(pageYm.year, pageYm.monthValue, false)
                markYear(date.year)
                records = m
                editing = null
                reloadKey++
                snack = "${date.monthValue}月${date.dayOfMonth}日已清空，这个月不再自动按模板补"
            }
        )
    }

    pickDate?.let { which ->
        val init = if (which == "anchor")
            runCatching { LocalDate.parse(settings.anchor) }.getOrDefault(LocalDate.of(2026, 4, 1))
        else LocalDate.of(settings.workStartYear, settings.workStartMonth.coerceIn(1, 12), 1)
        DatePickDialog(init, onDismiss = { pickDate = null }) { d ->
            if (which == "anchor") onSettings(settings.copy(anchor = d.toString()))
            else onSettings(settings.copy(workStartYear = d.year, workStartMonth = d.monthValue))
            pickDate = null
        }
    }

    if (askActivate) {
        IosAlert(
            title = "本月还没录入",
            body = "${pageYm.year}年${pageYm.monthValue}月还没有实际工时，日历上只显示该上什么班。要开始手动录工时吗？",
            ok = "启用本月",
            onOk = {
                store.setActive(pageYm.year, pageYm.monthValue, true)
                askActivate = false
                reloadKey++
            },
            onDismiss = { askActivate = false }
        )
    }

    personPick?.let { list ->
        PersonPickerSheet(
            names = list,
            current = curPerson,
            onPick = { n ->
                personPick = null
                switchTo(n)
                snack = "已切到 $n"
            },
            onDismiss = { personPick = null }
        )
    }

    if (clearOpen) {
        ClearDataSheet(
            years = store.yearsWithData().ifEmpty { listOf(YearMonth.now().year) },
            hasMonth = { y, m -> store.peopleOfMonth(y, m).isNotEmpty() },
            onAsk = { t ->
                clearOpen = false
                clearAsk = t
            },
            onDismiss = { clearOpen = false }
        )
    }

    clearAsk?.let { t ->
        val (title, body) = when (t) {
            is ClearTarget.Month -> "删除 ${t.y}年${t.m}月？" to "这个月所有人的班次、工时、加班和收支都会删掉，删了不能恢复。"
            is ClearTarget.Year -> "删除 ${t.y}年全部月份？" to "${t.y}年所有月份的班次、工时、加班和收支都会删掉。"
            ClearTarget.All -> "删除所有月份数据？" to "本机保存的全部月份都会清空，只保留薪资架构、班次设置和外观。"
        }
        IosAlert(
            title = title,
            body = body,
            ok = "删除",
            destructive = true,
            onOk = {
                when (t) {
                    is ClearTarget.Month -> store.clearMonth(t.y, t.m)
                    is ClearTarget.Year -> store.clearYear(t.y)
                    ClearTarget.All -> store.clearAllMonths()
                }
                people = store.allPeople()
                if (people.isNotEmpty() && !people.contains(curPerson)) switchTo(people.first())
                clearAsk = null
                reloadKey++
                extras = emptyList()
                snack = "已删除"
            },
            onDismiss = { clearAsk = null }
        )
    }

    if (askRefresh) {
        IosAlert(
            title = "假期规则已保存",
            body = "要不要把已经导入的月份按新规则重算一遍？只重算从表格读进来的天，你手动改过的天不动。",
            ok = "立即刷新",
            onOk = {
                askRefresh = false
                val n = store.refreshAllMonths(settings)
                reloadKey++
                snack = if (n > 0) "已重算 $n 个月" else "没有可刷新的月份"
            },
            onDismiss = { askRefresh = false }
        )
    }

    pending?.let { res ->
        IosAlert(
            title = "覆盖本月数据？",
            body = "${res.year}年${res.month}月里 ${res.names.joinToString("、")} 已经有记录。导入会用表里的班次覆盖这些人的本月工时。",
            ok = "覆盖导入",
            onOk = { applyImport(res) },
            onDismiss = { pending = null }
        )
    }
}

// ---------------- 公共组件 ----------------

private enum class Sub(val title: String) {
    SALARY("薪资设置"),
    SHIFTS("班次管理"),
    LEAVES("假期符号"),
    RULES("排班规则"),
    PATTERN("工作模式"),
    THEME("主题设置"),
    CARDS("卡片样式"),
    CARDART("界面背景"),
    CROP("调整显示区域"),
    SFX("保存音效"),
    YEAR("年度统筹"),
    LAB("实验室"),
    YEARS("轮班渲染年份"),
    HOLIDAYS("年假期"),
    LOGS("运行日志"),
    GUIDE("使用指引"),
    ABOUT("关于应用"),
    PRIVACY("隐私政策"),
    TERMS("用户协议"),
    LICENSES("开源许可"),
    UPDATE("更新"),
    DONATE("打赏"),
    DISCLAIMER("免责声明")
}

/** 光斑：多段径向渐变把边缘自己软掉，不用 Modifier.blur（省掉每帧的离屏模糊） */
/** 背景：一层纯底色（或用户自己设的图）。不再默认铺渐变光斑 */
@Composable
private fun LiquidBackground(settings: Settings) {
    val p = LocalPalette.current
    val backdrop = LocalGlassBackdrop.current
    // 背景图层：玻璃卡片就从这张图里取「自己身后那一块」，采样质量/模糊由设置决定
    val layer = rememberGraphicsLayer()
    backdrop.layer = layer
    // 背景参数一变就标脏，下一帧重录（不然换主题、换背景图后玻璃里还是旧图）
    remember(p.bg, p.dark, settings.bgImage, settings.bgBlur, settings.bgDim) {
        backdrop.needsRecord = true
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .onSizeChanged { backdrop.needsRecord = true }
            .onGloballyPositioned { coords ->
                val pos = coords.positionInWindow()
                if (backdrop.origin != pos) backdrop.needsRecord = true
                backdrop.origin = pos
            }
            .glassBackdropLayer(backdrop)
    ) {
        // 这一帧先当「没图」处理；下面真解出图来了会再置 true（两个 SideEffect 同帧按序执行）
        SideEffect { backdrop.hasImage = false }
        // 自己设的背景图：模糊靠「先缩小再放大」做。
        // 不在大图上挂 RenderEffect/Modifier.blur——一屏 2800px 的纹理在多数 GPU 上按块算，
        // 块与块的接缝就是一道横贯屏幕的灰带，之前那些「灰色方块」就是这么来的。
        if (settings.bgImage.isNotBlank()) {
            // 模糊滑杆 0..24 分 5 档，跨档才重解一次，拖动时不反复解码
            val step = (settings.bgBlur / 6f).toInt().coerceIn(0, 4)
            val bmp by produceState<android.graphics.Bitmap?>(null, settings.bgImage, step) {
                value = withContext(Dispatchers.IO) {
                    runCatching {
                        val probe = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        android.graphics.BitmapFactory.decodeFile(settings.bgImage, probe)
                        if (probe.outWidth <= 0 || probe.outHeight <= 0) return@runCatching null
                        var sample = 1
                        val long = maxOf(probe.outWidth, probe.outHeight)
                        while (long / sample > 1440) sample *= 2
                        val full = android.graphics.BitmapFactory.decodeFile(
                            settings.bgImage,
                            android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                        ) ?: return@runCatching null
                        // 先真糊一遍，再缩到目标尺寸。
                        // 以前是「直接缩到 190 再放大」：放大时每个源像素摊成一大块，
                        // 看着就是像素画。模糊必须在缩小之前做，糊完的图再放大才是柔的。
                        val midR = 520f / maxOf(full.width, full.height).toFloat()
                        val mid = if (midR >= 1f) full else android.graphics.Bitmap.createScaledBitmap(
                            full,
                            (full.width * midR).toInt().coerceAtLeast(24),
                            (full.height * midR).toInt().coerceAtLeast(24),
                            true
                        )
                        val blurR = intArrayOf(0, 4, 8, 13, 20)[step]
                        val soft = if (blurR > 0) com.shuaiqi.shiftpay.core.Blur.soft(mid, blurR) else mid
                        val target = intArrayOf(1000, 860, 720, 600, 480)[step]
                        val ratio = target.toFloat() / maxOf(soft.width, soft.height).toFloat()
                        if (ratio >= 1f) soft else android.graphics.Bitmap.createScaledBitmap(
                            soft,
                            (soft.width * ratio).toInt().coerceAtLeast(24),
                            (soft.height * ratio).toInt().coerceAtLeast(24),
                            true
                        )
                    }.getOrNull()
                }
            }
            // 背景图是异步解码的：图到了要重录一遍，不然玻璃里永远是没图的那一版
            LaunchedEffect(bmp) { backdrop.needsRecord = true }
            val b = bmp
            // 大卡片要不要当玻璃（此页下面真有图），玻璃面板按这个选「纸」还是「玻璃」
            SideEffect { backdrop.hasImage = b != null }
            // 图没解出来（换过手机、文件被清）就什么都不压：绝不能只盖一层遮罩当背景
            if (b != null) {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    // High = 三次采样：放大时不会把每个源像素摊成一块方格
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            }
            val veil = if (p.dark) {
                Color.Black.copy(alpha = (0.18f + settings.bgDim * 0.78f).coerceIn(0f, 0.94f))
            } else {
                Color.White.copy(alpha = (0.08f + settings.bgDim * 0.80f).coerceIn(0f, 0.94f))
            }
            if (b != null) Box(Modifier.fillMaxSize().background(veil))
            if (b != null) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                (if (p.dark) Color.Black else Color.White).copy(alpha = 0.12f),
                                Color.Transparent,
                                (if (p.dark) Color.Black else Color.White).copy(alpha = 0.18f)
                            )
                        )
                    )
                )
            }
            return@Box
        }
        // 默认背景就是一层纯底色：不再画那三团渐变光斑。
        // 玻璃要透的是「真东西」，底色干净时层次交给卡片自己的 rim 和投影，不再靠背景堆色。
    }
}

/** 底部悬浮玻璃胶囊（iOS 26 液态玻璃 tab 栏）：图标 + 10 号字标签，选中项图标带淡蓝底 */
/**
 * 底部 dock：
 * - 常态：一颗宽扁的选中胶囊（形状照「复原」按钮那种圆角药丸），跟着选中的 tab 滑过去；
 * - 长按：胶囊长大、变透明，露出折射和彩虹衍射边，可以跟着手指在 dock 上左右跑，
 *   松手落在哪一格就切到哪一格。
 */
@Composable
private fun GlassTabBar(
    tab: Int,
    onSelect: (Int) -> Unit,
    // 设置页的预览用的是同一个 dock，但那里不能抢手势、也不该带导航栏留白
    interactive: Boolean = true,
    compact: Boolean = false
) {
    val p = LocalPalette.current
    val backdrop = LocalGlassBackdrop.current
    // dock 也要真采样：它面积最大，玻璃里透出来的背景一眼就能看出真假
    var dockPos by remember { mutableStateOf(Offset.Zero) }
    var dragX by remember { mutableStateOf<Float?>(null) }
    var hovered by remember { mutableIntStateOf(tab) }
    val dragging = dragX != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (compact) Modifier.padding(horizontal = 2.dp)
                else Modifier.navigationBarsPadding().padding(start = 36.dp, end = 36.dp, top = 6.dp, bottom = 10.dp)
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .pointerInput(interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { off ->
                        onSelect((off.x / (size.width / TAB_COUNT.toFloat())).toInt().coerceIn(0, TAB_COUNT - 1))
                    }
                }
                .pointerInput(interactive) {
                    if (!interactive) return@pointerInput
                    detectDragGesturesAfterLongPress(
                        onDragStart = { off ->
                            dragX = off.x.coerceIn(0f, size.width.toFloat())
                            hovered = (off.x / (size.width / TAB_COUNT.toFloat())).toInt().coerceIn(0, TAB_COUNT - 1)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val x = change.position.x.coerceIn(0f, size.width.toFloat())
                            dragX = x
                            hovered = (x / (size.width / TAB_COUNT.toFloat())).toInt().coerceIn(0, TAB_COUNT - 1)
                        },
                        onDragEnd = {
                            val target = hovered
                            dragX = null
                            onSelect(target)
                        },
                        onDragCancel = { dragX = null }
                    )
                }
        ) {
            val segW = constraints.maxWidth / TAB_COUNT.toFloat()
            // 磨砂颗粒预先烘成一张小位图：原来是每帧画 1500 个圆，
            // dock 一动（滑动收起、拖动胶囊）就是 1500 次 drawCircle，首页横滑会明显掉帧
            val grainImage = remember(p.dark) {
                val w = 720
                val h = 150
                val bmp = android.graphics.Bitmap.createBitmap(
                    w, h, android.graphics.Bitmap.Config.ARGB_8888
                )
                val cc = android.graphics.Canvas(bmp)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                paint.color = android.graphics.Color.WHITE
                val rnd = java.util.Random(20261222L)
                repeat(1500) {
                    val x = rnd.nextFloat() * w
                    val y = rnd.nextFloat() * h
                    val a = 0.03f + rnd.nextFloat() * 0.05f
                    paint.alpha = (((if (p.dark) a * 0.9f else a) * 255f).toInt()).coerceIn(0, 255)
                    cc.drawCircle(x, y, 1.9f, paint)
                }
                bmp.asImageBitmap()
            }
            val cx by animateFloatAsState(
                targetValue = dragX ?: (segW * (tab + 0.5f)),
                animationSpec = if (dragging) tween(0) else spring(dampingRatio = 0.66f, stiffness = 460f),
                label = "dockX"
            )
            // 胶囊留白照 Lumi 的 dock：条高 56、内容留白 4，指示块高 48、宽 = 段宽 − 8。
            // 拖动时整体再松 2dp。
            val density = LocalDensity.current
            val segDp = with(density) { segW.toDp() }
            val pillW by animateDpAsState(
                if (dragging) segDp - 6.dp else segDp - 8.dp,
                tween(140), label = "pillW"
            )
            val pillH by animateDpAsState(if (dragging) 50.dp else 48.dp, tween(140), label = "pillH")

            // dock 底：跟着「外观」换材质
            val look = LocalLook.current
            val dockShape = RoundedCornerShape(50)
            Box(
                Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { dockPos = it.positionInWindow() }
                    .then(
                        when (look) {
                            // 扁平：一条纯色条 + 细边，不透明
                            Look.FLAT -> Modifier
                                .clip(dockShape)
                                .background(if (p.dark) p.card else Color.White)
                                .border(1.dp, p.line, dockShape)
                            // 磨砂：原来的雾面 + 细颗粒
                            Look.FROST -> Modifier
                                .clip(dockShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            if (p.dark) lerp(p.bg, Color.White, 0.10f).copy(alpha = 0.72f)
                                            else Color.White.copy(alpha = 0.50f),
                                            if (p.dark) lerp(p.bg, Color.White, 0.03f).copy(alpha = 0.82f)
                                            else Color.White.copy(alpha = 0.42f)
                                        )
                                    )
                                )
                            // 液态玻璃：照 Lumi 的配方做——真采样背景、放大 6% 当透镜、白染色很淡（0.32−0.28×通透度）、
                            // 1px 轮廓光 + 底部内阴影 + 20dp 投影。不画扫掠彩虹，Lumi 的玻璃就是干净的
                            // 液态玻璃：照 Lumi 的 dock 做——真采样背景、染色用 Navigation 那一套参数、
                            // 投影 14dp / α0.065、边缘一圈 0.62 的轮廓光。不画扫掠彩虹，Lumi 的玻璃是干净的
                            Look.GLASS -> Modifier
                                .shadow(
                                    // Lumi: Shadow(radius = 14.dp, color = Black.copy(alpha = 0.065f))
                                    elevation = 14.dp,
                                    shape = dockShape,
                                    ambientColor = Color.Black.copy(alpha = 0.065f),
                                    spotColor = Color.Black.copy(alpha = 0.065f)
                                )
                                .clip(dockShape)
                                .drawBehind {
                                    val w = size.width
                                    val h = size.height
                                    val cr = h / 2f
                                    // 真采样：dock 身后那一条背景，放大一点边缘才有透镜感
                                    drawGlassSample(backdrop, dockPos, zoom = 1.05f)
                                    // 表面染色：Lumi 的三段 wash，顶上一档更亮、底部一条极淡的回光
                                    drawRoundRect(
                                        brush = lumiGlassWash(backdrop.tint, p.dark, 0.46f),
                                        cornerRadius = CornerRadius(cr, cr)
                                    )
                                    // 底部内阴影：玻璃的厚度压在下沿（Lumi InnerShadow 4dp / 0.04 的放大版）
                                    val shade = 6.dp.toPx()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = if (p.dark) 0.10f else 0.045f)
                                            ),
                                            startY = h - shade,
                                            endY = h
                                        ),
                                        topLeft = Offset(0f, h - shade),
                                        size = Size(w, shade)
                                    )
                                    // 1px 轮廓光：左上受光 0.62，右下淡下去
                                    val stroke = 1.dp.toPx()
                                    drawRoundRect(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.62f),
                                                Color.White.copy(alpha = 0.05f),
                                                Color.White.copy(alpha = if (p.dark) 0.26f else 0.40f)
                                            ),
                                            start = Offset.Zero,
                                            end = Offset(w, h)
                                        ),
                                        topLeft = Offset(stroke / 2f, stroke / 2f),
                                        size = Size(w - stroke, h - stroke),
                                        cornerRadius = CornerRadius(
                                            (cr - stroke / 2f).coerceAtLeast(0f),
                                            (cr - stroke / 2f).coerceAtLeast(0f)
                                        ),
                                        style = Stroke(width = stroke)
                                    )
                                }
                        }
                    )
                    .then(
                        if (look == Look.FROST) {
                            // 磨砂颗粒 + 顶部一层霜
                            Modifier.drawBehind {
                                drawImage(
                                    image = grainImage,
                                    dstSize = IntSize(
                                        size.width.roundToInt().coerceAtLeast(1),
                                        size.height.roundToInt().coerceAtLeast(1)
                                    )
                                )
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (p.dark) 0.10f else 0.22f),
                                            Color.Transparent
                                        ),
                                        endY = size.height * 0.55f
                                    )
                                )
                            }
                        } else Modifier
                    )
                    .then(
                        when (look) {
                            // 玻璃的边已经在上面一笔画完（斜向 rim），这里不再叠第二道描边
                            Look.GLASS -> Modifier
                            Look.FROST -> Modifier.border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (p.dark) 0.22f else 0.80f),
                                        Color.White.copy(alpha = if (p.dark) 0.06f else 0.30f)
                                    )
                                ),
                                dockShape
                            )
                            Look.FLAT -> Modifier
                        }
                    )
            )

            // 选中 / 拖动中的胶囊
            // 托起来拖动时它也是一块真玻璃：把身后那片背景采进来，边沿再折射一圈，
            // 染色压到几乎不留白——不然就是一块白塑料在 dock 上滑。
            var pillPos by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (cx - pillW.toPx() / 2f).roundToInt(),
                            ((56.dp - pillH).toPx() / 2f).roundToInt()
                        )
                    }
                    .size(pillW, pillH)
                    .onGloballyPositioned { pillPos = it.positionInWindow() }
                    .clip(RoundedCornerShape(50))
                    .then(
                        if (look == Look.GLASS && dragging) Modifier.drawBehind {
                            val w = size.width
                            val h = size.height
                            val cr = h / 2f
                            val boost2 = backdrop.strength.coerceIn(0.5f, 1.5f)
                            drawGlassSample(backdrop, pillPos, zoom = 1.06f)
                            val ring2 = (1.8f + 1.1f * boost2).dp.toPx().coerceAtMost(h * 0.30f)
                            val ringB2 = ring2 * 1.7f
                            fun rp(inset: Float) = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        Rect(inset, inset, w - inset, h - inset),
                                        CornerRadius(
                                            (cr - inset).coerceAtLeast(0.5f),
                                            (cr - inset).coerceAtLeast(0.5f)
                                        )
                                    )
                                )
                            }
                            if (w > ringB2 * 2.2f && ring2 > 0.4f) {
                                clipPath(rp(ringB2), ClipOp.Difference) {
                                    drawGlassSample(backdrop, pillPos, zoom = 1.10f + 0.04f * boost2)
                                }
                                clipPath(rp(ring2 * 0.85f)) {
                                    clipPath(rp(ring2 * 0.30f), ClipOp.Difference) {
                                        drawGlassSample(backdrop, pillPos, zoom = 1.16f + 0.05f * boost2)
                                    }
                                }
                            }
                        } else Modifier
                    )
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (dragging) {
                                    if (p.dark) p.blue.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.10f)
                                } else {
                                    lerp(p.blue, Color.White, if (p.dark) 0f else 0.86f)
                                        .copy(alpha = if (p.dark) 0.34f else 0.95f)
                                },
                                if (dragging) {
                                    if (p.dark) p.blue.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.04f)
                                } else {
                                    lerp(p.blue, Color.White, if (p.dark) 0f else 0.91f)
                                        .copy(alpha = if (p.dark) 0.26f else 0.78f)
                                }
                            )
                        )
                    )
            ) {
                // 顶部高光：玻璃的厚度
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.58f)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (dragging) 0.16f else 0.52f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // 彩虹衍射：常态很淡，托起来时明显
                Box(
                    Modifier
                        .fillMaxSize()
                        .border(
                            1.2.dp,
                            Brush.sweepGradient(
                                listOf(
                                    Color(0xFF6FD8FF).copy(alpha = if (dragging) 0.62f else 0.22f),
                                    Color(0xFFFF86DC).copy(alpha = if (dragging) 0.50f else 0.16f),
                                    Color.Transparent,
                                    Color(0xFFFFD86A).copy(alpha = if (dragging) 0.42f else 0.10f),
                                    Color(0xFF6FD8FF).copy(alpha = if (dragging) 0.62f else 0.22f)
                                )
                            ),
                            RoundedCornerShape(50)
                        )
                )
                // 扁平：一块实底盖住上面的高光和彩虹边，只留一个干净的主题色胶囊
                if (look == Look.FLAT) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(lerp(p.card, p.blue, if (p.dark) 0.34f else 0.20f))
                    )
                }
            }

            // 图标：跟着 hovered 亮起来
            Row(modifier = Modifier.fillMaxSize()) {
                DockIcon(IosTabIcon.Calendar, !dragging && tab == 0, dragging && hovered == 0, Modifier.weight(1f))
                DockIcon(IosTabIcon.Money, !dragging && tab == 1, dragging && hovered == 1, Modifier.weight(1f))
                DockIcon(IosTabIcon.Pension, !dragging && tab == 2, dragging && hovered == 2, Modifier.weight(1f))
                DockIcon(IosTabIcon.Person, !dragging && tab == 3, dragging && hovered == 3, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RowScope.DockIcon(
    glyph: IosTabIcon,
    selected: Boolean,
    hovered: Boolean,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    val active = selected || hovered
    val scale by animateFloatAsState(
        if (hovered) 1.14f else if (active) 1.04f else 1f,
        spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "dockScale"
    )
    val tint by animateColorAsState(if (active) p.blue else p.dim, tween(160), label = "dockTint")
    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) {
            IosTabGlyph(glyph, active, tint, 24.dp, halo = 0f)
        }
    }
}

// ---------------- 日历 ----------------

@Composable
private fun CalendarTab(
    months: List<YearMonth>,
    pager: PagerState,
    store: Store,
    settings: Settings,
    person: String,
    onPickPerson: () -> Unit,
    currentIndex: Int,
    // 热区起点：早于它的月份默认不算，等用户真翻过去再读
    renderYears: Set<Int> = emptySet(),
    currentRecords: Map<LocalDate, DayRecord>,
    currentRecordsYm: YearMonth? = null,
    recCache: MutableMap<String, Map<LocalDate, DayRecord>>? = null,
    recSig: Int = 0,
    onPickDate: (LocalDate) -> Unit,
    onImport: () -> Unit,
    onAutoFull: () -> Unit,
    onReset: () -> Unit,
    onScrollDy: ((Float) -> Unit)? = null,
    // 年视图状态提到外面受控：dock 里点「日历」要能把它关掉
    yearView: Boolean = false,
    onYearView: (Boolean) -> Unit = {},
    // 系统预测返回的拖动进度（0=没在拖，1=拖到底）：年视图靠它跟手缩回
    backPull: State<Float> = remember { mutableFloatStateOf(0f) },
    // 第 5 行空白区横滑切 dock：+1 = 下一页，-1 = 上一页
    onSwitchTab: (Int) -> Unit = {}
) {
    // 首帧只组合当前月：冷启动时别一上来就同时构建 3 个月的日历（约 900 个节点）。
    // 之后等 350ms（首帧稳定、字体与玻璃都画完）再放开邻页预组合；
    // 手指开始滑时也立刻放开，保证第一次滑动就有邻页在手。
    var spread by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(350)
        spread = 1
    }
    LaunchedEffect(pager.isScrollInProgress) {
        if (pager.isScrollInProgress) spread = 1
    }

    var menuOpen by remember { mutableStateOf(false) }
    var importHint by remember { mutableStateOf(false) }
    var shownYear by remember { mutableStateOf(months[pager.currentPage.coerceIn(0, months.lastIndex)].year) }
    val scope = rememberCoroutineScope()
    val ymNow = months[pager.currentPage.coerceIn(0, months.lastIndex)]

    // 换页用的淡入淡出：跨好几个月时立刻换页再淡进来，不做「一页页飞过去」的横向动画
    val reveal = remember { Animatable(1f) }

    // 换页：相邻月就正常滑过去，跨月太多就「淡出 → 瞬间换页 → 淡入」，
    // 免得 pager 一页页飞过去，那正是之前选完月份左右抖一下的原因
    fun jumpToIndex(i: Int) {
        scope.launch {
            if (abs(i - pager.currentPage) <= 1) {
                pager.animateScrollToPage(i)
            } else {
                reveal.animateTo(0f, tween(90))
                pager.scrollToPage(i)
                reveal.animateTo(1f, tween(190))
            }
        }
    }

    // 两条通道，各走各的时长和曲线：
    // 「手势」= 捏合 / 边缘拖回，手指还按在屏幕上，收尾必须极短，否则抬手指时画面还在磨；
    // 「点击」= 点「年」、点年视图里那一格，是主动动作，可以用长一点的那套，
    // 内容换位和 Q 弹都得让人看清楚。
    var elegantNext by remember { mutableStateOf(true) }

    fun gotoMonth(target: YearMonth) {
        // 目标可能在这一屏的月份范围外（年视图能翻到任意年），就贴到最近的一头
        val i = months.indexOf(target).let { if (it < 0) { if (target < months.first()) 0 else months.lastIndex } else it }
        elegantNext = true
        onYearView(false)
        jumpToIndex(i)
    }

    // 滚动方向上报给 dock：往上推内容就收起，往回滑就弹出来
    val scrollCb by rememberUpdatedState(onScrollDy)
    val scrollConn = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // 阈值放小：手一往上推就报，收起 / 复位交给上层按累计距离判断
                if (abs(available.y) > 0.3f) scrollCb?.invoke(available.y)
                return Offset.Zero
            }
        }
    }

    if (importHint) {
        IosSheet({ importHint = false }) {
            Text("导入本月考勤表", color = TextMain, style = IosType.title2)
            Spacer(Modifier.height(6.dp))
            Text("只认公司考勤系统导出的月度考勤表，不是工资条、也不是自己排的班表。", color = TextDim, style = IosType.footnote)
            Spacer(Modifier.height(12.dp))
            GlassPanel(radius = 16, refraction = false, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    HintLine("格式", "Excel：.xlsx / .xls")
                    HintLine("表一", "考勤表：一行一个人，日期分列；B7 之后才是人员")
                    HintLine("表二", "补贴表：用来对出当天上的是白班还是中班")
                    HintLine("符号", "白 / 中 / 8 / 12 / Z / T / N / △ 等按我的 → 假期规则换算")
                }
            }
            Spacer(Modifier.height(14.dp))
            IosButton("去选表格", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
                importHint = false
                onImport()
            }
            Spacer(Modifier.height(6.dp))
        }
    }

    // 捏合手势挂在整个日历区的最外层：月历里捏合进年视图，年视图里张开回月历。
    // 放在 Crossfade 外面，切视图时手势协程不会被重建，也就不会丢事件。
    // 月历 / 年视图不再用 Crossfade 硬切：两层叠在同一个画布上，靠 zoomProg（0=月历，1=年视图）
    // 同时做缩放和淡入淡出，中间不出现空白帧，观感就是镜头一路推过去（一镜到底）。
    // 实验室里关掉「一镜到底」时只保留淡入淡出（缩放权重归零），仍然不闪。
    val oneShot = settings.labOneShot
    var zoomProg by remember { mutableFloatStateOf(if (yearView) 1f else 0f) }
    // 「一镜到底」的落点：当前这一月在年视图里那一小格。
    // 尺寸和位置都不许估——估出来的落点会让月历卡缩到错误的地方，
    // 所以下面在布局里把顶栏/栅格的真实高度量出来，再用同一套矩形推两张层
    val curMonthIdx = (ymNow.monthValue - 1).coerceIn(0, 11)
    // 边缘右滑返回时手指拉出来的进度（左边缘拖动 = 把镜头拉回来）。
    // 系统预测返回给的是 backPull，自带返回手势给的是 dragPull，取两者大的那个。
    var dragPull by remember { mutableFloatStateOf(0f) }
    // 后台那层不收手势，靠「关掉它自己的滚动」而不是挪位置：
    // 挪位置会重排整层（pager + 三页日历），退出年视图时就是那一下卡。
    // pager 的 userScrollEnabled=false 之后，竖直位移它一点不碰，LazyColumn 直接接管。
    // 另外：过渡没走完之前两层都不收点击。淡出那 380ms 手指还按在屏幕上，
    // 下层若已经 enabled，抬手就会误触到下面的日期格子（用户反馈的「误触天色块」）。
    // 捏合越过半程后就不再跟手指了，剩下的交给动画；这个标记管「已经交出去了」
    var pinchCommitted by remember { mutableStateOf(false) }
    var monthHot by remember { mutableStateOf(!yearView) }
    var yearHot by remember { mutableStateOf(yearView) }
    var hotInit by remember { mutableStateOf(false) }
    LaunchedEffect(yearView) {
        if (!hotInit) { hotInit = true; return@LaunchedEffect }
        if (yearView) {
            monthHot = false; yearHot = false
            // 快通道 200ms 走完，再等 200 才放开点击就是「点不动」
            delay(if (elegantNext) 200L else 90L); yearHot = true
        } else {
            yearHot = false; monthHot = false
            delay(if (elegantNext) 430L else 230L); monthHot = true
        }
    }
    var yearBuilt by remember { mutableStateOf(yearView) }
    // 预热：月视图稳态里就把年历墙组合好（整层挪到屏幕外、alpha 0）。
    // 冷启动第一次捏合之所以卡在那一帧，就是要现组合整墙、现量字、现录一层全屏位图
    var wallWarm by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1100)
        wallWarm = true
    }
    val zoomScope = rememberCoroutineScope()
    val zoomJob = remember { arrayOfNulls<Job>(1) }
    // 过渡动画是否在跑。年历墙的竖向滚动挂在这个标记上：
    // 日志里每次捏合后面都跟一串 [YSCROLL]，就是手指还在屏上、列表已经在滚了
    var zoomBusy by remember { mutableStateOf(false) }
    fun zoomTo(target: Float, dur: Int, onDone: (() -> Unit)? = null) {
        zoomJob[0]?.cancel()
        zoomJob[0] = zoomScope.launch {
            zoomBusy = true
            try {
            animate(
                initialValue = zoomProg,
                targetValue = target,
                // 480ms 在 60Hz 上约 29 帧，30Hz 屏也有 14 帧，够看清曲线形状；
                // 关掉开关时才回到带缓动的淡入淡出
                animationSpec = tween(
                    dur,
                    // 曲线的四个控制点 x 必须递增：0 → 0.18 → 0.32 → 1。
                    // 上一版是 0.28 → 0.06，x 轴回折了，采样出来前段一顿一顿、末段又几乎不动，
                    // 眼睛读到的就是「线性 + 撞停」。这条是真·先快后慢，长尾收得软
                    easing = when {
                        !oneShot -> CubicBezierEasing(0.22f, 0.9f, 0.2f, 1f)
                        // 快通道：起步更冲、尾巴更短，200ms 里也要看得出减速，不能是匀速滑过去
                        !elegantNext -> CubicBezierEasing(0.12f, 0.96f, 0.22f, 1f)
                        // 优雅通道：同一形状但尾巴更长，内容换位和 Q 弹才有时间被看清
                        else -> CubicBezierEasing(0.18f, 0.89f, 0.32f, 1f)
                    }
                )
            ) { v, _ -> zoomProg = v }
            // 退场动画真的走完才拆：以前是调用的当下就拆，年历墙一帧内硬切消失，
            // 而月历卡那时还是全透明的，中间就露出半秒空屏（录屏里那段空白就是它）
            if (target <= 0f) yearBuilt = false
            onDone?.invoke()
            } finally {
                zoomBusy = false
            }
        }
    }
    LaunchedEffect(yearView, oneShot) {
        if (yearView) yearBuilt = true
        Dbg.log(
            "ZOOM", "yearView=$yearView oneShot=$oneShot from=%.2f monthHot=$monthHot yearHot=$yearHot menu=$menuOpen"
                .format(zoomProg)
        )
        // 进场前先让墙排一次版（只对优雅通道有意义：200ms 的通道等不起这一帧）
        if (yearView && oneShot && elegantNext) withFrameNanos { }
        val dur = when {
            !oneShot -> 190
            elegantNext -> 480
            else -> 200
        }
        Dbg.log("ZOOM", "dur=$dur elegant=$elegantNext")
        zoomTo(if (yearView) 1f else 0f, dur)
    }
    // 预测返回松手 / 取消时 backPull 会归零。若这一下真的退回了月历，就直接落位：
    // 否则年视图会先弹回 1 再动画回 0，看着像闪一下。
    val yvNow by rememberUpdatedState(yearView)
    LaunchedEffect(Unit) {
        var prev = 0f
        snapshotFlow { backPull.value }.collect { v ->
            if (prev > 0.02f && v <= 0.02f) {
                zoomJob[0]?.cancel()
                zoomProg = if (yvNow) 1f else 0f
                Dbg.log("ZOOM", "gesture end -> snap %.2f".format(zoomProg))
            }
            prev = v
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollConn)
            .calendarGestures(
                // 一镜到底开着的时候，捏合完全由 onPinch 接管：那一套按「进度」走，
                // 这里按「累计 58px」的老旁路必须关掉，否则它会抢在进度之前先切视图
                onShrink = {
                    if (!oneShot && !yearView) {
                        shownYear = ymNow.year
                        yearBuilt = true
                        onYearView(true)
                    }
                },
                onSpread = { if (!oneShot && yearView) onYearView(false) },
                onPinch = { r ->
                    if (oneShot) {
                        if (r < 0f) {
                            // 松手：还没越过半程就回弹
                            if (!pinchCommitted) {
                                val go = zoomProg > 0.5f
                                if (go) yearBuilt = true
                                elegantNext = false
                                if (go != yearView) {
                                    Dbg.log("GEST", "pinch end -> ${if (go) "year" else "month"}")
                                    onYearView(go)
                                } else zoomTo(if (go) 1f else 0f, 200)
                            }
                            pinchCommitted = false
                        } else if (!pinchCommitted) {
                            if (!yearBuilt) {
                                // 年历墙在第一次上报时才建，而且建的位置就是它最终该在的位置
                                shownYear = ymNow.year
                                yearBuilt = true
                            }
                            zoomJob[0]?.cancel()
                            dragPull = 0f
                            // 月历里合拢＝推镜头 0→1；年视图里张开＝拉镜头 1→0。
                            // 0.42：捏到快一半就到头，但手指只驱动前半程——
                            // 越过 50% 立刻交给动画，后半段手指再快也不会把画面一冲到底
                            val t = if (yearView) (r - 1f) / 0.42f else (1f - r) / 0.42f
                            val raw = if (yearView) 1f - t else t
                            zoomProg =
                                if (yearView) raw.coerceIn(0.5f, 1f) else raw.coerceIn(0f, 0.5f)
                            if ((!yearView && raw >= 0.5f) || (yearView && raw <= 0.5f)) {
                                pinchCommitted = true
                                val goYear = !yearView
                                if (goYear) yearBuilt = true
                                Dbg.log("GEST", "pinch commit -> ${if (goYear) "year" else "month"}")
                                // 状态立刻翻，动画只负责把剩下半程画完。
                                // 以前是等 420ms 动画结束再从回调翻：那段时间年历墙已经在屏幕上了，
                                // 但「当前视图」还是月历，手指往下一落就按月历处理，于是点不动、点不出来；
                                // 而且这条回调还会被别的动画取消掉，直接卡在半路
                                elegantNext = false
                                if (goYear != yvNow) onYearView(goYear)
                                else zoomTo(if (goYear) 1f else 0f, 200)
                            }
                        }
                    } else if (r >= 0f) {
                        // 关掉一镜到底时仍然让淡入淡出跟着手指走一点，观感不至于断层
                        val t = if (yearView) (r - 1f) / 0.42f else (1f - r) / 0.42f
                        zoomProg =
                            if (yearView) (1f - t).coerceIn(0f, 1f) else t.coerceIn(0f, 1f)
                    }
                }
            )
    ) {
        IosTopHaze(height = 210.dp)
      BoxWithConstraints(Modifier.fillMaxSize()) {
        // 两张层要共用同一个矩形，交接那一刻才严丝合缝：
        // 月历卡一路缩成「年历墙上这一月」那一格，年视图就从那一格一路长到全屏。
        // 高度都不写死，全部从布局里量（onSizeChanged 给的尺寸不受 graphicsLayer 缩放影响）
        val dens = LocalDensity.current
        var hActions by remember { mutableIntStateOf(0) }
        var hSwitch by remember { mutableIntStateOf(0) }
        var hYTop by remember { mutableIntStateOf(0) }
        var hYLabel by remember { mutableIntStateOf(0) }
        var hYBlock by remember { mutableIntStateOf(0) }
        val cardLayer = rememberGraphicsLayer()
        val cardRec = remember { booleanArrayOf(false) }
        val geoW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val geoH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        // 月历卡：左右各 16dp 内边距，卡高是定死的 MONTH_CARD_H，顶在第二行下面 6dp
        val cardW = (geoW - with(dens) { 32.dp.toPx() }).coerceAtLeast(1f)
        val cardH = with(dens) { MONTH_CARD_H.toPx() }.coerceAtLeast(1f)
        val cardCx = geoW / 2f
        val cardCy = hActions + hSwitch + with(dens) { 6.dp.toPx() } + cardH / 2f
        // 年视图那一格：年历墙左右各 8dp，3 列等分；行高就是一块小历的高度
        val blockW = ((geoW - with(dens) { 16.dp.toPx() }) / 3f).coerceAtLeast(1f)
        val blockH = (if (hYBlock > 0) hYBlock.toFloat() else with(dens) { 116.dp.toPx() }).coerceAtLeast(1f)
        val topH = if (hYTop > 0) hYTop.toFloat() else with(dens) { 104.dp.toPx() }
        val labelH = if (hYLabel > 0) hYLabel.toFloat() else with(dens) { 18.dp.toPx() }
        val blockCx = with(dens) { 8.dp.toPx() } + (curMonthIdx % 3 + 0.5f) * blockW
        // 年视图每一项的顶上还有 4dp 内边距，再往下才是年份标签行和那一行小历
        val blockCy = topH + with(dens) { 4.dp.toPx() } + labelH +
            (curMonthIdx / 3) * blockH + blockH / 2f
        // 进度只在 graphicsLayer 里读：读 state 会触发重建图层而不是重组整棵树，
        // 33 帧动画才不会每帧把月历和年历都重排一遍
        fun zoomZ(): Float {
            val pl = maxOf(backPull.value, dragPull)
            return if (pl > 0f) (1f - pl).coerceIn(0f, 1f) else zoomProg
        }
        // 非线性交给时间轴的缓动曲线，这里保持直给：
        // 以前「缓动曲线 + 抛物线」两层叠在一起，末段十几帧几乎不动，看着反而像匀速撞停
        fun zoomP(): Float = zoomZ()
        // 卡片只在前 52% 里走完「缩小 + 移位」：easeOutCubic 起步吃掉大半截距离，
        // 到 0.52 时正好压在年历墙那一格上，之后锁死不动。
        // 后面再叠一项 sin(π t) 的过冲——落进去的时候比格子略小一点再弹回来，这就是 Q 弹；
        // t=1 时它归零，最终位置和尺寸一像素不差
        fun landOf(p: Float): Float {
            val t = (p / 0.52f).coerceIn(0f, 1f)
            val e = 1f - (1f - t) * (1f - t) * (1f - t)
            return e + kotlin.math.sin(Math.PI * t).toFloat() * 0.06f
        }
        // 卡片此刻的缩放：落点就是年历墙那一格的尺寸，所以不再乘任何墙的缩放
        fun cardSx(p: Float): Float = (1f - (1f - blockW / cardW) * landOf(p)).coerceAtLeast(0.04f)
        fun cardSy(p: Float): Float = (1f - (1f - blockH / cardH) * landOf(p)).coerceAtLeast(0.04f)
        // 卡片内容什么时候从「月历页」换成「年历墙上那一格」：0.14 起换、0.34 换完。
        // 换完那一刻卡片已经贴在格子上（land≈0.96），所以两张是同一个东西的前后两态
        fun swapOf(p: Float): Float = ((p - 0.14f) / 0.20f).coerceIn(0f, 1f)
        // 双指在捏的时候，月历一律不收点击：跟手阶段 yearView 还是 false，
        // 那一段的点击原本还归月历管，手指一抬正好落在日期格上就是误触。
        // 用 derivedStateOf 是为了只在跨过这个阈值时重组一次，不是每帧
        val monthTouch by remember { derivedStateOf { monthHot && zoomProg <= 0.02f } }
        // 年历墙什么时候收竖向滚动：只在稳态（贴着 0 或贴着 1）。过渡途中一律锁，
        // 不然手指还按在屏上、列表已经在滚，就是「一边缩放一边滚」那种错位感
        val wallTouch by remember {
            derivedStateOf { !zoomBusy && (zoomP() <= 0.02f || zoomP() >= 0.999f) }
        }
        // 过渡途中（离开两端任意一端）把玻璃降级成纯色：这 200~480ms 里两张层同时在画，
        // 每帧还在变透明度，玻璃那几层渐变就是纯开销。用 derivedStateOf 只在一进一出时翻两次
        val glassFast by remember {
            derivedStateOf { zoomBusy || (zoomP() > 0.02f && zoomP() < 0.998f) }
        }
        LaunchedEffect(glassFast) { com.shuaiqi.shiftpay.ui.GlassPerf.fast = glassFast }
        // 两张层的绘制缓存：过渡时每帧只变 alpha 和缩放，不该让底下的内容重画。
        // 月历卡是玻璃 + 一整月 Canvas，年历墙是 12 块 Canvas——每帧重画就是掉帧的根源
        val wallLayer = rememberGraphicsLayer()
        val wallRec = remember { booleanArrayOf(false) }
        if (yearBuilt || wallWarm) {
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    // 先录一次，之后每帧只 draw 这张层；不走过渡或回到稳态就照常画
                    if (oneShot && zoomP() < 0.999f) {
                        if (!wallRec[0]) {
                            wallLayer.record { this@drawWithContent.drawContent() }
                            wallRec[0] = true
                        }
                        drawLayer(wallLayer)
                    } else {
                        if (wallRec[0]) wallRec[0] = false
                        drawContent()
                    }
                }
                .graphicsLayer {
                    // 预测返回 / 边缘拖动都由 pull 接管：手指往右拖，年视图一边缩一边淡出
                    val z = zoomZ()
                    val p = zoomP()
                    // 全程不缩放、不推近：墙一上来就是最终尺寸，只把不透明度推上去。
                    // 「从四周挤过来」就是缩放造成的——参考视频里年视图是「直接就在那儿」
                    scaleX = 1f; scaleY = 1f
                    translationY = 0f
                    if (oneShot) {
                        alpha = ((p - 0.02f) / 0.40f).coerceIn(0f, 1f)
                        // 预热后这层常驻（省下每次进出的组合开销），月视图稳态下整层挪出屏幕：
                        // 挪出去命中测试跟着失效，月历里的点击和滑动不会漏到下面的列表上
                        translationX = if (p <= 0.002f) -geoW * 40f else 0f
                    } else {
                        translationX = 0f
                        alpha = z
                    }
                }
        ) {
        // 年视图是一个连续的年份列表：上下滚就是滚轮一样一年接一年地过，
        // 不是「滑一下跳一年」。范围给到前后几十年，翻起来够用也够快。
        // 和月历分页同一个时间窗：能滚到的年份，点下去一定能跳过去
        val yFirst = com.shuaiqi.shiftpay.data.CalendarRange.earlyFirst
        val yLast = com.shuaiqi.shiftpay.data.CalendarRange.yearLast
        val listState = rememberLazyListState(
            initialFirstVisibleItemIndex = (shownYear - yFirst).coerceIn(0, yLast - yFirst) * 4
        )
        // 标题只跟着「第一项索引」走：用 derivedStateOf 收窄重组范围，
        // 滚动时不会把整个年视图连同手势一起重组（之前卡就卡在这）
        val topYear = remember(listState, yFirst) {
            derivedStateOf { yFirst + listState.firstVisibleItemIndex / 4 }
        }
        val years = remember(yFirst, yLast) { (yFirst..yLast).toList() }
        val gotoToday: () -> Unit = {
            val t = LocalDate.now()
            val yi = (t.year - yFirst).coerceIn(0, yLast - yFirst)
            val row = (t.monthValue - 1) / 3
            scope.launch { listState.animateScrollToItem(yi * 4 + row) }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val yp = LocalPalette.current
        val yBackdrop = LocalGlassBackdrop.current
        // 年视图不是卡片，是铺满屏的一整面「年历墙」：背景图在下面的时候，
        // 一月的数字、月份名、色块全压在画上，看不清。这里压一层跟主题深浅对应的雾——
        // 浅色盖白、深色盖近黑，只有真解出了背景图才需要
        if (yBackdrop.hasImage) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        if (yp.dark) Color(0xFF0B0B0D).copy(alpha = 0.80f)
                        else Color.White.copy(alpha = 0.78f)
                    )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .edgeSwipeBack(
                    onBack = { elegantNext = false; onYearView(false) },
                    // 跟手：手指往右拖，月历就一点点放大回来；松手拉过三成才真回去
                    onPull = { p ->
                        if (p < 0f) {
                            val v = dragPull
                            zoomJob[0]?.cancel()
                            zoomProg = (1f - v).coerceIn(0f, 1f)
                            dragPull = 0f
                            if (v > 0.32f) {
                                Dbg.log("GEST", "edge back commit v=%.2f".format(v))
                                elegantNext = false
                                onYearView(false)
                            } else {
                                Dbg.log("GEST", "edge back cancel v=%.2f".format(v))
                                elegantNext = false
                                zoomTo(1f, 200)
                            }
                        } else {
                            zoomJob[0]?.cancel()
                            dragPull = p
                        }
                    }
                )
        ) {
            YearTopBar(
                topYear = topYear,
                yFirst = yFirst,
                yLast = yLast,
                onStep = { shownYear = it },
                enabled = yearHot,
                onH = { hYTop = it }
            )
            // 点箭头时把列表滚过去；手指滚动本身不经过 shownYear
            LaunchedEffect(shownYear) {
                val target = ((shownYear - yFirst).coerceIn(0, yLast - yFirst)) * 4
                if (target != listState.firstVisibleItemIndex) {
                    // 只有「已经站在年视图里、用户点箭头换年」才走动画滚动。
                    // 进场途中和预热期间一律瞬时跳：否则刚张开就在屏幕上滑一整年，
                    // 看着像卡了一下，实际是列表在补位置
                    if (zoomProg < 0.99f) listState.scrollToItem(target)
                    else listState.animateScrollToItem(target)
                }
            }
            // 一年拆成 4 个 item（每行 3 个月）：单 item 变矮以后滚动时每帧只组合一行，
            // 不会一整年十二个月挤在一帧里铺开，滑动才跟得上手
            val sharedMeasurer = rememberTextMeasurer(cacheSize = 320)
            val today = remember { LocalDate.now() }
            // 诊断：这条列表到底有没有收到手指、有没有进入滚动
            LaunchedEffect(listState) {
                snapshotFlow { listState.isScrollInProgress to listState.firstVisibleItemIndex }
                    .collect { (run, idx) -> if (run) Dbg.detail("YSCROLL", "idx=$idx") }
            }
            LazyColumn(
                state = listState,
                // 不挂 userScrollEnabled = yearView（状态没跟上时整块会死），
                // 挂「稳态」：贴住 0 或 1 才收手，过渡里锁住
                userScrollEnabled = wallTouch,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val d = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            Dbg.detail("YDOWN", "x=%.0f y=%.0f".format(d.position.x, d.position.y))
                            // 进场动画还没跑完手指就落下了：立刻交出控制权，别让动画继续推。
                            // 退场途中不许这么干——那时候手指落下来是想滚月历的，
                            // 一个 tap 就把年视图弹回来，就是「点了反而更乱」
                            if (zoomJob[0]?.isActive == true && zoomProg > 0.5f) {
                                zoomJob[0]?.cancel()
                                zoomTo(1f, 120)
                            }
                            do {
                                val e = awaitPointerEvent(PointerEventPass.Final)
                            } while (e.changes.any { it.pressed })
                        }
                    },
                contentPadding = PaddingValues(bottom = 140.dp)
            ) {
                items(years.size * 4, key = { it }) { i ->
                    val y = years[i / 4]
                    YearBlock(
                        year = y,
                        current = ymNow,
                        onPick = { gotoMonth(it) },
                        row = i % 4,
                        measurer = sharedMeasurer,
                        today = today,
                        enabled = yearHot,
                        modeId = settings.modeId,
                        onLabelH = { if (i % 4 == 0) hYLabel = it },
                        onRowH = { hYBlock = it }
                    )
                }
            }
        }
            // 「今」绝对定位：固定在右侧约四成高处，不跟列表一起滚
            GlassPanel(
                radius = 24,
                elevation = 12,
                // 圆形按钮：扁平外观下也要正圆，不能被圆角矩形切成八角
                circle = true,
                sample = true,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    // 80% 屏高：再往下会压到年份列表最后一行
                    .padding(top = maxHeight * 0.80f - 24.dp, end = 18.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    // 年视图没打开时这层还叠在底下（alpha=0），点它等于点穿，所以要关掉
                    .clickable(enabled = yearHot) { gotoToday() }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("今", color = Blue, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        }
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // 这层不再整页缩放：缩的只有下面那张月历卡，顶栏和说明行各自淡掉。
                    // 这里只负责完全退场后把整层挪出屏——graphicsLayer 的位移同样参与命中测试，
                    // 这样它连「空手不消费但仍在命中树里」的机会都没有，且不触发布局
                    val z = zoomZ()
                    translationX = if (z > 0.999f) -8000.dp.toPx() else 0f
                    alpha = if (oneShot) 1f else (1f - (1f - (1f - z) * (1f - z)) * 1.20f).coerceIn(0f, 1f)
                }
        ) {
        Column(modifier = Modifier.fillMaxSize()) {
        // 第 1 行：功能按钮（人名 / 年 / 今 / ⋯）
        // 外面套 Box 只为量高度：一镜到底要把月历卡准确落到年视图那一格上
        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { hActions = it.height }
                .graphicsLayer { if (oneShot) alpha = (1f - zoomP() * 2.2f).coerceIn(0f, 1f) }
        ) {
        MonthActions(
            onYear = { shownYear = ymNow.year; elegantNext = true; onYearView(true) },
            onToday = {
                val t = YearMonth.now()
                val i = months.indexOf(t)
                if (i >= 0) jumpToIndex(i)
            },
            onMore = { menuOpen = true },
            enabled = monthTouch
        )
        }
        // 第 2 行：左右切换年月（点年月弹年份轮盘）
        // 月份标题自己读 pager.currentPage，滚动时只有这一小块重组
        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { hSwitch = it.height }
                .graphicsLayer { if (oneShot) alpha = (1f - zoomP() * 2.2f).coerceIn(0f, 1f) }
        ) {
        MonthSwitcher(
            pager = pager,
            months = months,
            enabled = monthTouch,
            tick = settings.wheelTick,
            // 轮盘选完：同一个月、换一年。翻过分界线时 askEarly 会自己弹出来问要不要加载
            onWheelPick = { y, m ->
                val i = months.indexOf(YearMonth.of(y, m))
                if (i >= 0) jumpToIndex(i)
            }
        )
        }
        // 第 3 行：固定高度的月历卡。只有这一块吃横滑 = 翻月，
        Box(
            Modifier
                .fillMaxWidth()
                .height(MONTH_CARD_H + 6.dp)
                .graphicsLayer {
                    // 一镜到底：就这一张卡在缩、在挪，顶栏和说明行不跟着缩（各自淡掉）。
                    // 落点就是年历墙那一格的矩形，墙不缩放，所以这里不用再换算墙的缩放
                    val p = zoomP()
                    if (oneShot) {
                        val land = landOf(p)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        scaleX = cardSx(p)
                        scaleY = cardSy(p)
                        translationX = land * (blockCx - cardCx)
                        // 落位途中先抬起来、再落下去，落地那一下还有 sin 那点过冲（在 landOf 里），
                        // 合起来就是「被拿起来、塞进格子、弹一下」
                        val t = (p / 0.52f).coerceIn(0f, 1f)
                        val lift = kotlin.math.sin(Math.PI * t).toFloat() * 10.dp.toPx()
                        val drop = kotlin.math.sin(2.0 * Math.PI * t).toFloat() * 2.5.dp.toPx() * (1f - t)
                        translationY = land * (blockCy - cardCy) - lift + drop
                        // 0.38 起退、0.64 退净：退之前它已经是那一格的放大版，所以看着是「那一格落定」
                        this.alpha = reveal.value * ((0.64f - p) / 0.26f).coerceIn(0f, 1f)
                    } else {
                        this.alpha = reveal.value
                    }
                }
        ) {
        // 内容 A：月历页。录一层，过渡时每帧只改它的 alpha，内容一次都不用重画
        Box(
            Modifier
                .matchParentSize()
                .drawWithContent {
                    val p = zoomP()
                    if (oneShot && p > 0.001f && p < 0.999f) {
                        if (!cardRec[0]) {
                            cardLayer.record { this@drawWithContent.drawContent() }
                            cardRec[0] = true
                        }
                        drawLayer(cardLayer)
                    } else {
                        if (cardRec[0]) cardRec[0] = false
                        drawContent()
                    }
                }
                .graphicsLayer { if (oneShot) alpha = 1f - swapOf(zoomP()) }
        ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            // 年视图展开时这层还叠在底下（alpha=0），它的拖动必须关掉：
            // 否则竖直划一下位移先被 pager 吃掉，年视图的列表就滚不动
            userScrollEnabled = monthTouch,
            // 首帧只组合当前页，撑过第一帧后再放开相邻页预组合：
            // 冷启动不用一上来就同时构建 3 个月的日历（约 900 个节点）。
            beyondViewportPageCount = spread,
            key = { months[it] }
        ) { page ->
            val m = months[page]
            val isCurrent = page == currentIndex
            MonthPage(
                ym = m,
                store = store,
                settings = settings,
                isCurrent = isCurrent,
                currentRecords = currentRecords,
                recordsYm = currentRecordsYm,
                recCache = recCache,
                recSig = recSig,
                onPick = onPickDate,
                enabled = monthTouch,
                bare = m.year !in renderYears && !store.isActive(m.year, m.monthValue)
            )
        }
        }
        // 内容 B：年历墙上「这一月」那一格。不是把月历页压小，而是直接把那一格搬过来、
        // 按 1/当前卡缩放 放大摆在卡片正中——卡缩到格子大小那一刻两张一像素不差地重合。
        // 所以后半程看到的就是年视图里的块，不再有色块被挤成一团，也没有「从四周挤过来」
        if (oneShot) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(with(dens) { blockW.toDp() }, with(dens) { blockH.toDp() })
                    .graphicsLayer {
                        val p = zoomP()
                        scaleX = 1f / cardSx(p)
                        scaleY = 1f / cardSy(p)
                        this.alpha = swapOf(p)
                    }
            ) {
                YearCellBlock(
                    year = ymNow.year,
                    month = ymNow.monthValue,
                    isCurrent = true,
                    modeId = settings.modeId,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        }
        // 第 4 行：节假日 / 农历 / 干支生肖
        MonthInfoCard(
            ym = ymNow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                // 它也属于「月视图」，一镜到底里必须跟着淡：以前没管它，
                // 年视图开到一半还能看见「农历 冬月十七」压在下半屏
                .graphicsLayer { if (oneShot) alpha = (1f - zoomP() * 2.2f).coerceIn(0f, 1f) },
            enabled = monthTouch
        )
        // 第 5 行：弹性空白。铺满到底，dock 再高也不会压住第 4 行；
        // 这一块横滑 = 切 dock 的 tab（月历只在第 3 行里翻月）
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .tabSwipe(enabled = monthTouch) { d -> onSwitchTab(d) }
        )
        }
        }
        IosDropMenu(menuOpen, { menuOpen = false }) {
            IosRow(
                "导入本月", value = "考勤表", chevron = true, height = 42.dp,
                onClick = { menuOpen = false; importHint = true }
            )
            IosRow(
                "自动全勤", value = "按工作日填满", chevron = true, height = 42.dp,
                onClick = { menuOpen = false; onAutoFull() }
            )
            IosRow(
                "按模板重排", value = "清空重来", last = true, height = 42.dp,
                onClick = { menuOpen = false; onReset() }
            )
        }
      }
    }
}

/**
 * 从左边缘往右滑 = 返回上一层，跟 iOS 的返回手势一个意思。
 * 只在 Final 阶段旁观、不消费事件：从边上起手才接管，从中间起手一律让给列表滚动。
 */
private fun Modifier.edgeSwipeBack(
    onBack: () -> Unit,
    // 跟手模式：拖动中回调 0..1 的进度，松手回调 -1f，去留由调用方判断。
    // 给了 onPull 就不再在拖过阈值时直接回调 onBack，否则画面会先跳一下。
    onPull: ((Float) -> Unit)? = null
): Modifier = composed {
    val cb by rememberUpdatedState(onBack)
    val pullCb by rememberUpdatedState(onPull)
    pointerInput(Unit) {
        val edge = 56.dp.toPx()
        val threshold = 72.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.position.x > edge) {
                // 不是从边上起手：把这一轮手势看完，不抢
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Final)
                    if (e.changes.none { it.pressed }) break
                }
                return@awaitEachGesture
            }
            var dx = 0f
            var fired = false
            // 拖到半个屏宽就算拉到底，手感上不会觉得「要拉很远」
            val span = (size.width * 0.55f).coerceAtLeast(1f)
            while (true) {
                val e = awaitPointerEvent(PointerEventPass.Final)
                val c = e.changes.firstOrNull { it.id == down.id } ?: break
                dx += c.position.x - c.previousPosition.x
                val pull = pullCb
                if (pull != null) {
                    pull((dx / span).coerceIn(0f, 1f))
                } else if (!fired && dx > threshold) {
                    fired = true
                    cb()
                }
                if (!c.pressed) break
            }
            if (pullCb != null) pullCb?.invoke(-1f)
        }
    }
}

/** 年视图顶栏：大号年份跟着滚动变，旁边是上一档/下一档年份 */
@Composable
private fun YearTopBar(
    topYear: State<Int>,
    yFirst: Int,
    yLast: Int,
    onStep: (Int) -> Unit,
    enabled: Boolean = true,
    onH: ((Int) -> Unit)? = null
) {
    val y = topYear.value
    Column(Modifier.onSizeChanged { onH?.invoke(it.height) }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 18.dp, end = 16.dp, top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$y",
                color = TextMain,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp
            )
            Spacer(Modifier.weight(1f))
            // 「今」不再放在顶栏：它已经改成绝对定位的悬浮圆（见年视图层），这里只留翻年箭头
            Spacer(Modifier.width(4.dp))
            IosRoundButton(34.dp, -1, TextMain, enabled) { onStep((y - 1).coerceIn(yFirst, yLast)) }
            Spacer(Modifier.width(8.dp))
            IosRoundButton(34.dp, 1, TextMain, enabled) { onStep((y + 1).coerceIn(yFirst, yLast)) }
        }
        Text(
            "上下滚动换年 · 右滑或返回键回月历",
            color = TextDim, style = IosType.caption2,
            modifier = Modifier.padding(start = 18.dp, bottom = 2.dp)
        )
    }
}

/** 年视图里的一年：一条细线 + 小年份，下面 12 个月的小历（只有日期，不画班次） */
@Composable
private fun YearBlock(
    year: Int,
    current: YearMonth,
    onPick: (YearMonth) -> Unit,
    row: Int,
    measurer: TextMeasurer,
    today: LocalDate,
    enabled: Boolean = true,
    // 传给小历，决定周六要不要跟着周日一起变蓝（单休/大小周只变周日）
    modeId: String = "cycle3",
    // 两处实测高度：年份标签行、一行小历。一镜到底的落点全靠它们定位
    onLabelH: ((Int) -> Unit)? = null,
    onRowH: ((Int) -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth().padding(top = if (row == 0) 4.dp else 0.dp)) {
        if (row == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .onSizeChanged { onLabelH?.invoke(it.height) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "$year",
                    color = if (year == current.year) Blue else TextDim.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .height(0.6.dp)
                        .background(Line.copy(alpha = 0.55f))
                )
            }
        }
        YearGrid(
            year = year, current = current, onPick = onPick,
            row = row, measurer = measurer, today = today, enabled = enabled,
            modeId = modeId, onRowH = onRowH
        )
    }
}

/**
 * 首页第 1 行：功能按钮区。
 *
 * 人名不再挂在这（换人改从「我的」里点卡片），这一行只留三颗圆钮：
 * 年视图、回到今天、更多。三颗都是同一套圆形玻璃，跟返回箭头、年视图顶栏一个样。
 */
@Composable
private fun MonthActions(
    onYear: () -> Unit,
    onToday: () -> Unit,
    onMore: () -> Unit,
    enabled: Boolean = true
) {
    val p = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 18.dp, end = 16.dp, top = 6.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左边空着给壁纸透气：原来这里是「人名 ▾」，换人挪去「我的」了
        Spacer(Modifier.weight(1f))
        GlassRoundIcon(
            size = 36.dp,
            tint = p.text,
            icon = Icons.Outlined.CalendarMonth,
            enabled = enabled,
            onClick = onYear
        )
        Spacer(Modifier.width(8.dp))
        // 「今」：一颗圆玻璃加一个字，跟年视图里那颗悬浮的「今」是同一个长相
        GlassPanel(
            radius = 18,
            refraction = false,
            elevation = 6,
            circle = true,
            sample = true,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled) { onToday() }
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "今",
                    color = if (enabled) p.blue else p.blue.copy(alpha = 0.4f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        GlassRoundIcon(
            size = 36.dp,
            tint = p.text,
            icon = Icons.Outlined.MoreHoriz,
            enabled = enabled,
            onClick = onMore
        )
    }
}

/**
 * 首页第 4 行：节假日 / 农历 / 干支生肖。
 *
 * 这些原来压在月历卡里，条数一变卡就跟着长一分；挪出来以后卡能定高，
 * 它们自己也就一行农历、两行节日，高度稳定。
 */
@Composable
private fun MonthInfoCard(
    ym: YearMonth,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val p = LocalPalette.current
    val fests = remember(ym, Calendar.versionState.value) { Calendar.festsIn(ym) }
    // 农历只认「今天」，不是当前翻到的那个月：读者想知道的是今天初几
    val lunar = remember { Lunar.of(LocalDate.now()) }
    // 外面再包一层：这个卡片必须和月历卡同样宽。
    // 之前只写 fillMaxWidth 时它被内容撑成了 wrap（右侧露出一条页面底色，看着像一条灰带）
    Box(modifier.fillMaxWidth()) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), radius = 16, refraction = false, elevation = 4) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("农历", color = TextDim, fontSize = 11.sp, modifier = Modifier.width(40.dp))
                Text(
                    lunar?.let { "${it.text} · ${it.ganZhi}年 · 属${it.zodiac}" }
                        ?: "2000—2098 年才有农历",
                    color = if (enabled) p.text else p.text.copy(alpha = 0.5f),
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.Top) {
                Text("节假日", color = TextDim, fontSize = 11.sp, modifier = Modifier.width(40.dp))
                Text(
                    when {
                        fests.isEmpty() && ym.year < com.shuaiqi.shiftpay.data.CalendarRange.HOLIDAY_FROM ->
                            "${ym.year} 年没有内置放假安排，周末按 2 倍算"
                        fests.isEmpty() -> "本月没有法定节假日"
                        else -> fests.joinToString("　") { f ->
                            "${f.from.monthValue}/${f.from.dayOfMonth}" +
                                (if (f.to != f.from) "—${f.to.monthValue}/${f.to.dayOfMonth}" else "") +
                                " ${f.name}" + if (f.estimated) "（推定）" else ""
                        }
                    },
                    color = if (enabled) p.text else p.text.copy(alpha = 0.5f),
                    fontSize = 12.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    }
}

/** 第 5 行空白区：横滑切 dock 的 tab。竖向和斜向都不认，免得跟别的手势打架 */
private fun Modifier.tabSwipe(enabled: Boolean = true, onSwitch: (Int) -> Unit): Modifier = composed {
    val cb by rememberUpdatedState(onSwitch)
    val en by rememberUpdatedState(enabled)
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var dx = 0f
            var dy = 0f
            while (true) {
                val e = awaitPointerEvent()
                val c = e.changes.firstOrNull { it.id == down.id } ?: break
                dx += c.position.x - c.previousPosition.x
                dy += c.position.y - c.previousPosition.y
                if (!c.pressed) break
            }
            if (!en) return@awaitEachGesture
            val th = 42.dp.toPx()
            // 得是明显的横划：横向位移过阈值，并且至少是竖向的 1.4 倍
            if (abs(dx) > th && abs(dx) > abs(dy) * 1.4f) cb(if (dx < 0f) 1 else -1)
        }
    }
}

/**
 * 第 2 行：左右两个圆按钮夹住年月，像 iOS 的「上个月/下个月」。
 * 点年月弹年份轮盘（轮盘左右滑切年，比一格一格按快多了）。
 */
@Composable
private fun MonthSwitcher(
    pager: PagerState,
    months: List<YearMonth>,
    // 年视图展开时这一排还叠在下面（alpha=0）：必须整排闭门，
    // 否则点年视图顶栏的箭头会顺带点开月历的「⋯」（用户反馈的穿透抽屉）
    enabled: Boolean = true,
    // 点年月弹年份轮盘：轮盘选完直接跳过去（早年限要不要加载由外面问）
    onWheelPick: (year: Int, month: Int) -> Unit = { _, _ -> },
    // 音效设置里的轮盘咔哒声
    tick: Boolean = true
) {
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()
    val idx = pager.currentPage.coerceIn(0, months.lastIndex)
    val ym = months[idx]
    var wheelOpen by remember { mutableStateOf(false) }
    if (wheelOpen) {
        YearWheelSheet(
            current = ym,
            firstYear = months.firstOrNull()?.year ?: ym.year,
            lastYear = months.lastOrNull()?.year ?: ym.year,
            onPick = { y, m ->
                wheelOpen = false
                onWheelPick(y, m)
            },
            onDismiss = { wheelOpen = false },
            enabled = enabled,
            tick = tick
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosRoundButton(38.dp, -1, p.text, enabled) {
            scope.launch {
                pager.animateScrollToPage((pager.currentPage - 1).coerceAtLeast(0))
            }
        }
        Spacer(Modifier.weight(1f))
        // 点年月直接弹轮盘，不用一格一格翻
        Text(
            "${ym.year}年${ym.monthValue}月",
            color = TextMain, style = IosType.headline,
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .clickable(enabled = enabled) { wheelOpen = true }
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Spacer(Modifier.weight(1f))
        IosRoundButton(38.dp, 1, p.text, enabled) {
            scope.launch {
                pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(months.lastIndex))
            }
        }
    }
}



/**
 * 年月选择：上面滚年份，下面 12 个月一格。
 * 只列「有数据范围」（months）里的年月，范围外的灰掉——免得跳到空白页。
 */
@Composable
private fun MonthPickerSheet(
    current: YearMonth,
    months: List<YearMonth>,
    onDismiss: () -> Unit,
    onPick: (YearMonth) -> Unit
) {
    val first = months.firstOrNull() ?: current
    val last = months.lastOrNull() ?: current
    var year by remember { mutableStateOf(current.year) }
    val minYear = first.year
    val maxYear = last.year

    IosSheet(onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("跳到", color = TextMain, style = IosType.title2)
            Spacer(Modifier.weight(1f))
            Text("${first.year}.${first.monthValue} 起", color = TextDim, style = IosType.caption2)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IosRoundButton(34.dp, -1, TextMain) { if (year > minYear) year-- }
            Spacer(Modifier.weight(1f))
            Text("$year 年", color = TextMain, style = IosType.headline)
            Spacer(Modifier.weight(1f))
            IosRoundButton(34.dp, 1, TextMain) { if (year < maxYear) year++ }
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            (1..12).chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { m ->
                        val target = YearMonth.of(year, m)
                        val enabled = target in first..last
                        val on = target == current
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    when {
                                        on -> Blue.copy(alpha = 0.16f)
                                        enabled -> LocalPalette.current.fill.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(enabled = enabled) { onPick(target) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$m 月",
                                color = when {
                                    on -> Blue
                                    enabled -> TextMain
                                    else -> TextDim.copy(alpha = 0.35f)
                                },
                                fontSize = 15.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                    // 最后一行只有 4 个，补齐保持等宽
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("今天 ${YearMonth.now().year}.${YearMonth.now().monthValue}", color = TextDim, style = IosType.caption2)
    }
}

@Composable
private fun HintLine(k: String, v: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
        Text(k, color = TextDim, style = IosType.footnote, modifier = Modifier.width(52.dp))
        Text(v, color = TextMain, style = IosType.footnote)
    }
}

@Composable
private fun MonthPage(
    ym: YearMonth,
    store: Store,
    settings: Settings,
    isCurrent: Boolean,
    currentRecords: Map<LocalDate, DayRecord>,
    recordsYm: YearMonth? = null,
    recCache: MutableMap<String, Map<LocalDate, DayRecord>>? = null,
    recSig: Int = 0,
    onPick: (LocalDate) -> Unit,
    enabled: Boolean = true,
    // 早于热区：不排班，只画日期
    bare: Boolean = false
) {
    val act = store.isActive(ym.year, ym.monthValue)
    // 这个月要不要按模板把空着的日子补出来：
    //   · 还没激活 —— 要。那是「下周、下个月该上什么班」的预览，日历不能空着；
    //   · 已激活，而且是导入 / 自动全勤 / 按模板重排出来的 —— 要；
    //   · 已激活，但只是手点了某一天改的 —— 不要。其余的格子就该空着，别替用户铺满。
    val fill = !act || store.isPatternMonth(ym.year, ym.monthValue)
    val fresh = isCurrent && recordsYm == ym && currentRecords.isNotEmpty()
    val cacheKey = "$ym|$recSig"
    val cached = recCache?.get(cacheKey)
    // 缓存没命中时不再在组合里同步排整月（首次进冷月 100ms 上下，正好卡在手停那一帧）。
    // 先在后台算，算完写回缓存并触发一次重组；开始这一两帧只画日期，不画色块。
    var computed by remember(cacheKey, act, fill) { mutableStateOf<Map<LocalDate, DayRecord>?>(null) }
    // 不补的月份直接读盘：一个月最多 31 条，同步解析也就零点几毫秒
    val plain = remember(cacheKey, fill) {
        if (!fill && act) store.loadMonth(ym.year, ym.monthValue).toMap() else null
    }
    LaunchedEffect(cacheKey, act, fill, bare, fresh, cached) {
        if (bare || !fill || fresh || cached != null || computed != null) return@LaunchedEffect
        val m = withContext(Dispatchers.Default) {
            Engine.ensureMonth(ym, settings, store.loadMonth(ym.year, ym.monthValue), act).toMap()
        }
        recCache?.put(cacheKey, m)
        computed = m
    }
    val recs: Map<LocalDate, DayRecord> = when {
        bare -> emptyMap()
        fresh -> currentRecords
        cached != null -> cached
        computed != null -> computed!!
        plain != null -> plain
        else -> emptyMap()
    }
    // 正在后台补排的月份：这一两帧按「裸日期」画，不能先铺一层空色块（看着像「这天没排班」）
    val filling = act && fill && !bare && !fresh && cached == null && computed == null
    // 月历卡自己的底图（主题设置 → 背景 → 月历卡图片），横滑的三页共用一份
    val monthImg = rememberCardArt(
        path = settings.monthBg,
        fx = settings.monthFx, fy = settings.monthFy, zoom = settings.monthZoom,
        veil = settings.cardVeil, enabled = settings.cardArtOn
    )
    // 页面只放日历本身：金额、说明都在结算页，节假日挪到首页第 4 行
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(6.dp))
        // 日历卡是整屏最大的一块玻璃：关掉折射的两个大径向渐变、阴影降一档，
        // 横滑时三页同时在场，这一层省下来的就是帧率
        CompositionLocalProvider(LocalCardBackdrop provides monthImg) {
        GlassPanel(
            modifier = Modifier.fillMaxSize(),
            radius = 18, refraction = false, elevation = 8
        ) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                MonthCalendar(
                    ym, recs, act, onPick,
                    modeId = settings.modeId, leaves = settings.leaves, enabled = enabled,
                    bare = bare || filling,
                    // 卡高要定死（第 3 行按固定高度装它）：节假日清单不再跟着条目数变长
                    festList = false
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Legend(settings.modeShifts())
                }
            }
        }
        }
    }
}

@Composable
private fun Legend(shifts: List<Shift> = listOf(Shift.DAY, Shift.MID, Shift.NIGHT, Shift.REST)) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        shifts.forEach { s ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                IosSwatch(shiftColor(s), 9.dp)
                Spacer(Modifier.width(5.dp))
                // 卡高是定死的（MONTH_CARD_H），这里按 10sp + 12sp 行高收着排，
                // 不然 11sp 的默认行高会把字的下沿顶出卡片底边，看着像被切了一半
                Text(
                    s.cn, color = TextDim,
                    style = IosType.caption2.copy(fontSize = 10.sp, lineHeight = 12.sp)
                )
            }
        }
    }
}

/**
 * 右上角「⋯」点开的下拉小抽屉：从按钮下方滑出来，点空白处收起。
 *
 * 必须用 Popup 而不是就地 Box(fillMaxSize)：首页/结算页的根是 Column，
 * 就地铺一个满屏 Box 会把整页挤下去（v2.49 点开抽屉整页空白就是这个）。
 * Popup 独立成层，不参与布局，也不受父级 clipping 影响。
 */
@Composable
private fun IosDropMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    width: Dp = 212.dp,
    topPadding: Dp = 58.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return
    var appear by remember { mutableStateOf(false) }
    // 记一笔：抽屉一打开就崩的话，运行日志里能看出崩在这一步
    LaunchedEffect(Unit) { Dbg.log("MENU", "drop menu open"); appear = true }
    val a by animateFloatAsState(if (appear) 1f else 0.001f, tween(140), label = "dropA")
    val dy by animateDpAsState(if (appear) 0.dp else (-10).dp, tween(180, easing = FastOutSlowInEasing), label = "dropY")
    val solid = Surface1
    val dark = LocalPalette.current.dark
    // 就地铺满，不做 Popup：Popup 另开一个窗口，事件绕开 Compose 的命中链（点顶栏能点穿到下面），
    // 窗口在页面重组/销毁时还容易把节点 detach 掉——点「⋯」直接闪退就是它。
    // 这层必须放在 Box 父级的最后一个子项，才会盖在内容之上。
    Box(Modifier.fillMaxSize()) {
        // 点空白处收起；这层同时把落到抽屉外的点击全部吃掉，不让它穿到日历格子上
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                // 内容区是边到边画的，先让过状态栏再把抽屉挂在按钮下面
                .statusBarsPadding()
                .padding(top = topPadding, end = 12.dp)
                .width(width)
                .offset(y = dy)
                .graphicsLayer { alpha = a }
        ) {
            GlassPanel(
                radius = 18, refraction = false, elevation = 26, fill = 1f,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 抽屉下面是整片日历，玻璃太透会看不清字：先铺一层近乎实心的底，
                // 玻璃只负责边缘高光和厚度，不再当“透光窗”
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            solid.copy(alpha = if (dark) 0.94f else 0.92f),
                            RoundedCornerShape(18.dp)
                        )
                )
                Column(Modifier.padding(vertical = 2.dp), content = content)
            }
        }
    }
}

/** 一格数字 + 下面一行小字，四个并排就是一条统计带 */
@Composable
private fun StatCell(value: String, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    Column(
        modifier = modifier.padding(start = if (first) 0.dp else 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = TextMain, style = IosType.body.copy(fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.height(2.dp))
        Text(label, color = TextDim, style = IosType.caption2)
    }
}

@Composable
private fun StatDivider() {
    Box(Modifier.width(1.dp).height(24.dp).background(Line))
}

// ---------------- 结算 ----------------

@Composable
private fun SettleTab(
    summary: MonthSummary?,
    active: Boolean,
    warnings: List<String>,
    extras: List<ExtraItem>,
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onExtras: (List<ExtraItem>) -> Unit,
    onImport: () -> Unit,
    taxOverride: Double?,
    onTax: (Double?) -> Unit,
    onAutoFull: () -> Unit,
    onOpenYear: () -> Unit
) {
    // 右上角一枚圆形玻璃按钮：点开是本月操作，年度统计也收在里面
    var menuOpen by remember { mutableStateOf(false) }
    var importHint by remember { mutableStateOf(false) }
    val yearEntry: @Composable RowScope.() -> Unit = {
        GlassRoundIcon(
            size = 38.dp,
            tint = Blue,
            icon = Icons.Outlined.MoreHoriz,
            onClick = { menuOpen = true }
        )
    }
    val settleMenu: @Composable ColumnScope.() -> Unit = {
        IosRow("年度统计", value = "全年汇总", chevron = true, height = 42.dp,
            onClick = { menuOpen = false; onOpenYear() })
        IosRow("导入本月", value = "考勤表", chevron = true, height = 42.dp,
            onClick = { menuOpen = false; importHint = true })
        IosRow("自动全勤", value = "按工作日填满", last = true, height = 42.dp,
            onClick = { menuOpen = false; onAutoFull() })
    }
    if (importHint) {
        IosSheet({ importHint = false }) {
            Text("导入本月考勤表", color = TextMain, style = IosType.title2)
            Spacer(Modifier.height(6.dp))
            Text("只认公司考勤系统导出的月度考勤表，不是工资条、也不是自己排的班表。", color = TextDim, style = IosType.footnote)
            Spacer(Modifier.height(12.dp))
            GlassPanel(radius = 16, refraction = false, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    HintLine("格式", "Excel：.xlsx / .xls")
                    HintLine("表一", "考勤表：一行一个人，日期分列；B7 之后才是人员")
                    HintLine("表二", "补贴表：用来对出当天上的是白班还是中班")
                    HintLine("符号", "白 / 中 / 8 / 12 / Z / T / N / △ 等按我的 → 假期规则换算")
                }
            }
            Spacer(Modifier.height(14.dp))
            IosButton("去选表格", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
                importHint = false
                onImport()
            }
            Spacer(Modifier.height(6.dp))
        }
    }
    if (!active || summary == null) {
        Box(Modifier.fillMaxSize()) {
        IosPage(title = "结算", subtitle = "没有实际工时就没有加班和补贴", trailing = yearEntry) {
            Spacer(Modifier.height(4.dp))
            Text(
                "当前是「${Pattern.of(settings.modeId).label}」。一键自动全勤会把这个月该上班的日子按正常班填上，之后还能逐天改；也可以直接导入公司考勤表。",
                color = TextDim, style = IosType.footnote,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(10.dp))
            IosButton("自动全勤", IosButtonStyle.Filled, Modifier.fillMaxWidth(), onClick = onAutoFull)
        }
        IosDropMenu(menuOpen, { menuOpen = false }, content = settleMenu)
        }
        return
    }

    val s = summary
    var adding by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<EditTarget?>(null) }
    var taxSheet by remember { mutableStateOf(false) }
    val save: (EditTarget, Double) -> Unit = { t, v ->
        when {
            t.key == "hourly" -> onSettings(settings.copy(fixedHourly = v))
            t.key == "mid" -> onSettings(settings.copy(midSub = v))
            t.key == "night" -> onSettings(settings.copy(nightSub = v))
            t.key == "hot" -> onSettings(settings.copy(hotSub = v))
            t.key == "special" -> onSettings(settings.copy(specialDeduct = v))
            t.key.startsWith("sub:") -> {
                val id = t.key.removePrefix("sub:")
                onSettings(settings.copy(subsidies = settings.subsidies.map {
                    if (it.id == id) it.copy(amount = v) else it
                }))
            }
            t.key.startsWith("so:") -> {
                val id = t.key.removePrefix("so:")
                onSettings(settings.copy(socialItems = settings.socialItems.map {
                    if (it.id == id) it.copy(amount = v) else it
                }))
            }
            t.key.startsWith("item:") -> {
                val id = t.key.removePrefix("item:")
                onSettings(settings.copy(items = settings.payItems.map {
                    if (it.id == id) it.copy(amount = v) else it
                }))
            }
        }
        target = null
    }
    Box(Modifier.fillMaxSize()) {
    IosPage(title = "结算", subtitle = "按当月实际工时逐项算给你看", trailing = yearEntry) {
        if (warnings.isNotEmpty()) {
            WarningCard(warnings)
            Spacer(Modifier.height(14.dp))
        }
        PayHero(s)
        Spacer(Modifier.height(18.dp))

        IosSection(
            header = "工时台账",
            footer = "工时和天数由日历自动统计。时薪可锁死，也可在薪资架构里留 0 跟着底薪走。"
        ) {
            IosRow("当月工作日", "${s.workDays} 天")
            EditRow(
                label = if (settings.fixedHourly > 0.0) "计薪时薪（自定）" else "计薪时薪（自动）",
                value = "¥${String.format("%.6f", s.hourly)}"
            ) {
                target = EditTarget(
                    "hourly", "固定计薪时薪",
                    "填了数，加班费就全按它算：1.5 倍 × 时薪、2 倍 × 时薪。填 0 = 还是按「底薪 ÷ (当月工作日 × 8)」自动算。",
                    settings.fixedHourly, max = 200.0, step = 0.5
                )
            }
            IosRow("应出勤工时", "${trim1(s.requiredHours)} h")
            IosRow("实际出勤工时", "${trim1(s.attendHours)} h")
            IosRow("出勤班次", "${s.shifts} 班", last = true)
        }

        IosSection(
            header = "加班与缺勤抵扣",
            footer = "缺额先抵 1.5 倍池，再抵 2 倍池，3 倍池不动。"
        ) {
            IosRow("1.5 倍池（工作日）", "${trim1(s.pool15)} h")
            Box(
                Modifier
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(GoldSoft)
            ) {
                IosRow("2 倍池（休息日 / 节假日）", "${trim1(s.pool20)} h", last = true)
            }
            Spacer(Modifier.height(2.dp))
            Box(
                Modifier
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(GoldDeep)
            ) {
                IosRow(
                    "3 倍池（法定当天）", "${trim1(s.pool30)} h",
                    labelColor = GoldInk, valueColor = GoldInk, last = true
                )
            }
            Spacer(Modifier.height(2.dp))
            IosRow("缺勤缺额 D", "${trim1(s.lack)} h", valueColor = Red)
            IosRow("抵扣后 1.5 倍", "${trim1(s.remain15)} h")
            IosRow("抵扣后 2 倍", "${trim1(s.remain20)} h")
            if (s.lackLeft > 0.001) {
                IosRow("仍未覆盖的缺额", "${trim1(s.lackLeft)} h", valueColor = Amber)
            }
            IosRow("加班费合计", "¥${String.format("%.2f", s.otPay)}", valueColor = Amber, last = true)
        }

        IosSection(
            header = "固定收入",
            footer = "带铅笔的行能点开改数字。夜班数、加班、缺勤是日历算出来的，要改回日历点那一天。"
        ) {
            settings.payItems.filter { it.kind == "in" }.forEach { it2 ->
                EditRow(it2.name, "¥${String.format("%.2f", it2.amount)}") {
                    target = EditTarget("item:${it2.id}", it2.name, "每月固定发，请假缺勤不打折", it2.amount)
                }
            }
            settings.subsidies.filter { it.kind == "in" }.forEach { it2 ->
                EditRow("${it2.name}", "¥${String.format("%.2f", it2.amount)}") {
                    target = EditTarget(
                        "sub:${it2.id}", it2.name,
                        "每月固定补贴，房补、交通补这类，请假也照发",
                        it2.amount
                    )
                }
            }
            if (settings.modeShifts().contains(Shift.MID)) {
                EditRow(
                    label = "中班 ${s.midCount} 个 × ¥${String.format("%.2f", settings.midSub)}",
                    value = "¥${String.format("%.2f", s.midPay)}"
                ) {
                    target = EditTarget(
                        "mid", "中班单价",
                        "只改每个中班补多少钱。中班个数是日历里数出来的 ${s.midCount} 个，改不了。",
                        settings.midSub, max = 300.0, step = 5.0
                    )
                }
            }
            if (settings.modeShifts().contains(Shift.NIGHT)) {
                EditRow(
                    label = "夜班 ${s.nightCount} 个 × ¥${String.format("%.2f", settings.nightSub)}",
                    value = "¥${String.format("%.2f", s.nightPay)}"
                ) {
                    target = EditTarget(
                        "night", "夜班单价",
                        "只改每晚补多少钱。夜班个数是日历里数出来的 ${s.nightCount} 个，改不了。",
                        settings.nightSub, max = 300.0, step = 5.0
                    )
                }
            }
            EditRow("高温补贴", "¥${String.format("%.2f", s.hotPay)}") {
                target = EditTarget(
                    "hot", "高温补贴",
                    "六到九月按这个数发；其他月份不计发，所以上面是 ¥0.00。",
                    settings.hotSub, max = 1500.0, step = 10.0
                )
            }
            // 自填的其他收入 / 支出并进这张卡：奖金、餐补、罚款、垫付都在这里直接加、直接删，
            // 不再单开一张「其他收入 / 支出」
            extras.forEach { e ->
                IosRow(
                    label = e.name,
                    value = (if (e.income) "+" else "−") + "¥" + String.format("%.2f", e.amount),
                    valueColor = if (e.income) Green else Red,
                    tail = {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { onExtras(extras.filterNot { it.id == e.id }) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, null, tint = TextDim, modifier = Modifier.size(13.dp))
                        }
                    }
                )
                IosDivider(16.dp)
            }
            if (extras.isEmpty()) {
                Row(
                    Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("奖金、餐补、罚款、垫付都能记一条", color = TextDim, style = IosType.footnote)
                }
                IosDivider(16.dp)
            }
            IosRow(
                label = "添加一条",
                labelColor = Blue,
                last = true,
                onClick = { adding = true },
                tail = {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Add, null, tint = Blue, modifier = Modifier.size(18.dp))
                }
            )
        }

        IosSection(
            header = "社保公积金",
            footer = "合计是各子项相加，去「薪资设置 → 社保公积金」拆开改。"
        ) {
            settings.socialItems.forEach { it2 ->
                EditRow("${it2.name}", "−¥${String.format("%.2f", it2.amount)}", valueColor = Red) {
                    target = EditTarget(
                        "so:${it2.id}", it2.name,
                        "社保公积金的一个子项，改这里等于在薪资设置里改同一个数",
                        it2.amount, max = 20000.0, step = 1.0
                    )
                }
            }
            IosRow(
                label = "社保公积金合计",
                value = "−¥${String.format("%.2f", settings.socialTotal)}",
                valueColor = Red,
                last = settings.payItems.none { it.kind == "out" }
            )
            settings.payItems.filter { it.kind == "out" }.forEach { it2 ->
                EditRow(it2.name, "−¥${String.format("%.2f", it2.amount)}", valueColor = Red) {
                    target = EditTarget("item:${it2.id}", it2.name, "个人缴纳部分，工资条上的数", it2.amount)
                }
            }
        }

        // 个税：能改，下面把算式一步一步摆出来
        IosSection(
            header = "个税（累计预扣）",
            footer = if (s.taxManual)
                "本月个税是你手填的 ¥${String.format("%.2f", s.tax)}，点这一行可以改回去按公式算。"
            else "按月累计预扣：累计应缴 − 之前各月已缴。点这一行可以手填本月个税（最高 100 万），手填后不再跟公式走。"
        ) {
            EditRow(
                label = "本月个税" + if (s.taxManual) "（手填）" else "（自动）",
                value = "−¥${String.format("%,.2f", s.tax)}",
                valueColor = Red
            ) { taxSheet = true }
            EditRow("专项附加扣除", "¥${String.format("%.2f", settings.specialDeduct)}") {
                target = EditTarget(
                    "special", "专项附加扣除",
                    "每月抵扣基数，影响算出来的个税，不直接扣钱",
                    settings.specialDeduct, max = 6000.0, step = 100.0
                )
            }
            IosRow("累计月份", "第 ${s.months} 个月")
            IosRow("累计收入", "¥${String.format("%,.2f", s.cumIncome)}")
            IosRow("累计减除费用", "¥${String.format("%,.2f", s.cumBase)}", last = false)
            IosRow("累计应纳税所得额", "¥${String.format("%,.2f", s.cumTaxable)}")
            IosRow(
                "适用税率",
                "${String.format("%.0f", s.taxRate * 100)}%　速算 ${String.format("%,.0f", s.taxQuick)}",
                last = true
            )
            // 算式：直接摊在下面，不弹窗
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    "累计应纳税所得 = 累计收入 − ${s.months} × (5000 + 社保 ${String.format("%.2f", settings.deductTotal)} + 专项 ${String.format("%.2f", settings.specialDeduct)})",
                    color = TextDim, style = IosType.caption2
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "= ${String.format("%,.2f", s.cumIncome)} − ${String.format("%,.2f", s.cumBase)} = ${String.format("%,.2f", s.cumTaxable)}",
                    color = TextMain, style = IosType.caption2
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "累计应缴 = ${String.format("%,.2f", s.cumTaxable)} × ${String.format("%.0f", s.taxRate * 100)}% − ${String.format("%,.0f", s.taxQuick)} = ${String.format("%,.2f", s.cumTaxable * s.taxRate - s.taxQuick)}",
                    color = TextMain, style = IosType.caption2
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "本月应缴 = 累计应缴 − 之前已缴 ${String.format("%,.2f", s.prevTax)} = ${String.format("%,.2f", (s.cumTaxable * s.taxRate - s.taxQuick - s.prevTax).coerceAtLeast(0.0))}",
                    color = TextMain, style = IosType.caption2
                )
            }
        }

        val inc = extras.filter { it.income }.sumOf { it.amount }
        val dec = extras.filterNot { it.income }.sumOf { it.amount }
        IosSection(header = "到手") {
            IosRow("其他收入", "+¥" + String.format("%.2f", inc), valueColor = Green)
            IosRow("其他支出", "−¥" + String.format("%.2f", dec), valueColor = Red)
            IosRow(
                label = "最终到手",
                value = "¥" + String.format("%,.2f", s.realPay + inc - dec),
                valueColor = Blue,
                last = true
            )
        }
    }
    IosDropMenu(menuOpen, { menuOpen = false }, content = settleMenu)
    }
    if (target?.key == "hourly") {
        HourlySheet(
            current = settings.fixedHourly,
            calcBase = settings.calcBase,
            baseHint = settings.payItems.firstOrNull { it.id == "base" }?.amount ?: settings.base,
            monthDays = settings.monthDays,
            onDismiss = { target = null },
            onConfirm = { locked, base, days ->
                onSettings(settings.copy(fixedHourly = locked, calcBase = base, monthDays = days))
                target = null
            }
        )
    } else target?.let { t ->
        EditValueSheet(
            title = t.title,
            hint = t.hint,
            initial = t.value,
            maxValue = t.max,
            stepValue = t.step,
            onDismiss = { target = null },
            onConfirm = { save(t, it) }
        )
    }
    if (adding) {
        AddExtraSheet(
            onDismiss = { adding = false },
            onAdd = { name, amount, income ->
                onExtras(extras + ExtraItem(System.currentTimeMillis(), name, amount, income))
                adding = false
            }
        )
    }
    if (taxSheet) {
        TaxSheet(
            current = taxOverride ?: s.tax,
            manual = taxOverride != null,
            auto = s.tax,
            onDismiss = { taxSheet = false },
            onConfirm = { v ->
                onTax(v)
                taxSheet = false
            },
            onAuto = {
                onTax(null)
                taxSheet = false
            }
        )
    }
}

/** 手填本月个税：最高 100 万，填完就不再跟公式走，也能一键回自动 */
@Composable
private fun TaxSheet(
    current: Double,
    manual: Boolean,
    auto: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
    onAuto: () -> Unit
) {
    var text by remember { mutableStateOf(if (manual) String.format("%.2f", current) else "") }
    val v = text.trim().replace(",", ".").toDoubleOrNull()
    val ok = v != null && v >= 0.0 && v <= 1_000_000.0
    IosSheet(onDismiss) {
        Text("本月个税", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text(
            "手填了就按你填的扣，不再走累计预扣；最高 100 万一个月。公式算出来是 ¥${String.format("%,.2f", auto)}。",
            color = TextDim, style = IosType.footnote
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.8f else 0.95f))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { input ->
                    val t = input.filter { it.isDigit() || it == '.' || it == ',' }
                    text = t.take(12)
                },
                singleLine = true,
                textStyle = TextStyle(color = Blue, fontSize = 19.sp, fontWeight = FontWeight.Medium),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(Blue),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) {
                            Text(
                                String.format("%.2f", auto),
                                color = TextDim.copy(alpha = 0.74f), fontSize = 16.sp, maxLines = 1
                            )
                        }
                        inner()
                    }
                }
            )
            Text("元", color = TextDim, style = IosType.footnote)
        }
        if (!ok && text.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("填 0 到 100 万之间的数", color = Red, style = IosType.caption2)
        }
        Spacer(Modifier.height(16.dp))
        IosButton("保存", IosButtonStyle.Filled, Modifier.fillMaxWidth(), enabled = ok) {
            v?.let { onConfirm(it.coerceIn(0.0, 1_000_000.0)) }
        }
        Spacer(Modifier.height(8.dp))
        IosButton(if (manual) "改回按公式自动算" else "取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) {
            if (manual) onAuto() else onDismiss()
        }
    }
}

/** 结算页可改的一项 */
private data class EditTarget(
    val key: String,
    val title: String,
    val hint: String,
    val value: Double,
    val max: Double = 0.0,
    val step: Double = 0.0
)

@Composable
private fun EditRow(
    label: String,
    value: String,
    valueColor: Color = TextDim,
    last: Boolean = false,
    onClick: () -> Unit
) {
    IosRow(
        label = label,
        value = value,
        valueColor = valueColor,
        last = last,
        onClick = onClick,
        tail = {
            Spacer(Modifier.width(7.dp))
            Icon(
                Icons.Outlined.Edit,
                contentDescription = "可修改",
                tint = TextDim.copy(alpha = 0.70f),
                modifier = Modifier.size(14.dp)
            )
        }
    )
}

@Composable
private fun EditValueSheet(
    title: String,
    hint: String,
    initial: Double,
    maxValue: Double = 0.0,
    stepValue: Double = 0.0,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    NumSheet(
        title = title, hint = hint, current = initial,
        min = 0.0,
        max = if (maxValue > 0.0) maxValue
        else when {
            initial > 6000 -> initial * 2.0
            initial > 1000 -> 6000.0
            else -> 2000.0
        },
        step = if (stepValue > 0.0) stepValue
        else when {
            initial > 6000 -> 50.0
            initial > 1000 -> 10.0
            initial > 100 -> 5.0
            else -> 1.0
        },
        suffix = "元", decimals = 2,
        onDismiss = onDismiss, onConfirm = onConfirm
    )
}

@Composable
private fun AddExtraSheet(onDismiss: () -> Unit, onAdd: (String, Double, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var income by remember { mutableStateOf(true) }
    IosSheet(onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("添加一条", color = TextMain, style = IosType.title2)
                Spacer(Modifier.height(3.dp))
                Text("写清楚是什么钱，月结时一眼能对", color = TextDim, style = IosType.footnote)
            }
        }
        Spacer(Modifier.height(12.dp))
        IosSection(header = "项目") {
            IosFieldRow("名称", name) { name = it }
            IosFieldRow("金额", amount, suffix = "元", last = true) { amount = it }
        }
        IosSection(header = "类型") {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                IosSegmented(
                    options = listOf("in" to "收入", "out" to "支出"),
                    selected = if (income) "in" else "out",
                    modifier = Modifier.fillMaxWidth()
                ) { income = it == "in" }
            }
        }
        Spacer(Modifier.height(4.dp))
        IosButton("添加", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            val v = amount.replace(",", ".").toDoubleOrNull() ?: 0.0
            if (name.isBlank() || v <= 0.0) return@IosButton
            onAdd(name.trim(), v, income)
        }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
private fun WarningCard(warnings: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Red.copy(alpha = 0.12f))
            .border(0.5.dp, Red.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text("待核对 ${warnings.size} 条", color = Red, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        warnings.take(5).forEach {
            Text("· $it", color = TextDim, style = IosType.caption)
        }
    }
}

/** 结算页的金额主卡：实发最大，应付在旁边 */
@Composable
private fun PayHero(s: MonthSummary) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), radius = 20) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text("预计实发", color = TextDim, style = IosType.footnote)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "¥", color = TextDim, fontSize = 22.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    String.format("%,.2f", s.realPay),
                    color = TextMain, fontSize = 42.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.2).sp, maxLines = 1
                )
            }
            Spacer(Modifier.height(14.dp))
            IosDivider(inset = 0.dp)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("应付工资", color = TextDim, style = IosType.caption2)
                    Spacer(Modifier.height(3.dp))
                    Text("¥${String.format("%.2f", s.shouldPay)}", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(Modifier.weight(1f)) {
                    Text("加班费", color = TextDim, style = IosType.caption2)
                    Spacer(Modifier.height(3.dp))
                    Text("¥${String.format("%.2f", s.otPay)}", color = Amber, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(Modifier.weight(1f)) {
                    Text("扣款合计", color = TextDim, style = IosType.caption2)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "−¥${String.format("%.2f", s.deduct + s.tax)}",
                        color = Red, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ---------------- 我的 ----------------

/**
 * 养老：按浙江 2025 口径，把「基础养老金 + 个人账户养老金」算给你看。
 * 参数都存进 Settings，换手机、重装都还在。
 */
@Composable
private fun PensionTab(settings: Settings, onSettings: (Settings) -> Unit) {
    var gender by remember(settings.pGender) { mutableStateOf(settings.pGender) }
    var birthY by remember(settings.pBirthY) { mutableStateOf(settings.pBirthY.toDouble()) }
    var birthM by remember(settings.pBirthM) { mutableStateOf(settings.pBirthM.toDouble()) }
    var years by remember(settings.pYears) { mutableStateOf(settings.pYears) }
    var index by remember(settings.pIndex) { mutableStateOf(settings.pIndex) }
    var account by remember(settings.pAccount) { mutableStateOf(settings.pAccount) }
    var point by remember(settings.pPoint) { mutableStateOf(settings.pPoint) }
    var delay by remember(settings.pFlex) { mutableStateOf(settings.pFlex) }

    fun save() = onSettings(
        settings.copy(
            pGender = gender,
            pBirthY = birthY.toInt(),
            pBirthM = birthM.toInt().coerceIn(1, 12),
            pYears = years,
            pIndex = index,
            pAccount = account,
            pPoint = point,
            pFlex = delay
        )
    )

    val r = Pension.calc(
        gender = gender,
        birthYear = birthY.toInt(),
        birthMonth = birthM.toInt().coerceIn(1, 12),
        paidYears = years,
        index = index,
        account = account,
        point = point,
        delayYears = delay
    )
    val retireYears = r.retireAge.toInt()
    val retireMonths = Math.round((r.retireAge - retireYears) * 12.0).toInt()
    val baseNow = settings.hourlyBase

    IosPage(title = "养老", subtitle = "基础养老金 + 个人账户，按浙江口径试算") {
        // 结果卡
        GlassPanel(modifier = Modifier.fillMaxWidth(), radius = 20) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                Text("预计每月养老金", color = TextDim, style = IosType.footnote)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "¥",
                        color = TextDim, fontSize = 20.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "%,.0f".format(r.total),
                        color = TextMain,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(6.dp))
                val ageText = "退休年龄 ${retireYears} 岁" + (if (retireMonths > 0) " ${retireMonths} 个月" else "")
                Text(
                    "$ageText　计发月数 ${String.format("%.1f", r.months)}　缴费 ${trim1(years)} 年",
                    color = TextDim, style = IosType.caption2
                )
                Spacer(Modifier.height(12.dp))
                IosDivider(inset = 0.dp)
                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    StatCell("¥${String.format("%,.0f", r.basePension)}", "基础养老金", Modifier.weight(1f), first = true)
                    StatDivider()
                    StatCell("¥${String.format("%,.0f", r.accountPension)}", "个人账户", Modifier.weight(1f))
                    StatDivider()
                    StatCell("${String.format("%.1f", index)}", "平均指数", Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        IosSection(header = "身份", footer = "男女退休年龄和延迟节奏不同，选对才算得准。") {
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("性别", color = TextMain, style = IosType.body)
                Spacer(Modifier.weight(1f))
                IosSegmented(
                    options = listOf("male" to "男", "f55" to "女干部", "f50" to "女工人"),
                    selected = gender,
                    modifier = Modifier.width(200.dp)
                ) { gender = it; save() }
            }
            IosDivider(16.dp)
            NumRow(
                label = "出生年份", value = birthY, suffix = "年", decimals = 0,
                min = 1950.0, max = 2010.0, step = 1.0,
                hint = "算退休年龄用", onValue = { birthY = it; save() }
            )
            NumRow(
                label = "出生月份", value = birthM, suffix = "月", decimals = 0,
                min = 1.0, max = 12.0, step = 1.0,
                hint = "延迟退休是按出生年月逐月推的，月份会影响退休时间",
                last = true, onValue = { birthM = it; save() }
            )
        }

        IosSection(
            header = "缴费情况",
            footer = "缴费年限填累计年数（含外地转入），账户余额在浙里办可查。"
        ) {
            NumRow(
                label = "累计缴费年限", value = years, suffix = "年", decimals = 2,
                min = 0.0, max = 45.0, step = 0.5,
                hint = "最低缴费年限 2030 年起逐年提高，从 15 年到 20 年",
                onValue = { years = it; save() }
            )
            NumRow(
                label = "平均缴费指数", value = index, suffix = "", decimals = 2,
                min = 0.6, max = 3.0, step = 0.05,
                hint = "按最低基数缴就是 0.6，按社平工资缴是 1.0，封顶 3.0",
                onValue = { index = it; save() }
            )
            NumRow(
                label = "个人账户储存额", value = account, suffix = "元", decimals = 0,
                min = 0.0, max = 600000.0, step = 1000.0,
                hint = "个人缴的 8% 都进这个账户，含利息",
                onValue = { account = it; save() }
            )
            IosRow(
                label = "按 8% 粗估账户",
                value = "≈ ¥${String.format("%,.0f", baseNow * 0.08 * 12 * years)}",
                valueColor = Blue,
                onClick = {
                    account = baseNow * 0.08 * 12 * years
                    save()
                }
            )
            NumRow(
                label = "退休时计发基数", value = point, suffix = "元", decimals = 0,
                min = 5000.0, max = 20000.0, step = 100.0,
                hint = "浙江 2025 年是 8433 元/月，每年会调；退休在几十年后，这里可以填你估的数",
                onValue = { point = it; save() }
            )
            NumRow(
                label = "弹性延迟", value = delay.toDouble(), suffix = "年", decimals = 0,
                min = 0.0, max = 3.0, step = 1.0,
                hint = "和单位协商最多延 3 年，延得越久计发月数越小、每月领得越多",
                last = true,
                onValue = { delay = it.toInt(); save() }
            )
        }

        IosSection(header = "算法") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    "① 基础养老金 =（计发基数 × a + 计发基数 × 平均指数）÷ 2 × 缴费年限 × 1%",
                    color = TextMain, style = IosType.caption2
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "= （${String.format("%,.0f", point)} × ${String.format("%.2f", r.indexFactor)} + ${String.format("%,.0f", point)} × ${String.format("%.2f", index)}）÷ 2 × ${trim1(years)} × 1% = ¥${String.format("%,.2f", r.basePension)}",
                    color = TextDim, style = IosType.caption2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "② 个人账户养老金 = 个人账户储存额 ÷ 计发月数 = ${String.format("%,.0f", account)} ÷ ${String.format("%.1f", r.months)} = ¥${String.format("%,.2f", r.accountPension)}",
                    color = TextMain, style = IosType.caption2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "③ 合计 = ① + ② = ¥${String.format("%,.2f", r.total)}／月",
                    color = TextMain, style = IosType.caption2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "退休年份约 ${r.retireYear} 年，当年要求的最低缴费年限 ${trim1(r.minYears)} 年" +
                        if (r.yearsEnough) "（已够）" else "（还差 ${trim1(r.minYears - years)} 年，届时不能按月领）",
                    color = if (r.yearsEnough) TextDim else Red,
                    style = IosType.caption2
                )
            }
        }

        IosSection(
            header = "几个容易搞错的点",
            footer = "只是估算，实际以社保核定为准。"
        ) {
            PensionNote("计发月数是「个人账户余额分多少个月发完」的意思，不是一个只能领这么多月——个人账户领完了，统筹基金接着发，养老金终身发放。")
            PensionNote("延迟退休：男 60→63，原 55 岁女 55→58，原 50 岁女 50→55，都是从 2025 年 1 月起按出生年月逐月推，不是一刀切。")
            PensionNote("缴费年限不够时有两种走法：继续缴到够，或转成居民养老保险；2030 年起最低年限从 15 年逐步提到 20 年。")
            PensionNote("1996 年前参加工作的还有过渡性养老金，要视同缴费年限，本页没算；有那段工龄的要去社保窗口核定。")
            PensionNote("多缴多得、长缴多得、晚退多得：多缴 1 年基础养老金多 1% 的计发比例，晚退 1 年计发月数还会变小。")
        }
    }
}

@Composable
private fun PensionNote(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(TextDim.copy(alpha = 0.74f))
        )
        Spacer(Modifier.width(9.dp))
        Text(text, color = TextDim, style = IosType.caption2)
    }
}

@Composable
private fun MeTab(
    settings: Settings,
    canImport: Boolean,
    person: String,
    peopleCount: Int,
    onPickPerson: () -> Unit,
    onClearData: () -> Unit,
    onOpen: (Sub) -> Unit
) {
    val mode = Pattern.of(settings.modeId)
    val accent = accentOf(settings.accent)
    val themeText = when (settings.themeMode) {
        "light" -> "浅色"
        "dark" -> "深色"
        else -> "自动"
    }

    IosPage(title = "我的", subtitle = "数据存在这台手机上，节假日每月自动更新") {
        if (canImport && person.isNotBlank() && peopleCount > 0) {
            ProfileCard(person, mode.label, peopleCount, onPickPerson)
            Spacer(Modifier.height(18.dp))
        }

        IosSection(header = "工资") {
            IosRow(
                "薪资设置",
                value = if (settings.fixed > 0) "固定项 ¥${String.format("%,.0f", settings.fixed)}" else "待填写",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.AccountBalanceWallet, Green) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.SALARY) }
            )
            IosRow(
                "班次管理",
                value = settings.modeShifts().joinToString(" / ") { it.cn },
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Schedule, Blue) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.SHIFTS) }
            )
            IosRow(
                "工作模式",
                value = mode.label,
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Work, Purple) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.PATTERN) }
            )
            IosRow(
                "假期符号",
                value = "${settings.leaves.size} 种",
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.DateRange, LEAVE_PAID) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.LEAVES) }
            )
        }

        IosSection(header = "数据") {
            IosRow(
                "清除月份数据",
                value = "按月 / 按年 / 全部",
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Delete, Red) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onClearData
            )
        }

        IosSection(header = "外观") {
            IosRow(
                "保存音效",
                value = if (!settings.sfxOn) "已关" else if (settings.sfxPath.isBlank()) "金币" else "自定义",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.VolumeUp, Green) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.SFX) }
            )
            IosRow(
                "主题设置",
                value = "$themeText · ${accent.name}",
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Palette, Amber) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.THEME) }
            )
        }

        IosSection(header = "节假日") {
            IosRow(
                "年假期",
                value = "${com.shuaiqi.shiftpay.data.CalendarRange.earlyFirst}—${com.shuaiqi.shiftpay.data.CalendarRange.yearLast}",
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Event, Red) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.HOLIDAYS) }
            )
        }

        IosSection(header = "实验室") {
            IosRow(
                "实验室",
                value = if (settings.labPredictiveBack && settings.labOneShot) "全开" else "部分关闭",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Event, Purple) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.LAB) }
            )
            IosRow(
                "运行日志",
                value = "发我排查用",
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Schedule, TextDim) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.LOGS) }
            )
        }

        IosSection(header = "关于") {
            IosRow(
                "使用指引",
                value = "三步上手",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Work, Green) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.GUIDE) }
            )
            IosRow(
                "关于应用",
                value = APP_VERSION,
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Restore, TextDim) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.ABOUT) }
            )
            IosRow(
                "请我喝杯茶",
                value = "打赏",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Payments, Amber) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.DONATE) }
            )
            IosRow(
                "免责声明",
                value = null,
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Filled.Warning, Red) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { onOpen(Sub.DISCLAIMER) }
            )
        }
    }
}

@Composable
private fun ProfileCard(
    name: String,
    modeLabel: String = "三班倒",
    peopleCount: Int = 1,
    onClick: (() -> Unit)? = null
) {
    val p = LocalPalette.current
    val shown = name.ifBlank { "自己" }
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        radius = 20
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(p.blue.copy(alpha = 0.16f))
                    .border(0.5.dp, p.blue.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(shown.take(1), color = Blue, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(shown, color = TextMain, style = IosType.headline)
                Spacer(Modifier.height(3.dp))
                Text("精密制造 · $modeLabel", color = TextDim, style = IosType.footnote)
            }
            if (onClick != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (peopleCount > 1) "共 $peopleCount 人" else "切换",
                        color = TextDim, style = IosType.footnote
                    )
                    Spacer(Modifier.width(4.dp))
                    IosChevron()
                }
            }
        }
    }
}

/** 清除数据的三种粒度 */
private sealed interface ClearTarget {
    data class Month(val y: Int, val m: Int) : ClearTarget
    data class Year(val y: Int) : ClearTarget
    data object All : ClearTarget
}

/** 人员气泡：圆形头像 + 名字，表里读到几个人就摆几个 */
@Composable
private fun PersonBubble(
    name: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(CircleShape)
                .background(if (selected) p.blue else p.blue.copy(alpha = 0.13f))
                .border(
                    0.5.dp,
                    if (selected) p.blue else p.blue.copy(alpha = 0.25f),
                    CircleShape
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.take(1),
                color = if (selected) Color.White else Blue,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            name,
            color = if (selected) TextMain else TextDim,
            fontSize = 12.5.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PersonPickerSheet(
    names: List<String>,
    current: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    IosSheet(onDismiss) {
        Text(if (names.isEmpty()) "还没有人员" else "选择人员", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(6.dp))
        Text(
            if (names.isEmpty()) "先在日历页导入一张考勤表，表头下面的姓名会自动出现在这里"
            else "应用里存了 ${names.size} 个人；每月数据按人分开存，点谁就切到谁的排班、加班和工资",
            color = TextDim, style = IosType.footnote
        )
        Spacer(Modifier.height(20.dp))
        names.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { n ->
                    PersonBubble(n, n == current, Modifier.weight(1f)) { onPick(n) }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(14.dp))
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** 清除面板：先选年，再点月份；或直接清整年、清全部 */
@Composable
private fun ClearDataSheet(
    years: List<Int>,
    hasMonth: (Int, Int) -> Boolean,
    onAsk: (ClearTarget) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalPalette.current
    var year by remember(years) { mutableIntStateOf(years.lastOrNull() ?: YearMonth.now().year) }

    IosSheet(onDismiss) {
        Text("清除月份数据", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(6.dp))
        Text("只删班次、工时、加班和收支；薪资架构、班次、外观都保留。导入的表格也是按人存在这台手机上的。", color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            years.forEach { y ->
                val on = y == year
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (on) p.blue else p.fill)
                        .clickable { year = y }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        "$y 年",
                        color = if (on) Color.White else TextMain,
                        fontSize = 14.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        for (rowStart in listOf(1, 4, 7, 10)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (m in rowStart until rowStart + 3) {
                    val has = hasMonth(year, m)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (has) p.blue.copy(alpha = 0.12f) else p.fill.copy(alpha = 0.6f))
                            .clickable(enabled = has) { onAsk(ClearTarget.Month(year, m)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${m}月",
                            color = if (has) Blue else TextDim.copy(alpha = 0.74f),
                            fontSize = 14.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(8.dp))
        IosButton("删除 $year 年全部", style = IosButtonStyle.Gray) {
            onAsk(ClearTarget.Year(year))
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(p.fill)
                .clickable { onAsk(ClearTarget.All) },
            contentAlignment = Alignment.Center
        ) {
            Text("删除全部月份", color = p.red, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------------- 二级页 ----------------

@Composable
private fun SubPage(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    IosPage(title = title, subtitle = subtitle, onBack = onBack, bottomSpace = 40.dp, content = content)
}

// ---------------- 年度统计在 YearStats.kt ----------------


@Composable
private fun SubSalary(settings: Settings, onSettings: (Settings) -> Unit, onBack: () -> Unit) {
    var items by remember(settings.payItems) { mutableStateOf(settings.payItems) }
    var subs by remember(settings.subsidies) { mutableStateOf(settings.subsidies) }
    var socials by remember(settings.socialItems) { mutableStateOf(settings.socialItems) }
    var mid by remember(settings.midSub) { mutableStateOf(settings.midSub) }
    var night by remember(settings.nightSub) { mutableStateOf(settings.nightSub) }
    var hot by remember(settings.hotSub) { mutableStateOf(settings.hotSub) }
    var special by remember(settings.specialDeduct) { mutableStateOf(settings.specialDeduct) }
    var fixedH by remember(settings.fixedHourly) { mutableStateOf(settings.fixedHourly) }
    var calcBaseNew by remember(settings.calcBase) { mutableStateOf(settings.calcBase) }
    var monthDaysNew by remember(settings.monthDays) { mutableStateOf(settings.monthDays) }
    var formulaOpen by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf<String?>(null) }
    var socialOpen by remember { mutableStateOf(false) }

    val income = items.filter { it.kind == "in" }
    val extraDeduct = items.filter { it.kind == "out" }
    val incomeSum = income.sumOf { it.amount }
    val subsSum = subs.sumOf { it.amount }
    val socialSum = socials.sumOf { it.amount }
    val baseNow = income.firstOrNull { it.id == "base" }?.amount ?: settings.hourlyBase
    val autoH = Engine.autoHourly(baseNow, settings.monthDays)
    val showH = if (fixedH > 0.0) fixedH else autoH

    fun setAmount(list: List<PayItem>, id: String, v: Double) =
        list.map { if (it.id == id) it.copy(amount = v) else it }

    SubPage("薪资架构", onBack) {
        IosSection(
            header = "薪资架构",
            footer = "只放工资性的固定部分，加起来 ¥${String.format("%,.2f", incomeSum)}，请假缺勤都不打折。补贴、社保拆到下面单独两栏。"
        ) {
            income.forEachIndexed { i, it ->
                PayItemRow(
                    name = it.name,
                    amount = it.amount,
                    hint = "每月固定发的一笔，请假缺勤都不打折",
                    onName = { n -> items = items.map { x -> if (x.id == it.id) x.copy(name = n) else x } },
                    onAmount = { v -> items = setAmount(items, it.id, v) },
                    onDelete = { items = items.filterNot { x -> x.id == it.id } },
                    last = i == income.lastIndex
                )
            }
            if (income.isEmpty()) IosRow("还没有固定收入项", labelColor = TextDim, last = true)
            if (extraDeduct.isNotEmpty()) {
                extraDeduct.forEachIndexed { i, it ->
                    PayItemRow(
                        name = it.name,
                        amount = it.amount,
                        color = Red,
                        hint = "每月固定扣的一笔，直接从应付里减",
                        onName = { n -> items = items.map { x -> if (x.id == it.id) x.copy(name = n) else x } },
                        onAmount = { v -> items = setAmount(items, it.id, v) },
                        onDelete = { items = items.filterNot { x -> x.id == it.id } },
                        last = false
                    )
                }
            }
            IosRow(
                label = "添加收入项",
                labelColor = Blue,
                last = true,
                onClick = { adding = "in" },
                tail = {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Add, null, tint = Blue, modifier = Modifier.size(18.dp))
                }
            )
        }

        IosSection(
            header = "补贴",
            footer = "房租、交通这类每月固定发的放这里；夜班、高温按个数或月份自动算。"
        ) {
            subs.forEachIndexed { i, it ->
                PayItemRow(
                    name = it.name,
                    amount = it.amount,
                    hint = "每月固定发的补贴",
                    onName = { n -> subs = subs.map { x -> if (x.id == it.id) x.copy(name = n) else x } },
                    onAmount = { v -> subs = subs.map { x -> if (x.id == it.id) x.copy(amount = v) else x } },
                    onDelete = { subs = subs.filterNot { x -> x.id == it.id } },
                    last = false
                )
            }
            if (subs.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("补贴合计", color = TextDim, style = IosType.footnote)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "¥${String.format("%,.2f", subsSum)}",
                        color = Green, fontSize = 14.sp, fontWeight = FontWeight.Medium
                    )
                }
                IosDivider(16.dp)
            }
            NumRow(
                label = "中班 / 个", value = mid, min = 0.0, max = 300.0, step = 5.0,
                hint = "每个中班补多少，跟日历里数出来的中班个数相乘", onValue = { mid = it }
            )
            NumRow(
                label = "夜班 / 个", value = night, min = 0.0, max = 300.0, step = 5.0,
                hint = "每晚补多少，跟日历里数出来的夜班个数相乘", onValue = { night = it }
            )
            NumRow(
                label = "高温 6—9 月", value = hot, min = 0.0, max = 1500.0, step = 10.0,
                hint = "只在六到九月发，其他月份不计",
                last = true,
                onValue = { hot = it }
            )
            IosRow(
                label = "添加补贴项",
                labelColor = Blue,
                last = true,
                onClick = { adding = "sub" },
                tail = {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Add, null, tint = Blue, modifier = Modifier.size(18.dp))
                }
            )
        }

        // 社保公积金：手风琴，点开才看到子项，合计跟着子项走
        IosSection(
            header = null,
            footer = "合计 ¥${String.format("%,.2f", socialSum)} 直接进扣款，也进个税的社保扣除。子项按你工资条拆，养老 / 医疗 / 失业 / 工伤 / 生育 / 公积金都能单独改。"
        ) {
            AccordionCard(
                title = "社保与公积金",
                trailing = "¥${String.format("%,.2f", socialSum)}",
                subtitle = "${socials.size} 个子项 · 点开改明细",
                expanded = socialOpen,
                onToggle = { socialOpen = !socialOpen }
            ) {
                socials.forEachIndexed { i, it ->
                    PayItemRow(
                        name = it.name,
                        amount = it.amount,
                        color = Red,
                        hint = "个人缴纳部分，按工资条上的数填",
                        onName = { n ->
                            socials = socials.map { x -> if (x.id == it.id) x.copy(name = n) else x }
                        },
                        onAmount = { v ->
                            socials = socials.map { x -> if (x.id == it.id) x.copy(amount = v) else x }
                        },
                        onDelete = { socials = socials.filterNot { x -> x.id == it.id } },
                        last = i == socials.lastIndex
                    )
                }
                Row(
                    Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("合计", color = TextDim, style = IosType.footnote)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "¥${String.format("%,.2f", socialSum)}",
                        color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                IosDivider(16.dp)
                IosRow(
                    label = "添加子项",
                    labelColor = Blue,
                    last = true,
                    onClick = { adding = "social" },
                    tail = {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.Add, null, tint = Blue, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }

        IosSection(header = "个税", footer = "按累计预扣法算。结算页能改当月数值，也能看算式。") {
            NumRow(
                label = "专项附加扣除", value = special, min = 0.0, max = 6000.0, step = 100.0,
                hint = "算个税用的月抵扣额，不直接从工资里扣", last = true, onValue = { special = it }
            )
        }

        IosSection(
            header = "小时薪资",
            footer = if (fixedH > 0.0)
                "现在是自定的 ¥${String.format("%.4f", fixedH)}/小时，加班费不受底薪影响；点开可以改回按底薪算。"
            else "按公式：¥${String.format("%,.2f", baseNow)} ÷ 8 ÷ ${trim2(settings.monthDays)} = ¥${String.format("%.4f", autoH)}/小时。点开可改底薪和天数。"
        ) {
            IosRow(
                label = "当前小时薪资",
                value = "¥${String.format("%.4f", showH)}/h",
                valueColor = TextMain,
                height = 52.dp,
                last = true,
                onClick = { formulaOpen = true },
                tail = {
                    Spacer(Modifier.width(7.dp))
                    Icon(
                        Icons.Outlined.Edit, contentDescription = "可修改",
                        tint = TextDim.copy(alpha = 0.70f), modifier = Modifier.size(14.dp)
                    )
                }
            )
        }

        IosButton("保存", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            onSettings(
                settings.copy(
                    items = items,
                    subsidies = subs,
                    socialItems = socials,
                    midSub = mid,
                    nightSub = night,
                    hotSub = hot,
                    specialDeduct = special,
                    fixedHourly = fixedH,
                    calcBase = calcBaseNew,
                    monthDays = monthDaysNew
                )
            )
            onBack()
        }
        Spacer(Modifier.height(8.dp))
        IosButton("恢复默认架构", IosButtonStyle.Gray, Modifier.fillMaxWidth()) {
            // 项名保留，金额一律清零，等你按自己的工资条重填
            items = Settings.defaultItems()
            subs = listOf(PayItem("rent", "房租补贴", 0.0, "in"))
            socials = defaultSocial()
        }
    }

    if (formulaOpen) {
        HourlySheet(
            current = fixedH,
            calcBase = settings.calcBase,
            baseHint = baseNow,
            monthDays = settings.monthDays,
            onDismiss = { formulaOpen = false },
            onConfirm = { locked, base, days ->
                fixedH = locked
                calcBaseNew = base
                monthDaysNew = days
                formulaOpen = false
            }
        )
    }

    adding?.let { kind ->
        AddPayItemSheet(
            income = kind != "out",
            title = when (kind) {
                "social" -> "添加社保子项"
                "sub" -> "添加补贴"
                else -> null
            },
            onDismiss = { adding = null },
            onAdd = { name, amount ->
                when (kind) {
                    "social" -> socials = socials + SocialItem("s${System.currentTimeMillis()}", name, amount)
                    "sub" -> subs = subs + PayItem("u${System.currentTimeMillis()}", name, amount, "in")
                    "out" -> items = items + PayItem("u${System.currentTimeMillis()}", name, amount, "out")
                    else -> items = items + PayItem("u${System.currentTimeMillis()}", name, amount, "in")
                }
                adding = null
            }
        )
    }
}

/** 手风琴卡片：标题一行，点开才展开明细，箭头跟着转 */
@Composable
private fun AccordionCard(
    title: String,
    trailing: String,
    subtitle: String? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), radius = 14, refraction = false, shadow = false) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = TextMain, style = IosType.body)
                    if (subtitle != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(subtitle, color = TextDim, style = IosType.caption2)
                    }
                }
                Text(
                    trailing,
                    color = TextMain,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(6.dp))
                val rot by animateFloatAsState(if (expanded) 90f else 0f, spring(dampingRatio = 0.62f, stiffness = 520f), label = "accRot")
                Box(
                    Modifier.graphicsLayer {
                        rotationZ = rot
                    }
                ) {
                    IosChevron()
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.78f, stiffness = 320f)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                Column(Modifier.fillMaxWidth()) {
                    IosDivider(0.dp)
                    content()
                }
            }
        }
    }
}

/** 薪资架构的一行：点名称改名、点金额改钱，右边可以删 */
@Composable
private fun PayItemRow(
    name: String,
    amount: Double,
    color: Color = TextMain,
    last: Boolean = false,
    hint: String = "",
    onName: (String) -> Unit,
    onAmount: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var rename by remember { mutableStateOf(false) }
    var editNum by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            color = TextMain,
            style = IosType.body,
            modifier = Modifier
                .widthIn(min = 70.dp, max = 150.dp)
                .clickable { rename = true }
                .padding(vertical = 6.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .clickable { editNum = true }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(fmtNum(amount, 2), color = color, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(" 元", color = TextDim, style = IosType.body)
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Outlined.Edit, contentDescription = "可修改",
                tint = TextDim.copy(alpha = 0.62f), modifier = Modifier.size(13.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier.size(32.dp).clip(CircleShape).clickable { onDelete() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Close, "删除", tint = TextDim, modifier = Modifier.size(14.dp))
        }
    }
    if (!last) IosDivider(16.dp)

    if (rename) {
        TextSheet(
            title = "改个名字",
            hint = "现在叫「$name」，填你工资条上的叫法",
            placeholder = "项目名称",
            onDismiss = { rename = false },
            onConfirm = { onName(it); rename = false }
        )
    }
    if (editNum) {
        NumSheet(
            title = name, hint = hint, current = amount,
            min = 0.0,
            max = if (amount > 6000) amount * 2.0 else if (amount > 1000) 6000.0 else 2000.0,
            step = if (amount > 1000) 10.0 else 1.0,
            suffix = "元", decimals = 2,
            onDismiss = { editNum = false },
            onConfirm = { onAmount(it); editNum = false }
        )
    }
}

@Composable
private fun AddPayItemSheet(
    income: Boolean,
    title: String? = null,
    onDismiss: () -> Unit,
    onAdd: (String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    IosSheet(onDismiss) {
        Text(title ?: (if (income) "添加收入项" else "添加扣款项"), color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text(
            when (title) {
                "添加社保子项" -> "比如大病医疗、补充养老，自己起个名字"
                "添加补贴" -> "每月固定发的一笔，比如交通补、餐补"
                else -> if (income) "每月固定发的一笔，比如岗位补贴、交通补" else "每月固定扣的一笔，比如住宿费、餐费"
            },
            color = TextDim, style = IosType.footnote
        )
        Spacer(Modifier.height(12.dp))
        IosSection(header = "项目") {
            IosFieldRow("名称", name, decimal = false) { name = it }
            IosFieldRow("金额", amount, suffix = "元", last = true) { amount = it }
        }
        Spacer(Modifier.height(4.dp))
        IosButton("添加", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            val v = amount.replace(",", ".").toDoubleOrNull() ?: 0.0
            if (name.isBlank() || v <= 0.0) return@IosButton
            onAdd(name.trim(), v)
        }
        Spacer(Modifier.height(8.dp))
        IosButton("取消", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDismiss() }
    }
}

private fun timeOf(s: Shift): String = when (s) {
    Shift.DAY -> "08:30 — 21:00"
    Shift.MID -> "13:00 — 次日 01:30"
    Shift.NIGHT -> "21:00 — 次日 08:00"
    else -> "不排班"
}

@Composable
private fun SubShifts(
    settings: Settings,
    onSettings: (Settings) -> Unit,
    renderYearCount: Int,
    onOpenYears: () -> Unit,
    canImport: Boolean,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onBack: () -> Unit
) {
    val mode = Pattern.of(settings.modeId)
    var dayTime by remember(settings.modeId, settings.tDay) { mutableStateOf(Pattern.timeOf(settings, Shift.DAY)) }
    var midTime by remember(settings.modeId, settings.tMid) { mutableStateOf(Pattern.timeOf(settings, Shift.MID)) }
    var nightTime by remember(settings.modeId, settings.tNight) { mutableStateOf(Pattern.timeOf(settings, Shift.NIGHT)) }
    var dayH by remember(settings.hDay, settings.modeId) { mutableStateOf(trim1(settings.hoursOf(Shift.DAY))) }
    var midH by remember(settings.hMid, settings.modeId) { mutableStateOf(trim1(settings.hoursOf(Shift.MID))) }
    var nightH by remember(settings.hNight, settings.modeId) { mutableStateOf(trim1(settings.hoursOf(Shift.NIGHT))) }
    var timeSheet by remember { mutableStateOf<Shift?>(null) }

    // 轮班模板：只管这几天的顺序，先改后存
    var cycle by remember(settings.modeId, settings.cycle) { mutableStateOf(Pattern.cycleOf(settings)) }

    SubPage("班次管理", onBack) {
        // 轮班模板：第 1 天…第 N 天，点一天换一个班
        if (mode.editableCycle) {
            Spacer(Modifier.height(4.dp))
            GlassPanel(Modifier.fillMaxWidth(), radius = 18, refraction = false, elevation = 6) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("轮班模板", color = TextMain, style = IosType.headline)
                        Spacer(Modifier.weight(1f))
                        BumpButton("−", enabled = cycle.length > 1) {
                            cycle = cycle.dropLast(1)
                        }
                        Text(
                            "${cycle.length} 天",
                            color = TextDim, style = IosType.caption,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        BumpButton("＋", enabled = cycle.length < 14) {
                            cycle = cycle + "休"
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cycle.forEachIndexed { i, ch ->
                            val sh = Shift.parseSymbol(ch.toString()) ?: Shift.REST
                            DayChip(index = i + 1, shift = sh) {
                                // 点一下换下一个班：白 → 中 → 夜 → 休
                                val order = mode.shifts
                                val at = order.indexOf(sh).let { if (it < 0) 0 else it }
                                val nxt = order[(at + 1) % order.size]
                                val sym = when (nxt) {
                                    Shift.DAY -> '白'
                                    Shift.MID -> '中'
                                    Shift.NIGHT -> '夜'
                                    else -> '休'
                                }
                                cycle = cycle.substring(0, i) + sym + cycle.substring(i + 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "点一天换一个班（${mode.shifts.joinToString(" → ") { it.cn }}），转完最后一天接回第 1 天。",
                        color = TextDim, style = IosType.caption2
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // 预览只展示循环长相：把模板连着摆几轮，不用再翻月历对
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("循环样式", color = TextMain, style = IosType.headline)
            Spacer(Modifier.weight(1f))
            Text("${cycle.length} 天一轮，一直循环", color = TextDim, style = IosType.caption)
        }
        Spacer(Modifier.height(8.dp))
        GlassPanel(Modifier.fillMaxWidth(), radius = 18, refraction = false, elevation = 6) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 摆三轮，够看出「转完一圈接回第一天」了
                    for (round in 0 until 3) {
                        if (round > 0) {
                            Text(
                                "→",
                                color = TextDim.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                        cycle.forEachIndexed { i, ch ->
                            val sh = Shift.parseSymbol(ch.toString()) ?: Shift.REST
                            val c = shiftColor(sh)
                            Box(
                                Modifier
                                    .width(34.dp)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    sh.cn.take(1),
                                    color = c, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (mode.editableCycle)
                        "日历只按这个顺序在最近几年的常用范围里铺；再往前的月份只显示日期，不带班次色块。"
                    else "「${mode.label}」的循环由工作模式固定，改不了顺序；日历同样只在常用范围里铺色块。",
                    color = TextDim, style = IosType.caption2
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        IosSection(
            header = "渲染年份",
            footer = "选中的色块表示这些年已按默认工作模式排好班。"
        ) {
            IosRow(
                "已开年份",
                value = "${renderYearCount} 年",
                chevron = true,
                height = 52.dp,
                last = true,
                onClick = onOpenYears
            )
        }

        IosSection(
            header = "${mode.label}用到的班次",
            footer = "只列当前模式用到的班次。时段可改；超过 8 小时的部分自动进 1.5 倍池。"
        ) {
            mode.shifts.forEachIndexed { i, sh ->
                val last = i == mode.shifts.lastIndex
                if (!sh.worked) {
                    IosRow(
                        label = sh.cn,
                        value = "不排班",
                        leading = { IosSwatch(shiftColor(sh), 12.dp) },
                        height = 52.dp,
                        last = last,
                        tail = {
                            Spacer(Modifier.width(10.dp))
                            Text("—", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    )
                } else {
                    val timeVal = when (sh) {
                        Shift.DAY -> dayTime
                        Shift.MID -> midTime
                        else -> nightTime
                    }
                    val hourVal = when (sh) {
                        Shift.DAY -> dayH
                        Shift.MID -> midH
                        else -> nightH
                    }
                    CanvasShiftRow(
                        shift = sh,
                        time = timeVal,
                        hours = hourVal,
                        last = last,
                        onTime = { timeSheet = sh },
                        onHours = {
                            when (sh) {
                                Shift.DAY -> dayH = trim1(it)
                                Shift.MID -> midH = trim1(it)
                                else -> nightH = trim1(it)
                            }
                        }
                    )
                }
            }
        }

        IosSection(
            header = "符号",
            footer = "导入按这些符号认班次，导出同一套。"
        ) {
            mode.shifts.forEachIndexed { i, sh ->
                IosRow(sh.cn, sh.code, last = i == mode.shifts.lastIndex)
            }
        }

        IosSection(
            header = "数据",
            footer = if (canImport) "导入只认三班倒；导出所有模式都能用。"
            else "当前是「${mode.label}」，导入公司考勤表会串班次，请在日历里手改；导出照常能用。"
        ) {
            IosRow(
                "导入考勤表",
                value = if (canImport) "xlsx" else "仅三班倒",
                labelColor = if (canImport) Blue else TextDim,
                chevron = canImport,
                leading = { IosIconBadge(Icons.Outlined.FileUpload, if (canImport) Blue else TextDim) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = if (canImport) onImport else null
            )
            IosRow(
                "导出本月",
                value = "同名三表",
                labelColor = Blue,
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.FileDownload, Green) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onExport
            )
        }

        IosButton("保存班次", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            fun keep(t: String, def: String) = if (t.trim() == def) "" else t.trim()
            onSettings(
                settings.copy(
                    cycle = if (mode.editableCycle) cycle else settings.cycle,
                    patternEnd = "",
                    hDay = dayH.replace(",", ".").toDoubleOrNull() ?: settings.hDay,
                    hMid = midH.replace(",", ".").toDoubleOrNull() ?: settings.hMid,
                    hNight = nightH.replace(",", ".").toDoubleOrNull() ?: settings.hNight,
                    tDay = if (mode.shifts.contains(Shift.DAY)) keep(dayTime, mode.timeDay) else settings.tDay,
                    tMid = if (mode.shifts.contains(Shift.MID)) keep(midTime, mode.timeMid) else settings.tMid,
                    tNight = if (mode.shifts.contains(Shift.NIGHT)) keep(nightTime, mode.timeNight) else settings.tNight
                )
            )
            onBack()
        }
        Spacer(Modifier.height(8.dp))
        IosButton("恢复该模式的默认时段", IosButtonStyle.Gray, Modifier.fillMaxWidth()) {
            dayTime = Pattern.of(settings.modeId).timeDay
            midTime = Pattern.of(settings.modeId).timeMid
            nightTime = Pattern.of(settings.modeId).timeNight
            dayH = trim1(mode.defDayHours)
            midH = trim1(mode.defMidHours)
            nightH = trim1(mode.defNightHours)
        }
    }

    timeSheet?.let { sh ->
        val raw = when (sh) {
            Shift.DAY -> dayTime
            Shift.MID -> midTime
            else -> nightTime
        }
        ShiftTimeSheet(
            shiftName = sh.cn,
            raw = raw,
            onDismiss = { timeSheet = null },
            onConfirm = {
                when (sh) {
                    Shift.DAY -> dayTime = it
                    Shift.MID -> midTime = it
                    else -> nightTime = it
                }
                timeSheet = null
            }
        )
    }
}

/** 班次行：色块 + 名称 + 时段（点开用时间选择器）+ 小时（点开用滑块） */
@Composable
private fun CanvasShiftRow(
    shift: Shift,
    time: String,
    hours: String,
    last: Boolean,
    onTime: () -> Unit,
    onHours: (Double) -> Unit
) {
    val hv = hours.replace(",", ".").toDoubleOrNull() ?: 0.0
    var editH by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosSwatch(shiftColor(shift), 12.dp)
        Spacer(Modifier.width(10.dp))
        Text(shift.cn, color = TextMain, style = IosType.body)
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onTime() }
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(time, color = TextDim, fontSize = 13.sp, textAlign = TextAlign.End)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Outlined.Schedule, contentDescription = "选时段",
                tint = TextDim.copy(alpha = 0.62f), modifier = Modifier.size(12.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { editH = true }
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(trim1(hv), color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(" h", color = TextDim, style = IosType.body)
        }
    }
    if (!last) IosDivider(16.dp)

    if (editH) {
        NumSheet(
            title = "${shift.cn} 计薪小时",
            hint = "这一班每天算几小时，超出 8 小时的部分自动进 1.5 倍池",
            current = hv, min = 0.0, max = 16.0, step = 0.5, suffix = "h", decimals = 1,
            onDismiss = { editH = false },
            onConfirm = { onHours(it); editH = false }
        )
    }
}

@Composable
private fun SubPattern(
    settings: Settings,
    onBack: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onOpenRules: () -> Unit,
    onSwitch: (WorkMode) -> Unit
) {
    val cur = Pattern.of(settings.modeId)
    var pending by remember { mutableStateOf<WorkMode?>(null) }

    SubPage("工作模式", onBack) {
        IosCard(radius = 16) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosIconBadge(Icons.Filled.Warning, Amber, 26)
                    Spacer(Modifier.width(10.dp))
                    Text("换模式会清空历史数据", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "不同模式的工作日口径不一样，混在一起算出来的加班会错。所以切换时会清掉所有月份的班次、考勤和收支记录（薪资架构、主题这些设置保留）。切之前建议先备份。",
                    color = TextDim, style = IosType.caption
                )
                Spacer(Modifier.height(10.dp))
                IosButton("先备份再换", IosButtonStyle.Gray, Modifier.fillMaxWidth(), onClick = onBackup)
            }
        }
        Spacer(Modifier.height(14.dp))

        IosSection(
            header = "选一个和你一样的排法",
            footer = "现在是「${cur.label}」，可换回三班倒。其他模式不能导入，但能导出。"
        ) {
            Pattern.all.forEachIndexed { i, m ->
                val on = m.id == cur.id
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { if (!on) pending = m }
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            m.label,
                            color = if (on) Blue else TextMain,
                            fontSize = 16.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(m.periodText, color = TextDim, style = IosType.caption2)
                        Spacer(Modifier.weight(1f))
                        if (on) Icon(
                            Icons.Filled.Check, null, tint = Blue, modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(m.summary, color = TextDim, style = IosType.caption)
                }
                if (i != Pattern.all.lastIndex) IosDivider(16.dp)
            }
        }

        IosCard(radius = 16) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("现在用的是「${cur.label}」", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text(cur.detail, color = TextDim, style = IosType.caption)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (cur.importable) "这个模式可以导入公司考勤表。" else "这个模式不支持导入，班次请在日历里点某一天手改，结算会跟着算。",
                    color = if (cur.importable) Green else Amber,
                    style = IosType.caption
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        IosSection(
            header = "这个模式的排班规则",
            footer = "一格一天，按顺序循环。班次时长在「班次管理」改；自己写序列选「自定义轮班」。"
        ) {
            if (cur.id == "half_month") {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("1 号—15 号：白班（${trim1(settings.hDay)}h）", color = TextMain, style = IosType.body)
                    Spacer(Modifier.height(4.dp))
                    Text("16 号—月底：夜班（${trim1(settings.hNight)}h），下个月对调", color = TextMain, style = IosType.body)
                }
            } else {
                val cyc = Pattern.cycleOf(settings)
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                    cyc.take(14).forEachIndexed { i, c ->
                        val cs = Shift.parseSymbol(c.toString()) ?: Shift.REST
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${i + 1}", color = TextDim, style = IosType.caption2)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(shiftColor(cs)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    cs.cn, color = blockText(shiftColor(cs)),
                                    fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            IosDivider(16.dp)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("这个模式用到的班次", color = TextDim, style = IosType.caption)
                Spacer(Modifier.weight(1f))
                Text(
                    cur.shifts.joinToString(" / ") { it.cn },
                    color = TextMain, style = IosType.caption
                )
            }
        }

        IosSection(
            header = "细调",
            footer = "锚点、序列、年限都在「排班规则」里改。"
        ) {
            IosRow(
                "排班规则",
                value = cur.periodText,
                chevron = true,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Repeat, Purple) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onOpenRules
            )
        }

        IosSection(
            header = "数据",
            footer = "备份是一个 json 文件。换模式前先备一份，清掉就找不回。"
        ) {
            IosRow(
                "备份全部数据",
                value = "json",
                labelColor = Blue,
                leading = { IosIconBadge(Icons.Outlined.Backup, Blue) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onBackup
            )
            IosRow(
                "从备份恢复",
                value = "会覆盖当前",
                labelColor = Blue,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Restore, Amber) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onRestore
            )
        }
    }

    pending?.let { m ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("切到「${m.label}」？", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "会清空所有月份的班次、考勤和收支记录，清掉之后算不回来。薪资架构、主题这些设置会保留。\n\n建议先备份：备份文件可以随时从「从备份恢复」导回来。",
                    color = TextDim, fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { pending = null; onSwitch(m) }) {
                    Text("确定切换", color = Red, fontSize = 15.sp)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { pending = null; onBackup() }) {
                        Text("先备份", color = Blue, fontSize = 15.sp)
                    }
                    TextButton(onClick = { pending = null }) {
                        Text("取消", color = Blue, fontSize = 15.sp)
                    }
                }
            },
            containerColor = Surface1,
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
private fun SubRules(
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onPickAnchor: () -> Unit,
    onPickWorkStart: () -> Unit
) {
    var cycle by remember(settings.cycle) { mutableStateOf(settings.cycle) }
    val cyc = if (cycle.isBlank()) "休白中夜" else cycle
    val mode = Pattern.of(settings.modeId)
    val today = LocalDate.now()

    SubPage("排班规则", onBack) {
        IosSection(header = "轮班", footer = "按天循环：休白中夜就是休、白、中、夜，然后重复。") {
            IosRow(
                "起始锚点",
                settings.anchor,
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.Event, Blue) },
                dividerInset = 56.dp,
                height = 52.dp,
                last = true,
                onClick = onPickAnchor
            )
        }

        // 序列编辑器：点格子换班次，不用手打
        if (mode.editableCycle) IosCard(radius = 16) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp)) {
                Text("点格子换班次", color = TextDim, style = IosType.caption2, modifier = Modifier.padding(start = 4.dp))
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    cyc.forEachIndexed { i, c ->
                        val cs = Shift.parseSymbol(c.toString()) ?: Shift.REST
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("第${i + 1}天", color = TextDim, style = IosType.caption2)
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(shiftColor(cs))
                                    .clickable {
                                        val order = Pattern.of(settings.modeId).shifts
                                        val next = order[(order.indexOf(cs) + 1).coerceAtLeast(0) % order.size]
                                        cycle = cycle.substring(0, i) + next.code + cycle.substring(i + 1)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    cs.cn, color = blockText(shiftColor(cs)),
                                    fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("一共 ${cyc.length} 天一轮", color = TextDim, style = IosType.footnote)
                    Spacer(Modifier.weight(1f))
                    NumStepPill("−", enabled = cyc.length > 2) {
                        cycle = cyc.dropLast(1)
                    }
                    Spacer(Modifier.width(8.dp))
                    NumStepPill("＋", enabled = cyc.length < 10) {
                        cycle = cyc + (Shift.REST.code)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        IosButton("保存规则", IosButtonStyle.Filled, Modifier.fillMaxWidth()) {
            onSettings(settings.copy(cycle = if (mode.editableCycle) cycle else settings.cycle))
            onBack()
        }
        Spacer(Modifier.height(8.dp))
        IosButton("按模板重排本月", IosButtonStyle.Gray, Modifier.fillMaxWidth(), onClick = onReset)

        Spacer(Modifier.height(20.dp))
        IosSection(
            header = "工作年限",
            footer = "默认从今年 1 月起 12 个月，往前调才有更早的月份。"
        ) {
            IosRow(
                "开始年月",
                "${settings.workStartYear}年${settings.workStartMonth}月",
                chevron = true,
                leading = { IosIconBadge(Icons.Outlined.DateRange, Purple) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = onPickWorkStart
            )
            IosRow("可回溯范围", "该年月起", last = true)
        }

        IosSection(header = "近 8 天") {
            for (i in 0 until 8) {
                val d = today.plusDays(i.toLong())
                val s = shiftOn(settings, d)
                IosRow(
                    label = "${d.monthValue}/${d.dayOfMonth}  ${weekCn(d)}",
                    value = null,
                    last = i == 7,
                    labelColor = if (i == 0) Blue else TextMain,
                    tail = {
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(shiftColor(s))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(s.cn, color = blockText(shiftColor(s)), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                )
            }
        }
    }
}


/** 假期符号管理：内置 + 自定义，改完保存回到调用方弹「刷新已导入月份」 */
@Composable
private fun SubLeaves(
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var editing by remember { mutableStateOf<LeaveRule?>(null) }
    var creating by remember { mutableStateOf(false) }

    val commit: (List<LeaveRule>) -> Unit = { list ->
        onSettings(settings.copy(leaves = list))
        onSaved()
    }

    SubPage("假期符号", onBack) {
        IosSection(
            header = "共 ${settings.leaves.size} 种",
            footer = "计薪假按 8 小时算（紫块）；不计薪假记 0 小时并算缺勤（陶土色）。导入时同样的字会自动认成这个假。"
        ) {
            settings.leaves.forEachIndexed { i, r ->
                IosRow(
                    label = r.name,
                    value = if (r.paid) "${pctText(r.ratio)} · 计薪" else "不计薪",
                    valueColor = if (r.paid) LEAVE_PAID else LEAVE_UNPAID,
                    chevron = true,
                    last = i == settings.leaves.lastIndex,
                    height = 50.dp,
                    leading = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background((if (r.paid) LEAVE_PAID else LEAVE_UNPAID).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                r.code,
                                color = if (r.paid) LEAVE_PAID else LEAVE_UNPAID,
                                fontSize = if (r.code.length > 2) 10.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    },
                    dividerInset = 58.dp,
                    onClick = { editing = r }
                )
            }
        }

        IosSection(footer = "符号最多 3 个字；名称是日历上显示的字。") {
            IosRow(
                label = "添加自定义假期",
                labelColor = Blue,
                last = true,
                leading = { IosIconBadge(Icons.Filled.Add, Blue) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { creating = true }
            )
        }

        IosSection(footer = "删了内置的也能在下面恢复。") {
            IosRow(
                label = "恢复默认假期符号",
                labelColor = Blue,
                last = true,
                leading = { IosIconBadge(Icons.Outlined.Restore, TextDim) },
                dividerInset = 56.dp,
                height = 52.dp,
                onClick = { commit(defaultLeaves()) }
            )
        }
    }

    val base = editing
    if (creating || base != null) {
        LeaveEditSheet(
            rule = base,
            existing = settings.leaves,
            onDismiss = { creating = false; editing = null },
            onSave = { r ->
                val list = settings.leaves.toMutableList()
                val idx = if (base == null) -1 else list.indexOfFirst { it.code == base.code }
                if (idx >= 0) list[idx] = r else list.add(r)
                creating = false
                editing = null
                commit(list)
            },
            onDelete = if (base == null) null else ({
                val code = base.code
                creating = false
                editing = null
                commit(settings.leaves.filter { it.code != code })
            })
        )
    }
}

private fun pctText(r: Double): String {
    val v = (r * 100).toInt()
    return "$v%"
}

/** 单个假期的编辑面板 */
@Composable
private fun LeaveEditSheet(
    rule: LeaveRule?,
    existing: List<LeaveRule>,
    onDismiss: () -> Unit,
    onSave: (LeaveRule) -> Unit,
    onDelete: (() -> Unit)?
) {
    var code by remember { mutableStateOf(rule?.code.orEmpty()) }
    var name by remember { mutableStateOf(rule?.name.orEmpty()) }
    var paid by remember { mutableStateOf(rule?.paid ?: true) }
    var ratioKey by remember {
        val v = rule?.ratio ?: 1.0
        mutableStateOf(if (v >= 0.95) "100" else if (v >= 0.7) "80" else "60")
    }
    val trimmed = code.trim()
    val dup = existing.any { it.code == trimmed && it.code != rule?.code }
    val valid = trimmed.isNotEmpty() && trimmed.length <= 3 && name.trim().isNotEmpty() && !dup

    IosSheet(onDismiss) {
        Text(
            if (rule == null) "添加假期符号" else "编辑「${rule.name}」",
            color = TextMain,
            style = IosType.headline
        )
        Spacer(Modifier.height(14.dp))

        IosSection(header = "符号", footer = if (dup) "这个符号已经有了，换一个。" else "符号最多 3 个字，导入表格里认的就是它。") {
            IosFieldRow("符号", code, decimal = false) { code = it.take(3) }
            IosFieldRow("名称", name, decimal = false, last = true) { name = it.take(6) }
        }

        IosSection(header = "计薪", footer = "计薪假按 8 小时出勤算；不计薪假记 0 小时并算缺勤。") {
            Row(
                modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("计薪", color = TextMain, style = IosType.body)
                Spacer(Modifier.weight(1f))
                IosSwitch(paid) { paid = it }
            }
        }

        if (paid) {
            IosSection(header = "比例") {
                Row(
                    modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("按 8 小时的", color = TextMain, style = IosType.body)
                    Spacer(Modifier.weight(1f))
                    IosSegmented(
                        options = listOf("100" to "100%", "80" to "80%", "60" to "60%"),
                        selected = ratioKey,
                        modifier = Modifier.width(180.dp)
                    ) { ratioKey = it }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            IosButton("取消", IosButtonStyle.Gray, Modifier.weight(1f)) { onDismiss() }
            Spacer(Modifier.width(10.dp))
            IosButton("保存", IosButtonStyle.Filled, Modifier.weight(1f), enabled = valid) {
                onSave(
                    LeaveRule(
                        code = trimmed,
                        name = name.trim(),
                        paid = paid,
                        ratio = when (ratioKey) { "80" -> 0.8; "60" -> 0.6; else -> 1.0 },
                        builtin = rule?.builtin ?: false
                    )
                )
            }
        }
        if (onDelete != null) {
            Spacer(Modifier.height(8.dp))
            IosButton("删除这个符号", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onDelete() }
        }
        Spacer(Modifier.height(4.dp))
    }
}

/* ---------------- 卡片样式：第三级（选卡 → 换图/取景 → 裁剪） ---------------- */

/**
 * 卡片样式：月历卡和其它卡片各占一张图，点一行进去单独设。
 * 缩略图用的是真卡同一套取景与纸面遮盖，所以这里看到的就是首页那张卡的样子。
 */
@Composable
private fun SubCards(
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onOpen: (String) -> Unit,
    onBack: () -> Unit
) {
    fun tag(path: String) = when {
        path.isBlank() -> "未设置"
        path.startsWith("builtin:") -> "内置图"
        else -> "相册图"
    }
    SubPage("卡片样式", onBack, subtitle = "月和卡各一张图，取景、可见度都能单独调。") {
        IosSection(header = "卡片", footer = "点进去换图、挪位置。") {
            IosRow(
                label = "月历卡",
                value = tag(settings.monthBg),
                chevron = true,
                height = 66.dp,
                leading = {
                    CardThumb(
                        settings.monthBg, settings.monthFx, settings.monthFy,
                        settings.monthZoom, settings.cardVeil,
                        Modifier.size(46.dp), radius = 10, emptyHint = "空"
                    )
                    Spacer(Modifier.width(12.dp))
                },
                onClick = { onOpen("month") }
            )
            IosRow(
                label = "其它卡片",
                value = tag(settings.cardBg),
                chevron = true,
                height = 66.dp,
                last = true,
                leading = {
                    CardThumb(
                        settings.cardBg, settings.cardFx, settings.cardFy,
                        settings.cardZoom, settings.cardVeil,
                        Modifier.size(46.dp), radius = 10, emptyHint = "空"
                    )
                    Spacer(Modifier.width(12.dp))
                },
                onClick = { onOpen("card") }
            )
        }
        IosSection(
            header = "总开关",
            footer = "关掉后卡片回到主题底色，照片还留着。"
        ) {
            IosRow(
                "使用卡片图",
                value = if (settings.cardArtOn) "开" else "关",
                height = 54.dp,
                last = true,
                tail = {
                    IosSwitch(settings.cardArtOn) { onSettings(settings.copy(cardArtOn = it)) }
                }
            )
        }
    }
}

/** 单张卡的背景设置：预览 + 换图 + 取景 + 可见度 */
@Composable
private fun SubCardArt(
    target: String,
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onCrop: () -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val isMonth = target == "month"
    val path = if (isMonth) settings.monthBg else settings.cardBg
    val fx = if (isMonth) settings.monthFx else settings.cardFx
    val fy = if (isMonth) settings.monthFy else settings.cardFy
    val zoom = if (isMonth) settings.monthZoom else settings.cardZoom
    var srcOpen by remember { mutableStateOf(false) }

    fun put(p: String) {
        onSettings(if (isMonth) settings.copy(monthBg = p) else settings.copy(cardBg = p))
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val prefix = if (isMonth) "mbg_" else "cbg_"
        scope.launch {
            val file = File(ctx.filesDir, "$prefix${System.currentTimeMillis()}.jpg")
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)!!.use { ins ->
                        file.outputStream().use { out -> ins.copyTo(out) }
                    }
                    true
                }.getOrDefault(false)
            }
            if (ok) {
                put(file.absolutePath)
                withContext(Dispatchers.IO) {
                    (ctx.filesDir.listFiles() ?: emptyArray())
                        .filter { it.name.startsWith(prefix) && it.absolutePath != file.absolutePath }
                        .forEach { it.delete() }
                }
            }
        }
    }

    // 可见度：纸面越薄越能看见照片
    val vis = ((1.00f - settings.cardVeil) / 0.50f * 100f).coerceIn(0f, 100f)

    SubPage(if (isMonth) "月历卡背景" else "卡片背景", onBack) {
        IosSection(header = "预览", footer = "和首页那张卡是同一套画法。") {
            CardThumb(
                path, fx, fy, zoom, settings.cardVeil,
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(200.dp),
                radius = 18, emptyHint = "还没有图，点下面「更换照片」"
            )
        }
        IosSection(header = "照片") {
            IosRow("更换照片", chevron = true, onClick = { srcOpen = true })
            IosRow("调整显示区域", chevron = true, onClick = onCrop)
            IosRow("移除照片", valueColor = Red, last = true, onClick = { put("") })
        }
        IosSection(header = "显示", footer = "可见度越低，纸面越厚，字越清楚。") {
            IosSliderRow(
                label = "照片可见度",
                value = vis,
                range = 0f..100f,
                valueText = "${vis.toInt()}%"
            ) { v ->
                onSettings(
                    settings.copy(cardVeil = (1.00f - 0.50f * v / 100f).coerceIn(0.45f, 1f))
                )
            }
        }
    }

    if (srcOpen) {
        ArtSourceDialog(
            onPick = { p -> srcOpen = false; put(p) },
            onAlbum = { srcOpen = false; picker.launch("image/*") },
            onDismiss = { srcOpen = false }
        )
    }
}

/** 换图的来源：两只内置插画 + 相册 */
@Composable
private fun ArtSourceDialog(
    onPick: (String) -> Unit,
    onAlbum: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalPalette.current
    androidx.compose.ui.window.Dialog(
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
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (p.dark) p.card2 else Color.White)
                    .pointerInput(Unit) { detectTapGestures { } },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "换一张",
                    color = TextMain,
                    style = IosType.headline,
                    modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                )
                listOf(
                    Triple("builtin:month", "内置 · 提灯那张", R.drawable.art_month),
                    Triple("builtin:card", "内置 · 铁锹那张", R.drawable.art_card)
                ).forEach { (key, label, res) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onPick(key) }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.fill)
                        ) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(res),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(label, color = TextMain, style = IosType.body)
                    }
                }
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
                            onClick = onAlbum
                        ),
                    contentAlignment = Alignment.Center
                ) { Text("从相册选", color = Blue, fontSize = 17.sp) }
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
                ) { Text("取消", color = TextDim, fontSize = 17.sp) }
            }
        }
    }
}

/** 调整显示区域：拖图挪位置、双指缩放，下面两块小卡实时看竖屏/横屏效果 */
@Composable
private fun SubCrop(
    target: String,
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onBack: () -> Unit
) {
    val isMonth = target == "month"
    val path = if (isMonth) settings.monthBg else settings.cardBg
    var fx by remember(path) { mutableFloatStateOf(if (isMonth) settings.monthFx else settings.cardFx) }
    var fy by remember(path) { mutableFloatStateOf(if (isMonth) settings.monthFy else settings.cardFy) }
    var zoom by remember(path) { mutableFloatStateOf(if (isMonth) settings.monthZoom else settings.cardZoom) }
    val art = rememberCardArt(path, fx, fy, zoom, 0f, enabled = true)

    fun save() {
        if (isMonth) {
            onSettings(settings.copy(monthFx = fx, monthFy = fy, monthZoom = zoom))
        } else {
            onSettings(settings.copy(cardFx = fx, cardFy = fy, cardZoom = zoom))
        }
        onBack()
    }

    SubPage("调整显示区域", onBack, subtitle = "拖图挪位置，双指缩放。") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(330.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(LocalPalette.current.fill)
                .pointerInput(path) {
                    detectTransformGestures { _, pan, z, _ ->
                        fx = (fx - pan.x / size.width.toFloat()).coerceIn(0f, 1f)
                        fy = (fy - pan.y / size.height.toFloat()).coerceIn(0f, 1f)
                        zoom = (zoom * z).coerceIn(1f, 2.6f)
                    }
                }
        ) {
            val a = art
            if (a == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("这张卡还没有图", color = TextDim, style = IosType.footnote)
                }
            } else {
                Canvas(Modifier.fillMaxSize()) {
                    drawBgCover(a.bmp, size.width, size.height, a.fx, a.fy, a.zoom)
                }
                // 中心点只是提示「保留下来的那块以这里为中心」
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(26.dp)
                        .border(3.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                CardThumb(
                    path, fx, fy, zoom, settings.cardVeil,
                    Modifier.fillMaxWidth().height(140.dp), radius = 12, emptyHint = "空"
                )
                Spacer(Modifier.height(6.dp))
                Text("竖屏", color = TextDim, style = IosType.caption2)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                CardThumb(
                    path, fx, fy, zoom, settings.cardVeil,
                    Modifier.fillMaxWidth().height(96.dp), radius = 12, emptyHint = "空"
                )
                Spacer(Modifier.height(6.dp))
                Text("横屏", color = TextDim, style = IosType.caption2)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            IosButton("重置为居中", IosButtonStyle.Gray, Modifier.weight(1f)) {
                fx = 0.5f; fy = 0.5f; zoom = 1f
            }
            Spacer(Modifier.width(10.dp))
            IosButton("保存", IosButtonStyle.Filled, Modifier.weight(1f)) { save() }
        }
    }
}

/**
 * 内置主题：一套配色 + 材质 + 深浅，点一下全上。
 * 只改观感相关的几项（主题色、深色模式、去色、材质），工资、班次、数据一个都不动。
 */
private data class PresetTheme(
    val id: String,
    val name: String,
    val accent: String,
    val dark: String,
    val desat: Float,
    val look: String
) {
    fun match(s: Settings): Boolean =
        s.accent == accent && s.themeMode == dark && kotlin.math.abs(s.desat - desat) < 0.02f && s.look == look

    fun apply(s: Settings): Settings = s.copy(accent = accent, themeMode = dark, desat = desat, look = look)
}

private val PresetThemes = listOf(
    PresetTheme("classic", "原色", "blue", "auto", 0f, "glass"),
    PresetTheme("sakura", "樱粉", "pink", "light", 0.04f, "glass"),
    PresetTheme("mint", "薄荷", "teal", "light", 0.04f, "glass"),
    PresetTheme("amber", "琥珀", "gold", "light", 0.08f, "frost"),
    PresetTheme("ink", "墨夜", "indigo", "dark", 0.10f, "glass"),
    PresetTheme("graphite", "石墨", "blue", "dark", 0.92f, "flat")
)

@Composable
private fun SubTheme(
    settings: Settings,
    onSettings: (Settings) -> Unit,
    onCards: () -> Unit = {},
    onBack: () -> Unit
) {
    val dark = LocalPalette.current.dark
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tintPick by remember { mutableStateOf<Int?>(null) }
    var wheelOpen by remember { mutableStateOf(false) }
    var tintWheel by remember { mutableStateOf<Int?>(null) }
    // 三处选图共用这一个选择器：bg_ 整页背景 / mbg_ 月历卡 / cbg_ 其它卡片
    var pickTarget by remember { mutableStateOf("bg") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val target = pickTarget
        val prefix = when (target) {
            "month" -> "mbg_"
            "card" -> "cbg_"
            else -> "bg_"
        }
        scope.launch {
            val file = File(ctx.filesDir, "$prefix${System.currentTimeMillis()}.jpg")
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)!!.use { ins ->
                        file.outputStream().use { out -> ins.copyTo(out) }
                    }
                    true
                }.getOrDefault(false)
            }
            if (ok) {
                onSettings(
                    when (target) {
                        "month" -> settings.copy(monthBg = file.absolutePath)
                        "card" -> settings.copy(cardBg = file.absolutePath)
                        else -> settings.copy(bgImage = file.absolutePath)
                    }
                )
                // 同一处只留当前这张，换掉就删旧的
                withContext(Dispatchers.IO) {
                    (ctx.filesDir.listFiles() ?: emptyArray())
                        .filter { it.name.startsWith(prefix) && it.absolutePath != file.absolutePath }
                        .forEach { it.delete() }
                }
            }
        }
    }
    SubPage("主题设置", onBack) {
        val look = lookOf(settings.look)
        IosSection(
            header = "内置主题",
            footer = "点一下就套好，下面各项还能单独改。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PresetThemes.forEach { t ->
                        val on = t.match(settings)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accentOf(t.accent).light)
                                    .then(
                                        if (on) Modifier.border(
                                            2.dp,
                                            LocalPalette.current.text.copy(alpha = 0.85f),
                                            CircleShape
                                        ) else Modifier
                                    )
                                    .clickable { onSettings(t.apply(settings)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (on) Icon(
                                    Icons.Filled.Check, null,
                                    tint = Color.White, modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                t.name,
                                color = if (on) TextMain else TextDim,
                                style = IosType.caption2
                            )
                        }
                    }
                }
            }
        }
        IosSection(header = "外观") {
            IosSelectRow(
                label = "材质",
                value = settings.look,
                options = Look.values().map { it.key to it.label },
                onPick = { onSettings(settings.copy(look = it)) },
                last = true
            )
        }
        // 预览：不放自己画的仿制样品（手摆的圆钮和胶囊既对不上真身，图标也没法对齐），
        // 直接把真身摆上来——同一个 IosRoundButton、同一条 GlassTabBar，
        // 和首页共用一份代码，所以这里看到什么，回首页就是什么
        IosSection(
            header = "预览",
            footer = "和首页用的是同一个圆钮、同一条 dock。"
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IosRoundButton(size = 44.dp, dir = -1, onClick = {})
                Spacer(Modifier.height(12.dp))
                GlassTabBar(tab = 0, onSelect = {}, interactive = false, compact = true)
            }
        }

        // 液态玻璃的手感：通透度决定染色多淡，强度管边沿折射与轮廓光。
        IosSection(
            header = "玻璃手感",
            footer = "这一页的卡片、圆钮、开关就是玻璃本体，拖动当场就变。"
        ) {
            IosSliderRow(
                label = "通透度",
                value = settings.glassTint.toFloat(),
                range = 15f..85f,
                valueText = "${settings.glassTint}%",
                onChange = { onSettings(settings.copy(glassTint = it.toInt())) }
            )
            IosDivider()
            IosSliderRow(
                label = "光学强度",
                value = settings.glassStrength.toFloat(),
                range = 50f..150f,
                valueText = "${settings.glassStrength}%",
                onChange = { onSettings(settings.copy(glassStrength = it.toInt())) }
            )
        }

        IosSection(header = "深浅") {
            IosSelectRow(
                label = "深色模式",
                value = settings.themeMode,
                options = listOf("auto" to "自动", "light" to "浅色", "dark" to "深色"),
                onPick = { onSettings(settings.copy(themeMode = it)) },
                last = true
            )
        }

        IosSection(header = "主题色", footer = "图标、按钮、选中态、日历今天都跟着换色，深色自动用夜间色。") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosIconBadge(Icons.Outlined.Brush, Blue)
                    Spacer(Modifier.width(12.dp))
                    Text(accentOf(settings.accent).name, color = TextMain, style = IosType.body)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    AccentList.forEach { a ->
                        val on = a.id == settings.accent
                        val c = if (dark) a.dark else a.light
                        Box(
                            Modifier
                                .size(if (on) 30.dp else 26.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (on) Modifier.border(
                                        width = 2.dp,
                                        color = LocalPalette.current.text.copy(alpha = 0.85f),
                                        shape = CircleShape
                                    ) else Modifier
                                )
                                .clickable { onSettings(settings.copy(accent = a.id)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Icon(
                                Icons.Filled.Check, null,
                                tint = Color.White, modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(LocalPalette.current.fill.copy(alpha = if (dark) 0.55f else 0.7f))
                        .clickable { wheelOpen = true }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Brush.sweepGradient(HueRing))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("自定义取色", color = TextMain, style = IosType.body)
                    Spacer(Modifier.weight(1f))
                    if (settings.accent.startsWith("c:")) {
                        Text(
                            "#" + settings.accent.removePrefix("c:"),
                            color = TextDim, style = IosType.caption
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    IosChevron()
                }
            }
        }

        IosSection(
            header = "背景",
            footer = "背景图只存本机，不上传。模糊和遮罩压下去，卡片的字才清楚。"
        ) {
            IosRow(
                label = "背景图",
                value = if (settings.bgImage.isBlank()) "默认（纯色）" else "已设置",
                chevron = true,
                onClick = { pickTarget = "bg"; picker.launch("image/*") }
            )
            if (settings.bgImage.isNotBlank()) {
                IosRow(label = "清除背景图", valueColor = Red, onClick = { onSettings(settings.copy(bgImage = "")) })
            }
            IosDivider(16.dp)
            IosRow(
                label = "卡片样式",
                value = "月历卡 · 其它卡",
                chevron = true,
                onClick = onCards
            )
            IosDivider(16.dp)
            IosSliderRow(
                label = "模糊程度",
                value = settings.bgBlur,
                range = 0f..24f,
                valueText = "${(settings.bgBlur / 24f * 100).toInt()}%",
                hint = "不糊是清晰的照片，拉满基本就是一片色块；底图越糊，卡片上的字越清楚"
            ) { onSettings(settings.copy(bgBlur = it)) }
            IosDivider(16.dp)
            IosSliderRow(
                label = "遮罩浓度",
                value = settings.bgDim,
                range = 0f..0.85f,
                valueText = "${(settings.bgDim * 100).toInt()}%",
                hint = "往深了拉，底图变暗、字更清楚；浅色主题下也压暗，所以整体会变灰"
            ) { onSettings(settings.copy(bgDim = it)) }
        }

        IosSection(
            header = "去色",
            footer = "数值越大越灰，100% 就是纯黑白。"
        ) {
            IosSliderRow(
                label = "主题色去色",
                value = settings.desat,
                range = 0f..1f,
                valueText = "${(settings.desat * 100).toInt()}%",
                hint = "只影响主题色，不影响红绿状态色和日历班次色"
            ) { onSettings(settings.copy(desat = it)) }
        }

        IosSection(
            header = "日历班次颜色",
            footer = "只改色块，不改名字和时长。"
        ) {
            ShiftTintRow("白班", ShiftTint.day, 0) { tintPick = it }
            ShiftTintRow("中班", ShiftTint.mid, 1) { tintPick = it }
            ShiftTintRow("夜班", ShiftTint.night, 2) { tintPick = it }
            ShiftTintRow("休息", ShiftTint.rest, 3, last = true) { tintPick = it }
        }

        IosSection(header = "预览") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Blue),
                    contentAlignment = Alignment.Center
                ) { Text("主按钮", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Blue.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) { Text("次按钮", color = Blue, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
            }
        }

        tintWheel?.let { slot ->
            val cur = when (slot) {
                0 -> ShiftTint.day
                1 -> ShiftTint.mid
                2 -> ShiftTint.night
                else -> ShiftTint.rest
            }
            AccentWheelSheet(
                title = when (slot) {
                    0 -> "白班色块"
                    1 -> "中班色块"
                    2 -> "夜班色块"
                    else -> "休息色块"
                },
                hint = "色块里是白字，别选太浅的；选完日历马上变。",
                current = cur,
                canReset = false,
                onPick = { c ->
                    onSettings(
                        when (slot) {
                            0 -> settings.copy(cDay = c)
                            1 -> settings.copy(cMid = c)
                            2 -> settings.copy(cNight = c)
                            else -> settings.copy(cRest = c)
                        }
                    )
                    tintWheel = null
                },
                onReset = { tintWheel = null },
                onDismiss = { tintWheel = null }
            )
        }

        if (wheelOpen) {
            AccentWheelSheet(
                title = "自定义主题色",
                hint = "外圈转色相，越往圆心越淡，亮度在下面拉；选完按钮、选中态都跟着变。",
                current = accentOf(settings.accent).let { if (dark) it.dark else it.light },
                canReset = settings.accent.startsWith("c:"),
                onPick = { c ->
                    onSettings(settings.copy(accent = "c:" + "%06X".format(c)))
                    wheelOpen = false
                },
                onReset = {
                    onSettings(settings.copy(accent = "blue"))
                    wheelOpen = false
                },
                onDismiss = { wheelOpen = false }
            )
        }

        tintPick?.let { slot ->
            val cur = when (slot) {
                0 -> ShiftTint.day
                1 -> ShiftTint.mid
                2 -> ShiftTint.night
                else -> ShiftTint.rest
            }
            ShiftTintSheet(
                title = when (slot) {
                    0 -> "白班颜色"
                    1 -> "中班颜色"
                    2 -> "夜班颜色"
                    else -> "休息颜色"
                },
                current = cur,
                onPick = { c ->
                    onSettings(
                        when (slot) {
                            0 -> settings.copy(cDay = c)
                            1 -> settings.copy(cMid = c)
                            2 -> settings.copy(cNight = c)
                            else -> settings.copy(cRest = c)
                        }
                    )
                    tintPick = null
                },
                onCustom = {
                    tintWheel = slot
                    tintPick = null
                },
                onReset = {
                    onSettings(
                        when (slot) {
                            0 -> settings.copy(cDay = 0)
                            1 -> settings.copy(cMid = 0)
                            2 -> settings.copy(cNight = 0)
                            else -> settings.copy(cRest = 0)
                        }
                    )
                    tintPick = null
                },
                onDismiss = { tintPick = null }
            )
        }
    }
}

/** 色轮外圈的色相环（每 10° 一档，闭回起点） */
private val HueRing: List<Color> = (0..36).map { i ->
    Color(android.graphics.Color.HSVToColor(floatArrayOf((i * 10f) % 360f, 1f, 1f)))
}

/**
 * 轮盘取色：中间的圆盘 = 色相绕圈（0° 在右，顺时针）+ 越往中心越淡（饱和度），
 * 下面一条「亮度」滑块压暗。选完给 RRGGBB。
 */
@Composable
private fun AccentWheelSheet(
    title: String,
    hint: String,
    current: Color,
    canReset: Boolean,
    onPick: (Long) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val start = remember(current) {
        FloatArray(3).also {
            android.graphics.Color.colorToHSV(
                android.graphics.Color.rgb(
                    (current.red * 255f).toInt().coerceIn(0, 255),
                    (current.green * 255f).toInt().coerceIn(0, 255),
                    (current.blue * 255f).toInt().coerceIn(0, 255)
                ),
                it
            )
        }
    }
    var hue by remember { mutableStateOf(start[0]) }
    var sat by remember { mutableStateOf(start[1].coerceIn(0.12f, 1f)) }
    var value by remember { mutableStateOf(start[2].coerceIn(0.15f, 1f)) }
    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
    val picked = Color(argb)
    val hex = "%06X".format(argb and 0xFFFFFF)

    IosSheet(onDismiss) {
        Text(title, color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text(hint, color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(14.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .size(232.dp)
                    .pointerInput(Unit) {
                        fun pick(p: Offset) {
                            val r = size.width / 2f
                            val dx = p.x - r
                            val dy = p.y - r
                            val d = kotlin.math.hypot(dx, dy)
                            sat = (d / r).coerceIn(0f, 1f)
                            if (d > 6f) {
                                val a = Math.toDegrees(kotlin.math.atan2(dy, dx).toDouble()).toFloat()
                                hue = (a + 360f) % 360f
                            }
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            pick(down.position)
                            down.consume()
                            do {
                                val ev = awaitPointerEvent()
                                ev.changes.forEach { if (it.pressed) { pick(it.position); it.consume() } }
                            } while (ev.changes.any { it.pressed })
                        }
                    }
            ) {
                val r = size.minDimension / 2f
                val c = center
                drawCircle(brush = Brush.sweepGradient(HueRing), radius = r, center = c)
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White,
                        0.72f to Color.White.copy(alpha = 0.35f),
                        1f to Color.White.copy(alpha = 0f),
                        center = c,
                        radius = r
                    ),
                    radius = r,
                    center = c
                )
                if (value < 0.999f) {
                    drawCircle(Color.Black.copy(alpha = (1f - value) * 0.92f), radius = r, center = c)
                }
                val ang = Math.toRadians(hue.toDouble())
                val px = c.x + (kotlin.math.cos(ang) * r * sat).toFloat()
                val py = c.y + (kotlin.math.sin(ang) * r * sat).toFloat()
                drawCircle(Color.White, radius = 12.dp.toPx(), center = Offset(px, py), style = Stroke(width = 3.dp.toPx()))
                drawCircle(picked, radius = 8.dp.toPx(), center = Offset(px, py))
            }
        }

        Spacer(Modifier.height(10.dp))
        IosSliderRow(
            label = "亮度",
            value = value,
            range = 0.15f..1f,
            valueText = "${(value * 100).toInt()}%",
            hint = "同一个色相，亮度往下拉就沉，往上提就亮"
        ) { value = it }

        Spacer(Modifier.height(6.dp))
        val p = LocalPalette.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(p.fill.copy(alpha = if (p.dark) 0.7f else 0.6f))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(picked))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("#$hex", color = TextMain, style = IosType.subhead)
                Text(
                    "色相 ${hue.toInt()}°　饱和 ${(sat * 100).toInt()}%",
                    color = TextDim, style = IosType.caption2
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        IosButton("用这个颜色") { onPick(argb.toLong() and 0xFFFFFFL) }
        if (canReset) {
            Spacer(Modifier.height(8.dp))
            IosButton("回到默认", style = IosButtonStyle.Gray, onClick = onReset)
        }
    }
}

@Composable
private fun IosSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    hint: String? = null,
    onChange: (Float) -> Unit
) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TextMain, style = IosType.body)
            Spacer(Modifier.weight(1f))
            Text(valueText, color = p.blue, style = IosType.subhead)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = p.blue,
                activeTrackColor = p.blue,
                inactiveTrackColor = p.fill.copy(alpha = if (p.dark) 0.8f else 1f)
            )
        )
        if (hint != null) {
            Text(hint, color = TextDim, style = IosType.caption2)
        }
    }
}

/** 班次色块：左边一个胶囊预览，点开取色面板 */
@Composable
private fun ShiftTintRow(
    name: String,
    color: Color,
    slot: Int,
    last: Boolean = false,
    onClick: (Int) -> Unit
) {
    IosRow(
        label = name,
        last = last,
        onClick = { onClick(slot) },
        tail = {
            Box(
                Modifier
                    .size(width = 44.dp, height = 24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(color)
            )
            Spacer(Modifier.width(6.dp))
            IosChevron()
        }
    )
}

private val TINT_PRESETS = listOf(
    0xFF0A84FF, 0xFF2E9BFF, 0xFF5AC8FA, 0xFF00C7BE,
    0xFF30D158, 0xFF8FBF3F, 0xFFFFD60A, 0xFFFF9F0A,
    0xFFFF6B35, 0xFFFF453A, 0xFFE45C7B, 0xFFBF5AF2,
    0xFF7C5CD6, 0xFF5E5CE6, 0xFF7B5B47, 0xFFB27A5C,
    0xFF8E8E93, 0xFF48484A, 0xFF1C1C1E, 0xFFF2F2F7
)

@Composable
private fun ShiftTintSheet(
    title: String,
    current: Color,
    onPick: (Long) -> Unit,
    onCustom: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    IosSheet(onDismiss) {
        Text(title, color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(3.dp))
        Text("选一个色；色块里的班次名是白字，别选太浅的。", color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TINT_PRESETS.chunked(5).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { c ->
                        val col = Color(c)
                        val on = col.value == current.value
                        Box(
                            Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(col)
                                .then(
                                    if (on) Modifier.border(
                                        2.dp,
                                        LocalPalette.current.text.copy(alpha = 0.9f),
                                        RoundedCornerShape(11.dp)
                                    ) else Modifier
                                )
                                .clickable { onPick(c) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        IosButton("用轮盘自己调", style = IosButtonStyle.Gray, onClick = onCustom)
        Spacer(Modifier.height(8.dp))
        IosButton("恢复默认颜色", onClick = onReset)
    }
}

/** 毫秒 → 0.0s / 12.3s */
private fun fmtMs(ms: Long): String = String.format("%.1fs", ms / 1000f)

/**
 * 保存音效：默认内置金币音，可以换成自己的——换的时候必须先在上传后的裁剪页里框出 0.8 秒。
 */
@Composable
private fun SubSfx(settings: Settings, onSettings: (Settings) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var pickPath by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        err = null
        scope.launch {
            val dst = withContext(Dispatchers.IO) {
                runCatching {
                    val mime = ctx.contentResolver.getType(uri).orEmpty()
                    val ext = mime.substringAfterLast('/', "").ifBlank { "m4a" }
                    val name = "sfx_up." + (if (ext.length in 2..5) ext else "m4a")
                    val f = File(ctx.filesDir, name)
                    ctx.contentResolver.openInputStream(uri)!!.use { ins ->
                        f.outputStream().use { out -> ins.copyTo(out) }
                    }
                    f.absolutePath
                }.getOrNull()
            }
            busy = false
            if (dst == null) err = "这个文件读不出来，换一个（mp3 / m4a / wav 都行）" else pickPath = dst
        }
    }

    val trimPath = pickPath
    if (trimPath != null) {
        SfxTrimPage(
            path = trimPath,
            onCancel = { pickPath = null },
            onSaved = { start ->
                onSettings(settings.copy(sfxPath = trimPath, sfxStart = start, sfxOn = true))
                pickPath = null
            }
        )
        return
    }

    SubPage("保存音效", onBack) {
        IosSection(
            header = "什么时候响",
            footer = "只在保存某一天时响，导入、导出、翻月都不响。"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosIconBadge(Icons.Outlined.VolumeUp, Green)
                Spacer(Modifier.width(12.dp))
                Text("保存提示音", color = TextMain, style = IosType.body)
                Spacer(Modifier.weight(1f))
                IosSwitch(settings.sfxOn) { on -> onSettings(settings.copy(sfxOn = on)) }
            }
        }

        IosSection(
            header = "年份轮盘的咔哒声",
            footer = "滑轮盘每过一年响一下，划得快响得密。和保存音效互不影响。"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosIconBadge(Icons.Outlined.Schedule, Amber)
                Spacer(Modifier.width(12.dp))
                Text("轮盘咔哒声", color = TextMain, style = IosType.body)
                Spacer(Modifier.weight(1f))
                IosSwitch(settings.wheelTick) { on -> onSettings(settings.copy(wheelTick = on)) }
            }
        }

        IosSection(
            header = "当前音效",
            footer = "只存起点和 0.8 秒长度，原文件不动；换掉就找不回来。"
        ) {
            IosRow(
                label = "音效",
                value = if (settings.sfxPath.isBlank()) "经典金币" else "自定义",
                valueColor = if (settings.sfxPath.isBlank()) TextDim else Blue
            )
            IosRow(
                label = "试听",
                value = "0.8 秒",
                labelColor = Blue,
                chevron = true,
                onClick = { Sfx.play(ctx, settings.sfxPath, settings.sfxStart) }
            )
            IosRow(
                label = "上传自己的音效",
                value = if (busy) "读取中…" else "mp3 / m4a / wav",
                labelColor = if (busy) TextDim else Blue,
                chevron = !busy,
                onClick = { if (!busy) picker.launch("audio/*") }
            )
            IosRow(
                label = "恢复内置金币",
                valueColor = Red,
                last = true,
                onClick = {
                    onSettings(settings.copy(sfxPath = "", sfxStart = 0L))
                }
            )
        }

        err?.let {
            IosSection(header = "没读出来") {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(it, color = Red, style = IosType.caption)
                }
            }
        }

        IosSection(header = "说明") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    "内置那条是把经典马里奥金币音（两个音，B5 → E6）剪到 0.8 秒做的，存在安装包里，不联网、不上传。",
                    color = TextDim, style = IosType.caption2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "自己传的会在本机私有目录留一份，换手机请用「备份全部数据」——备份里只存路径，音效文件要重新传。",
                    color = TextDim, style = IosType.caption2
                )
            }
        }
    }
}

/**
 * 裁剪页（只在上传之后出现）：波形上拖着一条固定的 0.8 秒窗口，选完保存窗口起点。
 */
@Composable
private fun SfxTrimPage(path: String, onCancel: () -> Unit, onSaved: (Long) -> Unit) {
    val ctx = LocalContext.current
    var dur by remember(path) { mutableStateOf(0L) }
    var peaks by remember(path) { mutableStateOf(FloatArray(0)) }
    var startMs by remember(path) { mutableStateOf(0L) }
    var loading by remember(path) { mutableStateOf(true) }
    val win = Sfx.DURATION_MS

    LaunchedEffect(path) {
        val r = withContext(Dispatchers.IO) { AudioPeaks.read(path) }
        dur = r.durationMs
        peaks = r.peaks
        startMs = 0L
        loading = false
    }

    val maxStart = (dur - win).coerceAtLeast(0L)
    val p = LocalPalette.current
    // Canvas 的绘制作用域不是 @Composable，颜色要先取出来
    val waveColor = p.blue.copy(alpha = 0.5f)
    val edgeColor = p.blue

    SubPage("剪辑成 0.8 秒", onCancel) {
        IosSection(
            header = if (loading) "正在读这段声音…" else "拖出要的那 0.8 秒",
            footer = "固定取 0.8 秒，左右拖挑位置，试听准了再存。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                val shown = if (peaks.isEmpty()) FloatArray(96) { 0.12f } else peaks
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.fill.copy(alpha = if (p.dark) 0.45f else 0.55f))
                        .pointerInput(dur) {
                            if (dur <= 0L) return@pointerInput
                            val total = dur.toFloat()
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                down.consume()
                                // 按下就先用点中的位置居中，再跟手拖
                                startMs = ((down.position.x / size.width) * total - win / 2f).toLong()
                                    .coerceIn(0L, (dur - win).coerceAtLeast(0L))
                                var last = down.position.x
                                do {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.pressed } ?: break
                                    val dx = ch.position.x - last
                                    last = ch.position.x
                                    if (dx != 0f) {
                                        startMs = (startMs + (dx / size.width * total)).toLong()
                                            .coerceIn(0L, (dur - win).coerceAtLeast(0L))
                                    }
                                    ch.consume()
                                } while (ev.changes.any { it.pressed })
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val gap = 2.dp.toPx()
                    val bw = ((w - gap * (shown.size - 1)) / shown.size).coerceAtLeast(1f)
                    shown.forEachIndexed { i, v ->
                        val bh = (v.coerceIn(0.02f, 1f)) * (h - 8.dp.toPx())
                        drawRoundRect(
                            color = waveColor,
                            topLeft = Offset(i * (bw + gap), (h - bh) / 2f),
                            size = androidx.compose.ui.geometry.Size(bw, bh),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(bw / 2f)
                        )
                    }
                    if (dur > 0) {
                        val x0 = (startMs.toFloat() / dur) * w
                        val x1 = x0 + (win.toFloat() / dur) * w
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.16f),
                            topLeft = Offset(x0, 0f),
                            size = androidx.compose.ui.geometry.Size(x1 - x0, h),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                        )
                        drawRect(
                            color = edgeColor,
                            topLeft = Offset(x0, 0f),
                            size = androidx.compose.ui.geometry.Size(2.dp.toPx(), h)
                        )
                        drawRect(
                            color = edgeColor,
                            topLeft = Offset(x1 - 2.dp.toPx(), 0f),
                            size = androidx.compose.ui.geometry.Size(2.dp.toPx(), h)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (dur > 0) "${fmtMs(startMs)} — ${fmtMs(startMs + win)}" else "—",
                        color = TextMain, style = IosType.subhead
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (dur > 0) "全长 ${fmtMs(dur)}" else "读不出时长",
                        color = TextDim, style = IosType.caption2
                    )
                }
                if (dur in 1..(win - 1)) {
                    Spacer(Modifier.height(6.dp))
                    Text("这段只有 ${fmtMs(dur)}，不足 0.8 秒，存下来会放完就停。", color = Red, style = IosType.caption2)
                }
            }
        }

        IosSection(header = "听一下") {
            IosRow(
                label = "试听这一段",
                value = "0.8 秒",
                labelColor = Blue,
                chevron = true,
                onClick = { Sfx.play(ctx, path, startMs) }
            )
            IosRow(
                label = "从第 0 秒开始",
                valueColor = TextDim,
                last = true,
                onClick = { startMs = 0L }
            )
        }

        Spacer(Modifier.height(6.dp))
        IosButton(
            if (loading) "正在读取…" else "就用这一段",
            IosButtonStyle.Filled,
            Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Sfx.stopQuietly()
            onSaved(startMs.coerceIn(0L, maxStart))
        }
        Spacer(Modifier.height(8.dp))
        IosButton("重新选文件", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onCancel() }
    }
}

@Composable
private fun SubLab(settings: Settings, onSettings: (Settings) -> Unit, onBack: () -> Unit) {
    SubPage(
        "实验室", onBack,
        subtitle = "新交互先在这里试点，出问题可以单独关掉，不影响记账本身。"
    ) {
        IosSection(
            header = "实验功能",
            footer = "只影响交互和日志，不动算钱逻辑。"
        ) {
            IosRow(
                "预测返回",
                value = if (settings.labPredictiveBack) "开" else "关",
                height = 54.dp,
                tail = {
                    IosSwitch(settings.labPredictiveBack) {
                        onSettings(settings.copy(labPredictiveBack = it))
                    }
                }
            )
            IosRow(
                "一镜到底",
                value = if (settings.labOneShot) "开" else "关",
                height = 54.dp,
                tail = {
                    IosSwitch(settings.labOneShot) {
                        onSettings(settings.copy(labOneShot = it))
                    }
                }
            )
            // 高频埋点（每个滚动索引、每次按下都记一条）默认关：开着不卡但日志会被刷满，
            // 真要查年视图滚动的问题再打开
            IosRow(
                "详细日志",
                value = if (settings.labDetailLog) "开" else "关",
                height = 54.dp,
                last = true,
                tail = {
                    IosSwitch(settings.labDetailLog) {
                        onSettings(settings.copy(labDetailLog = it))
                    }
                }
            )
        }

        IosSection(header = "名词") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("预测返回", color = TextMain, style = IosType.footnote.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(3.dp))
                Text(
                    "从左边往右拖就是返回，这个手势一直都有；这个开关只管「要不要跟手预览」。" +
                        "开着：页面跟着手指挪、底下那页同步露出来、松手过三成才退；关掉：页面原地不动，划过去松手直接返回，省一点绘制。"
,
                    color = TextDim, style = IosType.caption
                )
                Spacer(Modifier.height(12.dp))
                Text("玻璃衍射", color = TextMain, style = IosType.footnote.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(3.dp))
                Text(
                    "按钮、胶囊、dock 边上那一点青/洋红——玻璃把光拆开留下的色散。" +
                        "只留在左上到右下这条对角上，不绕整圈；关掉之后只剩白 rim 和厚度，颜色更素，老机器也能省一点。",
                    color = TextDim, style = IosType.caption
                )
                Spacer(Modifier.height(12.dp))
                Text("一镜到底", color = TextMain, style = IosType.footnote.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(3.dp))
                Text(
                    "双指捏合进年视图、张开回月历的时候，不再用一个「淡出淡入」把画面切过去，而是月历整体缩小淡出、年视图在同一个画布上放大淡入，" +
                        "中间不出现空白帧，像镜头一路推过去。关掉就只有淡入淡出，更省一点。",
                    color = TextDim, style = IosType.caption
                )
            }
        }
    }
}

@Composable
private fun SubLogs(onBack: () -> Unit) {
    val p = LocalPalette.current
    val clip = LocalClipboardManager.current
    var tick by remember { mutableStateOf(0) }
    val text = remember(tick) { com.shuaiqi.shiftpay.core.Dbg.dump() }
    // 复制完按钮自己变一下：底下一行绿字太容易被忽略
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    SubPage("运行日志", onBack) {
        IosSection(
            header = "最近 ${com.shuaiqi.shiftpay.core.Dbg.count()} 条",
            footer = "翻页、导入、保存、崩溃都记一行。卡住或闪退就点「复制全部」发我。日志只在本机。"
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosButton(
                    if (copied) "已复制 ${com.shuaiqi.shiftpay.core.Dbg.count()} 条" else "复制全部",
                    if (copied) IosButtonStyle.Tinted else IosButtonStyle.Filled,
                    Modifier.weight(1f)
                ) {
                    clip.setText(AnnotatedString(com.shuaiqi.shiftpay.core.Dbg.dump()))
                    copied = true
                    Flash.show("日志已复制，直接粘进聊天框就行")
                }
                IosButton("刷新", IosButtonStyle.Gray, Modifier.weight(1f)) { tick++ }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosButton("清空", IosButtonStyle.Gray, Modifier.weight(1f)) {
                    com.shuaiqi.shiftpay.core.Dbg.clear()
                    tick++
                    Flash.show("日志已清空")
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (text.isBlank()) {
            IosSection(header = "内容") {
                Text(
                    "还没有日志。用一会儿再回来看。",
                    color = TextDim, style = IosType.caption,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            // 日志卡固定最大高度：超长时在卡内滚动，不再把整页撑长、顶乱布局。
            // 右侧一条细滑块当滚动条（Compose 1.6 没内置 Scrollbar，按 scrollState 比例手绘）。
            val logScroll = rememberScrollState()
            IosSection(header = "内容") {
                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    Box(
                        Modifier
                            .verticalScroll(logScroll)
                            .padding(start = 14.dp, end = 22.dp, top = 12.dp, bottom = 12.dp)
                    ) {
                        androidx.compose.foundation.text.selection.SelectionContainer {
                            Text(
                                text,
                                color = TextDim,
                                fontSize = 10.5.sp,
                                lineHeight = 15.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    if (logScroll.maxValue > 0) {
                        val viewH = maxHeight
                        val ratio = (logScroll.value.toFloat() / logScroll.maxValue)
                        val thumbH = (viewH * 0.28f).coerceIn(28.dp, viewH)
                        val top = (viewH - thumbH) * ratio
                        Box(
                            Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 6.dp)
                                .width(2.5.dp)
                                .height(thumbH)
                                .offset(y = top)
                                .clip(RoundedCornerShape(2.dp))
                                .background(p.thumb.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubAbout(onBack: () -> Unit, onOpen: (Sub) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalPalette.current
    var syncing by remember { mutableStateOf(false) }
    var syncMsg by remember { mutableStateOf<String?>(null) }
    val prefs = remember { ctx.getSharedPreferences("app", android.content.Context.MODE_PRIVATE) }
    var channel by remember { mutableStateOf(prefs.getString("channel", "stable") ?: "stable") }

    // 上次崩在哪儿：没有模拟器，UI 崩了只能靠这条记录定位，长按可以选中复制
    val crash = remember {
        ctx.getSharedPreferences("shiftpay", android.content.Context.MODE_PRIVATE)
            .getString("crash_last", null)
    }
    val repo = "https://github.com/LIUshuaiqi19/shiftpay"
    fun open(url: String) {
        runCatching {
            ctx.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            )
        }
    }

    SubPage("关于应用", onBack) {
        // 头卡：图标 + 名字 + 版本，底下一颗「检查更新」
        GlassPanel(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), radius = 20) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Brush.verticalGradient(listOf(p.orange, p.red))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("班", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("记班了", color = TextMain, style = IosType.headline)
                        Spacer(Modifier.height(3.dp))
                        Text("版本 $APP_VERSION · 构建 140", color = TextDim, style = IosType.caption)
                    }
                }
                Spacer(Modifier.height(14.dp))
                IosButton("检查更新", IosButtonStyle.Gray, Modifier.fillMaxWidth()) { onOpen(Sub.UPDATE) }
                Spacer(Modifier.height(8.dp))
                Text(
                    "免费使用，禁止商用。装新版是覆盖安装，数据不丢。",
                    color = TextDim, style = IosType.caption2
                )
            }
        }

        IosSection(
            header = "更新渠道",
            footer = "正式版只认标了 latest 的那一版；预览版把预发布也算上，能早一点拿到，也可能不稳。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("接收哪个", color = TextMain, style = IosType.body)
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(p.fill)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("新", color = p.orange, style = IosType.caption2,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                IosSegmented(
                    options = listOf("正式版", "预览版及正式版"),
                    index = if (channel == "preview") 1 else 0
                ) { i ->
                    channel = if (i == 1) "preview" else "stable"
                    prefs.edit().putString("channel", channel).apply()
                }
            }
        }

        IosSection {
            IosRow(
                "更新日志",
                value = "v$APP_VERSION",
                chevron = true,
                height = 52.dp,
                onClick = { open("$repo/blob/main/CHANGELOG.md") }
            )
            IosRow(
                "反馈邮箱",
                value = "2936656278@qq.com",
                chevron = true,
                height = 52.dp,
                onClick = { open("mailto:2936656278@qq.com") }
            )
            IosRow(
                "GitHub Discussions",
                value = null,
                chevron = true,
                height = 52.dp,
                onClick = { open("$repo/discussions") }
            )
            IosRow(
                "GitHub 仓库",
                value = "LIUshuaiqi19/shiftpay",
                chevron = true,
                last = true,
                height = 52.dp,
                onClick = { open(repo) }
            )
        }

        IosSection(footer = "三份都写在 App 里，不用联网也能看。") {
            IosRow("隐私政策", chevron = true, height = 52.dp, onClick = { onOpen(Sub.PRIVACY) })
            IosRow("用户协议", chevron = true, height = 52.dp, onClick = { onOpen(Sub.TERMS) })
            IosRow("开源许可", chevron = true, last = true, height = 52.dp, onClick = { onOpen(Sub.LICENSES) })
        }

        IosSection(
            header = "数据",
            footer = syncMsg ?: "不用注册，工资数据只在这台手机上，卸载就没了。"
        ) {
            IosRow("存哪", "应用私有目录")
            IosRow("包名", "com.shuaiqi.shiftpay")
            IosRow(
                "更新节假日",
                value = if (syncing) "正在拉取…" else "立即更新",
                chevron = !syncing,
                last = true,
                onClick = {
                    if (syncing) return@IosRow
                    syncing = true
                    scope.launch {
                        val n = withContext(Dispatchers.IO) { HolidaySync.refresh(ctx) }
                        if (n > 0) {
                            Calendar.reload(ctx)
                            syncMsg = "已更新 $n 年数据（${YearMonth.now().year}、${YearMonth.now().year + 1}）"
                        } else {
                            syncMsg = "没连上 timor.tech，日历继续用上次拉到的数据"
                        }
                        syncing = false
                    }
                }
            )
        }

        if (crash != null) {
            IosSection(
                header = "上次闪退",
                footer = "崩溃堆栈，长按可复制，发我就能定位。"
            ) {
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Text(
                        crash.take(1600),
                        color = TextDim,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

/**
 * 使用指引：三条必须做的 + 三条可选的，每条一句话，能跳的直接跳过去。
 * 不做多页轮播——装完 App 第一件事是算工资，不是看教程。
 */
@Composable
private fun SubGuide(onBack: () -> Unit, onOpen: (Sub) -> Unit) {
    val p = LocalPalette.current
    @Composable
    fun step(n: Int, title: String, body: String, last: Boolean = false) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (p.dark) Color(0xFF2C2C2E) else Color(0xFFEDEDF0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "$n",
                    color = TextDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, style = IosType.body)
                Spacer(Modifier.height(3.dp))
                Text(body, color = TextDim, style = IosType.footnote, lineHeight = 19.sp)
            }
        }
    }

    SubPage("使用指引", onBack, subtitle = "三步就能用起来，后面几步是可选的") {
        IosSection(header = "必须做的三步") {
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                step(
                    1, "填工资底数",
                    "我的 → 薪资设置：底薪、绩效、技能、房租，社保和公积金照工资条填。" +
                        "算得准不准，全看这几项。"
                )
                step(
                    2, "选工作模式",
                    "我的 → 工作模式：三班倒、两班倒、双休、一周一倒…选完日历自己排班，" +
                        "不用一天天点。"
                )
                step(
                    3, "在日历上记一天",
                    "首页点某一天：挑班次（白 / 中 / 夜 / 休），有加班就填小时数，存下来会响一声。",
                    last = true
                )
            }
        }

        IosSection(header = "用顺了再管这几件") {
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                step(
                    4, "导入公司考勤",
                    "我的 → 考勤导入：3 班倒模式能读公司的考勤 xlsx，一次把整月班次、加班、补贴读进来，" +
                        "再自动算成工资明细。"
                )
                step(
                    5, "看钱",
                    "底部「结算」是本月明细，五险一金、个税、预计实发都在这里；「年度」看全年每月税前税后。"
                )
                step(
                    6, "备份",
                    "我的 → 备份：导一个文件出去。换手机、清数据、卸载之前一定要先导，卸载等于全删。",
                    last = true
                )
            }
        }

        IosSection(footer = "指引只讲怎么开始，各项规则都在对应的设置页里，改完当场生效。") {
            IosRow(
                "去薪资设置",
                chevron = true,
                height = 52.dp,
                leading = { IosIconBadge(Icons.Outlined.Payments, Green) },
                dividerInset = 56.dp,
                onClick = { onOpen(Sub.SALARY) }
            )
            IosRow(
                "去工作模式",
                chevron = true,
                height = 52.dp,
                leading = { IosIconBadge(Icons.Outlined.Repeat, Blue) },
                dividerInset = 56.dp,
                onClick = { onOpen(Sub.PATTERN) }
            )
            IosRow(
                "去年度统筹",
                chevron = true,
                last = true,
                height = 52.dp,
                leading = { IosIconBadge(Icons.Outlined.CalendarMonth, Amber) },
                dividerInset = 56.dp,
                onClick = { onOpen(Sub.YEAR) }
            )
        }
    }
}

/**
 * 两段式选择器：灰底轨道 + 白色滑块。
 * 不用 Material 的 SegmentedButton，那套胶囊边距偏大，压不进 14dp 的卡片内边距。
 */
@Composable
private fun IosSegmented(options: List<String>, index: Int, onPick: (Int) -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(p.fill)
    ) {
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, label ->
                val on = i == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(2.5.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (on) p.thumb else Color.Transparent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPick(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (on) TextMain else TextDim,
                        fontSize = 14.sp,
                        fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** 文本页：一页全是「小标题 + 正文」的条目，隐私政策 / 用户协议 / 开源许可共用这一个 */
@Composable
private fun DocPage(title: String, onBack: () -> Unit, blocks: List<Pair<String, String>>) {
    SubPage(title, onBack) {
        blocks.forEach { (head, body) ->
            IosSection(header = head) {
                Text(
                    body,
                    color = TextMain,
                    style = IosType.footnote,
                    lineHeight = 20.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
        Text(
            "最后更新：2026-12-25",
            color = TextDim,
            style = IosType.caption2,
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, top = 2.dp, bottom = 8.dp)
        )
    }
}

private val PRIVACY_BLOCKS: List<Pair<String, String>> = listOf(
    "收集了什么" to
        "没有账号，不收集手机号、设备号、位置、通讯录，也没有统计 SDK 和广告 SDK。" +
        "App 不知道你是谁，只知道自己算出了一张工资表。",
    "数据存在哪" to
        "排班、考勤、工资、设置全部写在这台手机的私有目录（/data/data/com.shuaiqi.shiftpay），" +
        "不上传、不同步、不备份到任何服务器。卸载或清除数据就等于全删，删之前先导出备份。",
    "什么时候联网" to
        "只有两件事会出网：\n" +
        "1. 检查更新 —— 访问 github.com 与 api.github.com，只读公开的发布信息，请求里除了 App 名字没有别的东西。\n" +
        "2. 更新节假日 —— 访问 timor.tech，拿国务院办公厅通知整理出来的放假安排，不带任何本机数据。\n" +
        "除此之外断网也能完整使用。",
    "导出的文件" to
        "导出的考勤 Excel、备份文件放在你自己选的位置，App 不留副本、不上传。" +
        "发给谁、存哪儿由你决定，那之后的安全不再由 App 负责。",
    "权限" to
        "网络：查更新、同步节假日。\n" +
        "存储（按系统版本走媒体/文档权限）：只在导入考勤、导出表格、选背景图、上传音效时使用。\n" +
        "通知：只有提醒类功能会用到，不给也不影响算工资。",
    "第三方" to
        "没有第三方统计、推送、广告、崩溃上报。依赖只有 AndroidX 与 Jetpack Compose（Apache-2.0），" +
        "全部编译进安装包，不额外联网。"
)

private val TERMS_BLOCKS: List<Pair<String, String>> = listOf(
    "授权范围" to
        "本 App 采用 PolyForm Noncommercial License 1.0.0：免费使用、可以自己改、可以自己编译，" +
        "但禁止商用 —— 不许上架应用商店、不许售卖或随硬件捆绑、不许接进收费产品或订阅服务、" +
        "不许在公司内部作为经营工具使用。商用需要单独书面授权（2936656278@qq.com）。",
    "算钱口径" to
        "月计薪天数 21.75；底薪按当月实际出勤折算；绩效、技能、房租这些固定项不打折；" +
        "白班 08:30—21:00 计 11.5 小时、中班 13:00—次日 01:30 计 11.5 小时、夜班 21:00—次日 06:00 计 11 小时；" +
        "加班按 1.5 / 2 / 3 倍分池，缺勤先抵 1.5 倍池再抵 2 倍池。以上都可以在薪资设置里改，以你改过的为准。",
    "不提供担保" to
        "算出来的数只作参考，发多少以公司财务口径为准；节假日以国务院办公厅通知为准，" +
        "第三方整理的数据可能滞后或有误。App 按「现状」提供，不承诺适销性或特定用途适用性。",
    "数据责任" to
        "数据只存在你手机上。卸载、清数据、换机、手机损坏都会导致数据丢失，" +
        "请自己定期导出备份。因未备份造成的损失由使用者承担。",
    "协议变更" to
        "协议随版本更新，安装新版本即视为接受更新后的协议。不接受可以停止使用并卸载。", 
    "免责" to
        "在法律允许的最大范围内，作者不对使用本 App 产生的任何直接或间接损失承担责任，" +
        "包括但不限于工资算错导致的少发多发、数据丢失、误工。"
)

private val LICENSE_BLOCKS: List<Pair<String, String>> = listOf(
    "记班了（本 App）" to
        "PolyForm Noncommercial License 1.0.0\n" +
        "Copyright (c) 2026 刘帅崎 (LIUshuaiqi19)\n" +
        "完整条款见仓库根目录的 LICENSE 文件：github.com/LIUshuaiqi19/shiftpay/blob/main/LICENSE",
    "AndroidX / Jetpack Compose / Kotlin" to
        "Apache License 2.0 —— 界面、状态、图形层全部由 Compose 绘制，" +
        "没有引入第三方 UI 库、图表库或图片加载库。",
    "农历数据" to
        "2000—2098 的农历年表由 lunardate 项目的历年数据导出后离线打包，" +
        "只做「几月初几 / 干支 / 生肖」换算，不含宜忌黄历。",
    "节假日数据" to
        "2000—2026 的放假安排内置在安装包里；今年与明年跟 timor.tech 整理的国务院办公厅通知对齐。" +
        "数据本身是政府公开信息整理，不主张额外权利。",
    "音效" to
        "保存提示音是安装包内的一段 0.5 秒短音频（res/raw）；" +
        "你也可以在「保存音效」里上传自己的音频，那部分版权归你。",
    "字体与图标" to
        "全部使用系统字体与 Material 图标（Apache-2.0），未内置第三方字体文件。"
)

/**
 * 更新页。
 *
 * 这一版只是把「怎么更新」写清楚，还没有真的去问服务器：
 * 仓库还没上传，写一个会联网检查的按钮等于骗人。等 Releases 建好，
 * 这里换成一次 GET + 版本号比较，按钮就真能用了。
 */
/**
 * 更新页：进页面自动问一次 GitHub Releases，也能手动重查。
 *
 * 仓库地址是写死在 `GhUpdate` 里的：这是个只认自己仓库的工具，
 * 做成可配置反而多出一堆「填错了地址」的问题。
 */
/**
 * 启动时的更新弹窗：三种形态共用一块卡。
 * - 公告（tag 后缀 read）：只有「知道了」，看过记下 tag，同一个公告不再弹
 * - 强制（yes）：没有关闭途径，点外面和返回键都无效，只有「立即更新」
 * - 普通：可以「稍后」，也可以直接去下
 */
@Composable
private fun UpdateDialog(release: GhUpdate.Release, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()
    val force = release.kind == GhUpdate.Kind.FORCE
    val notice = release.kind == GhUpdate.Kind.NOTICE
    val title = when {
        notice -> "公告"
        force -> "需要更新到 ${release.version}"
        else -> "有新版本 ${release.version}"
    }
    val notes = if (notice) NOTICE_TEXT else release.notes.trim().ifBlank {
        "这版没写更新内容，装上去就是最新的。"
    }
    // -1 没开始；0..100 下载中；101 校验中；102 已交给系统安装器
    var pct by remember { mutableStateOf(-1) }
    var err by remember { mutableStateOf<String?>(null) }

    fun openInBrowser() {
        val url = release.apkUrl.ifBlank { release.pageUrl }
        if (url.isNotBlank()) runCatching {
            ctx.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            )
        }
        if (!force) onClose()
    }

    /**
     * 应用内更新：先看有没有「安装未知应用」的权限，没有就跳开关页；
     * 下载到缓存目录，验签名，过了再交给系统安装器。MD5 只防传坏，签名才认来源。
     */
    fun start() {
        if (pct >= 0) return
        if (release.apkUrl.isBlank()) {
            err = "这个 release 没挂安装包，只能去浏览器里下"
            return
        }
        if (!com.shuaiqi.shiftpay.core.Updater.canInstall(ctx)) {
            com.shuaiqi.shiftpay.core.Updater.openInstallSetting(ctx)
            err = "先去打开「允许安装未知应用」，回来再点一次"
            return
        }
        err = null
        pct = 0
        scope.launch {
            val (f, msg) = com.shuaiqi.shiftpay.core.Updater.prepare(ctx, release.apkUrl) { pct = it }
            if (f == null) {
                pct = -1
                err = msg
                return@launch
            }
            pct = 101
            val go = com.shuaiqi.shiftpay.core.Updater.install(ctx, f)
            if (go.isSuccess) {
                pct = 102
                if (!force) onClose()
            } else {
                pct = 101
                err = "唤起安装器失败：${go.exceptionOrNull()?.message ?: "系统拦了"}"
            }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = { if (!force) onClose() },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = !force,
            dismissOnClickOutside = !force,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { if (!force) onClose() } },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (p.dark) p.card2 else Color.White)
                    .pointerInput(Unit) { detectTapGestures { } },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    title,
                    color = TextMain,
                    style = IosType.headline,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)
                )
                if (!notice && release.sizeBytes > 0 && pct < 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "安装包 ${String.format("%.2f", release.sizeBytes / 1024.0 / 1024.0)} MB · 覆盖安装不丢数据",
                        color = TextDim, style = IosType.caption2
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    notes,
                    color = TextDim,
                    style = IosType.footnote,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState())
                )
                if (pct >= 0) {
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(p.hairline)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(if (pct in 0..100) pct / 100f else 1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Blue)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        when {
                            pct in 0..100 -> "正在下载 $pct%"
                            pct == 101 -> "正在校验签名…"
                            else -> "已交给系统安装器，跟着系统提示点就行"
                        },
                        color = TextDim, style = IosType.caption2
                    )
                }
                if (err != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        err!!,
                        color = Red,
                        style = IosType.caption2,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { openInBrowser() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("改成在浏览器里下载", color = Blue, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(p.hairline)
                )
                if (notice) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onClose
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text("知道了", color = Blue, fontSize = 17.sp) }
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        if (!force) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { if (pct < 0) onClose() },
                                contentAlignment = Alignment.Center
                            ) { Text("稍后", color = TextDim, fontSize = 17.sp) }
                            Box(Modifier.width(0.5.dp).height(46.dp).background(p.hairline))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { start() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when {
                                    pct in 0..100 -> "下载中 $pct%"
                                    pct == 101 -> "校验中…"
                                    pct == 102 -> "已开始"
                                    else -> if (force) "立即更新" else "下载并安装"
                                },
                                color = if (force) Red else Blue,
                                fontSize = 17.sp,
                                fontWeight = if (force || pct < 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubUpdate(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<GhUpdate.Release?>(null) }
    var failed by remember { mutableStateOf(false) }
    // 应用内更新：-1 没开始，0..100 下载中，101 校验/等待系统安装器
    var pct by remember { mutableStateOf(-1) }
    var updErr by remember { mutableStateOf<String?>(null) }
    var installed by remember { mutableStateOf(false) }
    val nPrefs = ctx.getSharedPreferences("app", android.content.Context.MODE_PRIVATE)
    var muted by remember { mutableStateOf(nPrefs.getBoolean("noticeMute", false)) }

    fun openUrl(url: String) {
        if (url.isBlank()) return
        runCatching {
            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }
    }

    fun check() {
        if (busy) return
        busy = true
        failed = false
        scope.launch {
            val previewCh = ctx.getSharedPreferences("app", android.content.Context.MODE_PRIVATE)
                .getString("channel", "stable") == "preview"
            val r = GhUpdate.latest(preview = previewCh)
            release = r
            failed = r == null
            busy = false
        }
    }
    LaunchedEffect(Unit) { check() }

    val hasNew = release != null && release!!.kind != GhUpdate.Kind.NOTICE &&
        GhUpdate.newer(release!!.version, APP_VERSION)
    val isNotice = release?.kind == GhUpdate.Kind.NOTICE

    SubPage("更新", onBack) {
        IosSection(
            header = "当前装的是",
            footer = "同包名同签名，覆盖装不丢数据。"
        ) {
            IosRow("版本", APP_VERSION)
            IosRow("构建号", "140", last = true)
        }

        IosSection(
            header = "线上最新",
            footer = "只查 GitHub 公开接口，不登录、不带账号。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                when {
                    busy -> Text("正在问 GitHub…", color = TextDim, style = IosType.footnote)
                    failed -> Text(
                        "连不上 GitHub（网络被挡或刚发版还没同步）。刷新一下再试，或者按下面的手动步骤装。",
                        color = TextDim, style = IosType.footnote
                    )
                    release == null -> Text("还没有发布过版本。", color = TextDim, style = IosType.footnote)
                    hasNew -> {
                        Text(
                            if (release!!.kind == GhUpdate.Kind.FORCE) "必须更新：${release!!.tag}"
                            else "有新版：${release!!.tag}",
                            color = Blue, style = IosType.body
                        )
                        if (release!!.sizeBytes > 0) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "安装包 ${String.format("%.2f", release!!.sizeBytes / 1024.0 / 1024.0)} MB · 换签同包，直接覆盖",
                                color = TextDim, style = IosType.caption2
                            )
                        }
                    }
                    isNotice -> Text("有一条公告（${release!!.tag}）", color = Blue, style = IosType.body)
                    else -> Text("已是最新（${release!!.tag}）", color = Green, style = IosType.body)
                }
                Spacer(Modifier.height(10.dp))
                Row {
                    IosButton(
                        if (busy) "查询中" else "检查更新",
                        IosButtonStyle.Gray,
                        Modifier.weight(1f),
                        enabled = !busy
                    ) { check() }
                    if (hasNew) {
                        Spacer(Modifier.width(10.dp))
                        IosButton(
                            when {
                                pct in 0..100 -> "下载中 $pct%"
                                pct == 101 -> "校验中…"
                                installed -> "已开始安装"
                                else -> "下载并安装"
                            },
                            IosButtonStyle.Filled,
                            Modifier.weight(1f),
                            enabled = pct < 0
                        ) {
                            val r = release ?: return@IosButton
                            updErr = null
                            installed = false
                            pct = 0
                            scope.launch {
                                val (f, msg) =
                                    com.shuaiqi.shiftpay.core.Updater.prepare(ctx, r.apkUrl) { pct = it }
                                if (f == null) {
                                    pct = -1
                                    updErr = msg
                                    return@launch
                                }
                                pct = 101
                                val go = com.shuaiqi.shiftpay.core.Updater.install(ctx, f)
                                if (go.isSuccess) {
                                    installed = true
                                } else {
                                    updErr = "唤起安装器失败：${go.exceptionOrNull()?.message ?: "系统拦了"}"
                                }
                                pct = -1
                            }
                        }
                    }
                }
                // 进度条 + 结果：和启动弹窗一致，失败了也给浏览器这条退路
                if (pct in 0..100) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(LocalPalette.current.hairline)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(pct / 100f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Blue)
                        )
                    }
                }
                if (installed) {
                    Spacer(Modifier.height(8.dp))
                    Text("安装包已下载并校验通过，跟着系统的安装提示点就行。", color = Green, style = IosType.caption2)
                }
                if (updErr != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(updErr!!, color = Red, style = IosType.caption2)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { openUrl(release?.apkUrl ?: release?.pageUrl.orEmpty()) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("改成在浏览器里下载", color = Blue, fontSize = 13.sp)
                    }
                }
                if (hasNew) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { openUrl(release?.pageUrl.orEmpty()) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("打开 Release 页面", color = TextDim, fontSize = 12.sp)
                    }
                }
            }
        }

        IosSection(
            header = "怎么装新版",
            footer = "每个版本一个 APK，挂在 Releases 上。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                listOf(
                    "上面那个「下载」会打开浏览器，下完点开安装",
                    "系统提示「未知来源」就临时允许一次",
                    "覆盖安装，别先卸载（卸载等于清数据）",
                    "装完打开 → 我的 → 版本，版本号变了就说明装上了"
                ).forEachIndexed { i, line ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            "${i + 1}.",
                            color = TextDim, style = IosType.footnote,
                            modifier = Modifier.width(18.dp)
                        )
                        Text(line, color = TextMain, style = IosType.footnote)
                    }
                    if (i < 3) Spacer(Modifier.height(8.dp))
                }
            }
        }

        IosSection(
            header = "公告提醒",
            footer = "关掉之后线上再发公告也不会弹；只影响启动时的公告，不影响查新版。"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosIconBadge(Icons.Outlined.Event, Blue)
                Spacer(Modifier.width(12.dp))
                Text("接收公告", color = TextMain, style = IosType.body)
                Spacer(Modifier.weight(1f))
                IosSwitch(!muted) { on ->
                    muted = !on
                    nPrefs.edit().putBoolean("noticeMute", muted).apply()
                }
            }
        }

        IosSection(header = "本版") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                listOf(
                    "启动时弹一次公告：免费使用，禁止商用",
                    "公告只弹一次，弹过就记下来，之后不再打扰；更新页里能开回来",
                    "许可证改成 PolyForm Noncommercial：可自用、可改、可学习，商用要授权",
                    "更新页的「本版」改成写当前版本，不再停留在旧内容"
                ).forEach { line ->
                    Row(Modifier.fillMaxWidth()) {
                        Text("·", color = TextDim, style = IosType.footnote, modifier = Modifier.width(12.dp))
                        Text(line, color = TextMain, style = IosType.footnote)
                    }
                    Spacer(Modifier.height(7.dp))
                }
            }
        }
    }
}

/**
 * 打赏页：两张收款码，别的什么都不做。
 *
 * 码是静态图（res/drawable 里的 webp），点了不会跳转、不联网、不记录——
 * 扫码付钱发生在对方的 App 里，这边什么都拿不到。
 */
@Composable
private fun SubDonate(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    // 存图：8/9 要存储权限，10 以后 MediaStore 直接写，不弹任何框
    var pending by remember { mutableStateOf<Pair<Int, String>?>(null) }
    fun doSave(id: Int, name: String) {
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                com.shuaiqi.shiftpay.core.Saver.saveDrawable(ctx, id, name)
            }
            Flash.show(
                r.fold(
                    { "已存到 $it" },
                    { "没存上：${it.message ?: "系统不让写相册"}" }
                )
            )
        }
    }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        val p = pending
        pending = null
        if (ok && p != null) doSave(p.first, p.second) else if (!ok) Flash.show("没给存储权限，存不进相册")
    }
    fun save(id: Int, name: String) {
        if (com.shuaiqi.shiftpay.core.Saver.needsPerm(ctx)) {
            pending = id to name
            permLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            doSave(id, name)
        }
    }

    SubPage("打赏", onBack) {
        IosSection(
            header = "先说清楚",
            footer = "不打赏也能用全部功能，打赏不解锁任何东西。"
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    "这个 App 没有广告、没有注册、没有服务器，数据全在你手机上。" +
                        "如果它帮你少算错一次加班费，愿意的话可以扫下面任意一张。",
                    color = TextMain, style = IosType.footnote
                )
            }
        }

        IosSection(
            header = "微信",
            footer = "存进相册后，微信「扫一扫 → 相册」选这张图。"
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.qr_wechat),
                    contentDescription = "微信收款码",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
                IosButton("保存到相册", IosButtonStyle.Gray, Modifier.fillMaxWidth()) {
                    save(R.drawable.qr_wechat, "微信收款码")
                }
            }
        }

        IosSection(
            header = "支付宝",
            footer = "存进相册后，支付宝「扫一扫 → 相册」选这张图。"
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.qr_alipay),
                    contentDescription = "支付宝收款码",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
                IosButton("保存到相册", IosButtonStyle.Gray, Modifier.fillMaxWidth()) {
                    save(R.drawable.qr_alipay, "支付宝收款码")
                }
            }
        }

        IosSection(header = "几句实话") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                listOf(
                    "金额随意，一块两块也是心意，别为了打赏把自己搞紧张。",
                    "打赏是赠与，付了不退；也不对应任何服务承诺或售后。",
                    "二维码是静态的，App 不会因为你扫码拿到任何信息，也不知道谁打了赏。"
                ).forEachIndexed { i, line ->
                    Text(line, color = TextDim, style = IosType.footnote)
                    if (i < 2) Spacer(Modifier.height(8.dp))
                }
            }
        }

        // 打赏页顺手把联系方式放在这：想反馈问题的人，多半是翻到这个页面来的。
        IosSection(
            header = "联系作者",
            footer = "点一下复制。报 bug 请附「运行日志」里复制的那段。"
        ) {
            IosRow(
                label = "邮箱",
                value = DONATE_MAIL,
                valueColor = Blue,
                last = true,
                onClick = {
                    clip.setText(AnnotatedString(DONATE_MAIL))
                    copied = true
                    Flash.show("邮箱已复制")
                },
                tail = {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                        contentDescription = if (copied) "已复制" else "复制邮箱",
                        tint = TextDim,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

private const val DONATE_MAIL = "2936656278@qq.com"

/**
 * 免责声明。
 *
 * 这一版把「钱只在本机」「农历只是日期」「打赏是赠与」「包从哪来」都写进去了：
 * 加功能容易顺手加一句「本工具不负责」，但真正会被人拿来问的是这几条。
 */
@Composable
private fun SubDisclaimer(onBack: () -> Unit) {
    val items = listOf(
        "1. 这是个私人记账工具，不是官方考勤或薪资系统，和公司、劳动部门没有任何关系。",
        "2. 算出来的加班费、补贴、个税都只是按你填的规则推出来的参考值。发多少以公司工资条和银行到账为准，差几十块别拿这个去理论。",
        "3. 法定节假日和调休来自国务院办公厅历年放假通知，2000—2026 已经内置；今年和明年会跟 timor.tech 整理的版本对齐，联网失败就用内置那份，可能滞后。2027 起通知还没发，只标 13 天法定节假日，不合并连休、不设调休上班。有出入请在「我的 → 年假期」里逐天改，改过的以你改的为准。",
        "4. 农历（正月初一、闰月、干支、生肖）是一张 2000—2098 的离线表，只用来显示日期，不含宜忌、算命这类内容；表外年份就不显示农历，不会瞎猜。",
        "5. App 只在为节假日取数据时发一次网络请求，不带参数、不带你的数据。班次、工时、工资、姓名、导入的考勤表全部只存在本机应用目录：不上传、不统计、不备份到云端。卸载或清除数据就没了，换手机请先用「备份全部数据」导一份 json。",
        "6. 导入的公司考勤表只在你手机上解析，原文件不会被改动，也不会外传。",
        "7. 打赏是自愿赠与，付了不退，也不对应任何功能解锁或售后承诺；不打赏一样能用全部功能。收款码是静态图片，App 不会知道你扫没扫、给了多少。",
        "8. 新版以 APK 形式从 GitHub Releases 发布，同包名同签名可以覆盖安装。只对这个渠道出去的包负责，从别处转来的包请自己判断来源。",
        "9. 因使用本工具产生的任何争议、损失，作者不承担责任。继续用就表示你认这一条。"
    )
    SubPage("免责声明", onBack) {
        IosSection(header = "须知") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                items.forEachIndexed { i, line ->
                    Text(line, color = TextMain, style = IosType.footnote)
                    if (i < items.lastIndex) Spacer(Modifier.height(10.dp))
                }
            }
        }
        IosSection(header = "一句话") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    "它只是帮你把「这个月上了几个班、加了多少小时、大概多少钱」算清楚，别把它当发工资的依据。",
                    color = TextDim, style = IosType.footnote
                )
            }
        }
    }
}

private fun shiftOn(settings: Settings, d: LocalDate): Shift {
    val anchor = runCatching { LocalDate.parse(settings.anchor) }.getOrDefault(LocalDate.of(2026, 4, 1))
    val cyc = if (settings.cycle.isBlank()) "休白中夜" else settings.cycle
    val n = cyc.length
    var idx = ((d.toEpochDay() - anchor.toEpochDay()) % n).toInt()
    if (idx < 0) idx += n
    return Shift.parseSymbol(cyc[idx].toString()) ?: Shift.REST
}

private fun num(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

// ---------------- 弹窗 ----------------

@Composable
private fun IosAlert(
    title: String,
    body: String,
    ok: String,
    destructive: Boolean = false,
    onOk: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface2,
        shape = RoundedCornerShape(22.dp),
        title = { Text(title, color = TextMain, style = IosType.headline) },
        text = { Text(body, color = TextDim, style = IosType.footnote) },
        confirmButton = {
            TextButton(onClick = onOk) {
                Text(ok, color = if (destructive) Red else Blue, fontSize = 17.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = Blue, fontSize = 17.sp) }
        }
    )
}

@Composable
private fun DatePickDialog(initial: LocalDate, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    val st = rememberDatePickerState(initialSelectedDateMillis = initial.toEpochDay() * 86_400_000L)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val ms = st.selectedDateMillis
                onPick(if (ms == null) initial else LocalDate.ofEpochDay(ms / 86_400_000L))
            }) { Text("确定", color = Blue, fontSize = 16.sp) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消", color = Blue, fontSize = 16.sp) } },
        colors = DatePickerDefaults.colors(containerColor = Surface1)
    ) {
        DatePicker(state = st, colors = DatePickerDefaults.colors(containerColor = Surface1))
    }
}

/** 改一天：底部面板，班次、实际工时、保存——全程不跳页 */
@Composable
private fun DayEditDialog(
    date: LocalDate,
    rec: DayRecord?,
    modeId: String,
    leaves: List<LeaveRule>,
    onDismiss: () -> Unit,
    onConfirm: (DayRecord) -> Unit,
    // 把这天从排班里摘掉：记录删了，日历经他一格子就空着
    onClear: (() -> Unit)? = null
) {
    val type = Calendar.typeOf(date, modeId)
    val isWork = type == DayType.WORK
    var leave by remember { mutableStateOf(rec?.leave.orEmpty()) }
    val leaveRule = leaves.firstOrNull { it.code == leave }
    val base = when {
        leaveRule != null -> if (leaveRule.paid) 8.0 * leaveRule.ratio else 0.0
        isWork -> 8.0
        else -> 0.0
    }
    var shift by remember { mutableStateOf(rec?.shift ?: Shift.REST) }
    // 输入框从空开始，只在你按「自己填」时才需要一个数
    var hoursTxt by remember { mutableStateOf("") }

    val entered = hoursTxt.replace(",", ".").toDoubleOrNull() ?: base
    val otCalc = if (shift.worked) (entered - base).coerceAtLeast(0.0) else 0.0
    val quick = if (isWork) listOf(8.0, 9.0, 9.5, 10.0, 11.0, 11.5)
    else listOf(4.0, 6.0, 8.0, 9.5, 11.0, 11.5)

    IosInlineSheet(onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${date.monthValue}月${date.dayOfMonth}日",
                    color = TextMain, style = IosType.title2
                )
                Spacer(Modifier.height(3.dp))
                Text("${weekCn(date)} · ${Calendar.labelOf(date, modeId)}", color = TextDim, style = IosType.footnote)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("计入加班", color = TextDim, style = IosType.caption2)
                Spacer(Modifier.height(4.dp))
                Text("${trim1(otCalc)} h", color = Amber, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("班次", color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            val opts = Pattern.of(modeId).shifts
            opts.forEach { s ->
                ShiftChip(s, shift == s && leave.isEmpty(), Modifier.weight(1f)) {
                    shift = s
                    leave = ""
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("假期", color = TextDim, style = IosType.footnote)
            Spacer(Modifier.width(8.dp))
            Text(
                if (leave.isEmpty()) "点一个就记成带薪/不带薪假" else "已记 ${leaveRule?.name ?: leave}",
                color = if (leave.isEmpty()) TextDim.copy(alpha = 0.78f) else LEAVE_PAID,
                style = IosType.caption2
            )
        }
        Spacer(Modifier.height(8.dp))
        leaves.chunked(6).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { r ->
                    LeaveChip(
                        name = r.name,
                        selected = leave == r.code,
                        paid = r.paid,
                        modifier = Modifier.weight(1f)
                    ) {
                        leave = if (leave == r.code) "" else r.code
                        if (leave.isNotEmpty()) shift = Shift.REST
                    }
                }
                repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(18.dp))
        Text("实际工时（含加班）", color = TextDim, style = IosType.footnote)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            quick.take(3).forEach { h ->
                HourChip(h, entered == h, Modifier.weight(1f)) { hoursTxt = trim1(h) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            quick.drop(3).forEach { h ->
                HourChip(h, entered == h, Modifier.weight(1f)) { hoursTxt = trim1(h) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(IosFill.copy(alpha = if (LocalPalette.current.dark) 0.8f else 0.9f))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("自己填", color = TextDim, style = IosType.subhead)
            Spacer(Modifier.weight(1f))
            BasicTextField(
                value = hoursTxt,
                onValueChange = { hoursTxt = it },
                singleLine = true,
                textStyle = TextStyle(color = Blue, fontSize = 17.sp, textAlign = TextAlign.End),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(Blue),
                modifier = Modifier.widthIn(min = 86.dp, max = 140.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterEnd) {
                        if (hoursTxt.isEmpty()) {
                            Text("手输工时", color = TextDim.copy(alpha = 0.74f), fontSize = 15.sp, maxLines = 1)
                        }
                        inner()
                    }
                }
            )
            Text(" h", color = TextDim, style = IosType.subhead)
        }

        if (onClear != null) {
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onClear() },
                contentAlignment = Alignment.Center
            ) {
                Text("清除当天排班", color = Red, style = IosType.body)
            }
        }

        Spacer(Modifier.height(if (onClear != null) 8.dp else 20.dp))
        Row(Modifier.fillMaxWidth()) {
            IosButton("取消", IosButtonStyle.Gray, Modifier.weight(1f)) { onDismiss() }
            Spacer(Modifier.width(10.dp))
            IosButton("保存", IosButtonStyle.Filled, Modifier.weight(1f)) {
                onConfirm(DayRecord(shift = shift, ot = otCalc, leave = leave))
            }
        }
    }
}

/** 导入 / 导出时的全屏加载：半透明压暗 + 玻璃卡 + 三个跳点 */
@Composable
private fun LoadingVeil(text: String) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (p.dark) 0.42f else 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Surface2)
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DotsLoading()
            Spacer(Modifier.height(13.dp))
            Text(text, color = TextDim, style = IosType.footnote)
        }
    }
}

@Composable
private fun DotsLoading() {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        t.animateTo(1f, infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        repeat(3) { i ->
            val ph = ((t.value * 3f) - i).coerceIn(0f, 1f)
            val s = 0.72f + 0.42f * kotlin.math.sin(ph * Math.PI).toFloat()
            Box(
                Modifier
                    .size(10.dp)
                    .graphicsLayer {
                        scaleX = s
                        scaleY = s
                        alpha = 0.5f + (s - 0.72f) / 0.42f * 0.5f
                    }
                    .clip(CircleShape)
                    .background(Blue)
            )
        }
    }
}

private data class Grain(val x: Float, val y: Float, val alpha: Float)

/** 假期小胶囊：计薪紫、不计薪陶土，选中实心 */
@Composable
private fun LeaveChip(
    name: String,
    selected: Boolean,
    paid: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = if (paid) LEAVE_PAID else LEAVE_UNPAID
    Box(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) c else c.copy(alpha = 0.12f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = if (selected) Color.White else c,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun NumStepPill(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(p.fill.copy(alpha = if (p.dark) 0.8f else 1f))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, color = if (enabled) Blue else TextDim.copy(alpha = 0.70f),
            fontSize = 18.sp, fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HourChip(h: Double, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .padding(3.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) p.blue.copy(alpha = 0.9f) else p.fill.copy(alpha = if (p.dark) 0.7f else 1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            trim1(h) + "h",
            color = if (selected) Color.White else TextMain,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ShiftChip(shift: Shift, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val c = shiftColor(shift)
    Box(
        modifier = modifier
            .padding(3.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) c else p.fill.copy(alpha = if (p.dark) 0.7f else 1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            shift.cn,
            color = if (selected) blockText(c) else TextMain,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun weekCn(d: LocalDate): String = when (d.dayOfWeek.value) {
    1 -> "周一"; 2 -> "周二"; 3 -> "周三"; 4 -> "周四"; 5 -> "周五"; 6 -> "周六"; else -> "周日"
}

/** 模板里那个小圆按钮：−/＋/‹/› 都用它，纯文字不建图标 */
@Composable
private fun BumpButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.10f else 0.04f))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (enabled) TextMain else TextDim.copy(alpha = 0.4f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** 「第 N 天」的班次格：底色是这一班颜色的淡版，点一下换班 */
@Composable
private fun DayChip(index: Int, shift: Shift, onClick: () -> Unit) {
    val c = shiftColor(shift)
    Column(
        modifier = Modifier
            .width(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.copy(alpha = 0.20f))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("第${index}天", color = TextDim, fontSize = 9.sp)
        Spacer(Modifier.height(3.dp))
        Text(shift.cn, color = c, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/**
 * 第一次进来先让人选排班方式，不默认按三班倒给人排好。
 * 选完立刻从今天起算「第 1 天」，日历上马上能看到对不对。
 */
@Composable
private fun ModeChooser(current: String, onPick: (WorkMode) -> Unit) {
    val p = LocalPalette.current
    // clickable 只为一件事：把点击留在这一层，别漏到底下的日历上
    Box(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {}
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Spacer(Modifier.height(20.dp))
            Text(
                "你的班是怎么转的？",
                color = TextMain, style = IosType.title2,
                modifier = Modifier.padding(horizontal = 22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "选一个最接近的，后面在「班次管理」里能改循环顺序、开始日期和时段。随时可以换。",
                color = TextDim, style = IosType.footnote,
                modifier = Modifier.padding(horizontal = 22.dp)
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(Pattern.all) { m ->
                    GlassPanel(Modifier.fillMaxWidth(), radius = 16, refraction = false, elevation = 4) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(m) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.label, color = TextMain, style = IosType.headline)
                                    if (m.id == current) {
                                        Spacer(Modifier.width(8.dp))
                                        Text("当前", color = Blue, style = IosType.caption2)
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(m.summary, color = TextDim, style = IosType.caption)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("›", color = TextDim, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}

/** 停在没开色块的年份：问一次要不要按当前排班把这一年铺出来 */
@Composable
private fun ApplyYearDialog(year: Int, onDismiss: () -> Unit, onConfirm: (Boolean) -> Unit) {
    var dontAsk by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface2,
        shape = RoundedCornerShape(22.dp),
        title = { Text("把 $year 年铺上排班？", color = TextMain, style = IosType.headline) },
        text = {
            Column {
                Text(
                    "$year 年还没开轮班色块，现在这一年的日历只有日期。" +
                        "确认后按当前的循环模板把这一年排出来。",
                    color = TextDim, style = IosType.footnote
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { dontAsk = !dontAsk }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = dontAsk,
                        onCheckedChange = { dontAsk = it },
                        colors = CheckboxDefaults.colors(checkedColor = Blue, uncheckedColor = TextDim)
                    )
                    Text("今天不再提示", color = TextMain, style = IosType.footnote)
                }
            }
        },
        confirmButton = {
            DropletPress({ onConfirm(dontAsk) }) {
                Text("确认", color = Blue, fontSize = 17.sp)
            }
        },
        dismissButton = {
            DropletPress(onDismiss) {
                Text("取消", color = Blue, fontSize = 17.sp)
            }
        }
    )
}

/**
 * 水滴按下：没有按钮玻璃底、没有涟漪，按下去整块像水珠被按扁一下再弹回来。
 * 只做视觉反馈，点击还是 onClick。
 */
@Composable
private fun DropletPress(onClick: () -> Unit, content: @Composable () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 900f),
        label = "droplet"
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                // 按下去的那一下底下透一点光，像水珠压出水痕
                alpha = if (pressed) 0.82f else 1f
            }
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

/**
 * 轮班渲染年份：2000—2150 一格一格列出来。
 * 开了的年 = 主题色边框 + 淡主题色底；没开的 = 灰底。
 * 双击直接开/关，单击弹一行菜单（怕人不知道能双击）。
 */
@Composable
private fun SubYearRender(
    years: Set<Int>,
    hasRecords: (Int) -> Boolean,
    onEnable: (Int) -> Unit,
    onDisable: (Int) -> Unit,
    onBack: () -> Unit
) {
    val p = LocalPalette.current
    var menuYear by remember { mutableStateOf<Int?>(null) }
    var offYear by remember { mutableStateOf<Int?>(null) }
    val nowY = LocalDate.now().year

    fun toggle(y: Int) {
        if (y in years) offYear = y else onEnable(y)
    }

    SubPage("轮班渲染年份", onBack) {
        IosSection(
            header = "开着的年份 ${years.count { com.shuaiqi.shiftpay.data.CalendarRange.inWindow(it) }} 个",
            footer = "双击开关，单击出菜单。没开的年份只显示日期。"
        ) {
            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                var i = 0
                val y0 = com.shuaiqi.shiftpay.data.CalendarRange.earlyFirst
                val y1 = com.shuaiqi.shiftpay.data.CalendarRange.yearLast
                while (i <= y1 - y0) {
                    Row(Modifier.fillMaxWidth()) {
                        for (c in 0 until 4) {
                            val y = y0 + i + c
                            if (y > y1) {
                                Box(Modifier.weight(1f))
                            } else {
                                val on = y in years
                                var down by remember { mutableStateOf(false) }
                                val cellScale by animateFloatAsState(
                                    targetValue = if (down) 0.93f else 1f,
                                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 950f),
                                    label = "cellDrop"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(3.dp)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (on) p.blue.copy(alpha = 0.16f)
                                            else (if (p.dark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.04f))
                                        )
                                        .border(
                                            width = if (on) 1.5.dp else 1.dp,
                                            color = if (on) p.blue else p.line,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .graphicsLayer { scaleX = cellScale; scaleY = cellScale }
                                        .pointerInput(y) {
                                            // 只负责「按下」这个视觉状态
                                            awaitEachGesture {
                                                awaitFirstDown(requireUnconsumed = false)
                                                down = true
                                                waitForUpOrCancellation()
                                                down = false
                                            }
                                        }
                                        .pointerInput(y, on) {
                                            detectTapGestures(
                                                onTap = { menuYear = y },
                                                onDoubleTap = { toggle(y) }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            y.toString(),
                                            color = if (on) p.blue else TextDim,
                                            fontSize = 14.sp,
                                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                        if (y == nowY) {
                                            Text("今年", color = TextDim.copy(alpha = 0.7f), fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    i += 4
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "提示：关掉一年会删掉那年存下的全部排班记录，无法恢复；手动录入的考勤也在里面。",
            color = TextDim, style = IosType.caption2,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }

    // 单击菜单
    menuYear?.let { y ->
        val on = y in years
        IosAlert(
            title = "$y 年",
            body = if (on) "这一年现在是开着轮班渲染的（日历会显示班次色块）。" else "这一年还没开轮班渲染（日历只显示日期）。",
            ok = if (on) "关闭轮班渲染" else "开启轮班渲染",
            destructive = on,
            onOk = { menuYear = null; toggle(y) },
            onDismiss = { menuYear = null }
        )
    }

    // 关闭确认：有记录的要明确说清会删什么
    offYear?.let { y ->
        val has = hasRecords(y)
        IosAlert(
            title = "关闭 $y 年的轮班渲染",
            body = if (has)
                "该年存在记录：确认后会删掉 $y 年已保存的全部排班记录，这一年不再按班次循环保留数据，日历回到只显示日期。删除后无法恢复。"
            else
                "该年没有保存过记录。确认后 $y 年不再显示班次色块，日历只显示日期。",
            ok = "确认关闭",
            destructive = true,
            onOk = { offYear = null; onDisable(y) },
            onDismiss = { offYear = null }
        )
    }
}

// ---------------- 年假期 ----------------

/** 周几的中文，只给年假期列表用 */
private fun holWeek(d: LocalDate): String =
    arrayOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[d.dayOfWeek.value - 1]

/**
 * 年假期：每年到底用哪份假期数据，逐天看 / 改 / 删。
 *
 * 2000—2026 是历年国务院办公厅放假通知整理好的整套（放假段 + 调休上班 + 法定 3 倍日）；
 * 2027 起通知还没发，只按《全国年节及纪念日放假办法》13 天法定假日推算，
 * 不合并连休、不设调休上班——所以在日历上那几年只有 3 倍日，没有 2 倍长段。
 */
@Composable
private fun SubHolidayYears(onBack: () -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = LocalDate.now()
    var year by remember { mutableStateOf(minOf(today.year, HolidaySync.OFFICIAL_LAST)) }
    var tick by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var addOn by remember { mutableStateOf<LocalDate?>(null) }
    var editDay by remember { mutableStateOf<HolidaySync.Day?>(null) }
    var resetAsk by remember { mutableStateOf(false) }

    val days = remember(year, tick) { HolidaySync.readYear(ctx, year) }
    val src = remember(year, tick) { HolidaySync.sourceOf(ctx, year) }
    val offCount = days.count { it.off }
    val workCount = days.count { !it.off }

    fun toast(msg: String) {
        android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
    }

    // 所有改动都走这里：写本地 → 重载日历 → 让首页重算
    fun commit(list: List<HolidaySync.Day>, msg: String) {
        HolidaySync.writeYear(ctx, year, list)
        Calendar.reload(ctx)
        onChanged()
        tick++
        toast(msg)
    }

    SubPage(
        "年假期", onBack,
        subtitle = "${HolidaySync.FIRST_YEAR}—${HolidaySync.LAST_YEAR} · 月历能翻到的年份都能在这里查和改"
    ) {
        IosSection(
            header = "看哪一年",
            footer = if (year > HolidaySync.OFFICIAL_LAST)
                "2027 起官方还没发放假通知，这里只放 13 天法定假日，不合并连休、不设调休上班。等通知发了再联网查，或者自己在这里加。"
            else
                "2000—2026 是历年通知整理好的整套：哪天放假、哪天补班、哪几天给 3 倍，都在里面。改过的年份以你改的为准。"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosRoundButton(36.dp, -1, TextMain, year > HolidaySync.FIRST_YEAR) { year-- }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$year 年", color = TextMain, style = IosType.title2)
                    Text(src, color = TextDim, style = IosType.footnote)
                }
                IosRoundButton(36.dp, 1, TextMain, year < HolidaySync.LAST_YEAR) { year++ }
            }
        }

        IosSection(
            header = if (days.isEmpty()) "这一年还没有数据" else "放假 $offCount 天 · 调休上班 $workCount 天",
            footer = if (days.isEmpty()) "点下面的「加上法定日」按 13 天法定假日铺一份，或者自己一天一天加。" else "点某一天可以改它的口径，或者删掉。"
        ) {
            if (days.isEmpty()) {
                IosRow(
                    "这一年是空的", value = "点下面补",
                    last = true
                )
            } else {
                days.forEachIndexed { i, d ->
                    val date = runCatching { LocalDate.parse(d.date) }.getOrNull()
                    val when_ = if (date != null) "${date.monthValue}月${date.dayOfMonth}日 ${holWeek(date)}" else d.date
                    val tag = when {
                        !d.off -> "调休上班"
                        d.legal -> "3 倍"
                        else -> "2 倍"
                    }
                    val tint = when {
                        !d.off -> TextDim
                        d.legal -> Red
                        else -> Amber
                    }
                    IosRow(
                        label = "$when_  ${d.name}",
                        value = tag,
                        valueColor = tint,
                        last = i == days.lastIndex,
                        onClick = { editDay = d }
                    )
                }
            }
        }

        Column(Modifier.fillMaxWidth()) {
            if (year <= HolidaySync.OFFICIAL_LAST) {
                IosButton(
                    text = if (busy) "正在联网查…" else "联网查这一年的放假通知",
                    style = IosButtonStyle.Tinted,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    if (busy) return@IosButton
                    busy = true
                    scope.launch {
                        val n = withContext(Dispatchers.IO) { HolidaySync.refresh(ctx, listOf(year)) }
                        if (n > 0) {
                            Calendar.reload(ctx)
                            onChanged()
                            tick++
                            toast("$year 年已更新")
                        } else {
                            toast("没连上，继续用现在这份")
                        }
                        busy = false
                    }
                }
            }
            IosButton(
                text = "添加一天",
                style = IosButtonStyle.Gray,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            ) { pickDate = true }
            if (src == "本地数据") {
                IosButton(
                    text = "丢掉改动，恢复内置数据",
                    style = IosButtonStyle.Gray,
                    modifier = Modifier.fillMaxWidth()
                ) { resetAsk = true }
            }
        }
    }

    if (pickDate) {
        DatePickDialog(
            initial = LocalDate.of(year, 1, 1),
            onDismiss = { pickDate = false },
            onPick = { d ->
                pickDate = false
                addOn = if (d.year == year) d else LocalDate.of(year, d.monthValue, d.dayOfMonth)
            }
        )
    }

    addOn?.let { date ->
        AddHolidaySheet(
            date = date,
            onCancel = { addOn = null },
            onAdd = { name, off, legal ->
                val d = date.toString()
                val list = days.filterNot { it.date == d } + HolidaySync.Day(d, name, off, legal)
                addOn = null
                commit(list, "已加上 ${date.monthValue}月${date.dayOfMonth}日")
            }
        )
    }

    editDay?.let { d ->
        val date = runCatching { LocalDate.parse(d.date) }.getOrNull()
        IosInlineSheet({ editDay = null }) {
            Text(
                (if (date != null) "${date.monthValue}月${date.dayOfMonth}日 " else "") + d.name,
                color = TextMain, style = IosType.title2
            )
            Spacer(Modifier.height(10.dp))
            IosRow("改成法定 3 倍", onClick = {
                commit(days.map { if (it.date == d.date) it.copy(off = true, legal = true) else it }, "已改成 3 倍")
                editDay = null
            })
            IosRow("改成假日 2 倍", onClick = {
                commit(days.map { if (it.date == d.date) it.copy(off = true, legal = false) else it }, "已改成 2 倍")
                editDay = null
            })
            IosRow("改成调休上班", onClick = {
                commit(days.map { if (it.date == d.date) it.copy(off = false, legal = false) else it }, "已改成调休上班")
                editDay = null
            })
            IosRow(
                "删掉这一天", valueColor = Red, last = true, onClick = {
                    commit(days.filterNot { it.date == d.date }, "已删掉这一天")
                    editDay = null
                }
            )
        }
    }

    if (resetAsk) {
        IosAlert(
            title = "恢复内置数据？",
            body = "$year 年现在用的是你自己改过的那份。恢复以后，改动全部丢掉，回到 App 自带的数据。",
            ok = "恢复",
            destructive = true,
            onOk = {
                resetAsk = false
                HolidaySync.clearYear(ctx, year)
                Calendar.reload(ctx)
                onChanged()
                tick++
                toast("$year 年已恢复内置数据")
            },
            onDismiss = { resetAsk = false }
        )
    }
}

/** 加一天假：先挑口径（3 倍 / 2 倍 / 调休上班），再挑是哪个节 */
@Composable
private fun AddHolidaySheet(
    date: LocalDate,
    onCancel: () -> Unit,
    onAdd: (name: String, off: Boolean, legal: Boolean) -> Unit
) {
    var type by remember { mutableStateOf(0) }   // 0 = 3 倍，1 = 2 倍，2 = 调休上班
    var name by remember { mutableStateOf("春节") }
    val names = listOf("元旦", "春节", "清明", "劳动", "端午", "中秋", "国庆")
    val types = listOf("法定 3 倍", "假日 2 倍", "调休上班")

    IosInlineSheet(onCancel) {
        Text("${date.monthValue}月${date.dayOfMonth}日 ${holWeek(date)}", color = TextMain, style = IosType.title2)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            types.forEachIndexed { i, t ->
                Chip(text = t, on = i == type, modifier = Modifier.padding(end = 8.dp)) { type = i }
            }
        }
        if (type < 2) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                names.forEach { n ->
                    Chip(text = n, on = n == name, modifier = Modifier.padding(end = 8.dp)) { name = n }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        IosButton(
            text = "添加",
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) { onAdd(if (type == 2) "调休" else name, type < 2, type == 0) }
        IosButton(text = "取消", style = IosButtonStyle.Gray, modifier = Modifier.fillMaxWidth()) { onCancel() }
    }
}

/** 小胶囊选择块：亮着是主题色底，没选是灰底 */
@Composable
private fun Chip(text: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (on) p.blue.copy(alpha = 0.22f) else (if (p.dark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f)))
            .border(1.dp, if (on) p.blue else p.line, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(text, color = if (on) p.blue else TextMain, style = IosType.callout)
    }
}
