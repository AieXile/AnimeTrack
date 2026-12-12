package com.aiexile.animetrack.ui.settings

import android.graphics.Bitmap
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.foundation.shape.CircleShape
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.NavigationLabelMode
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.model.ThemeMode
import com.aiexile.animetrack.ui.components.GlassEffectPreviewContent
import com.aiexile.animetrack.ui.components.bouncyClickable
import com.aiexile.animetrack.ui.components.previewNavIcons
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.ui.theme.LocalChromeStyle
import com.aiexile.animetrack.ui.theme.ThemePreset
import com.aiexile.animetrack.ui.theme.availableThemePresets
import com.aiexile.animetrack.ui.theme.isAppDarkTheme
import com.aiexile.animetrack.ui.components.BottomNavigationBar
import com.aiexile.animetrack.ui.components.isCompactWidth
import sh.calvin.reorderable.DragGestureDetector
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SettingsScreen(
    showBottomBar: Boolean = true,
    onNavigateAbout: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onNavigatePrivacyPolicy: () -> Unit = {},
    onNavigateCustomize: () -> Unit = {},
    onNavigateAppearance: () -> Unit = {},
    onNavigateFeatures: () -> Unit = {},
    onNavigateDataManage: () -> Unit = {},
    onNavigateLogin: () -> Unit = {},
    onNavigateUpdateNotification: () -> Unit = {},
    onNavigateWidgetGuide: () -> Unit = {},
    onNavigateBangumiProxy: () -> Unit = {},
    onNavigateFeedback: () -> Unit = {},
    onNavigatePlayback: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    settingsRepository: SettingsRepository? = null,
    settingsListState: LazyListState = rememberLazyListState(),
    onNavigateToScreen: (String) -> Unit,
    onPagerScrollEnabledChange: (Boolean) -> Unit = {},
    isCurrentPage: Boolean = true
) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory())
    val scope = rememberCoroutineScope()
    var localBentoLayout by rememberSaveable { mutableStateOf(false) }
    val bentoLayout = settingsRepository?.let { repository ->
        repository.settingsBentoLayout.collectAsStateWithLifecycle(repository.cachedSettingsBentoLayout()).value
    } ?: localBentoLayout
    var searchActive by remember { mutableStateOf(false) }
    var showDeveloperNotes by rememberSaveable { mutableStateOf(false) }
    var showClassicTmdbDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var tileEditMode by remember { mutableStateOf(false) }
    val layoutTransition = updateTransition(bentoLayout, label = "settings layout")
    val displayedBento = layoutTransition.currentState
    LaunchedEffect(bentoLayout, displayedBento) {
        if (!bentoLayout && !displayedBento) tileEditMode = false
    }
    val classicListState = rememberLazyListState()
    val searchListState = if (searchActive) rememberLazyListState() else null
    val tileTransition = LocalSettingsTileTransition.current
    val initiallyBento = remember { bentoLayout }
    var playEntrance by remember { mutableStateOf(initiallyBento && !settingsViewModel.tileEntranceClaimed) }
    var startEntrance by remember { mutableStateOf(false) }
    LaunchedEffect(isCurrentPage) {
        if (initiallyBento && isCurrentPage && !startEntrance) {
            playEntrance = settingsViewModel.claimTileEntrance()
            startEntrance = playEntrance
        }
    }

    // 进入编辑态时回到顶部，保证磁贴区完整可见（编辑时页面不可滚动）
    LaunchedEffect(tileEditMode) {
        if (tileEditMode) settingsListState.animateScrollToItem(0)
    }

    // 返回键先收起设置搜索，而不是直接退出主界面
    BackHandler(enabled = searchActive) {
        searchActive = false
        searchQuery = ""
    }
    // 编辑布局时，返回键先退出编辑态
    BackHandler(enabled = bentoLayout && tileEditMode && !searchActive) {
        tileEditMode = false
    }

    // 编辑布局时纵向列表已锁滚动，横向 Pager 也一并停用，避免拖拽中误切页签
    LaunchedEffect(bentoLayout, tileEditMode) {
        onPagerScrollEnabledChange(!bentoLayout || !tileEditMode)
    }
    DisposableEffect(Unit) {
        onDispose { onPagerScrollEnabledChange(true) }
    }

    // 反馈新回复红点：登录态、SSE 监听与查询都在 ViewModel 里，页面恢复时刷新一次
    val userLoggedIn by settingsViewModel.userLoggedIn.collectAsStateWithLifecycle()
    val feedbackUnread by settingsViewModel.feedbackUnread.collectAsStateWithLifecycle()
    LifecycleResumeEffect(userLoggedIn) {
        settingsViewModel.refreshFeedbackUnread()
        onPauseOrDispose { }
    }

    val updateNotificationVisible = settingsRepository?.let { repository ->
        repository.updateNotificationVisible
            .collectAsStateWithLifecycle(repository.cachedUpdateNotificationVisible()).value
    } ?: false
    val updateNotificationEnabled = settingsRepository?.let { repository ->
        repository.updateNotificationEnabled
            .collectAsStateWithLifecycle(repository.cachedUpdateNotificationEnabled()).value
    } ?: false

    // 布局切换期间两侧都需要数据，直到退出动画结束再取消订阅。
    val needsBento = bentoLayout || displayedBento
    val needsClassic = !bentoLayout || !displayedBento
    val recentSettingIds = settingsRepository?.takeIf { needsBento || searchActive }?.let { repository ->
        repository.recentSettings
            .collectAsStateWithLifecycle(repository.cachedRecentSettings()).value
    } ?: emptyList()
    val persistedTileOrder = settingsRepository?.takeIf { needsBento }?.let { repository ->
        repository.settingsTileOrder
            .collectAsStateWithLifecycle(repository.cachedSettingsTileOrder()).value
    } ?: emptyList()

    // 搜索态返回按钮：与顶栏 navigationIcon 共用，收起搜索而不退出设置页
    val closeSearch: (() -> Unit)? = if (searchActive) {
        {
            searchActive = false
            searchQuery = ""
        }
    } else {
        null
    }

    val settingsTitle = stringResource(R.string.settings_title)
    AppScaffold(
        title = if (searchActive) {
            stringResource(R.string.common_search)
        } else {
            settingsTitle
        },
        onBack = closeSearch,
        titleContent = if (searchActive) null else {
            {
                SettingsLayoutTitle(settingsTitle) {
                    tileTransition?.select(null)
                    if (settingsRepository != null) {
                        settingsRepository.setSettingsBentoLayout(!bentoLayout)
                    } else {
                        localBentoLayout = !bentoLayout
                    }
                }
            }
        },
        actions = {
            if (!searchActive) {
                IconButton(onClick = onOpenAnnouncements) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.CAMPAIGN),
                        contentDescription = stringResource(R.string.developer_announcement),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                if (bentoLayout) {
                    IconButton(onClick = { tileEditMode = !tileEditMode }) {
                        Icon(
                            painter = rememberAppIconPainter(if (tileEditMode) AppIcon.CHECK else AppIcon.EDIT),
                            contentDescription = stringResource(
                                if (tileEditMode) R.string.settings_edit_done else R.string.settings_edit_layout
                            ),
                            tint = if (tileEditMode) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    IconButton(onClick = { searchActive = true }) {
                        Icon(
                            rememberAppIconPainter(AppIcon.SEARCH),
                            contentDescription = stringResource(R.string.common_search),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = "settings",
                    onNavigate = onNavigate
                )
            }
        }
    ) { chrome ->
        // ---- 登录状态（登录卡片副标题） ----
        val bilibiliLoggedIn by settingsViewModel.bilibiliLoggedIn.collectAsStateWithLifecycle()
        val bangumiLoggedIn by settingsViewModel.bangumiLoggedIn.collectAsStateWithLifecycle()
        val bilibiliTokenExpired by settingsViewModel.bilibiliTokenExpired.collectAsStateWithLifecycle()
        val bangumiTokenExpired by settingsViewModel.bangumiTokenExpired.collectAsStateWithLifecycle()
        val userTokenExpired by settingsViewModel.userTokenExpired.collectAsStateWithLifecycle()
        val anyTokenExpired = bilibiliTokenExpired || bangumiTokenExpired || userTokenExpired

        // ---- 各设置项的标题 / 副标题 ----
        val animetrackConnectedText = stringResource(R.string.settings_animetrack_connected)
        val bilibiliConnectedText = stringResource(R.string.settings_bilibili_connected)
        val bangumiConnectedText = stringResource(R.string.settings_bangumi_connected)
        val connectedSuffix = stringResource(R.string.settings_connected_suffix)
        val loginDefaultSubtitle = stringResource(R.string.settings_login_subtitle)
        val tokenExpiredHint = stringResource(R.string.token_expired_card_subtitle)
        val loginStatusParts = buildList {
            if (animetrackConnectedText.isNotEmpty() && userLoggedIn) add(animetrackConnectedText)
            if (bilibiliLoggedIn) add(bilibiliConnectedText)
            if (bangumiLoggedIn) add(bangumiConnectedText)
        }
        val loginSubtitle = when {
            // 任一数据源 token 失效：优先提示重新登录
            anyTokenExpired -> tokenExpiredHint
            loginStatusParts.isEmpty() -> loginDefaultSubtitle
            else -> "${loginStatusParts.joinToString(" · ")} $connectedSuffix"
        }

        val currentPreset = settingsRepository?.themePreset?.collectAsStateWithLifecycle(ThemePreset.MONO_BLACK)?.value
        val currentMode = settingsRepository?.themeMode?.collectAsStateWithLifecycle(ThemeMode.SYSTEM)?.value
        val modeLabel = when (currentMode) {
            ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
            ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
            else -> stringResource(R.string.settings_theme_system)
        }

        val chromeStyle = LocalChromeStyle.current
        // ---- 快捷入口：最近使用 + 状态推荐 ----
        val quickDestinations = if (needsBento || searchActive) remember(
            recentSettingIds,
            userLoggedIn,
            updateNotificationVisible,
            updateNotificationEnabled
        ) {
            buildQuickDestinations(
                recentIds = recentSettingIds,
                userLoggedIn = userLoggedIn,
                updateNotificationVisible = updateNotificationVisible,
                updateNotificationEnabled = updateNotificationEnabled
            )
        } else emptyList()
        val recentDestinations = if (searchActive) remember(recentSettingIds, updateNotificationVisible) {
            recentSettingIds
                .mapNotNull { QuickSettingDestination.fromId(it) }
                .filter { it != QuickSettingDestination.NOTIFICATIONS || updateNotificationVisible }
                .distinct()
                .take(4)
        } else emptyList()

        val recordQuickSetting: (QuickSettingDestination) -> Unit = { destination ->
            settingsViewModel.recordRecentSetting(destination.id)
        }
        val navigateQuickSetting: (QuickSettingDestination) -> Unit = { destination ->
            recordQuickSetting(destination)
            when (destination) {
                QuickSettingDestination.LOGIN -> onNavigateLogin()
                QuickSettingDestination.APPEARANCE -> onNavigateAppearance()
                QuickSettingDestination.NAVIGATION -> onNavigateCustomize()
                QuickSettingDestination.FEATURES -> onNavigateFeatures()
                QuickSettingDestination.DATA -> onNavigateDataManage()
                QuickSettingDestination.PLAYBACK -> onNavigatePlayback()
                QuickSettingDestination.FONT -> onNavigateToScreen(Routes.FONT_SETTINGS)
                QuickSettingDestination.PROXY -> onNavigateBangumiProxy()
                QuickSettingDestination.WIDGETS -> onNavigateWidgetGuide()
                QuickSettingDestination.NOTIFICATIONS -> onNavigateUpdateNotification()
                QuickSettingDestination.FEEDBACK -> onNavigateFeedback()
                QuickSettingDestination.ABOUT -> onNavigateAbout()
                QuickSettingDestination.TMDB -> {
                    SettingsHighlightBus.request(Routes.BANGUMI_PROXY, "tmdb")
                    onNavigateBangumiProxy()
                }
            }
        }

        val openQuickSetting: (QuickSettingDestination) -> Unit = { destination ->
            tileTransition?.select(null)
            navigateQuickSetting(destination)
        }

        // ---- Bento 磁贴顺序：拖动结束后持久化 ----
        val tileOrder = remember(needsBento) {
            mutableStateListOf<SettingsTileId>().apply {
                if (needsBento) addAll(normalizedTileOrder(persistedTileOrder))
            }
        }

        val themeSubtitleFormat = stringResource(R.string.settings_theme_subtitle_format)
        val appearanceTitle = stringResource(R.string.settings_appearance_interface)
        val appearanceSubtitle = currentPreset?.let { themeSubtitleFormat.format(it.displayName, modeLabel) }
            ?: stringResource(R.string.settings_appearance_default_subtitle)

        val playbackTitle = stringResource(R.string.settings_playback)
        val playbackSubtitle = stringResource(R.string.settings_playback_subtitle)
        val customizeNavTitle = stringResource(R.string.settings_customize_nav)
        val featuresTitle = stringResource(R.string.settings_features)
        val featuresSubtitle = stringResource(R.string.settings_features_subtitle)
        val proxyTitle = stringResource(R.string.settings_proxy)
        val dataManageTitle = stringResource(R.string.settings_data_manage)
        val dataManageSubtitle = stringResource(R.string.settings_data_manage_subtitle)

        val aboutTitle = stringResource(R.string.settings_about)
        val showClassic = needsClassic && !searchActive
        val tmdbApiKey = if (showClassic || showClassicTmdbDialog) {
            settingsRepository?.tmdbApiKey?.collectAsStateWithLifecycle(initialValue = null)?.value
        } else null
        val classicEntries = if (showClassic) buildList {
            add(ClassicSettingsEntry("login", stringResource(R.string.settings_login), AppIcon.IDENTITY_PLATFORM, loginSubtitle) {
                openQuickSetting(QuickSettingDestination.LOGIN)
            })
            add(ClassicSettingsEntry("appearance", stringResource(R.string.settings_appearance), AppIcon.PALETTE, appearanceSubtitle) {
                openQuickSetting(QuickSettingDestination.APPEARANCE)
            })
            add(ClassicSettingsEntry("font", stringResource(R.string.settings_font), AppIcon.FONT_DOWNLOAD,
                stringResource(R.string.settings_font_subtitle)) {
                openQuickSetting(QuickSettingDestination.FONT)
            })
            add(ClassicSettingsEntry("playback", playbackTitle, AppIcon.PLAY_CIRCLE, playbackSubtitle) {
                openQuickSetting(QuickSettingDestination.PLAYBACK)
            })
            add(ClassicSettingsEntry("navigation", customizeNavTitle, AppIcon.BOTTOM_NAVIGATION) {
                openQuickSetting(QuickSettingDestination.NAVIGATION)
            })
            add(ClassicSettingsEntry("features", featuresTitle, AppIcon.TUNE) {
                openQuickSetting(QuickSettingDestination.FEATURES)
            })
            add(ClassicSettingsEntry("widgets", stringResource(R.string.settings_widgets), AppIcon.DEVICES,
                stringResource(R.string.settings_widgets_subtitle)) {
                openQuickSetting(QuickSettingDestination.WIDGETS)
            })
            add(ClassicSettingsEntry("proxy", proxyTitle, AppIcon.CLOUD, stringResource(R.string.settings_proxy_subtitle)) {
                openQuickSetting(QuickSettingDestination.PROXY)
            })
            add(ClassicSettingsEntry("data", dataManageTitle, AppIcon.STORAGE, dataManageSubtitle) {
                openQuickSetting(QuickSettingDestination.DATA)
            })
            if (updateNotificationVisible) {
                val updateNotificationTitle = stringResource(R.string.settings_update_notification)
                val notificationHour = settingsRepository?.updateNotificationHour?.collectAsStateWithLifecycle(9)?.value ?: 9
                val notificationMinute = settingsRepository?.updateNotificationMinute?.collectAsStateWithLifecycle(0)?.value ?: 0
                val notificationSubtitle = if (updateNotificationEnabled) {
                    stringResource(R.string.settings_update_notification_summary, notificationHour, notificationMinute)
                } else {
                    stringResource(R.string.settings_update_notification_disabled)
                }
                add(ClassicSettingsEntry("notification", updateNotificationTitle, AppIcon.NOTIFICATIONS, notificationSubtitle) {
                    openQuickSetting(QuickSettingDestination.NOTIFICATIONS)
                })
            }
            val tmdbSubtitle = if (tmdbApiKey.isNullOrBlank()) stringResource(R.string.common_not_set) else "****"
            add(ClassicSettingsEntry("tmdb", stringResource(R.string.settings_tmdb_api_key), AppIcon.KEY, tmdbSubtitle) {
                showClassicTmdbDialog = true
            })
            add(ClassicSettingsEntry("feedback", stringResource(R.string.settings_feedback), AppIcon.FEEDBACK,
                stringResource(R.string.settings_feedback_subtitle), showBadge = feedbackUnread) {
                openQuickSetting(QuickSettingDestination.FEEDBACK)
            })
            add(ClassicSettingsEntry("about", aboutTitle, AppIcon.INFO) {
                openQuickSetting(QuickSettingDestination.ABOUT)
            })
        } else emptyList()

        // ---- 搜索结果：具体设置项（标题/描述/关键词模糊匹配，含拼音） ----
        val context = androidx.compose.ui.platform.LocalContext.current
        val searchResults = if (searchActive && searchQuery.isNotBlank()) {
            val showDarkStyle = isAppDarkTheme()
            val isCompact = isCompactWidth()
            val hideTopBarOnScroll = settingsRepository?.let { repository ->
                repository.hideTopBarOnScrollEnabled
                    .collectAsStateWithLifecycle(repository.cachedHideTopBarOnScroll()).value
            } ?: false
            val configuredChromeStyle = settingsRepository?.let { repository ->
                repository.chromeStyle.collectAsStateWithLifecycle(repository.cachedChromeStyle()).value
            } ?: chromeStyle
            val topBarGlassTheme = settingsRepository?.let { repository ->
                repository.topBarGlassThemeEnabled
                    .collectAsStateWithLifecycle(repository.cachedTopBarGlassThemeEnabled()).value
            } ?: false
            remember(
                context, searchQuery, showDarkStyle, isCompact, hideTopBarOnScroll,
                chromeStyle, configuredChromeStyle, topBarGlassTheme,
                updateNotificationVisible, updateNotificationEnabled
            ) {
                settingsSearchIndex.filter { item ->
                    val available = when (item.route) {
                        Routes.APPEARANCE -> when (item.key) {
                            "dark_style" -> showDarkStyle
                            "liquid_glass_backdrop_blur" -> configuredChromeStyle != ChromeStyle.STANDARD
                            else -> true
                        }
                        Routes.NAVIGATION_CUSTOMIZE -> when (item.key) {
                            "nav_style", "fab" -> isCompact
                            "statusbar" -> hideTopBarOnScroll
                            "topbar_adaptive_tint" -> topBarGlassTheme && chromeStyle == ChromeStyle.LIQUID_GLASS
                            else -> true
                        }
                        Routes.UPDATE_NOTIFICATION -> updateNotificationVisible && (item.key != "time" || updateNotificationEnabled)
                        else -> true
                    }
                    if (!available) return@filter false

                    val title = context.getString(item.titleRes)
                    val desc = item.descRes?.let { context.getString(it) } ?: ""
                    fuzzyMatch(searchQuery, title) || fuzzyMatch(searchQuery, desc) ||
                        item.keywords.any { fuzzyMatch(searchQuery, it) }
                }
            }
        } else {
            emptyList()
        }

        // 搜索结果点击：发起高亮定位请求并跳转对应子页面
        val onSearchResultClick: (SearchableSetting) -> Unit = { item ->
            tileTransition?.select(null)
            searchActive = false
            searchQuery = ""
            val destination = when {
                item.route == Routes.BANGUMI_PROXY && item.key == "tmdb" -> QuickSettingDestination.TMDB
                item.route == Routes.APPEARANCE && item.key in setOf("font", "device_font", "language") ->
                    QuickSettingDestination.FONT
                else -> quickDestinationForRoute(item.route)
            }
            destination?.let(recordQuickSetting)
            // 先登记定位请求再导航，确保目标页面进入组合时能立即消费；
            // 页面级条目（key = null）没有可定位的具体选项，不登记，避免请求滞留
            if (item.key != null) {
                SettingsHighlightBus.request(item.route, item.key)
            }
            when (item.route) {
                Routes.DEVELOPER_NOTES -> showDeveloperNotes = true
                Routes.ABOUT -> onNavigateAbout()
                Routes.PRIVACY_POLICY -> onNavigatePrivacyPolicy()
                Routes.NAVIGATION_CUSTOMIZE -> onNavigateCustomize()
                Routes.APPEARANCE -> onNavigateAppearance()
                Routes.FEATURES -> onNavigateFeatures()
                Routes.WIDGET_GUIDE -> onNavigateWidgetGuide()
                Routes.DATA_MANAGE -> onNavigateDataManage()
                Routes.UPDATE_NOTIFICATION -> onNavigateUpdateNotification()
                Routes.LOGIN -> onNavigateLogin()
                Routes.BANGUMI_PROXY -> onNavigateBangumiProxy()
                Routes.PLAYER_SETTINGS -> onNavigatePlayback()
                else -> onNavigateToScreen(item.route)
            }
        }

        val layoutContent: @Composable (Boolean) -> Unit = { showingBento ->
            LazyColumn(
                state = searchListState ?: if (showingBento) settingsListState else classicListState,
                // 大屏适配：限制内容最大宽度并居中，避免平板上表单拉伸过宽（手机宽度 <720dp 不受影响）
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                // 编辑布局时锁住页面滚动，避免拖拽卡片时整页跟着滑动
                userScrollEnabled = !showingBento || !tileEditMode,
                // 玻璃档由内容层垫出顶栏/底栏空间；原有 16/100dp 内边距叠加其上
                contentPadding = PaddingValues(
                    top = 16.dp + chrome.content.calculateTopPadding(),
                    bottom = 100.dp + chrome.content.calculateBottomPadding()
                )
            ) {
                if (searchActive) {
                    // ---- 搜索模式：独立搜索页（搜索框在内容区，不再借用顶栏） ----
                    item(key = "search_field") {
                        SettingsSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            autoFocus = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isBlank()) {
                        item(key = "search_landing") {
                            Column {
                                Text(
                                    text = stringResource(
                                        if (recentDestinations.isNotEmpty()) {
                                            R.string.settings_recent_used
                                        } else {
                                            R.string.settings_recommended
                                        }
                                    ),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                QuickDestinationChips(
                                    destinations = if (recentDestinations.isNotEmpty()) {
                                        recentDestinations
                                    } else {
                                        quickDestinations
                                    },
                                    onDestinationClick = { destination ->
                                        searchActive = false
                                        searchQuery = ""
                                        openQuickSetting(destination)
                                    }
                                )
                            }
                        }
                    } else if (searchResults.isEmpty()) {
                        item(key = "search_empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_search_no_result),
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(
                            count = searchResults.size,
                            key = { i -> searchResults[i].route + ":" + (searchResults[i].key ?: "") }
                        ) { i ->
                            val item = searchResults[i]
                            SearchSettingResultItem(
                                item = item,
                                onClick = { onSearchResultClick(item) }
                            )
                        }
                    }
                } else if (!showingBento) {
                    classicSettingsEntries(classicEntries)
                } else {
                    // ---- 浏览模式：搜索入口 + 快捷 chip + Bento 控制台 ----
                    // 编辑布局时收起非拖拽内容，聚焦磁贴本身
                    if (!tileEditMode) {
                        item(key = "settings_search_entry") {
                            SettingsSearchEntry(onClick = { searchActive = true })
                        }
                        item(key = "settings_quick_chips") {
                            QuickDestinationChips(
                                destinations = quickDestinations,
                                onDestinationClick = openQuickSetting
                            )
                        }
                        item(key = "account_sync") {
                            // 账号磁贴头像：优先 AnimeTrack 账号，其次 Bilibili / Bangumi
                            val userAvatar by settingsViewModel.userAvatar.collectAsStateWithLifecycle()
                            val bangumiAvatar by settingsViewModel.bangumiAvatar.collectAsStateWithLifecycle()
                            val bilibiliAvatar by settingsViewModel.bilibiliAvatar.collectAsStateWithLifecycle()

                            // AnimeTrack 头像可能是站内相对路径，登录态才展示，避免退出后残留
                            val resolvedUserAvatar = userAvatar?.let {
                                if (it.startsWith("http")) it else "https://www.aiexile.top$it"
                            }
                            val accountAvatar = remember(
                                resolvedUserAvatar,
                                bilibiliAvatar,
                                bangumiAvatar,
                                userLoggedIn,
                                bilibiliLoggedIn,
                                bangumiLoggedIn
                            ) {
                                listOf(
                                    resolvedUserAvatar.takeIf { userLoggedIn },
                                    bilibiliAvatar.takeIf { bilibiliLoggedIn },
                                    bangumiAvatar.takeIf { bangumiLoggedIn }
                                ).firstOrNull { !it.isNullOrBlank() }
                            }

                            val scale by rememberSettingsTileEntranceScale(playEntrance, startEntrance, 0)
                            val bounds = accountSettingsTileBounds(tileTransition)
                            AccountStatusTile(
                                title = stringResource(R.string.settings_section_account_sync),
                                subtitle = loginSubtitle,
                                avatarUrl = accountAvatar,
                                showAttention = anyTokenExpired,
                                modifier = Modifier.fillMaxWidth().then(bounds).graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                },
                                onClick = {
                                    tileTransition?.select(Routes.LOGIN)
                                    navigateQuickSetting(QuickSettingDestination.LOGIN)
                                }
                            )
                        }
                    }
                    item(key = "bento_tiles") {
                        // 只在磁贴进入组合时订阅预览数据，列表和搜索不参与。
                        val fabLocation = settingsRepository?.let { repository ->
                            repository.fabLocation
                                .collectAsStateWithLifecycle(FabLocation.NAV_BAR).value
                        } ?: FabLocation.NAV_BAR
                        val navigationStyle = settingsRepository?.let { repository ->
                            repository.navigationStyle
                                .collectAsStateWithLifecycle(NavigationStyle.CAPSULE).value
                        } ?: NavigationStyle.CAPSULE
                        val navigationLabelMode = settingsRepository?.let { repository ->
                            repository.navigationLabelMode
                                .collectAsStateWithLifecycle(repository.cachedNavigationLabelMode()).value
                        } ?: NavigationLabelMode.ICON_AND_TEXT
                        // 外观大卡预览底部导航：按用户实际开启的页签渲染真实图标
                        val showFavorites = settingsRepository?.let { repository ->
                            repository.showFavorites.collectAsStateWithLifecycle(false).value
                        } ?: false
                        val showTimeline = settingsRepository?.let { repository ->
                            repository.showTimeline.collectAsStateWithLifecycle(true).value
                        } ?: true
                        val showSchedule = settingsRepository?.let { repository ->
                            repository.showSchedule.collectAsStateWithLifecycle(true).value
                        } ?: true
                        val previewNavIconList = remember(showFavorites, showTimeline, showSchedule) {
                            previewNavIcons(showFavorites, showTimeline, showSchedule)
                        }

                        BentoReorderableGrid(
                            tiles = tileOrder,
                            editMode = tileEditMode,
                            appearanceTitle = appearanceTitle,
                            appearanceSubtitle = appearanceSubtitle,
                            chromeStyle = chromeStyle,
                            currentPreset = currentPreset,
                            navigationStyle = navigationStyle,
                            navigationLabelMode = navigationLabelMode,
                            fabLocation = fabLocation,
                            navigationTitle = customizeNavTitle,
                            navigationSubtitle = navigationStyle.displayName + " · " +
                                stringResource(chromeStyle.labelRes),
                            featuresTitle = featuresTitle,
                            featuresSubtitle = featuresSubtitle,
                            dataTitle = dataManageTitle,
                            dataSubtitle = dataManageSubtitle,
                            playbackTitle = playbackTitle,
                            playbackSubtitle = playbackSubtitle,
                            previewNavIcons = previewNavIconList,
                            playEntrance = playEntrance,
                            startEntrance = startEntrance,
                            onTileClick = { tile ->
                                tileTransition?.select(tile.route)
                                navigateQuickSetting(tile.destination)
                            },
                            onMove = { from, to ->
                                val moved = tileOrder.removeAt(from)
                                tileOrder.add(to, moved)
                            },
                            onPromote = { index ->
                                val previousBig = tileOrder[0]
                                tileOrder[0] = tileOrder[index]
                                tileOrder[index] = previousBig
                            },
                            onDragStopped = {
                                settingsViewModel.saveSettingsTileOrder(tileOrder.map { it.id })
                            }
                        )
                    }
                    if (!tileEditMode) {
                        item(key = "more_settings") {
                            MoreSettingsCard(
                                title = stringResource(R.string.common_more),
                                items = listOf(
                                    MoreSettingsEntry(
                                        title = proxyTitle,
                                        icon = AppIcon.CLOUD,
                                        onClick = { openQuickSetting(QuickSettingDestination.PROXY) }
                                    ),
                                    MoreSettingsEntry(
                                        title = stringResource(R.string.settings_help),
                                        icon = AppIcon.FEEDBACK,
                                        showBadge = feedbackUnread,
                                        onClick = { onNavigateToScreen(Routes.SETTINGS_HELP) }
                                    )
                                ),
                                footer = listOf(
                                    MoreSettingsEntry(
                                        title = stringResource(R.string.developer_notes_title),
                                        icon = AppIcon.FORUM,
                                        onClick = { showDeveloperNotes = true }
                                    ),
                                    MoreSettingsEntry(
                                        title = aboutTitle,
                                        icon = AppIcon.INFO,
                                        onClick = { openQuickSetting(QuickSettingDestination.ABOUT) }
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxSize().then(chrome.layout), contentAlignment = Alignment.TopCenter) {
            if (searchActive) {
                layoutContent(bentoLayout)
            } else {
                layoutTransition.AnimatedContent(
                    modifier = Modifier.fillMaxSize().clipToBounds(),
                    contentAlignment = Alignment.TopCenter,
                    transitionSpec = {
                        val direction = if (targetState) 1 else -1
                        (fadeIn(tween(260)) + slideInVertically(tween(320)) { direction * it / 24 }) togetherWith
                            (fadeOut(tween(240, delayMillis = 60)) +
                                slideOutVertically(tween(300)) { -direction * it / 24 })
                    },
                    content = { showingBento -> layoutContent(showingBento) }
                )
            }
        }
        if (showDeveloperNotes) {
            DeveloperNotesSheet(onDismiss = { showDeveloperNotes = false })
        }
        if (showClassicTmdbDialog) {
            TmdbApiKeyDialog(
                initialValue = tmdbApiKey.orEmpty(),
                onDismiss = { showClassicTmdbDialog = false },
                onSave = { input -> scope.launch { settingsRepository?.setTmdbApiKey(input) } }
            )
        }
    }
}

/** 浏览模式的搜索入口：点击进入顶部搜索态，避免搜索只藏在顶栏图标里。 */
@Composable
private fun SettingsSearchEntry(onClick: () -> Unit) {
    val shape = SquircleShape(14.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = rememberAppIconPainter(AppIcon.SEARCH),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.settings_search_hint),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 快捷 chip：最近使用的设置在前，空位由状态推荐补齐。 */
@Composable
private fun QuickDestinationChips(
    destinations: List<QuickSettingDestination>,
    onDestinationClick: (QuickSettingDestination) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        destinations.forEach { destination ->
            QuickChip(
                icon = destination.icon,
                label = stringResource(destination.titleRes),
                onClick = { onDestinationClick(destination) }
            )
        }
    }
}

@Composable
private fun QuickChip(
    icon: AppIcon,
    label: String,
    onClick: () -> Unit
) {
    val shape = SquircleShape(12.dp)
    Surface(
        modifier = Modifier
            .height(36.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = rememberAppIconPainter(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

/** 账号状态条：比磁贴更轻，承担「谁已连接 / 是否需要重新登录」的仪表盘信息。 */
@Composable
private fun AccountStatusTile(
    title: String,
    subtitle: String,
    avatarUrl: String?,
    showAttention: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = SquircleShape(18.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(avatarUrl)
                        .bitmapConfig(Bitmap.Config.HARDWARE)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.IDENTITY_PLATFORM),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (showAttention) {
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                )
            }
            Icon(
                painter = rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ThemePresetDots(currentPreset: ThemePreset?, maxCount: Int = 7) {
    val presets = availableThemePresets
    val visibleCount = maxCount.coerceAtLeast(2)
    // 保证当前主题一定在可见范围内：莫奈等排在末尾的预设不会被裁掉
    val visiblePresets = if (
        currentPreset != null &&
        currentPreset in presets &&
        currentPreset !in presets.take(visibleCount)
    ) {
        presets.take(visibleCount - 1) + currentPreset
    } else {
        presets.take(visibleCount)
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visiblePresets.forEach { preset ->
            val selected = preset == currentPreset
            val color = preset.seedColor ?: MaterialTheme.colorScheme.primary
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

/** 外观预览的示例场景：中性底色 + 少量主题色，避免预览卡片五颜六色。 */
@Composable
private fun NeutralGlassBackdrop() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(colors.surfaceContainerHigh, colors.surfaceContainerLow)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .height(42.dp)
                        .clip(SquircleShape(7.dp))
                        .background(colors.primary.copy(alpha = 0.18f))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.55f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.74f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.18f))
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .clip(SquircleShape(7.dp))
                        .background(colors.tertiary.copy(alpha = 0.10f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .clip(SquircleShape(7.dp))
                        .background(colors.surfaceContainerHighest)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.18f))
                    )
                }
            }
        }
    }
}

/** 通用 Bento 磁贴：标题 + 当前值副标题 + 可点整块。 */
@Composable
private fun SettingsTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = SquircleShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (clickEnabled) Modifier.bouncyClickable(scaleDown = 0.95f, onClick = onClick)
                else Modifier
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (dragHandleModifier != null) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .then(dragHandleModifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = rememberAppIconPainter(AppIcon.DRAG_HANDLE),
                            contentDescription = stringResource(R.string.settings_drag_hint),
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp)
            )
            content()
        }
    }
}

@Composable
private fun AppearanceTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true
) {
    SettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier.height(150.dp),
        dragHandleModifier = dragHandleModifier,
        clickEnabled = clickEnabled
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aa",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemeColorBar(MaterialTheme.colorScheme.primary, 1f)
                ThemeColorBar(MaterialTheme.colorScheme.tertiary, 0.66f)
                ThemeColorBar(MaterialTheme.colorScheme.secondary, 0.42f)
            }
        }
    }
}

@Composable
private fun ThemeColorBar(color: Color, fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(5.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.5f))
    )
}

