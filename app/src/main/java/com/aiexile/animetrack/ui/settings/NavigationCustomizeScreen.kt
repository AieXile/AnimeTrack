package com.aiexile.animetrack.ui.settings

import androidx.activity.compose.BackHandler

import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import com.aiexile.animetrack.ui.components.SquircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.aiexile.animetrack.ui.components.AppSwitch
import com.aiexile.animetrack.ui.components.AppTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.lazy.rememberLazyListState
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.components.isCompactWidth
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.NavigationLabelMode
import com.aiexile.animetrack.data.GreetingEffectStyle
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.StatusBarMode
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.ui.theme.LocalChromeStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationCustomizeScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val showFavorites by settingsRepository.showFavorites.collectAsStateWithLifecycle(false)
    val showTimeline by settingsRepository.showTimeline.collectAsStateWithLifecycle(true)
    val showSchedule by settingsRepository.showSchedule.collectAsStateWithLifecycle(true)
    val navigationStyle by settingsRepository.navigationStyle.collectAsStateWithLifecycle(NavigationStyle.BOTTOM)
    val fabLocation by settingsRepository.fabLocation.collectAsStateWithLifecycle(FabLocation.NAV_BAR)
    val navigationLabelMode by settingsRepository.navigationLabelMode.collectAsStateWithLifecycle(NavigationLabelMode.ICON_AND_TEXT)
    // 初始值取同步缓存（已持久化的值），避免首帧渲染默认关闭态、随后跳变为已开启的闪变
    val hideTopBarOnScroll by settingsRepository.hideTopBarOnScrollEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedHideTopBarOnScroll())
    val topBarRounded by settingsRepository.topBarRounded
        .collectAsStateWithLifecycle(settingsRepository.cachedTopBarRounded())
    val topBarGlassTheme by settingsRepository.topBarGlassThemeEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedTopBarGlassThemeEnabled())
    val topBarAdaptiveTint by settingsRepository.topBarAdaptiveTintEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedTopBarAdaptiveTintEnabled())
    val statusBarMode by settingsRepository.statusBarMode
        .collectAsStateWithLifecycle(settingsRepository.cachedStatusBarMode())

    // 大屏（Medium/Expanded）使用侧边导航栏且无 FAB：导航样式与 FAB 位置设置无效，隐藏对应分组
    val showCompactOnlySettings = isCompactWidth()
    val chromeStyle = LocalChromeStyle.current

    // 搜索定位：高亮目标项并滚动到所在分组
    val highlightKey = rememberSettingsHighlight(Routes.NAVIGATION_CUSTOMIZE)
    val listState = rememberLazyListState()
    // 分组顺序：导航栏 → 导航入口 → 顶部栏（含状态栏与首页欢迎语）。
    // 三个分组都收成可展开卡片，避免页面一眼堆满开关。
    val highlightAnchors = mapOf(
        "nav_style" to 1, "label_mode" to 1,
        "content" to 2, "fab" to 2,
        "topbar" to 3, "hide_topbar" to 3, "topbar_rounded" to 3,
        "topbar_glass" to 3, "topbar_adaptive_tint" to 3, "statusbar" to 3,
        "greeting" to 3, "typing_effect" to 3
    )
    // 玻璃档滚动定位需补偿顶栏高度，避免目标项被顶栏遮挡
    // 欢迎语聚焦时整组滚动到顶栏下缘，为下方超限提示留出键盘上方冗余
    val greetingGroupIndex = highlightAnchors["greeting"] ?: 0
    val navGroupKeys = setOf("nav_style", "label_mode")
    val entriesGroupKeys = setOf("content", "fab")
    val topBarGroupKeys = setOf(
        "topbar", "hide_topbar", "topbar_rounded", "topbar_glass",
        "topbar_adaptive_tint", "statusbar", "greeting", "typing_effect"
    )
    val expandNavStyleGroup = highlightKey in navGroupKeys
    val expandEntriesGroup = highlightKey in entriesGroupKeys
    val expandTopBarGroup = highlightKey in topBarGroupKeys

    AppScaffold(
        title = stringResource(R.string.nav_custom_title),
        onBack = onBack,
        // 键盘弹出时把 IME 边衬并入内容区域：标准模式收缩列表视口、
        // 玻璃模式抬高 contentPadding 驻留区，输入框区域随键盘抬升
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.ime)
    ) { chrome ->
        LaunchedEffect(highlightKey) {
            highlightAnchors[highlightKey]?.let {
                listState.animateScrollToItem(it, chrome.scrollCompensation)
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(chrome.layout)
                .padding(horizontal = 16.dp),
            contentPadding = chrome.content,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "spacer_top") { Spacer(modifier = Modifier.height(4.dp)) }

            item(key = "nav_group") {
                ExpandableSettingsGroup(
                    title = stringResource(R.string.nav_custom_nav_group),
                    expanded = expandNavStyleGroup || highlightKey == null
                ) {
                    if (showCompactOnlySettings) {
                        Row(
                            modifier = rememberHighlightModifier("nav_style", highlightKey),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NavigationStyleCard(
                                modifier = Modifier.weight(1f),
                                style = NavigationStyle.BOTTOM,
                                isSelected = navigationStyle == NavigationStyle.BOTTOM,
                                onClick = { scope.launch { settingsRepository.setNavigationStyle(NavigationStyle.BOTTOM) } }
                            )
                            NavigationStyleCard(
                                modifier = Modifier.weight(1f),
                                style = NavigationStyle.CAPSULE,
                                isSelected = navigationStyle == NavigationStyle.CAPSULE,
                                onClick = { scope.launch { settingsRepository.setNavigationStyle(NavigationStyle.CAPSULE) } }
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    GroupSubheading(text = stringResource(R.string.nav_custom_label_mode_title))
                    Spacer(modifier = Modifier.height(8.dp))
                    NavigationLabelModeSelector(
                        selected = navigationLabelMode,
                        onSelect = { mode ->
                            scope.launch { settingsRepository.setNavigationLabelMode(mode) }
                        },
                        modifier = rememberHighlightModifier("label_mode", highlightKey)
                    )
                }
            }

            item(key = "entries_group") {
                ExpandableSettingsGroup(
                    title = stringResource(R.string.nav_custom_entries_title),
                    subtitle = stringResource(R.string.nav_custom_entries_subtitle),
                    expanded = expandEntriesGroup
                ) {
                    GroupSubheading(text = stringResource(R.string.nav_custom_content_title))
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(modifier = rememberHighlightModifier("content", highlightKey)) {
                        SwitchItem(
                            title = stringResource(R.string.nav_custom_show_favorites),
                            description = stringResource(R.string.nav_custom_show_favorites_desc),
                            checked = showFavorites,
                            onCheckedChange = { scope.launch { settingsRepository.setShowFavorites(it) } }
                        )
                        SwitchItem(
                            title = stringResource(R.string.nav_custom_show_timeline),
                            description = stringResource(R.string.nav_custom_show_timeline_desc),
                            checked = showTimeline,
                            onCheckedChange = { scope.launch { settingsRepository.setShowTimeline(it) } }
                        )
                        SwitchItem(
                            title = stringResource(R.string.nav_custom_show_schedule),
                            description = stringResource(R.string.nav_custom_show_schedule_desc),
                            checked = showSchedule,
                            onCheckedChange = { scope.launch { settingsRepository.setShowSchedule(it) } }
                        )
                    }
                    if (showCompactOnlySettings) {
                        GroupDivider()
                        GroupSubheading(text = stringResource(R.string.nav_custom_fab_title))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = rememberHighlightModifier("fab", highlightKey),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FabLocationCard(
                                modifier = Modifier.weight(1f),
                                location = FabLocation.BOTTOM_RIGHT,
                                isSelected = fabLocation == FabLocation.BOTTOM_RIGHT,
                                onClick = { scope.launch { settingsRepository.setFabLocation(FabLocation.BOTTOM_RIGHT) } }
                            )
                            FabLocationCard(
                                modifier = Modifier.weight(1f),
                                location = FabLocation.TOP_BAR,
                                isSelected = fabLocation == FabLocation.TOP_BAR,
                                onClick = { scope.launch { settingsRepository.setFabLocation(FabLocation.TOP_BAR) } }
                            )
                            FabLocationCard(
                                modifier = Modifier.weight(1f),
                                location = FabLocation.NAV_BAR,
                                isSelected = fabLocation == FabLocation.NAV_BAR,
                                onClick = { scope.launch { settingsRepository.setFabLocation(FabLocation.NAV_BAR) } }
                            )
                        }
                        if (fabLocation.resolveFor(navigationStyle) != fabLocation) {
                            Text(
                                text = stringResource(R.string.nav_custom_fab_nav_bar_fallback),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            item(key = "topbar_group") {
                ExpandableSettingsGroup(
                    title = stringResource(R.string.nav_custom_topbar_title),
                    subtitle = stringResource(R.string.nav_custom_topbar_subtitle),
                    expanded = expandTopBarGroup,
                    modifier = rememberHighlightModifier("topbar", highlightKey)
                ) {
                    SwitchItem(
                        title = stringResource(R.string.nav_custom_hide_topbar_on_scroll),
                        description = stringResource(R.string.nav_custom_hide_topbar_on_scroll_desc),
                        checked = hideTopBarOnScroll,
                        onCheckedChange = { scope.launch { settingsRepository.setHideTopBarOnScrollEnabled(it) } },
                        itemKey = "hide_topbar",
                        highlightKey = highlightKey
                    )
                    SwitchItem(
                        title = stringResource(R.string.nav_custom_topbar_rounded),
                        description = stringResource(R.string.nav_custom_topbar_rounded_desc),
                        checked = topBarRounded,
                        onCheckedChange = { scope.launch { settingsRepository.setTopBarRounded(it) } },
                        itemKey = "topbar_rounded",
                        highlightKey = highlightKey
                    )
                    SwitchItem(
                        title = stringResource(R.string.nav_custom_topbar_glass),
                        description = stringResource(R.string.nav_custom_topbar_glass_desc),
                        checked = topBarGlassTheme,
                        onCheckedChange = { scope.launch { settingsRepository.setTopBarGlassThemeEnabled(it) } },
                        itemKey = "topbar_glass",
                        highlightKey = highlightKey
                    )
                    // 顶栏自适应亮度：仅「顶栏跟随玻璃材质」+ 液态玻璃档下出现
                    androidx.compose.animation.AnimatedVisibility(
                        visible = topBarGlassTheme && chromeStyle == ChromeStyle.LIQUID_GLASS,
                        enter = androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                            )
                        ) + androidx.compose.animation.fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(300)
                        ),
                        exit = androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.tween(200)
                        ) + androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(200)
                        )
                    ) {
                        SwitchItem(
                            title = stringResource(R.string.nav_custom_topbar_adaptive_tint),
                            description = stringResource(R.string.nav_custom_topbar_adaptive_tint_desc),
                            checked = topBarAdaptiveTint,
                            onCheckedChange = {
                                scope.launch { settingsRepository.setTopBarAdaptiveTintEnabled(it) }
                            },
                            itemKey = "topbar_adaptive_tint",
                            highlightKey = highlightKey
                        )
                    }
                    // 状态栏显示方式：仅「下滑隐藏顶栏」开启时可选，整段动画展开避免高度跳变
                    androidx.compose.animation.AnimatedVisibility(
                        visible = hideTopBarOnScroll,
                        enter = androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                            )
                        ) + androidx.compose.animation.fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(300)
                        ),
                        exit = androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.tween(200)
                        ) + androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(200)
                        )
                    ) {
                        Column(modifier = rememberHighlightModifier("statusbar", highlightKey)) {
                            GroupDivider()
                            GroupSubheading(text = stringResource(R.string.nav_custom_statusbar_mode))
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                StatusBarMode.entries.forEachIndexed { index, mode ->
                                    SegmentedButton(
                                        selected = statusBarMode == mode,
                                        onClick = { scope.launch { settingsRepository.setStatusBarMode(mode) } },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = StatusBarMode.entries.size
                                        ),
                                        icon = {},
                                        label = {
                                            Text(
                                                text = stringResource(mode.labelRes),
                                                maxLines = 1,
                                                fontSize = 13.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    GroupDivider()
                    Column(modifier = rememberHighlightModifier("greeting", highlightKey)) {
                        GroupSubheading(text = stringResource(R.string.nav_custom_greeting_title))
                        Text(
                            text = stringResource(R.string.nav_custom_greeting_subtitle),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val greetingEffectStyle by settingsRepository.greetingEffectStyle
                                .collectAsStateWithLifecycle(settingsRepository.cachedGreetingEffectStyle())
                            SingleChoiceSegmentedButtonRow(
                                modifier = rememberHighlightModifier("typing_effect", highlightKey)
                                    .fillMaxWidth()
                            ) {
                                GreetingEffectStyle.entries.forEachIndexed { index, style ->
                                    SegmentedButton(
                                        selected = greetingEffectStyle == style,
                                        onClick = { scope.launch { settingsRepository.setGreetingEffectStyle(style) } },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = GreetingEffectStyle.entries.size
                                        ),
                                        icon = {},
                                        label = {
                                            Text(
                                                text = stringResource(style.labelRes),
                                                maxLines = 1,
                                                fontSize = 13.sp
                                            )
                                        }
                                    )
                                }
                            }
                            CustomGreetingField(
                                customGreeting = settingsRepository.customGreeting.collectAsStateWithLifecycle("").value,
                                onGreetingChange = { scope.launch { settingsRepository.setCustomGreeting(it) } },
                                onFocus = {
                                    scope.launch {
                                        // 略延迟避开键盘弹出动画与输入框自带 bringIntoView 的滚动竞争
                                        delay(250)
                                        listState.animateScrollToItem(greetingGroupIndex, chrome.scrollCompensation)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item(key = "spacer_bottom") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

/** 分组内小标题：把同一大类里的设置再切成更易懂的小块。 */
@Composable
private fun GroupSubheading(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        modifier = Modifier.padding(vertical = 14.dp)
    )
}

/** 导航样式卡片：标签在上、预览居中、描述在下，选中态仅以外框标识（并排布局用竖版卡片） */
@Composable
private fun NavigationStyleCard(
    style: NavigationStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = style.displayName,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(SquircleShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = SquircleShape(16.dp)
                )
                .clickable(onClick = onClick)
        ) {
            // 页面内容示意线条
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(5.dp)
                        .clip(SquircleShape(2.5.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(5.dp)
                        .clip(SquircleShape(2.5.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
                )
            }
            if (style == NavigationStyle.BOTTOM) {
                // 贴底导航条：贴满卡片底边
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            } else {
                // 悬浮胶囊：左右与底部留边，全圆角浮于内容之上
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(SquircleShape(100.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            shape = SquircleShape(100.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when (style) {
                NavigationStyle.BOTTOM -> stringResource(R.string.nav_custom_style_bottom_desc)
                NavigationStyle.CAPSULE -> stringResource(R.string.nav_custom_style_capsule_desc)
            },
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/** 添加按钮位置卡片：标签在上、预览居中、描述在下，选中态仅以外框标识（并排布局用竖版卡片） */
@Composable
private fun FabLocationCard(
    location: FabLocation,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = location.displayName,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(SquircleShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = SquircleShape(16.dp)
                )
                .clickable(onClick = onClick)
        ) {
            // 页面内容示意线条（顶栏模式时避开顶部条）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (location == FabLocation.TOP_BAR) 22.dp else 8.dp,
                        bottom = 8.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(5.dp)
                        .clip(SquircleShape(2.5.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(5.dp)
                        .clip(SquircleShape(2.5.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
                )
            }
            if (location == FabLocation.BOTTOM_RIGHT) {
                // 底部导航条 + 右下角悬浮按钮
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 8.dp, bottom = 14.dp)
                        .size(22.dp)
                        .clip(SquircleShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.ADD),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else if (location == FabLocation.NAV_BAR) {
                // 悬浮胶囊（收窄居左）+ 右侧圆形加号，成组底部居中
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(SquircleShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        // 胶囊 Tab 示意点
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(SquircleShape(2.dp))
                                        .background(
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(SquircleShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = rememberAppIconPainter(AppIcon.ADD),
                            contentDescription = null,
                            modifier = Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            } else {
                // 顶部标题栏（左侧标题块）+ 顶栏右侧添加按钮
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                            .width(24.dp)
                            .height(4.dp)
                            .clip(SquircleShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                    )
                }
                Icon(
                    painter = rememberAppIconPainter(AppIcon.ADD),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 5.dp, top = 1.5.dp)
                        .size(11.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when (location) {
                FabLocation.BOTTOM_RIGHT -> stringResource(R.string.nav_custom_fab_bottom_right_desc)
                FabLocation.TOP_BAR -> stringResource(R.string.nav_custom_fab_top_bar_desc)
                FabLocation.NAV_BAR -> stringResource(R.string.nav_custom_fab_nav_bar_desc)
            },
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/**
 * 导航栏入口显示方式（图标与文字）选择器。
 * 手机端内嵌在「导航栏样式」分组，大屏单独成组（侧边导航栏同样生效），两处共用。
 */
@Composable
private fun NavigationLabelModeSelector(
    selected: NavigationLabelMode,
    onSelect: (NavigationLabelMode) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        NavigationLabelMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = NavigationLabelMode.entries.size
                ),
                icon = {},
                label = {
                    Text(
                        text = stringResource(mode.labelRes),
                        maxLines = 1,
                        fontSize = 13.sp
                    )
                }
            )
        }
    }
}

@Composable
private fun SwitchItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    itemKey: String? = null,
    highlightKey: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(rememberHighlightModifier(itemKey, highlightKey))
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private const val GREETING_MAX_WEIGHT = 24

private fun calculateGreetingWeight(text: String): Int {
    var weight = 0
    for (char in text) {
        weight += if (char.code > 0x2E7F) 2 else 1
    }
    return weight
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomGreetingField(
    customGreeting: String,
    onGreetingChange: (String) -> Unit,
    onFocus: () -> Unit
) {
    var textFieldValue by remember(customGreeting) { mutableStateOf(customGreeting) }
    val currentWeight = calculateGreetingWeight(textFieldValue)
    val isOverLimit = currentWeight > GREETING_MAX_WEIGHT
    var isFocused by remember { mutableStateOf(false) }

    // 聚焦时上滚整组；聚焦期间超限提示出现/消失改变组高度时再次上滚，确保提示不被键盘遮挡
    LaunchedEffect(isFocused, isOverLimit) {
        if (isFocused) onFocus()
    }

    Column {
        AppTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                textFieldValue = newValue
                onGreetingChange(newValue)
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            placeholder = {
                Text(
                    text = stringResource(R.string.nav_custom_greeting_placeholder),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = SquircleShape(12.dp),
            isError = isOverLimit
        )
        if (isOverLimit) {
            Text(
                text = stringResource(R.string.nav_custom_greeting_too_long),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
