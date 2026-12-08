package com.aiexile.animetrack.ui.navigation

import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.BenchmarkFixture
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.data.auth.AuthManager
import com.aiexile.animetrack.data.auth.BilibiliAuthManager
import com.aiexile.animetrack.data.auth.UserAuthManager
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.data.network.RetrofitClient
import com.aiexile.animetrack.data.remote.AnimeQuote
import com.aiexile.animetrack.data.remote.UpdateRepository
import com.aiexile.animetrack.BuildConfig
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.di.TopNoticeState
import com.aiexile.animetrack.di.ImportBannerState
import com.aiexile.animetrack.model.AuthSource
import com.aiexile.animetrack.push.PushRegistrationHelper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.aiexile.animetrack.ui.components.AdvancedBlurConfig
import com.aiexile.animetrack.ui.components.BottomNavigationBar
import com.aiexile.animetrack.ui.update.UpdateViewModel
import com.aiexile.animetrack.ui.announcement.AnnouncementDialog
import com.aiexile.animetrack.ui.announcement.AnnouncementViewModel
import com.aiexile.animetrack.ui.components.bottomNavBarHeight
import com.aiexile.animetrack.ui.components.CapsuleNavigationBar
import com.aiexile.animetrack.ui.components.HazeNavBackdropBlur
import com.aiexile.animetrack.ui.components.LiquidGlassNavBackdropBlur
import com.aiexile.animetrack.ui.components.SideNavigationRail
import com.aiexile.animetrack.ui.components.chrome.LocalAdvancedBlurConfig
import com.aiexile.animetrack.ui.components.isCompactWidth
import com.aiexile.animetrack.ui.components.liquidGlassCapsuleMaterial
import com.aiexile.animetrack.ui.components.toLiquifyBackdrop
import com.aiexile.animetrack.ui.theme.LocalChromeStyle
import com.aiexile.animetrack.ui.theme.isAppDarkTheme
import com.aiexile.animetrack.ui.home.BesideNavAddFab
import com.aiexile.animetrack.ui.home.BesideNavFabGap
import com.aiexile.animetrack.ui.home.BesideNavFabSize
import com.aiexile.animetrack.ui.home.BesideNavFabSlotWidth
import com.aiexile.animetrack.ui.home.BesideNavScrollToTopFab
import com.aiexile.animetrack.ui.home.BesideNavSlotBottomPadding
import com.aiexile.animetrack.ui.home.HomeFloatingActions
import com.hakim.liquify.GlassLook
import com.hakim.liquify.LiquidGlassGroup
import com.hakim.liquify.LiquifyTheme
import com.aiexile.animetrack.ui.home.HomeScreen
import com.aiexile.animetrack.ui.home.smoothScrollToTop
import com.aiexile.animetrack.ui.home.HomeTopBarLayer
import com.aiexile.animetrack.ui.home.HomeViewModel
import com.aiexile.animetrack.ui.onboarding.OnboardingScreen
import com.aiexile.animetrack.ui.schedule.ScheduleScreen
import com.aiexile.animetrack.ui.settings.EmailBindDialog
import com.aiexile.animetrack.ui.settings.LocalSettingsTileTransition
import com.aiexile.animetrack.ui.settings.SettingsScreen
import com.aiexile.animetrack.ui.settings.SettingsTileTransitionSource
import com.aiexile.animetrack.ui.player.PlayerScreen
import com.aiexile.animetrack.ui.player.webdav.WebDAVBrowseScreen
import com.aiexile.animetrack.ui.favorites.FavoritesScreen
import com.aiexile.animetrack.ui.timeline.TimelineScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun AnimeTrackApp(
    settingsRepository: SettingsRepository,
    isDataLoaded: java.util.concurrent.atomic.AtomicBoolean,
    splashDismissed: Boolean = true,
    widgetEntry: WidgetEntryRequest? = null,
    onWidgetEntryConsumed: () -> Unit = {}
) {
    val showFavorites by settingsRepository.showFavorites.collectAsStateWithLifecycle(false)
    val showTimeline by settingsRepository.showTimeline.collectAsStateWithLifecycle(true)
    val showSchedule by settingsRepository.showSchedule.collectAsStateWithLifecycle(true)
    val isPagerScrollEnabled = remember { mutableStateOf(true) }
    val navigationStyle by settingsRepository.navigationStyle.collectAsStateWithLifecycle(NavigationStyle.BOTTOM)
    // 大屏适配：Medium/Expanded 宽度使用左侧导航栏（覆盖导航样式设置），Compact 保持原底部导航/胶囊导航
    val useSideNavigation = !isCompactWidth()
    val preferredFabLocation by settingsRepository.fabLocation.collectAsStateWithLifecycle(FabLocation.NAV_BAR)
    val fabLocation = preferredFabLocation.resolveFor(navigationStyle)
    val isFirstLaunch by settingsRepository.isFirstLaunch.collectAsStateWithLifecycle(null)
    // 隐私同意状态：null = 加载中；false = 未同意（首启弹窗模态覆盖）；true = 已同意
    val privacyAccepted by settingsRepository.privacyPolicyAccepted.collectAsStateWithLifecycle(null)
    // 首启「帮助改进应用」弹窗：隐私同意后展示一次（崩溃追踪开关选择）
    val helpImproveDialogShown by settingsRepository.helpImproveDialogShown.collectAsStateWithLifecycle(null)
    // 采集包跳过首启/隐私流程并预置测试数据；正式包 BENCHMARK_MODE 恒为 false，行为不变。
    val benchmarkMode = BuildConfig.BENCHMARK_MODE
    val effectiveFirstLaunch = if (benchmarkMode) false else isFirstLaunch
    val effectivePrivacyAccepted = if (benchmarkMode) true else privacyAccepted
    LaunchedEffect(benchmarkMode) {
        if (!benchmarkMode) return@LaunchedEffect
        val repository = AppContainer.getAnimeRepository()
        withContext(Dispatchers.IO) {
            if (repository.getAllAnimes().first().isEmpty()) {
                repository.insertAnimes(BenchmarkFixture.animes())
            }
        }
    }

    // 更新 / 公告两个子 ViewModel 由本层持有：HomeViewModel 只做编排，不再拥有它们
    val updateViewModel: UpdateViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                UpdateViewModel(UpdateRepository(), settingsRepository) as T
        }
    )
    val announcementViewModel: AnnouncementViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AnnouncementViewModel(
                    settingsRepository,
                    AppContainer.getUserAuthManager(),
                    AppContainer.getSseClient()
                ) as T
        }
    )
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(updateViewModel, announcementViewModel)
    )
    // 网格滚动状态由 Compose 层持有：跨路由存活，配置变更重建时按 ViewModel 快照恢复
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = homeViewModel.savedGridScrollIndex(),
        initialFirstVisibleItemScrollOffset = homeViewModel.savedGridScrollOffset()
    )
    // 持续回写滚动位置快照，供配置变更重建后恢复
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset }
            .collect { (index, offset) -> homeViewModel.updateGridScrollPosition(index, offset) }
    }
    // 定位信号：新增 / 进度或状态变更后把网格滚到目标番剧所在位置。
    // 详情页打开期间 HomeScreen 未组合，但 LazyGridState 在此层持有，定位仍会先生效，
    // 返回主页时卡片已在可视区域内。
    // 目标卡不贴屏幕顶端：让出状态栏 + 顶栏高度，避免卡片被顶栏图层遮住上半部分。
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density)
    val scrollTargetInsetPx = statusBarTopPx + with(density) { 48.dp.roundToPx() }
    LaunchedEffect(gridState, homeViewModel, scrollTargetInsetPx) {
        homeViewModel.scrollToAnimeRequests.collect { target ->
            val targetIndex = homeViewModel.resolveGridIndexForAnime(target) ?: return@collect
            gridState.scrollToItem(targetIndex, scrollOffset = -scrollTargetInsetPx)
        }
    }
    // 设置列表随主路由和导航布局重建，滚动状态由外层持有。
    val settingsListState = rememberLazyListState()
    val hazeState = rememberHazeState()
    val navBackdrop = rememberLayerBackdrop()

    val configuredMainPages = remember(showFavorites, showTimeline, showSchedule) {
        buildMainPages(showFavorites, showTimeline, showSchedule)
    }
    var navJumpRoute by remember { mutableStateOf<String?>(null) }
    val (mainPagesState, pagerState) = rememberMainPager(configuredMainPages, navJumpRoute)
    val mainPages by mainPagesState

    val navController = rememberNavController()

    // ===== 大屏 List-Detail pane 状态（实现见 AdaptivePaneNav.kt） =====
    // Expanded 宽度下详情页/设置子页在右侧 pane 打开，主界面保持可见。
    val paneState = rememberPaneNavState(
        useSideNavigation = useSideNavigation,
        fullscreenNavController = navController
    )
    val onNavigateToScreen: (String) -> Unit = paneState.navigateTo

    // 决定初始路由
    var startRoute by remember { mutableStateOf<String?>(null) }
    var isInitialRouteSet by remember { mutableStateOf(false) }

    LaunchedEffect(effectiveFirstLaunch, effectivePrivacyAccepted) {
        // 隐私同意状态也加载完毕后才放行 splash：未同意用户由下方 privacy gate
        // 弹出同意弹窗（splash 消失瞬间弹窗出现，不闪主界面），已同意直接进主界面/引导
        if (!isInitialRouteSet && effectiveFirstLaunch != null && effectivePrivacyAccepted != null) {
            startRoute = if (effectiveFirstLaunch) Routes.ONBOARDING else Routes.MAIN
            isInitialRouteSet = true
            isDataLoaded.set(true)
        }
    }

    // 涟漪展开动画状态
    var onboardingRevealCenter by remember { mutableStateOf<Offset?>(null) }
    val onboardingRevealRadius = remember { Animatable(0f) }

    // 桌面组件点击入口：首帧导航图就绪后消费一次。
    // - 行点击 → 番剧详情；
    // - 头部/空白 → 回到主界面并切到对应页签（页签顺序受「导航自定义」影响，需按当前 mainPages 计算）；
    // - 首启引导或未同意隐私政策时只打开 app，不越权导航。
    LaunchedEffect(widgetEntry?.nonce, startRoute, privacyAccepted) {
        val request = widgetEntry ?: return@LaunchedEffect
        val route = startRoute ?: return@LaunchedEffect
        if (privacyAccepted == null) return@LaunchedEffect
        if (route == Routes.ONBOARDING || privacyAccepted == false) {
            onWidgetEntryConsumed()
            return@LaunchedEffect
        }
        // NavHost 的图在组合期挂载：给首帧最多约 160ms，避免极早期导航抛 "graph not set"
        var waitAttempts = 0
        while (navController.currentDestination == null && waitAttempts < 10) {
            waitAttempts++
            delay(16)
        }
        if (navController.currentDestination == null) {
            onWidgetEntryConsumed()
            return@LaunchedEffect
        }
        // 大屏 pane 打开时先收起，避免组件导航与侧栏内容叠加
        paneState.closePane()
        when (val entry = request.entry) {
            is WidgetEntry.AnimeDetail -> {
                // 组件点击与渲染之间番剧可能已被删除：不进入空详情页，回落首页
                val exists = withContext(Dispatchers.IO) {
                    AppContainer.getAnimeDatabase().animeDao().getAnimeById(entry.animeId) != null
                }
                if (exists) {
                    navController.navigate(Routes.animeDetail(entry.animeId, null))
                } else {
                    navController.popBackStack(Routes.MAIN, false)
                }
            }
            is WidgetEntry.MainTab -> {
                // 从详情/设置子页返回主界面后再切页签；已在主界面时该调用为无操作
                navController.popBackStack(Routes.MAIN, false)
                val index = mainPages.indexOfFirst { it.route == entry.route }
                if (index >= 0) pagerState.scrollToPage(index)
            }
        }
        onWidgetEntryConsumed()
    }

    // Tab 点击跳转目标（提升到外层，供 MainScreen 与 MainOverlay 共享）
    val navJumpTarget = mainPages.indexOfFirst { it.route == navJumpRoute }.takeIf { it >= 0 }
    val appScope = rememberCoroutineScope()
    val onTabNavigate: (String) -> Unit = { route ->
        val targetIndex = mainPages.indexOfFirst { it.route == route }
        // 守卫同时对比 currentPage 与 targetPage：跳转动画进行中 targetPage 即最终
        // 目标，相同目标的重复点击不再重启动画（中途重启会造成卡顿，且与其它导航
        // 来源竞态时可能取消原跳转）；不同目标仍可即时重定向
        val accepted = targetIndex >= 0 &&
                targetIndex != pagerState.currentPage &&
                targetIndex != pagerState.targetPage &&
                route != navJumpRoute
        AppLogManager.i(
            "TabNav",
            "navigate route=$route target=$targetIndex accepted=$accepted " +
                    "page=${pagerState.currentPage}/${pagerState.targetPage} " +
                    "scrolling=${pagerState.isScrollInProgress}"
        )
        if (accepted) {
            val pagesAtJump = mainPages
            navJumpRoute = route
            appScope.launch {
                try {
                    if (mainPages != pagesAtJump || navJumpRoute != route) return@launch
                    // 无条件先用 UserInput 优先级的空 scroll 抢占滚动互斥锁（取消任何
                    // 进行中的 fling/drag/snap，哪怕此刻 isScrollInProgress 尚未翻转），
                    // 空块执行完即释放，随后 animateScrollToPage 从空闲锁起步——
                    // 避免 Default 优先级被 UserInput 持锁静默取消的竞态窗口
                    pagerState.scroll(MutatePriority.UserInput) { }
                    // 跨页跳转动画在 0→3 方向屡次被未定位的 Default/UserInput 滚动在
                    // 启动后 ~100-200ms（动画滚至 2.x 处）掐断，页面 settle 在看板；
                    // 实测同一路径的"第二次点击"（从 2 出发的短跳转）必成功——失败时
                    // 在同协程内重试（重新抢锁后继续滚完），以重试对抗该竞态。
                    // CancellationException 也承载协程自身取消，故重试仅限 3 次，
                    // 且每次重试前都重新以 UserInput 抢锁，避免被锁内残留取消。
                    var attempts = 0
                    while (mainPages == pagesAtJump && navJumpRoute == route &&
                        pagerState.currentPage != targetIndex && attempts < 3
                    ) {
                        attempts++
                        try {
                            pagerState.animateScrollToPage(targetIndex)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            if (mainPages != pagesAtJump || navJumpRoute != route ||
                                attempts >= 3 || pagerState.currentPage == targetIndex
                            ) {
                                AppLogManager.w("TabNav", "jump CANCELLED target=$targetIndex at page=${pagerState.currentPage}/${pagerState.targetPage} scrolling=${pagerState.isScrollInProgress}")
                                throw e
                            }
                            AppLogManager.w("TabNav", "jump interrupted at page=${pagerState.currentPage}/${pagerState.targetPage}, retry #$attempts")
                            pagerState.scroll(MutatePriority.UserInput) { }
                        }
                    }
                    AppLogManager.i("TabNav", "jump done target=$targetIndex attempts=$attempts page=${pagerState.currentPage}/${pagerState.targetPage}")
                } finally {
                    if (navJumpRoute == route) navJumpRoute = null
                }
            }
        }
    }

    // 当前主页面路由（供 MainOverlay 判断 TopBar/FAB 可见性）
    val currentMainRoute = mainPages.getOrNull(pagerState.targetPage)?.route ?: "home"
    val visibleMainPages = mainPages.map { it.route }

    // 涟漪展开动画
    LaunchedEffect(onboardingRevealCenter) {
        val center = onboardingRevealCenter ?: return@LaunchedEffect
        val displayMetrics = android.content.res.Resources.getSystem().displayMetrics
        val screenWidth = displayMetrics.widthPixels.toFloat()
        val screenHeight = displayMetrics.heightPixels.toFloat()
        val corners = listOf(
            Offset(0f, 0f), Offset(screenWidth, 0f),
            Offset(0f, screenHeight), Offset(screenWidth, screenHeight)
        )
        val maxRadius = corners.maxOf { corner ->
            sqrt((corner.x - center.x) * (corner.x - center.x) + (corner.y - center.y) * (corner.y - center.y))
        }
        settingsRepository.setFirstLaunchCompleted()
        navController.navigate(Routes.MAIN) {
            popUpTo(Routes.ONBOARDING) { inclusive = true }
            // 开发者选项可会话中途重入向导：pop 后栈顶可能已是 MAIN，singleTop 避免重复压栈
            launchSingleTop = true
        }
        onboardingRevealRadius.snapTo(0f)
        onboardingRevealRadius.animateTo(
            targetValue = maxRadius,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        onboardingRevealCenter = null
    }

    // ===== 全局邮箱绑定检测 =====
    // 已登录但本地无邮箱的存量用户（服务器启用邮箱验证前登录的会话）：
    // 通过 profile 接口确认服务端也未绑定时，弹出强制绑定 Dialog（绑定或退出登录）。
    // 若已在其他设备绑定则回填本地邮箱，不弹窗。
    // 弹窗时序：等待启动的更新弹窗/公告弹窗全部结束后再显示，避免弹窗叠加。
    val userAuthManager = remember { AppContainer.getUserAuthManager() }
    val userLoggedIn by userAuthManager.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    val userEmail by userAuthManager.email.collectAsStateWithLifecycle(initialValue = null)
    val startupDialogsActive by AppContainer.startupDialogsActive.collectAsStateWithLifecycle()
    val animeRepository = remember { AppContainer.getAnimeRepository() }
    var forceBindToken by remember { mutableStateOf<String?>(null) }

    // 登录成功（新会话）后立即上报 registrationId 绑定到该会话：
    // 服务端按会话级存储 registration_id，用于被踢下线的实时透传通知。
    // saveLogin 已清除本地已上报标记，此处触发必然重新上报
    val appContext = LocalContext.current
    LaunchedEffect(userLoggedIn) {
        if (userLoggedIn) {
            PushRegistrationHelper.reportRegistrationIdIfNeeded(appContext)
        }
    }

    LaunchedEffect(userLoggedIn, userEmail) {
        if (userLoggedIn && userEmail == null) {
            val token = userAuthManager.getCachedAccessToken() ?: return@LaunchedEffect
            try {
                val profile = RetrofitClient.userAuthApi.getProfile("Bearer $token")
                val profileEmail = profile.user?.email
                if (profileEmail.isNullOrBlank()) {
                    // 服务端确认未绑定 → 等待启动弹窗结束后弹出强制绑定
                    forceBindToken = token
                } else {
                    // 其他设备已绑定，回填本地避免下次重复检测
                    userAuthManager.updateEmail(profileEmail)
                }
            } catch (_: Exception) {
                // 网络失败不弹窗，下次启动重试
            }
        } else {
            forceBindToken = null
        }
    }

    // 等待更新/公告弹窗结束（startupDialogsActive = false）后再显示强制绑定 Dialog
    if (forceBindToken != null && !startupDialogsActive) {
        EmailBindDialog(
            token = forceBindToken!!,
            onDismiss = {
                forceBindToken = null
                appScope.launch { userAuthManager.logout() }
            },
            onBound = { forceBindToken = null },
            userAuthManager = userAuthManager,
            animeRepository = animeRepository
        )
    }

    // ===== Token 失效全局横幅 =====
    // 任一数据源（Bangumi/Bilibili/自有服务器）token 失效时顶部横幅提醒；
    // 由持久化失效状态驱动（非一次性事件），冷启动、后台失效恢复前台后均可见。
    // 设备被下线（服务端 kicked 标记）与普通过期共用此横幅，文案区分。
    val bangumiAuthManager = remember { AppContainer.getAuthManager() }
    val bilibiliAuthManager = remember { AppContainer.getBilibiliAuthManager() }
    val userTokenExpired by userAuthManager.tokenExpired.collectAsStateWithLifecycle(initialValue = false)
    val userTokenKicked by userAuthManager.tokenKicked.collectAsStateWithLifecycle(initialValue = false)
    val bangumiTokenExpired by bangumiAuthManager.tokenExpired.collectAsStateWithLifecycle(initialValue = false)
    val bilibiliTokenExpired by bilibiliAuthManager.tokenExpired.collectAsStateWithLifecycle(initialValue = false)

    val expiredSources = buildSet {
        if (userTokenExpired) add(AuthSource.USER)
        if (bilibiliTokenExpired) add(AuthSource.BILIBILI)
        if (bangumiTokenExpired) add(AuthSource.BANGUMI)
    }

    // 会话内已手动关闭的源；某源失效恢复（重新登录成功/登出）时移出，
    // 下次再失效时横幅重新出现
    var dismissedSources by remember { mutableStateOf(setOf<AuthSource>()) }
    LaunchedEffect(userTokenExpired, bilibiliTokenExpired, bangumiTokenExpired) {
        if (!userTokenExpired) dismissedSources = dismissedSources - AuthSource.USER
        if (!bilibiliTokenExpired) dismissedSources = dismissedSources - AuthSource.BILIBILI
        if (!bangumiTokenExpired) dismissedSources = dismissedSources - AuthSource.BANGUMI
    }

    val bannerVisibleSources = expiredSources - dismissedSources

    // ===== 隐私政策同意（合规：首启弹窗，优先于新手引导与主界面） =====
    // 未同意时模态弹窗覆盖；同意后补初始化 JPush/崩溃上报（Application 延迟的部分）并请求通知权限。
    // 弹窗须等 splash 完全退出后显示：Compose Dialog 是独立 Window，会直接盖在
    // Activity 窗口的 splash 遮罩之上（出现时机 = 完整启动后、新手引导前）
    LaunchedEffect(privacyAccepted) {
        if (privacyAccepted == true) {
            (appContext.applicationContext as? com.aiexile.animetrack.AnimeTrackApp)
                ?.onPrivacyAccepted()
            (appContext as? com.aiexile.animetrack.MainActivity)
                ?.requestNotificationPermissionIfNeeded()
        }
    }
    // 隐私政策 / 首启「帮助改进应用」弹窗（渲染见 GlobalDialogs）：
    // 隐私弹窗仅在未同意且 splash 已退出后显示；首启弹窗在隐私同意后展示一次，
    // splash 未退出前不显示（同隐私弹窗：Dialog 独立 Window 会盖住 splash 遮罩）。
    // null = 加载中，不弹；点击「确定」标记已展示，之后在「设置 → 功能」中调整
    GlobalDialogs(
        privacyConsentVisible = effectivePrivacyAccepted == false && splashDismissed,
        onAcceptPrivacy = {
            appScope.launch { settingsRepository.setPrivacyPolicyAccepted(true) }
        },
        helpImproveVisible = !benchmarkMode && effectivePrivacyAccepted == true &&
            helpImproveDialogShown == false && splashDismissed,
        settingsRepository = settingsRepository,
        onConfirmHelpImprove = {
            appScope.launch { settingsRepository.setHelpImproveDialogShown(true) }
        }
    )
    // 未同意隐私政策：主界面不加载（仅保留上方模态同意弹窗，与原早退一致）
    if (effectivePrivacyAccepted == false) return

    // 等待初始路由确定
    val currentStartRoute = startRoute
    if (currentStartRoute == null) return

    // 跟踪 NavController 当前路由，供 MainOverlay 判断可见性
    val currentNavRoute by navController.currentBackStackEntryAsState()
    val isMainRoute = currentNavRoute?.destination?.route == Routes.MAIN

    // ===== 主界面返回策略 =====
    // 非首页页签（收藏/时间线/看板/设置）按返回先动画切回首页，首页再返回才交给系统退出；
    // 大屏 pane 打开时仍优先关闭 pane（见 AdaptivePaneNav.kt）；
    // 主页排序/搜索/多选、设置页搜索等页内状态由各自 BackHandler 消费（组合晚于本层，优先响应）
    val homePageIndex = remember(mainPages) { mainPages.indexOfFirst { it.route == "home" } }
    BackHandler(
        enabled = homePageIndex >= 0 && isMainRoute && !paneState.isPaneVisible &&
            (pagerState.currentPage != homePageIndex || pagerState.targetPage != homePageIndex)
    ) {
        // 复用 Tab 点击的动画跳转；切回动画进行中重复按返回会被 onTabNavigate 拒绝，
        // 仅消费本次按键，避免动画未完成时第二次返回直接退出应用
        mainPages.getOrNull(homePageIndex)?.let { onTabNavigate(it.route) }
    }

    // 用户操作路径埋点：全屏路由变化写入反馈日志（AppLogManager），
    // 崩溃或异常反馈时可还原用户所在页面与导航轨迹
    LaunchedEffect(currentNavRoute) {
        val entry = currentNavRoute ?: return@LaunchedEffect
        val route = entry.destination.route ?: return@LaunchedEffect
        val args = entry.arguments
        val extras = buildList {
            args?.getInt("animeId")?.let { add("animeId=$it") }
            args?.getInt("pageIndex")?.let { add("pageIndex=$it") }
            args?.getString("sessionId")?.let { add("sessionId=$it") }
        }
        AppLogManager.i("Nav", "页面: $route${if (extras.isEmpty()) "" else " ${extras.joinToString()}"}")
    }

    // NavHost 容器背景：只有在「黑底页 ↔ 黑底页」互转（播放器 ↔ WebDAV 浏览）时才切成黑，
    // 避免转场中页面缩放淡入露出浅色底造成白闪；
    // 从浅色页进入播放器时保持页面底色——否则退场页缩小后，四周空白会被填成黑色（详情页→播放器即如此）。
    val immersiveToImmersive =
        isImmersiveRoute(currentNavRoute?.destination?.route) &&
            isImmersiveRoute(navController.previousBackStackEntry?.destination?.route)
    val navHostContainerColor = if (immersiveToImmersive) {
        Color.Black
    } else {
        MaterialTheme.colorScheme.background
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SharedTransitionLayout {
            NavHost(
                navController = navController,
                startDestination = currentStartRoute,
                modifier = Modifier
                    .fillMaxSize()
                    .background(navHostContainerColor),
                enterTransition = {
                    enterTransition()
                },
                exitTransition = {
                    exitTransition()
                },
                popEnterTransition = {
                    enterTransition()
                },
                popExitTransition = {
                    exitTransition()
                }
            ) {
                // 引导页
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        settingsRepository = settingsRepository,
                        onStartReveal = { center ->
                            onboardingRevealCenter = center
                        }
                    )
                }

                // 主页
                composable(
                    route = Routes.MAIN,
                    arguments = Routes.mainArguments
                ) { entry ->
                    val tileTransition = if (useSideNavigation) null else {
                        remember(entry, this@composable, this@SharedTransitionLayout) {
                            SettingsTileTransitionSource(this@SharedTransitionLayout, this@composable, entry)
                        }
                    }
                    CompositionLocalProvider(LocalSettingsTileTransition provides tileTransition) {
                        MainScreen(
                            mainPages = mainPages,
                            pagerState = pagerState,
                            isPagerScrollEnabled = isPagerScrollEnabled.value,
                            navigationStyle = navigationStyle,
                            useSideNavigation = useSideNavigation,
                            paneNavController = paneState.navController,
                            paneWidth = paneState.paneWidth,
                            settingsRepository = settingsRepository,
                            homeViewModel = homeViewModel,
                            gridState = gridState,
                            settingsListState = settingsListState,
                            updateViewModel = updateViewModel,
                            announcementViewModel = announcementViewModel,
                            authManager = bangumiAuthManager,
                            bilibiliAuthManager = bilibiliAuthManager,
                            userAuthManager = userAuthManager,
                            hazeState = hazeState,
                            navBackdrop = navBackdrop,
                            onNavigateToScreen = onNavigateToScreen,
                            onPagerScrollEnabledChange = { isPagerScrollEnabled.value = it },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this@composable
                        )
                    }
                }

                // 详情页 + 设置子页：全屏 NavHost 与大屏 pane NavHost 共用注册
                sharedDestinations(
                    settingsRepository = settingsRepository,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    hostController = navController,
                    onNavigate = onNavigateToScreen
                )

                // 播放器
                composable(
                    route = Routes.PLAYER,
                    arguments = Routes.playerArguments
                ) { backStackEntry ->
                    val animeId = backStackEntry.arguments?.getInt("animeId") ?: return@composable
                    val localUri = backStackEntry.arguments?.getString("localUri")
                    val localTitle = backStackEntry.arguments?.getString("localTitle")
                    val localMediaId = backStackEntry.arguments?.getString("localMediaId")
                        ?.toLongOrNull()
                    val webPlay = backStackEntry.arguments?.getString("webPlay") == "true"
                    // 详情页进入时携带的共享元素命名空间：小窗封面 Morph 与详情页封面配对。
                    // null 表示不是从详情页进入，不参与共享元素（避免误配主页列表里的同 key 封面）
                    val sharedKeyPrefix = backStackEntry.arguments?.getString("sharedKeyPrefix")
                    PlayerScreen(
                        animeId = animeId,
                        initialLocalUri = localUri,
                        initialLocalTitle = localTitle,
                        initialLocalMediaId = localMediaId,
                        initialWebPlay = webPlay,
                        initialWebDavPlay = backStackEntry.arguments?.getBoolean("webDavPlay") == true,
                        sharedKeyPrefix = sharedKeyPrefix,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                        onBack = { navController.popBackStack() },
                        onBrowseWebDAV = {
                            // 选源页还没有视频，不在目录下面留一个空播放器和第二个媒体连接。
                            navController.navigate(Routes.webDavBrowse(animeId)) {
                                popUpTo(backStackEntry.destination.id) { inclusive = true }
                            }
                        },
                        onSelectLocalFile = { /* handled within PlayerScreen */ },
                        onOpenAnimeDetail = {
                            if (animeId > 0) {
                                // 带上播放器拿到的命名空间，返回详情时封面才能原路飞回
                                navController.navigate(
                                    Routes.animeDetail(animeId, null, sharedKeyPrefix)
                                )
                            }
                        },
                        webDavResultHandle = backStackEntry.savedStateHandle
                    )
                }

                // 网页播放
                composable(Routes.WEB_PLAYBACK, arguments = Routes.webPlaybackArguments) { backStackEntry ->
                    com.aiexile.animetrack.ui.player.web.WebPlaybackScreen(
                        onBack = { navController.popBackStack() },
                        animeId = backStackEntry.arguments?.getInt("animeId") ?: 0,
                        animeTitle = backStackEntry.arguments?.getString("animeTitle").orEmpty(),
                        onOpenPlayer = { animeId ->
                            navController.navigate(Routes.player(animeId, webPlay = true))
                        }
                    )
                }

                // WebDAV 番剧库与文件浏览
                composable(Routes.WEBDAV_BROWSE, arguments = Routes.webDavBrowseArguments) { browserEntry ->
                    WebDAVBrowseScreen(
                        onFileClick = { path, fileName ->
                            navController.playWebDavSelection(browserEntry, path, fileName)
                        },
                        onPlayMedia = { mediaId ->
                            if (navController.currentBackStackEntry === browserEntry) {
                                navController.navigate(Routes.player(0, localMediaId = mediaId))
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // MainOverlay：在 SharedTransitionLayout 外层渲染导航栏/FAB，
        // 使其绘制顺序晚于共享元素 Overlay，避免转场期间被飞行卡片遮盖。
        // 离开 MAIN 后不立即卸载，多保留一个动画时长让导航栏把下滑淡出播完；
        // 首次进入主界面（冷启动/离开引导页）不播入场动画，之后每次返回都滑回
        var navOverlayKeepMounted by remember { mutableStateOf(false) }
        var navOverlayHasLeftMain by remember { mutableStateOf(false) }
        LaunchedEffect(isMainRoute) {
            if (isMainRoute) {
                navOverlayKeepMounted = true
            } else {
                // 只在「确实离开过主界面」时标记（冷启动首帧路由尚未落定时
                // isMainRoute 也是 false，不能据此判定），避免首进主页播入场动画
                if (navOverlayKeepMounted) navOverlayHasLeftMain = true
                // 比动画略长，保证卸载时淡出已经走完，不截断最后一帧
                delay(NAV_OVERLAY_ANIM_DURATION + 50L)
                navOverlayKeepMounted = false
            }
        }
        if (isMainRoute || navOverlayKeepMounted) {
            MainOverlay(
                visible = isMainRoute,
                animateEnter = navOverlayHasLeftMain,
                navigationStyle = navigationStyle,
                useSideNavigation = useSideNavigation,
                pagerState = pagerState,
                homeViewModel = homeViewModel,
                gridState = gridState,
                hazeState = hazeState,
                settingsRepository = settingsRepository,
                fabLocation = fabLocation,
                currentRoute = currentMainRoute,
                visiblePages = visibleMainPages,
                onNavigate = onTabNavigate,
                navJumpTarget = navJumpTarget,
                onAddAnimeClick = { homeViewModel.showBottomSheet() },
                navBackdrop = navBackdrop
            )
        }

        // 主页顶栏层：独立挂载，离开主界面（打开详情页/进入二级页）时向上收起淡出，
        // 返回主界面时自上方落下淡入（首次显示不播动画）；底部导航栏与主页 FAB
        // 仍由 MainOverlay 管理（显隐行为不变）
        HomeTopBarLayer(
            homeViewModel = homeViewModel,
            settingsRepository = settingsRepository,
            visible = isMainRoute,
            isHomePage = currentMainRoute == "home",
            isCurrentPage = isMainRoute && pagerState.currentPage == homePageIndex,
            fabLocation = fabLocation,
            style = LocalChromeStyle.current,
            hazeState = hazeState,
            backdrop = navBackdrop,
            blurConfig = LocalAdvancedBlurConfig.current,
            useSideNavigation = useSideNavigation,
            isCapsuleNav = navigationStyle == NavigationStyle.CAPSULE,
            paneWidth = paneState.paneWidth,
            onAddClick = { homeViewModel.showBottomSheet() }
        )

        // Token 失效横幅：置顶悬浮；避开沉浸式页面（播放器/WebDAV 浏览）
        // 与启动更新/公告弹窗期间，避免视觉冲突
        val bannerActuallyVisible = bannerVisibleSources.isNotEmpty() &&
                !startupDialogsActive &&
                !isImmersiveRoute(currentNavRoute?.destination?.route)
        // toast 式提醒：实际显示 3 秒后自动消失；
        // 期间新源失效会重置计时；下次失效仍会重新出现（dismissed 机制见上）
        LaunchedEffect(bannerVisibleSources, bannerActuallyVisible) {
            if (bannerActuallyVisible) {
                delay(3000)
                dismissedSources = dismissedSources + bannerVisibleSources
            }
        }

        // 彩蛋语录横幅：全局状态驱动（AboutScreen 触发），展示 4 秒后自动消失，
        // 层级在顶层，切换界面不丢失
        val easterEggQuote by AppContainer.easterEggQuote.collectAsStateWithLifecycle()
        // 缓存最近一条语录，退出动画期间内容不闪空
        var lastEasterEggQuote by remember { mutableStateOf<AnimeQuote?>(null) }
        LaunchedEffect(easterEggQuote) {
            if (easterEggQuote != null) {
                lastEasterEggQuote = easterEggQuote
                delay(4000)
                AppContainer.easterEggQuote.value = null
            }
        }
        val quoteForDisplay = easterEggQuote ?: lastEasterEggQuote

        // 数据导入横幅：全局状态驱动（DataManageViewModel 导入流程写入），
        // 进行中不自动消失（导入挂在 applicationScope，退出数据管理界面不中断），
        // 结果展示 4 秒后自动消失；缓存最近一条，退出动画期间内容不闪空
        val importBanner by AppContainer.importBanner.collectAsStateWithLifecycle()
        var lastImportBanner by remember { mutableStateOf<ImportBannerState?>(null) }
        LaunchedEffect(importBanner) {
            if (importBanner != null) {
                lastImportBanner = importBanner
                if (!importBanner!!.loading) {
                    delay(4000)
                    AppContainer.importBanner.value = null
                }
            }
        }
        val importBannerForDisplay = importBanner ?: lastImportBanner

        // 通用顶部通知横幅：任何界面经 AppContainer.showTopNotice() 发起，
        // 展示 4 秒后自动消失；缓存最近一条，退出动画期间内容不闪空
        val topNotice by AppContainer.topNotice.collectAsStateWithLifecycle()
        var lastTopNotice by remember { mutableStateOf<TopNoticeState?>(null) }
        LaunchedEffect(topNotice) {
            if (topNotice != null) {
                lastTopNotice = topNotice
                delay(4000)
                AppContainer.topNotice.value = null
            }
        }
        val topNoticeForDisplay = topNotice ?: lastTopNotice

        // 启动时自动补全元数据缺失的番剧（如导入时未挂代理导致 Bangumi 匹配失败），
        // 24 小时节流（见 AnimeRepository.triggerCoverBackfillIfNeeded）
        LaunchedEffect(Unit) {
            animeRepository.triggerCoverBackfillIfNeeded()
        }

        // 顶部横幅组（Token 失效 / 彩蛋语录 / 数据导入 / 通用顶部通知，渲染见 OverlayBanners）：
        // 纵向堆叠，Token 失效与彩蛋同时出现概率极低；statusBarsPadding 统一由该组件加在堆叠容器上
        OverlayBanners(
            bannerActuallyVisible = bannerActuallyVisible,
            bannerVisibleSources = bannerVisibleSources,
            userTokenKicked = userTokenKicked,
            onTokenBannerClick = {
                // 单源失效直达该源登录页；多源失效进入登录管理页由用户自选
                val targetRoute = if (bannerVisibleSources.size == 1) {
                    bannerVisibleSources.first().loginRoute
                } else {
                    Routes.LOGIN
                }
                onNavigateToScreen(targetRoute)
            },
            onTokenBannerDismiss = { dismissedSources = dismissedSources + bannerVisibleSources },
            easterEggVisible = easterEggQuote != null,
            quoteForDisplay = quoteForDisplay,
            onEasterEggDismiss = { AppContainer.easterEggQuote.value = null },
            importBannerVisible = importBanner != null,
            importBannerForDisplay = importBannerForDisplay,
            onImportBannerDismiss = { AppContainer.importBanner.value = null },
            topNoticeVisible = topNotice != null,
            topNoticeForDisplay = topNoticeForDisplay,
            onTopNoticeDismiss = { AppContainer.topNotice.value = null }
        )

        // 涟漪展开遮罩层
        onboardingRevealCenter?.let { center ->
            val backgroundColor = MaterialTheme.colorScheme.background
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
            ) {
                drawRect(color = backgroundColor)
                drawCircle(
                    color = Color.Transparent,
                    radius = onboardingRevealRadius.value,
                    center = center,
                    blendMode = androidx.compose.ui.graphics.BlendMode.Clear
                )
            }
        }
    }
}

@Composable
internal fun rememberMainPager(
    configuredPages: List<MainPage>,
    pendingRoute: String? = null
): Pair<State<List<MainPage>>, PagerState> {
    val pages = remember { mutableStateOf(configuredPages) }
    val pager = rememberPagerState(pageCount = { pages.value.size })
    SideEffect {
        val previousPages = pages.value
        if (previousPages != configuredPages) {
            // 用旧列表解析路由，再一起更新列表和目标页。二级页期间 Pager 可能还没挂载。
            val route = pendingRoute ?: previousPages.getOrNull(pager.settledPage)?.route
            val index = configuredPages.indexOfFirst { it.route == route }.coerceAtLeast(0)
            pages.value = configuredPages
            pager.requestScrollToPage(index)
        }
    }
    return pages to pager
}

/**
 * 主屏幕：仅包含 Pager 内容。TopBar/BottomBar/FAB 已提升到 MainOverlay
 * （SharedTransitionLayout 外层）渲染，避免转场期间被共享元素 Overlay 遮盖。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun MainScreen(
    mainPages: List<MainPage>,
    pagerState: PagerState,
    isPagerScrollEnabled: Boolean,
    navigationStyle: NavigationStyle,
    useSideNavigation: Boolean,
    paneNavController: NavHostController,
    paneWidth: Dp,
    settingsRepository: SettingsRepository,
    homeViewModel: HomeViewModel,
    gridState: LazyGridState,
    settingsListState: LazyListState,
    updateViewModel: UpdateViewModel,
    announcementViewModel: AnnouncementViewModel,
    authManager: AuthManager,
    bilibiliAuthManager: BilibiliAuthManager,
    userAuthManager: UserAuthManager,
    hazeState: HazeState,
    navBackdrop: LayerBackdrop,
    onNavigateToScreen: (String) -> Unit,
    onPagerScrollEnabledChange: (Boolean) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val favoritesGridState = rememberLazyGridState()
    LaunchedEffect(pagerState, mainPages) {
        snapshotFlow { mainPages.getOrNull(pagerState.settledPage)?.route }.collect { route ->
            if (route != "favorites") favoritesGridState.requestScrollToItem(0)
        }
    }
    when {
        // 大屏：导航栏移至左侧，Pager 内容避开侧边导航栏区域；详情/设置子页在右侧 pane 打开
        useSideNavigation -> SideNavLayout(
            mainPages = mainPages,
            pagerState = pagerState,
            isPagerScrollEnabled = isPagerScrollEnabled,
            paneNavController = paneNavController,
            paneWidth = paneWidth,
            settingsRepository = settingsRepository,
            homeViewModel = homeViewModel,
            gridState = gridState,
            favoritesGridState = favoritesGridState,
            settingsListState = settingsListState,
            updateViewModel = updateViewModel,
            announcementViewModel = announcementViewModel,
            authManager = authManager,
            bilibiliAuthManager = bilibiliAuthManager,
            userAuthManager = userAuthManager,
            hazeState = hazeState,
            navBackdrop = navBackdrop,
            onNavigateToScreen = onNavigateToScreen,
            onPagerScrollEnabledChange = onPagerScrollEnabledChange,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
        navigationStyle == NavigationStyle.CAPSULE -> CapsuleNavLayout(
            mainPages = mainPages,
            pagerState = pagerState,
            isPagerScrollEnabled = isPagerScrollEnabled,
            settingsRepository = settingsRepository,
            homeViewModel = homeViewModel,
            gridState = gridState,
            favoritesGridState = favoritesGridState,
            settingsListState = settingsListState,
            updateViewModel = updateViewModel,
            announcementViewModel = announcementViewModel,
            authManager = authManager,
            bilibiliAuthManager = bilibiliAuthManager,
            userAuthManager = userAuthManager,
            hazeState = hazeState,
            navBackdrop = navBackdrop,
            onNavigateToScreen = onNavigateToScreen,
            onPagerScrollEnabledChange = onPagerScrollEnabledChange,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
        else -> BottomNavLayout(
            mainPages = mainPages,
            pagerState = pagerState,
            isPagerScrollEnabled = isPagerScrollEnabled,
            settingsRepository = settingsRepository,
            homeViewModel = homeViewModel,
            gridState = gridState,
            favoritesGridState = favoritesGridState,
            settingsListState = settingsListState,
            updateViewModel = updateViewModel,
            announcementViewModel = announcementViewModel,
            authManager = authManager,
            bilibiliAuthManager = bilibiliAuthManager,
            userAuthManager = userAuthManager,
            hazeState = hazeState,
            navBackdrop = navBackdrop,
            onNavigateToScreen = onNavigateToScreen,
            onPagerScrollEnabledChange = onPagerScrollEnabledChange,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}


/**
 * 胶囊导航栏布局：渲染 Pager 内容 + 导航栏四周磨砂层。
 * 实际的 CapsuleNavigationBar 在 MainOverlay 中渲染，胶囊栏为浮动设计，
 * 内容可滚动到其下方（与原行为一致）。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun CapsuleNavLayout(
    mainPages: List<MainPage>,
    pagerState: PagerState,
    isPagerScrollEnabled: Boolean,
    settingsRepository: SettingsRepository,
    homeViewModel: HomeViewModel,
    gridState: LazyGridState,
    favoritesGridState: LazyGridState,
    settingsListState: LazyListState,
    updateViewModel: UpdateViewModel,
    announcementViewModel: AnnouncementViewModel,
    authManager: AuthManager,
    bilibiliAuthManager: BilibiliAuthManager,
    userAuthManager: UserAuthManager,
    hazeState: HazeState,
    navBackdrop: LayerBackdrop,
    onNavigateToScreen: (String) -> Unit,
    onPagerScrollEnabledChange: (Boolean) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    // 条件挂载采样源：仅实际有消费者时才录制内容层，
    // 避免无消费者时的全屏 layer 录制开销（滚动时内容每帧变化会触发重录）。
    // - layerBackdrop 消费方（胶囊/搜索条/FAB/状态栏玻璃条）仅在液态玻璃档挂载
    // - hazeSource 消费方（胶囊毛玻璃/FAB/顶栏毛玻璃）仅在高级模糊档挂载
    val chromeStyle = LocalChromeStyle.current
    // 导航栏四周磨砂层开关：磨砂层与采样源同层渲染（见下），开关也在此读取。
    // 初值取同步缓存，避免从子页面返回重建时首帧闪变
    val navBackdropBlurEnabled by settingsRepository.capsuleLiquidGlassBackdropBlurEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedCapsuleLiquidGlassBackdropBlur())
    Box(modifier = Modifier.fillMaxSize()) {
        // 采样源：只包 Pager 内容，磨砂层与胶囊都不能落在录制子树里
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (chromeStyle == ChromeStyle.LIQUID_GLASS) {
                        Modifier.layerBackdrop(navBackdrop)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (chromeStyle == ChromeStyle.HAZE) {
                        Modifier.hazeSource(state = hazeState)
                    } else {
                        Modifier
                    }
                )
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { mainPages.getOrNull(it)?.route ?: it },
                userScrollEnabled = isPagerScrollEnabled
            ) { page ->
                MainPagerContent(
                    page = page,
                    mainPages = mainPages,
                    pagerState = pagerState,
                    settingsRepository = settingsRepository,
                    navigationStyle = NavigationStyle.CAPSULE,
                    homeViewModel = homeViewModel,
                    gridState = gridState,
                    favoritesGridState = favoritesGridState,
                    settingsListState = settingsListState,
                    updateViewModel = updateViewModel,
                    announcementViewModel = announcementViewModel,
                    authManager = authManager,
                    bilibiliAuthManager = bilibiliAuthManager,
                    userAuthManager = userAuthManager,
                    onNavigateToScreen = onNavigateToScreen,
                    onPagerScrollEnabledChange = onPagerScrollEnabledChange,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope
                )
            }
        }

        // 导航栏四周磨砂层（类 iOS Tab Bar；两种玻璃材质都有，共用同一开关）。
        // 必须与上面的采样源处于同一坐标系：此前它挂在 MainOverlay（SharedTransitionLayout
        // 外层），而采样源在 NavHost 的动画层内，从子页面返回时的缩放动画会让跨层坐标
        // 换算整体偏移，屏幕最底部一条采到源图层之外的透明像素，表现为「最底部失去模糊」。
        // 放在这里后采样方与源同层，任何转场变换都不影响映射。
        // 绘制顺序仍为：页面内容 < 磨砂层 < 胶囊（胶囊在 MainOverlay，绘制更晚）。
        if (navBackdropBlurEnabled) {
            when (chromeStyle) {
                ChromeStyle.LIQUID_GLASS -> LiquidGlassNavBackdropBlur(
                    backdrop = navBackdrop,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                ChromeStyle.HAZE -> HazeNavBackdropBlur(
                    hazeState = hazeState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                ChromeStyle.STANDARD -> Unit
            }
        }
    }
}

/**
 * 底部导航栏布局：Pager 内容 + 透明占位 BottomBar（保留高度以维持内容区域 padding）。
 * 实际的 BottomNavigationBar 在 MainOverlay 中渲染。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun BottomNavLayout(
    mainPages: List<MainPage>,
    pagerState: PagerState,
    isPagerScrollEnabled: Boolean,
    settingsRepository: SettingsRepository,
    homeViewModel: HomeViewModel,
    gridState: LazyGridState,
    favoritesGridState: LazyGridState,
    settingsListState: LazyListState,
    updateViewModel: UpdateViewModel,
    announcementViewModel: AnnouncementViewModel,
    authManager: AuthManager,
    bilibiliAuthManager: BilibiliAuthManager,
    userAuthManager: UserAuthManager,
    hazeState: HazeState,
    navBackdrop: LayerBackdrop,
    onNavigateToScreen: (String) -> Unit,
    onPagerScrollEnabledChange: (Boolean) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    // 与 CapsuleNavLayout 一致：玻璃档为内容挂对应采样源，否则 MainOverlay 中
    // FAB/顶栏的玻璃无采样源，毛玻璃/折射渲染异常
    val chromeStyle = LocalChromeStyle.current
    Scaffold(
        bottomBar = {
            // BottomBar 占位：实际 BottomNavigationBar 在 MainOverlay（SharedTransitionLayout 外层）渲染。
            // 保留与 BottomNavigationBar 一致的高度（navigationBarsPadding + bottomNavBarHeight）以维持内容区域 padding。
            val labelMode by settingsRepository.navigationLabelMode
                .collectAsStateWithLifecycle(settingsRepository.cachedNavigationLabelMode())
            Spacer(modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(bottomNavBarHeight(labelMode)))
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .then(
                    if (chromeStyle == ChromeStyle.LIQUID_GLASS) {
                        Modifier.layerBackdrop(navBackdrop)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (chromeStyle == ChromeStyle.HAZE) {
                        Modifier.hazeSource(state = hazeState)
                    } else {
                        Modifier
                    }
                )
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { mainPages.getOrNull(it)?.route ?: it },
                userScrollEnabled = isPagerScrollEnabled
            ) { page ->
                MainPagerContent(
                    page = page,
                    mainPages = mainPages,
                    pagerState = pagerState,
                    settingsRepository = settingsRepository,
                    navigationStyle = NavigationStyle.BOTTOM,
                    homeViewModel = homeViewModel,
                    gridState = gridState,
                    favoritesGridState = favoritesGridState,
                    settingsListState = settingsListState,
                    updateViewModel = updateViewModel,
                    announcementViewModel = announcementViewModel,
                    authManager = authManager,
                    bilibiliAuthManager = bilibiliAuthManager,
                    userAuthManager = userAuthManager,
                    onNavigateToScreen = onNavigateToScreen,
                    onPagerScrollEnabledChange = onPagerScrollEnabledChange,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope
                )
            }
        }
    }
}

/** Pager 页面内容路由 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun MainPagerContent(
    page: Int,
    mainPages: List<MainPage>,
    pagerState: PagerState,
    settingsRepository: SettingsRepository,
    navigationStyle: NavigationStyle,
    homeViewModel: HomeViewModel,
    gridState: LazyGridState,
    favoritesGridState: LazyGridState,
    settingsListState: LazyListState,
    updateViewModel: UpdateViewModel,
    announcementViewModel: AnnouncementViewModel,
    authManager: AuthManager,
    bilibiliAuthManager: BilibiliAuthManager,
    userAuthManager: UserAuthManager,
    onNavigateToScreen: (String) -> Unit,
    onPagerScrollEnabledChange: (Boolean) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    isPaneOpen: Boolean = false
) {
    val route = mainPages.getOrNull(page)?.route
    // 公告由当前首页/设置页共用同一弹窗，避免 Pager 预组合相邻页时重复显示。
    // 放在页面内容前组合，保持首页更新弹窗高于公告的既有层级。
    if (pagerState.currentPage == page && (route == "home" || route == "settings")) {
        AnnouncementDialog(
            viewModel = announcementViewModel,
            onNavigateLogin = { onNavigateToScreen(Routes.USER_LOGIN) }
        )
    }
    when (route) {
        "home" -> HomeScreen(
            viewModel = homeViewModel,
            updateViewModel = updateViewModel,
            gridState = gridState,
            showBottomBar = false,
            onNavigate = { },
            onNavigateToDetail = { animeId, coverUrl ->
                onNavigateToScreen(Routes.animeDetail(animeId, coverUrl))
            },
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            settingsRepository = settingsRepository,
            isCapsuleNav = navigationStyle == NavigationStyle.CAPSULE,
            isCurrentPage = pagerState.currentPage == page,
            onNavigateBilibiliLogin = { onNavigateToScreen(Routes.BILIBILI_LOGIN) },
            onNavigateBangumiLogin = { onNavigateToScreen(Routes.BANGUMI_LOGIN) },
            onNavigateBangumiAccount = { onNavigateToScreen(Routes.BANGUMI_ACCOUNT) },
            onNavigateUserLogin = { onNavigateToScreen(Routes.USER_LOGIN) },
            // 主界面「新回复」胶囊直跳历史列表（回复在历史会话中查看）
            onNavigateFeedback = { onNavigateToScreen(Routes.FEEDBACK_HISTORY) },
            authManager = authManager,
            bilibiliAuthManager = bilibiliAuthManager,
            userAuthManager = userAuthManager
        )
        "favorites" -> FavoritesScreen(
            onAnimeClick = { anime, sharedKeyPrefix ->
                onNavigateToScreen(
                    Routes.animeDetail(
                        animeId = anime.id,
                        coverUrl = anime.coverUrl,
                        sharedKeyPrefix = sharedKeyPrefix
                    )
                )
            },
            isCapsuleNav = navigationStyle == NavigationStyle.CAPSULE,
            canCloseFolderOnBack = pagerState.currentPage == page && !isPaneOpen,
            gridState = favoritesGridState,
            // 与主页同一组共享元素 Scope：收藏卡片 → 详情封面飞入飞出
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
        "timeline" -> TimelineScreen(showBottomBar = false, onNavigate = { })
        "schedule" -> ScheduleScreen(
            onAnimeClick = { animeId ->
                onNavigateToScreen(Routes.animeDetail(animeId, null))
            },
            onOpenDailyBroadcast = { onNavigateToScreen(Routes.DAILY_BROADCAST) },
            settingsRepository = settingsRepository
        )
        "settings" -> SettingsScreen(
            showBottomBar = false,
            isCurrentPage = pagerState.settledPage == page,
            onNavigateAbout = { onNavigateToScreen(Routes.ABOUT) },
            onOpenAnnouncements = { announcementViewModel.open() },
            onNavigatePrivacyPolicy = { onNavigateToScreen(Routes.PRIVACY_POLICY) },
            onNavigateCustomize = { onNavigateToScreen(Routes.NAVIGATION_CUSTOMIZE) },
            onNavigateAppearance = { onNavigateToScreen(Routes.APPEARANCE) },
            onNavigateFeatures = { onNavigateToScreen(Routes.FEATURES) },
            onNavigateDataManage = { onNavigateToScreen(Routes.DATA_MANAGE) },
            onNavigateUpdateNotification = { onNavigateToScreen(Routes.UPDATE_NOTIFICATION) },
            onNavigateWidgetGuide = { onNavigateToScreen(Routes.WIDGET_GUIDE) },
            onNavigateLogin = { onNavigateToScreen(Routes.LOGIN) },
            onNavigateBangumiProxy = { onNavigateToScreen(Routes.BANGUMI_PROXY) },
            onNavigateFeedback = { onNavigateToScreen(Routes.FEEDBACK) },
            onNavigatePlayback = { onNavigateToScreen(Routes.PLAYER_SETTINGS) },
            onNavigate = { },
            settingsRepository = settingsRepository,
            settingsListState = settingsListState,
            onNavigateToScreen = onNavigateToScreen,
            onPagerScrollEnabledChange = onPagerScrollEnabledChange
        )
    }
}

/**
 * 主界面 Overlay：在 SharedTransitionLayout 外层渲染导航栏/主页 FAB。
 * （主页顶栏由 [HomeTopBarLayer] 独立管理，以便离开主界面时播放向上收起动画）
 *
 * 作用：SharedTransitionLayout 在转场期间会于其根节点注入 Overlay 渲染层，
 * 飞行中的共享元素渲染在 Overlay 上，位于其内部所有 Scaffold 内容之上。
 * 将 BottomBar/FAB 提升到此 Overlay（即 SharedTransitionLayout 外层）之后，
 * 使其绘制顺序晚于共享元素 Overlay，从而避免被飞行卡片遮盖。
 *
 * 导航形态：大屏（useSideNavigation）渲染左侧 NavigationRail；
 * Compact 按导航样式设置渲染底部导航栏 / 胶囊导航栏。
 *
 * 可见性：仅在 MAIN 路由可见；离开时导航栏与 FAB 下滑淡出（大屏 Rail 左滑淡出），
 * 返回时滑回。离场后调用方会延迟卸载本层，让退出动画播完。
 *
 * @param visible 主界面（MAIN）路由是否可见，驱动导航栏/FAB 的进出场动画
 * @param animateEnter 首次显示传 false：不播入场动画（冷启动/离开引导页时瞬现）
 * @param currentRoute 当前 Pager 页面对应的路由（用于导航栏高亮与 FAB 可见性判断）
 * @param onNavigate Tab 点击导航回调
 * @param navJumpTarget CapsuleNav 直线跳转动画目标
 * @param onAddAnimeClick 添加番剧按钮点击回调
 */
@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
private fun MainOverlay(
    visible: Boolean,
    animateEnter: Boolean,
    navigationStyle: NavigationStyle,
    useSideNavigation: Boolean,
    pagerState: PagerState,
    homeViewModel: HomeViewModel,
    gridState: LazyGridState,
    hazeState: HazeState,
    settingsRepository: SettingsRepository,
    fabLocation: FabLocation,
    currentRoute: String,
    visiblePages: List<String>,
    onNavigate: (String) -> Unit,
    navJumpTarget: Int?,
    onAddAnimeClick: () -> Unit,
    navBackdrop: LayerBackdrop
) {
    val isCapsuleNav = navigationStyle == NavigationStyle.CAPSULE
    val isHomePage = currentRoute == "home"
    val chromeStyle = LocalChromeStyle.current
    // 初始值取同步缓存：从子页面返回 MainOverlay 重建时不闪现默认「图标+文字」
    val navigationLabelMode by settingsRepository.navigationLabelMode
        .collectAsStateWithLifecycle(settingsRepository.cachedNavigationLabelMode())

    // 高级模糊（毛玻璃）自定义参数由 MainActivity 统一下发，悬浮胶囊、主页顶栏与悬浮按钮共用
    val advancedBlurConfig = LocalAdvancedBlurConfig.current

    // 顶栏收起状态由 ViewModel 的 StateFlow 提供，Compose 层只收集
    val isTopBarHidden by homeViewModel.isTopBarHidden.collectAsStateWithLifecycle()

    // showScrollToTop：基于 gridState 滚动位置计算（与 HomeScreen 内部逻辑一致）
    var showScrollToTop by remember { mutableStateOf(false) }
    // 程序化回顶进行中：animateScrollToItem 分段弹簧每段收尾会短暂停住位置，
    // debounce 后误判"已停在中间项"而让按钮重新弹出、到顶又收起（到顶闪一下）。
    // 此标记期间忽略位置流，不显示按钮。
    var isScrollingToTop by remember { mutableStateOf(false) }
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.firstVisibleItemIndex }
            .debounce(50)
            .collect { index ->
                if (index > 2 && !showScrollToTop && !isScrollingToTop) showScrollToTop = true
                else if (index <= 1 && showScrollToTop) showScrollToTop = false
            }
    }

    // 回到顶部：点击后直接驱动 gridState，不经 ViewModel 状态回流，
    // 避免一次 uiState 变更引发 HomeScreen/网格整体重组后滚动才开始
    val scrollToTopScope = rememberCoroutineScope()
    val onScrollToTop: () -> Unit = {
        showScrollToTop = false
        isScrollingToTop = true
        scrollToTopScope.launch {
            try {
                gridState.smoothScrollToTop()
                // 到达顶部后补一次拉伸回弹（系统 overscroll 只对手势生效）
                homeViewModel.requestTopStretch()
            } finally {
                isScrollingToTop = false
            }
        }
    }

    // 顶栏下滑隐藏：开启开关后下滑收起顶栏，滚回列表顶部时展开（手机与平板一致）。
    // MainOverlay 随路由切换销毁重建（进详情页离开 MAIN 路由），rememberSaveable 无法
    // 跨销毁存活，初始 false 会瞬态触发「开关关闭」重置，清掉记忆的收拢状态——
    // 故初始值取同步缓存（与悬浮胶囊开关同方案），返回主页首帧即为真实开关值
    val hideTopBarOnScroll by settingsRepository.hideTopBarOnScrollEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedHideTopBarOnScroll())
    LaunchedEffect(gridState, hideTopBarOnScroll, isHomePage) {
        if (!hideTopBarOnScroll) {
            homeViewModel.updateTopBarHidden(false)
            return@LaunchedEffect
        }
        // 回到主页（切页/详情返回）时按当前滚动位置恢复显隐：列表恰在顶部 → 展开顶栏；
        // 深处（index > 2）→ 收起；其余中途位置保持离开前状态（homeViewModel 已记忆，
        // 不因 index <= 1 强制展开——轻微下滑收起后进详情返回应保持收起）
        if (isHomePage && !homeViewModel.uiState.value.isLocalSearchActive) {
            if (gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0) {
                homeViewModel.updateTopBarHidden(false)
            } else if (gridState.firstVisibleItemIndex > 2) {
                homeViewModel.updateTopBarHidden(true)
            }
        }
        var lastIndex = gridState.firstVisibleItemIndex
        var lastOffset = gridState.firstVisibleItemScrollOffset
        snapshotFlow { gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val delta = (index - lastIndex) * TOPBAR_SCROLL_DIRECTION_SCALE + (offset - lastOffset)
                lastIndex = index
                lastOffset = offset
                // 悬浮搜索态冻结顶栏显隐：搜索由 FAB 展开的悬浮搜索条承载，不随滚动切换
                if (homeViewModel.uiState.value.isLocalSearchActive) return@collect
                // 列表滚回顶部：展开顶栏（置于 isScrollInProgress 过滤之前，
                // 甩动停稳后最后一帧位置变化也要触发）
                if (index == 0 && offset == 0) {
                    if (isTopBarHidden) {
                        homeViewModel.updateTopBarHidden(false)
                    }
                    return@collect
                }
                // 仅响应用户真实滚动：pane 开合等布局变化导致列数/索引骤变不视为滚动方向
                if (!gridState.isScrollInProgress) return@collect
                if (delta > TOPBAR_SCROLL_DIRECTION_THRESHOLD) {
                    // 向下浏览内容：收起顶栏
                    if (!isTopBarHidden) {
                        homeViewModel.updateTopBarHidden(true)
                    }
                }
                // 上滑回滚不再展开顶栏：仅当列表滚回顶部（上方 index/offset 归零分支）才展开
            }
    }

    // 搜索关闭后顶栏保持收拢（搜索条收回为 FAB 的动画可见，不被顶栏展开覆盖）；
    // 顶栏仅在列表滚回顶部时重新展开，上滑回滚途中不触发。
    // 但搜索期间列表可能因结果集缩小自动归顶，位置之后不再变化、没有滚动事件驱动展开，
    // 顶栏会永久停在收拢态；故搜索结束后补一次判断：列表仍在顶部则展开。
    // 延迟到搜索条收回 FAB 的动画走完再展开，避免顶栏展开盖住收起动画
    LaunchedEffect(gridState, hideTopBarOnScroll, isHomePage) {
        if (!hideTopBarOnScroll) return@LaunchedEffect
        homeViewModel.uiState
            .map { it.isLocalSearchActive }
            .distinctUntilChanged()
            .drop(1)
            .collect { active ->
                if (active) return@collect
                delay(SEARCH_CLOSE_SETTLE_MS)
                // 延迟期间又重新进入搜索则不处理
                if (homeViewModel.uiState.value.isLocalSearchActive) return@collect
                if (gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0) {
                    homeViewModel.updateTopBarHidden(false)
                }
            }
    }

    // 路由级显隐状态：三种导航形态与 FAB 各持一份（同一时刻只有一个 AnimatedVisibility
    // 实例在组合中，但切换导航样式时新旧分支会短暂并存，故不共用状态对象）。
    // 初值 = 已可见且无需入场动画：首帧即为最终态，因此首次显示不会播入场动画
    val navInitialVisible = visible && !animateEnter
    val sideNavTransition = remember { MutableTransitionState(navInitialVisible) }
    sideNavTransition.targetState = visible
    val capsuleNavTransition = remember { MutableTransitionState(navInitialVisible) }
    capsuleNavTransition.targetState = visible
    val bottomNavTransition = remember { MutableTransitionState(navInitialVisible) }
    bottomNavTransition.targetState = visible
    val fabTransition = remember { MutableTransitionState(navInitialVisible) }
    fabTransition.targetState = visible

    Box(modifier = Modifier.fillMaxSize()) {
        // 导航栏：大屏使用左侧 NavigationRail，Compact 使用底部导航栏 / 胶囊导航栏
        if (useSideNavigation) {
            AnimatedVisibility(
                visibleState = sideNavTransition,
                modifier = Modifier.align(Alignment.CenterStart),
                // 侧栏贴着屏幕左缘：向左滑出，与底部栏下滑方向各自符合形态
                enter = fadeIn(navFadeSpec) + slideInHorizontally(navSlideSpec) { -it },
                exit = fadeOut(navFadeSpec) + slideOutHorizontally(navSlideSpec) { -it }
            ) {
                SideNavigationRail(
                    currentRoute = currentRoute,
                    visiblePages = visiblePages,
                    onNavigate = onNavigate,
                    labelMode = navigationLabelMode,
                    // 大屏回到顶部按钮：置于 Rail 底部槽位（仅主页可见时提供），替代右下角 FAB
                    bottomContent = if (isHomePage) {
                        {
                            AnimatedVisibility(
                                visible = showScrollToTop,
                                enter = fadeIn(tween(300)) + scaleIn(
                                    initialScale = 0.8f,
                                    animationSpec = tween(300)
                                ),
                                exit = fadeOut(tween(200)) + scaleOut(
                                    targetScale = 0.8f,
                                    animationSpec = tween(200)
                                )
                            ) {
                                IconButton(onClick = onScrollToTop) {
                                    Icon(
                                        painter = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
                                        contentDescription = stringResource(R.string.home_scroll_to_top),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        null
                    }
                )
            }
        } else if (isCapsuleNav) {
            // 「导航栏旁」FAB：主页时胶囊左缩让位，添加按钮从胶囊右端以 Metaball 流体融合拉出；
            // 离开主页时添加按钮缩回胶囊右端并融为一体，回到顶部按钮独立在上方原地显隐。
            val fabBesideNav = fabLocation == FabLocation.NAV_BAR
            val navFabMorphProgress = animateFloatAsState(
                targetValue = if (fabBesideNav && isHomePage) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
                label = "navFabMorph"
            )
            val readMorphProgress = remember(navFabMorphProgress) { { navFabMorphProgress.value } }
            val reserveEndWidth = remember(navFabMorphProgress) {
                { BesideNavFabSlotWidth * navFabMorphProgress.value.coerceIn(0f, 1f) }
            }
            val showAddMember = fabBesideNav && navFabMorphProgress.value > 0.008f
            val isLiquidGlass = chromeStyle == ChromeStyle.LIQUID_GLASS
            // 导航栏四周磨砂层已下移到 CapsuleNavLayout（与采样源同层，避免转场后
            // 跨层坐标偏移导致屏幕最底部失去模糊），此处只渲染胶囊与按钮
            AnimatedVisibility(
                visibleState = capsuleNavTransition,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(navFadeSpec) + slideInVertically(navSlideSpec) { it },
                exit = fadeOut(navFadeSpec) + slideOutVertically(navSlideSpec) { it }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (isLiquidGlass && fabBesideNav) {
                        val darkTheme = isAppDarkTheme()
                        val liquifyBackdrop = remember(navBackdrop) { navBackdrop.toLiquifyBackdrop() }
                        val capsuleMaterial = remember(darkTheme) { liquidGlassCapsuleMaterial(darkTheme) }
                        LiquifyTheme(
                            backdrop = liquifyBackdrop,
                            material = capsuleMaterial,
                            look = GlassLook.Liquid,
                            darkTheme = darkTheme
                        ) {
                            LiquidGlassGroup(
                                modifier = Modifier.fillMaxWidth(),
                                material = capsuleMaterial,
                                merge = 0.70f,
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                CapsuleNavigationBar(
                                    currentRoute = currentRoute,
                                    visiblePages = visiblePages,
                                    onNavigate = onNavigate,
                                    pagerState = pagerState,
                                    jumpTarget = navJumpTarget,
                                    labelMode = navigationLabelMode,
                                    hazeState = hazeState,
                                    style = chromeStyle,
                                    blurConfig = advancedBlurConfig,
                                    backdrop = navBackdrop,
                                    reserveEndWidth = reserveEndWidth,
                                    useLiquifyGroup = true,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                                if (showAddMember) {
                                    BesideNavAddFab(
                                        progress = readMorphProgress,
                                        enabled = isHomePage && navFabMorphProgress.value > 0.5f,
                                        onAddClick = onAddAnimeClick,
                                        hazeState = hazeState,
                                        style = chromeStyle,
                                        blurConfig = advancedBlurConfig,
                                        backdrop = navBackdrop,
                                        useLiquifyGroup = true,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 32.dp, bottom = BesideNavSlotBottomPadding)
                                    )
                                }
                            }
                        }
                    } else {
                        if (showAddMember) {
                            BesideNavAddFab(
                                progress = readMorphProgress,
                                enabled = isHomePage && navFabMorphProgress.value > 0.5f,
                                onAddClick = onAddAnimeClick,
                                hazeState = hazeState,
                                style = chromeStyle,
                                blurConfig = advancedBlurConfig,
                                backdrop = navBackdrop,
                                useLiquifyGroup = false,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 32.dp, bottom = BesideNavSlotBottomPadding)
                            )
                        }
                        CapsuleNavigationBar(
                            currentRoute = currentRoute,
                            visiblePages = visiblePages,
                            onNavigate = onNavigate,
                            pagerState = pagerState,
                            jumpTarget = navJumpTarget,
                            labelMode = navigationLabelMode,
                            hazeState = hazeState,
                            style = chromeStyle,
                            blurConfig = advancedBlurConfig,
                            backdrop = navBackdrop,
                            reserveEndWidth = reserveEndWidth,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                    if (fabBesideNav) {
                        BesideNavScrollToTopFab(
                            visible = isHomePage && showScrollToTop,
                            onScrollToTop = onScrollToTop,
                            hazeState = hazeState,
                            style = chromeStyle,
                            blurConfig = advancedBlurConfig,
                            backdrop = navBackdrop,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(
                                    end = 32.dp,
                                    bottom = BesideNavSlotBottomPadding + BesideNavFabSize + BesideNavFabGap
                                )
                        )
                    }
                }
            }
        } else {
            AnimatedVisibility(
                visibleState = bottomNavTransition,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(navFadeSpec) + slideInVertically(navSlideSpec) { it },
                exit = fadeOut(navFadeSpec) + slideOutVertically(navSlideSpec) { it }
            ) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    visiblePages = visiblePages,
                    onNavigate = onNavigate,
                    pagerState = pagerState,
                    labelMode = navigationLabelMode
                )
            }
        }

        // 主页顶栏（含收拢 morph / 状态栏遮罩 / 迁移 FAB）已移至 HomeTopBarLayer，
        // 以支持离开主界面时向上收起的退出动画
        AnimatedVisibility(
            visibleState = fabTransition,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = fadeIn(navFadeSpec) + slideInVertically(navSlideSpec) { it },
            exit = fadeOut(navFadeSpec) + slideOutVertically(navSlideSpec) { it }
        ) {
            // 路由进出由本层播放下滑淡出；页签切换仍按原行为瞬时显隐
            if (isHomePage && !useSideNavigation) {
                // 主页 FAB（仅 Compact 渲染）；大屏添加入口在顶栏、回到顶部在侧边导航栏底部槽位
                HomeFloatingActions(
                    fabLocation = fabLocation,
                    isCapsuleNav = isCapsuleNav && !useSideNavigation,
                    showScrollToTop = showScrollToTop,
                    onScrollToTop = onScrollToTop,
                    onAddClick = onAddAnimeClick,
                    hazeState = hazeState,
                    style = chromeStyle,
                    blurConfig = advancedBlurConfig,
                    backdrop = navBackdrop
                )
            }
        }
    }
}

/** 顶栏滚动方向检测：跨 item 位置换算基数与触发阈值（px），阈值过滤微小抖动 */
private const val TOPBAR_SCROLL_DIRECTION_SCALE = 100000
private const val TOPBAR_SCROLL_DIRECTION_THRESHOLD = 24

/** 退出搜索后等待悬浮搜索条收回 FAB 的时长（与搜索条宽度动画一致），之后才允许顶栏展开 */
private const val SEARCH_CLOSE_SETTLE_MS = 300L

/** 导航栏/FAB 路由级进出场时长（与主页顶栏退出时长一致），调用方按此延迟卸载 MainOverlay */
private const val NAV_OVERLAY_ANIM_DURATION = 200
private val navFadeSpec = tween<Float>(NAV_OVERLAY_ANIM_DURATION, easing = FastOutSlowInEasing)
private val navSlideSpec = tween<IntOffset>(NAV_OVERLAY_ANIM_DURATION, easing = FastOutSlowInEasing)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderScreen(
    title: String,
    showBottomBar: Boolean = true
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = title.lowercase(),
                    onNavigate = { }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.nav_app_page_in_development_format, title),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