/** 大卡外壳：左文右图，外观大卡与其他大卡共用同一套骨架。 */
@Composable
private fun BigSettingsTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true,
    containerBrush: Brush? = null,
    meta: (@Composable () -> Unit)? = null,
    preview: @Composable () -> Unit
) {
    val shape = SquircleShape(24.dp)
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (clickEnabled) Modifier.bouncyClickable(scaleDown = 0.97f, onClick = onClick) else Modifier)
            .then(containerBrush?.let { Modifier.background(it, shape) } ?: Modifier),
        shape = shape,
        color = if (containerBrush == null) colors.surfaceContainerLow else Color.Transparent,
        contentColor = contentColorFor(colors.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (meta != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    meta()
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Box(
                modifier = Modifier
                    .width(132.dp)
                    .fillMaxHeight()
                    .clip(SquircleShape(16.dp))
                    .background(colors.surfaceContainerHigh)
            ) {
                preview()
            }
        }
    }
}

@Composable
private fun BigAppearanceTile(
    title: String,
    subtitle: String,
    chromeStyle: ChromeStyle,
    currentPreset: ThemePreset?,
    previewNavIcons: List<AppIcon>,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    BigSettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        editMode = editMode,
        modifier = modifier,
        clickEnabled = clickEnabled,
        containerBrush = Brush.linearGradient(
            listOf(
                colors.primary.copy(alpha = 0.20f),
                colors.tertiary.copy(alpha = 0.10f),
                colors.surfaceContainerLow
            )
        ),
        meta = { ThemePresetDots(currentPreset = currentPreset) }
    ) {
        GlassEffectPreviewContent(
            style = chromeStyle,
            modifier = Modifier.fillMaxSize(),
            previewNavIcons = previewNavIcons,
            backdropContent = { NeutralGlassBackdrop() }
        )
    }
}

@Composable
private fun BigNavigationTile(
    title: String,
    subtitle: String,
    navigationStyle: NavigationStyle,
    labelMode: NavigationLabelMode,
    fabLocation: FabLocation,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true
) {
    val labelModeText = stringResource(
        when (labelMode) {
            NavigationLabelMode.ICON_ONLY -> R.string.nav_custom_label_icon_only
            NavigationLabelMode.ICON_AND_TEXT -> R.string.nav_custom_label_icon_text
            NavigationLabelMode.TEXT_ONLY -> R.string.nav_custom_label_text_only
        }
    )
    BigSettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        editMode = editMode,
        modifier = modifier,
        clickEnabled = clickEnabled,
        meta = {
            Text(
                text = "${navigationStyle.displayName} · $labelModeText",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            MiniNavBarPreview(
                style = navigationStyle,
                labelMode = labelMode,
                fabLocation = fabLocation,
                modifier = Modifier.fillMaxWidth(),
                showContent = true
            )
        }
    }
}

@Composable
private fun BigFeatureTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true
) {
    BigSettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        editMode = editMode,
        modifier = modifier,
        clickEnabled = clickEnabled,
        meta = {
            Text(
                text = stringResource(R.string.settings_big_features_meta),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCoverCard(accent = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                MiniCoverCard(accent = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCoverCard(accent = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
                MiniCoverCard(accent = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BigDataTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true
) {
    BigSettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        editMode = editMode,
        modifier = modifier,
        clickEnabled = clickEnabled,
        meta = {
            Text(
                text = stringResource(R.string.settings_big_data_meta),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            MiniDataRow(icon = AppIcon.FILE_INPUT, fraction = 0.82f)
            MiniDataRow(icon = AppIcon.FILE_DOWNLOAD, fraction = 0.64f)
            MiniDataRow(icon = AppIcon.CLOUD, fraction = 0.74f)
        }
    }
}

@Composable
private fun BigPlaybackTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    clickEnabled: Boolean = true
) {
    BigSettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        editMode = editMode,
        modifier = modifier,
        clickEnabled = clickEnabled,
        meta = {
            Text(
                text = stringResource(R.string.settings_big_playback_meta),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(SquircleShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.PLAY_ARROW),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                PlaybackBar(
                    fraction = 0.55f,
                    alpha = 0.55f,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                PlaybackBar(fraction = 0.9f, alpha = 0.28f)
                PlaybackBar(fraction = 0.55f, alpha = 0.16f)
            }
        }
    }
}

/** 功能大卡里的迷你卡片：示意首页卡片网格。 */
@Composable
private fun MiniCoverCard(
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(SquircleShape(8.dp))
            .background(accent.copy(alpha = 0.16f))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(10.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
        )
    }
}

/** 数据大卡里的迷你操作行：图标 + 进度条。 */
@Composable
private fun MiniDataRow(
    icon: AppIcon,
    fraction: Float
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = rememberAppIconPainter(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
        )
    }
}

@Composable
private fun PlaybackBar(
    fraction: Float,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth(fraction)
            .height(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
    )
}

@Composable
private fun NavigationTile(
    title: String,
    subtitle: String,
    navigationStyle: NavigationStyle,
    labelMode: NavigationLabelMode,
    fabLocation: FabLocation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true
) {
    SettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier.height(150.dp),
        dragHandleModifier = dragHandleModifier,
        clickEnabled = clickEnabled
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            MiniNavBarPreview(
                style = navigationStyle,
                labelMode = labelMode,
                fabLocation = fabLocation,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true
) {
    SettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier.height(150.dp),
        dragHandleModifier = dragHandleModifier,
        clickEnabled = clickEnabled
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(AppIcon.SEARCH, AppIcon.CALENDAR_MONTH, AppIcon.BOOKMARKS, AppIcon.TUNE)
                    .forEach { icon ->
                        GlyphBadge(icon = icon, size = 24.dp, iconSize = 14.dp)
                    }
            }
        }
    }
}

@Composable
private fun DataTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true
) {
    SettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier.height(150.dp),
        dragHandleModifier = dragHandleModifier,
        clickEnabled = clickEnabled
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlyphBadge(icon = AppIcon.FILE_INPUT, size = 30.dp, iconSize = 17.dp)
                GlyphBadge(icon = AppIcon.FILE_DOWNLOAD, size = 30.dp, iconSize = 17.dp)
                GlyphBadge(icon = AppIcon.CLOUD, size = 30.dp, iconSize = 17.dp)
            }
        }
    }
}

@Composable
private fun PlaybackTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    clickEnabled: Boolean = true
) {
    SettingsTile(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier.height(150.dp),
        dragHandleModifier = dragHandleModifier,
        clickEnabled = clickEnabled
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.PLAY_ARROW),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PlaybackBar(fraction = 1f, alpha = 0.75f)
                    PlaybackBar(fraction = 0.62f, alpha = 0.28f)
                    PlaybackBar(fraction = 0.38f, alpha = 0.16f)
                }
            }
        }
    }
}

@Composable
private fun MiniNavBarPreview(
    style: NavigationStyle,
    labelMode: NavigationLabelMode,
    fabLocation: FabLocation,
    modifier: Modifier = Modifier,
    showContent: Boolean = false
) {
    val icons = listOf(
        AppIcon.HOME_FILLED,
        AppIcon.CALENDAR_VIEW_DAY,
        AppIcon.CALENDAR_CLOCK,
        AppIcon.SETTINGS
    )
    val resolvedFab = fabLocation.resolveFor(style)
    val navShape = if (style == NavigationStyle.CAPSULE) CircleShape else SquircleShape(10.dp)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 迷你顶栏：承载 TOP_BAR 位置的加号，也让预览更像一台手机
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(SquircleShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
            )
            Spacer(modifier = Modifier.weight(1f))
            if (resolvedFab == FabLocation.TOP_BAR) {
                MiniAddButton(size = 14.dp)
            } else {
                Icon(
                    painter = rememberAppIconPainter(AppIcon.SEARCH),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(10.dp)
                )
            }
        }

        if (showContent) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(SquircleShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .then(
                            when {
                                resolvedFab == FabLocation.NAV_BAR -> Modifier.weight(1f)
                                style == NavigationStyle.CAPSULE -> Modifier.fillMaxWidth(0.88f)
                                else -> Modifier.fillMaxWidth()
                            }
                        )
                        .height(34.dp)
                        .clip(navShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = if (style == NavigationStyle.CAPSULE) 8.dp else 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    icons.forEachIndexed { index, icon ->
                        MiniNavItemPreview(
                            icon = icon,
                            labelMode = labelMode,
                            selected = index == 0
                        )
                    }
                }
                if (resolvedFab == FabLocation.NAV_BAR) {
                    Spacer(modifier = Modifier.width(6.dp))
                    MiniAddButton(size = 18.dp)
                }
            }
            if (resolvedFab == FabLocation.BOTTOM_RIGHT) {
                MiniAddButton(
                    size = 18.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniAddButton(
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = rememberAppIconPainter(AppIcon.ADD),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}

@Composable
private fun MiniNavItemPreview(
    icon: AppIcon,
    labelMode: NavigationLabelMode,
    selected: Boolean
) {
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (labelMode != NavigationLabelMode.TEXT_ONLY) {
            Icon(
                painter = rememberAppIconPainter(icon),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
        }
        if (labelMode != NavigationLabelMode.ICON_ONLY) {
            if (labelMode == NavigationLabelMode.ICON_AND_TEXT) {
                Spacer(modifier = Modifier.height(2.dp))
            }
            Box(
                modifier = Modifier
                    .width(if (labelMode == NavigationLabelMode.TEXT_ONLY) 14.dp else 9.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = if (selected) 0.9f else 0.5f))
            )
        }
    }
}

@Composable
private fun GlyphBadge(
    icon: AppIcon,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    iconSize: Dp = 17.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = rememberAppIconPainter(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize)
        )
    }
}

private enum class QuickSettingDestination(
    val id: String,
    @StringRes val titleRes: Int,
    val icon: AppIcon
) {
    LOGIN("login", R.string.settings_section_account_sync, AppIcon.IDENTITY_PLATFORM),
    APPEARANCE("appearance", R.string.settings_appearance_interface, AppIcon.PALETTE),
    NAVIGATION("navigation", R.string.settings_customize_nav, AppIcon.BOTTOM_NAVIGATION),
    FEATURES("features", R.string.settings_features, AppIcon.TUNE),
    DATA("data", R.string.settings_data_manage, AppIcon.STORAGE),
    PLAYBACK("playback", R.string.settings_playback, AppIcon.PLAY_CIRCLE),
    FONT("font", R.string.settings_font, AppIcon.FONT_DOWNLOAD),
    PROXY("proxy", R.string.settings_proxy, AppIcon.CLOUD),
    WIDGETS("widgets", R.string.settings_widgets, AppIcon.DEVICES),
    NOTIFICATIONS("notifications", R.string.settings_update_notification, AppIcon.NOTIFICATIONS),
    FEEDBACK("feedback", R.string.settings_feedback, AppIcon.FEEDBACK),
    ABOUT("about", R.string.settings_about, AppIcon.INFO),
    TMDB("tmdb", R.string.settings_tmdb_short, AppIcon.KEY);

    companion object {
        fun fromId(id: String): QuickSettingDestination? = entries.firstOrNull { it.id == id }
    }
}

private fun quickDestinationForRoute(route: String): QuickSettingDestination? = when (route) {
    Routes.LOGIN, Routes.BILIBILI_LOGIN -> QuickSettingDestination.LOGIN
    Routes.APPEARANCE -> QuickSettingDestination.APPEARANCE
    Routes.NAVIGATION_CUSTOMIZE -> QuickSettingDestination.NAVIGATION
    Routes.FEATURES -> QuickSettingDestination.FEATURES
    Routes.DATA_MANAGE, Routes.WEBDAV_SYNC -> QuickSettingDestination.DATA
    Routes.PLAYER_SETTINGS, Routes.MEDIA_LIBRARY -> QuickSettingDestination.PLAYBACK
    Routes.BANGUMI_PROXY -> QuickSettingDestination.PROXY
    Routes.WIDGET_GUIDE -> QuickSettingDestination.WIDGETS
    Routes.UPDATE_NOTIFICATION -> QuickSettingDestination.NOTIFICATIONS
    Routes.FEEDBACK -> QuickSettingDestination.FEEDBACK
    Routes.ABOUT, Routes.PRIVACY_POLICY -> QuickSettingDestination.ABOUT
    else -> null
}

private fun buildQuickDestinations(
    recentIds: List<String>,
    userLoggedIn: Boolean,
    updateNotificationVisible: Boolean,
    updateNotificationEnabled: Boolean
): List<QuickSettingDestination> {
    fun QuickSettingDestination.isAvailable(): Boolean =
        this != QuickSettingDestination.NOTIFICATIONS || updateNotificationVisible

    val recents = recentIds
        .mapNotNull { QuickSettingDestination.fromId(it) }
        .filter { it.isAvailable() }
        .distinct()

    val recommended = buildList {
        if (!userLoggedIn) add(QuickSettingDestination.LOGIN)
        if (updateNotificationVisible && !updateNotificationEnabled) {
            add(QuickSettingDestination.NOTIFICATIONS)
        }
        add(QuickSettingDestination.APPEARANCE)
        add(QuickSettingDestination.NAVIGATION)
        add(QuickSettingDestination.FEATURES)
        add(QuickSettingDestination.DATA)
        add(QuickSettingDestination.PLAYBACK)
        add(QuickSettingDestination.FONT)
    }.filter { it.isAvailable() }

    return (recents.take(3) + recommended).distinct().take(4)
}

private enum class SettingsTileId(
    val id: String,
    val destination: QuickSettingDestination,
    val route: String
) {
    APPEARANCE("appearance", QuickSettingDestination.APPEARANCE, Routes.APPEARANCE),
    NAVIGATION("navigation", QuickSettingDestination.NAVIGATION, Routes.NAVIGATION_CUSTOMIZE),
    FEATURES("features", QuickSettingDestination.FEATURES, Routes.FEATURES),
    DATA("data", QuickSettingDestination.DATA, Routes.DATA_MANAGE),
    PLAYBACK("playback", QuickSettingDestination.PLAYBACK, Routes.PLAYER_SETTINGS);

    companion object {
        val defaultOrder = listOf(APPEARANCE, NAVIGATION, FEATURES, DATA, PLAYBACK)
        fun fromId(id: String): SettingsTileId? = entries.firstOrNull { it.id == id }
    }
}

private fun normalizedTileOrder(ids: List<String>): List<SettingsTileId> {
    val parsed = ids.mapNotNull { SettingsTileId.fromId(it) }.distinct()
    // 旧版本只有 4 个磁贴，外观大卡固定在外，迁移时补到首位
    val withAppearance = if (SettingsTileId.APPEARANCE in parsed) {
        parsed
    } else {
        listOf(SettingsTileId.APPEARANCE) + parsed
    }
    return withAppearance + SettingsTileId.defaultOrder.filter { it !in withAppearance }
}

/**
 * Bento 磁贴区：首位为唯一大卡，其余为两列小卡。
 * 编辑态下长按把手拖动，把任意磁贴移到首位即可换大卡。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BentoReorderableGrid(
    tiles: List<SettingsTileId>,
    editMode: Boolean,
    appearanceTitle: String,
    appearanceSubtitle: String,
    chromeStyle: ChromeStyle,
    currentPreset: ThemePreset?,
    navigationStyle: NavigationStyle,
    navigationLabelMode: NavigationLabelMode,
    fabLocation: FabLocation,
    navigationTitle: String,
    navigationSubtitle: String,
    featuresTitle: String,
    featuresSubtitle: String,
    dataTitle: String,
    dataSubtitle: String,
    playbackTitle: String,
    playbackSubtitle: String,
    previewNavIcons: List<AppIcon>,
    playEntrance: Boolean,
    startEntrance: Boolean,
    onTileClick: (SettingsTileId) -> Unit,
    onMove: (Int, Int) -> Unit,
    onPromote: (Int) -> Unit,
    onDragStopped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val gridState = rememberLazyGridState()
    val tileTransition = LocalSettingsTileTransition.current
    var draggingTile by remember { mutableStateOf<SettingsTileId?>(null) }
    var hoveringBigSlot by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<BentoTilePreview?>(null) }
    var draggedTileBounds by remember { mutableStateOf<Rect?>(null) }
    var applyingPreview by remember { mutableStateOf(false) }
    val updateDrag by rememberUpdatedState<(SettingsTileId, Rect) -> Unit> { tile, bounds ->
        draggedTileBounds = bounds
        val layoutItems = gridState.layoutInfo.visibleItemsInfo
        val bigSlot = layoutItems.firstOrNull { it.index == 0 }?.bounds()
        hoveringBigSlot = bigSlot != null && bigSlot.contains(bounds.center)
        if (hoveringBigSlot && preview == null && bigSlot != null) {
            val index = tiles.indexOf(tile)
            val smallSlot = layoutItems.firstOrNull { it.index == index }?.bounds()
            if (index > 0 && smallSlot != null) {
                preview = BentoTilePreview(tile, tiles[0], bounds, smallSlot, bigSlot)
            }
        }
    }
    val finishDrag by rememberUpdatedState<(SettingsTileId, Rect?) -> Unit> { tile, draggedBounds ->
        val movement = preview
        val index = tiles.indexOf(tile)
        val shouldApply = index > 0 && movement?.promoted == tile &&
            draggedBounds != null && movement.bigSlot.contains(draggedBounds.center)
        draggingTile = null
        hoveringBigSlot = false
        if (shouldApply) {
            applyingPreview = true
            onPromote(index)
        } else {
            preview = null
            draggedTileBounds = null
        }
        onDragStopped()
    }
    // 大卡预览在网格上方绘制，正在拖动的小卡保留原来的布局和手势。
    val reorderableState = rememberReorderableLazyGridState(gridState) { from, to ->
        if (from.key == draggingTile?.id && from.index > 0 && to.index > 0 && from.index != to.index) {
            onMove(from.index, to.index)
        }
    }
    val bigHeight = 160.dp
    val tileContent: @Composable (SettingsTileId, Boolean, Modifier?, Boolean) -> Unit =
        { tileId, isBig, dragHandleModifier, clickEnabled ->
            when (tileId) {
                SettingsTileId.APPEARANCE -> if (isBig) {
                    BigAppearanceTile(
                        title = appearanceTitle,
                        subtitle = appearanceSubtitle,
                        chromeStyle = chromeStyle,
                        currentPreset = currentPreset,
                        previewNavIcons = previewNavIcons,
                        onClick = { onTileClick(tileId) },
                        editMode = editMode,
                        modifier = Modifier.fillMaxWidth(),
                        clickEnabled = clickEnabled
                    )
                } else {
                    AppearanceTile(
                        title = appearanceTitle,
                        subtitle = appearanceSubtitle,
                        onClick = { onTileClick(tileId) },
                        modifier = Modifier.fillMaxWidth(),
                        dragHandleModifier = dragHandleModifier,
                        clickEnabled = clickEnabled
                    )
                }
                SettingsTileId.NAVIGATION -> if (isBig) {
                    BigNavigationTile(
                        title = navigationTitle,
                        subtitle = navigationSubtitle,
                        navigationStyle = navigationStyle,
                        labelMode = navigationLabelMode,
                        fabLocation = fabLocation,
                        onClick = { onTileClick(tileId) },
                        editMode = editMode,
                        modifier = Modifier.fillMaxWidth(),
                        clickEnabled = clickEnabled
                    )
                } else {
                    NavigationTile(
                        title = navigationTitle,
                        subtitle = navigationSubtitle,
                        navigationStyle = navigationStyle,
                        labelMode = navigationLabelMode,
                        fabLocation = fabLocation,
                        onClick = { onTileClick(tileId) },
                        modifier = Modifier.fillMaxWidth(),
                        dragHandleModifier = dragHandleModifier,
                        clickEnabled = clickEnabled
                    )
                }
                SettingsTileId.FEATURES -> if (isBig) {
                    BigFeatureTile(
                        title = featuresTitle,
                        subtitle = featuresSubtitle,
                        onClick = { onTileClick(tileId) },
                        editMode = editMode,
                        modifier = Modifier.fillMaxWidth(),
                        clickEnabled = clickEnabled
                    )
                } else {
                    FeatureTile(
                        title = featuresTitle,
                        subtitle = featuresSubtitle,
                        onClick = { onTileClick(tileId) },
                        modifier = Modifier.fillMaxWidth(),
                        dragHandleModifier = dragHandleModifier,
                        clickEnabled = clickEnabled
                    )
                }
                SettingsTileId.DATA -> if (isBig) {
                    BigDataTile(
                        title = dataTitle,
                        subtitle = dataSubtitle,
                        onClick = { onTileClick(tileId) },
                        editMode = editMode,
                        modifier = Modifier.fillMaxWidth(),
                        clickEnabled = clickEnabled
                    )
                } else {
                    DataTile(
                        title = dataTitle,
                        subtitle = dataSubtitle,
                        onClick = { onTileClick(tileId) },
                        modifier = Modifier.fillMaxWidth(),
                        dragHandleModifier = dragHandleModifier,
                        clickEnabled = clickEnabled
                    )
                }
                SettingsTileId.PLAYBACK -> if (isBig) {
                    BigPlaybackTile(
                        title = playbackTitle,
                        subtitle = playbackSubtitle,
                        onClick = { onTileClick(tileId) },
                        editMode = editMode,
                        modifier = Modifier.fillMaxWidth(),
                        clickEnabled = clickEnabled
                    )
                } else {
                    PlaybackTile(
                        title = playbackTitle,
                        subtitle = playbackSubtitle,
                        onClick = { onTileClick(tileId) },
                        modifier = Modifier.fillMaxWidth(),
                        dragHandleModifier = dragHandleModifier,
                        clickEnabled = clickEnabled
                    )
                }
            }
        }
    Column(modifier = modifier.fillMaxWidth()) {
        Box {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(484.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                itemsIndexed(
                    items = tiles,
                    key = { _, tile -> tile.id },
                    span = { index, _ ->
                        if (index == 0) GridItemSpan(maxLineSpan) else GridItemSpan(1)
                    }
                ) { index, tileId ->
                    val isBig = index == 0
                    val renderSlot: @Composable (Boolean, Modifier?) -> Unit = { isDragging, dragHandleModifier ->
                        val clickEnabled = !editMode
                        val dragScale by animateFloatAsState(
                            targetValue = if (isDragging) 0.97f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "tileDragScale"
                        )
                        val entranceScale by rememberSettingsTileEntranceScale(
                            playEntrance, startEntrance, (index + 1) * 40L
                        )
                        val sharedBounds = if (!editMode && tileTransition != null) {
                            with(tileTransition.sharedScope) {
                                settingsTileBounds(tileId.route, tileTransition.visibilityScope)
                            }
                        } else Modifier
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isBig) Modifier.height(bigHeight) else Modifier)
                                .then(sharedBounds)
                                .graphicsLayer {
                                    val scale = dragScale * entranceScale
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = when {
                                        tileId == preview?.promoted || tileId == preview?.demoted -> 0f
                                        isDragging -> 0.9f
                                        else -> 1f
                                    }
                                }
                        ) {
                            tileContent(tileId, isBig, dragHandleModifier, clickEnabled)
                        }
                    }
                    if (isBig) {
                        renderSlot(false, null)
                    } else {
                        ReorderableItem(
                            state = reorderableState,
                            key = tileId.id,
                            animateItemModifier = if (applyingPreview) Modifier else Modifier.animateItem()
                        ) { isDragging ->
                            val handle = if (editMode) {
                                val detector = rememberBentoTileDragDetector(
                                    gridState = gridState,
                                    tile = tileId,
                                    onStart = { draggingTile = tileId },
                                    onMove = { updateDrag(tileId, it) },
                                    onFinish = { finishDrag(tileId, it) }
                                )
                                Modifier.draggableHandle(
                                    enabled = !applyingPreview,
                                    dragGestureDetector = detector,
                                    onDragStarted = {
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    }
                                )
                            } else {
                                null
                            }
                            renderSlot(isDragging, handle)
                        }
                    }
                }
            }
            preview?.let { movement ->
                val progress = remember(movement) { Animatable(0f) }
                LaunchedEffect(movement, hoveringBigSlot, applyingPreview) {
                    val expanded = hoveringBigSlot || applyingPreview
                    val target = if (expanded) 1f else 0f
                    if (progress.value != target) {
                        progress.animateTo(target, tween(if (expanded) 220 else 180, easing = FastOutSlowInEasing))
                    }
                    val applied = target == 1f && applyingPreview
                    val collapsed = target == 0f && !hoveringBigSlot && !applyingPreview
                    if (applied || collapsed) {
                        preview = null
                        if (applied) {
                            applyingPreview = false
                            draggedTileBounds = null
                        }
                    }
                }
                ResizingSettingsTile(
                    from = movement.bigSlot,
                    to = movement.smallSlot,
                    progress = { progress.value },
                    modifier = Modifier.matchParentSize(),
                    before = { tileContent(movement.demoted, true, null, false) },
                    after = { tileContent(movement.demoted, false, Modifier, false) }
                )
                ResizingSettingsTile(
                    from = movement.initialDragBounds,
                    to = movement.bigSlot,
                    liveFrom = { draggedTileBounds ?: movement.initialDragBounds },
                    progress = { progress.value },
                    modifier = Modifier.matchParentSize(),
                    before = { tileContent(movement.promoted, false, Modifier, false) },
                    after = { tileContent(movement.promoted, true, null, false) }
                )
            }
        }
        if (editMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = rememberAppIconPainter(AppIcon.DRAG_HANDLE),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.settings_drag_hint),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun rememberBentoTileDragDetector(
    gridState: LazyGridState,
    tile: SettingsTileId,
    onStart: () -> Unit,
    onMove: (Rect) -> Unit,
    onFinish: (Rect?) -> Unit
): DragGestureDetector {
    val start by rememberUpdatedState(onStart)
    val move by rememberUpdatedState(onMove)
    val finish by rememberUpdatedState(onFinish)
    return remember(gridState, tile) {
        object : DragGestureDetector {
            override suspend fun PointerInputScope.detect(
                onDragStart: (Offset) -> Unit,
                onDragEnd: () -> Unit,
                onDragCancel: () -> Unit,
                onDrag: (PointerInputChange, Offset) -> Unit
            ) {
                var draggedBounds: Rect? = null
                with(DragGestureDetector.LongPress) {
                    detect(
                        onDragStart = { position ->
                            draggedBounds = gridState.layoutInfo.visibleItemsInfo
                                .firstOrNull { it.key == tile.id }?.bounds()
                            start()
                            onDragStart(position)
                        },
                        onDragEnd = {
                            onDragEnd()
                            finish(draggedBounds)
                        },
                        onDragCancel = {
                            onDragCancel()
                            finish(null)
                        },
                        onDrag = { change, delta ->
                            draggedBounds = draggedBounds?.translate(delta)
                            draggedBounds?.let(move)
                            onDrag(change, delta)
                        }
                    )
                }
            }
        }
    }
}

private data class BentoTilePreview(
    val promoted: SettingsTileId,
    val demoted: SettingsTileId,
    val initialDragBounds: Rect,
    val smallSlot: Rect,
    val bigSlot: Rect
)

private fun LazyGridItemInfo.bounds() = Rect(
    left = offset.x.toFloat(),
    top = offset.y.toFloat(),
    right = (offset.x + size.width).toFloat(),
    bottom = (offset.y + size.height).toFloat()
)

@Composable
private fun ResizingSettingsTile(
    from: Rect,
    to: Rect,
    progress: () -> Float,
    modifier: Modifier,
    liveFrom: () -> Rect = { from },
    before: @Composable () -> Unit,
    after: @Composable () -> Unit
) {
    // 两种卡面以各自原始尺寸测量，避免宽度变化时文字逐帧重新排版。
    Layout(
        modifier = modifier.clearAndSetSemantics {},
        content = {
            Box { before() }
            Box { after() }
        }
    ) { measurables, constraints ->
        val source = measurables[0].measure(Constraints.fixed(from.width.roundToInt(), from.height.roundToInt()))
        val target = measurables[1].measure(Constraints.fixed(to.width.roundToInt(), to.height.roundToInt()))
        // 只在摆放时读取动画进度，网格和卡面不会随动画重新测量。
        layout(constraints.maxWidth, constraints.maxHeight) {
            val fraction = progress()
            val bounds = lerp(liveFrom(), to, fraction)
            val x = bounds.left.roundToInt()
            val y = bounds.top.roundToInt()
            source.placeWithLayer(x, y) {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = bounds.width / source.width
                scaleY = bounds.height / source.height
                alpha = 1f - fraction
            }
            target.placeWithLayer(x, y) {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = bounds.width / target.width
                scaleY = bounds.height / target.height
                alpha = fraction
            }
        }
    }
}

private data class MoreSettingsEntry(
    val title: String,
    val icon: AppIcon,
    val showBadge: Boolean = false,
    val onClick: () -> Unit
)

/** 低频设置的紧凑收口：一张卡内两列排布，不再是一行行同构卡片。 */
@Composable
private fun MoreSettingsCard(
    title: String,
    items: List<MoreSettingsEntry>,
    footer: List<MoreSettingsEntry>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SquircleShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            (items.chunked(2) + listOf(footer)).forEachIndexed { rowIndex, rowItems ->
                if (rowIndex > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { entry ->
                        MoreSettingsItem(
                            entry = entry,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreSettingsItem(
    entry: MoreSettingsEntry,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(SquircleShape(12.dp))
            .clickable(onClick = entry.onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = rememberAppIconPainter(entry.icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = entry.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (entry.showBadge) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
            )
        }
    }
}

/**
 * 搜索结果项：与设置页磁贴同一视觉语言的图标行，
 * 点击后跳转到所属页面并高亮定位到该选项。
 */
@Composable
private fun SearchSettingResultItem(
    item: SearchableSetting,
    onClick: () -> Unit
) {
    val icon = if (item.key == "tmdb") {
        QuickSettingDestination.TMDB.icon
    } else {
        quickDestinationForRoute(item.route)?.icon ?: AppIcon.SETTINGS
    }
    // 跳转提示：直接标出结果将跳转到哪个设置页
    val destinationTitleRes = when {
        item.route == Routes.SETTINGS_HELP -> R.string.settings_help
        item.route == Routes.DEVELOPER_NOTES -> null
        item.route == Routes.PRIVACY_POLICY -> R.string.settings_privacy_policy
        else -> quickDestinationForRoute(item.route)?.titleRes
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = SquircleShape(16.dp),
                spotColor = MaterialTheme.colorScheme.outlineVariant
            )
            .clip(SquircleShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = rememberAppIconPainter(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(item.titleRes),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            item.descRes?.let { descRes ->
                Text(
                    text = stringResource(descRes),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
        destinationTitleRes?.let { titleRes ->
            Text(
                text = stringResource(titleRes),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .widthIn(max = 96.dp)
            )
        }
        Icon(
            painter = rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )
    }
}
