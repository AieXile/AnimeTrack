package com.aiexile.animetrack.ui.settings

import com.aiexile.animetrack.ui.components.settings.SettingsOption
import androidx.activity.compose.BackHandler

import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import com.aiexile.animetrack.ui.components.SquircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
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
    val greetingEffectStyle by settingsRepository.greetingEffectStyle
        .collectAsStateWithLifecycle(settingsRepository.cachedGreetingEffectStyle())
    val customGreeting by settingsRepository.customGreeting.collectAsStateWithLifecycle("")
    val showSearchButton by settingsRepository.showSearchButton.collectAsStateWithLifecycle(true)

    val highlightKey = rememberSettingsHighlight(Routes.NAVIGATION_CUSTOMIZE)
    val highlightedSection = when (highlightKey) {
        "nav_style", "label_mode" -> "style"
        "content", "fab" -> "entries"
        "topbar", "hide_topbar", "topbar_rounded", "topbar_glass", "topbar_adaptive_tint", "statusbar" -> "top"
        "greeting", "typing_effect" -> "welcome"
        else -> null
    }

    AppScaffold(
        title = stringResource(R.string.nav_custom_title),
        onBack = onBack,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.ime)
    ) { chrome ->
        SettingsDeck(
            chrome,
            listOf(
                SettingsSection("style", R.string.settings_deck_nav, AppIcon.BOTTOM_NAVIGATION),
                SettingsSection("entries", R.string.settings_deck_entries, AppIcon.TUNE),
                SettingsSection("top", R.string.settings_deck_top, AppIcon.VERTICAL_ALIGN_TOP),
                SettingsSection("welcome", R.string.settings_deck_greeting, AppIcon.STAR_SHINE)
            ),
            highlightedSection,
            highlightKey
        ) { section, listState ->
            item(key = "preview") {
                when (section) {
                    "style", "entries" -> NavigationBarSettingsPreview(
                        compact = showCompactOnlySettings,
                        style = navigationStyle,
                        labels = navigationLabelMode,
                        fab = fabLocation,
                        showFavorites = showFavorites,
                        showTimeline = showTimeline,
                        showSchedule = showSchedule,
                        chromeStyle = chromeStyle,
                        greeting = customGreeting,
                        showSearch = showSearchButton
                    )
                    "top" -> TopBarSettingsPreview(
                        hideOnScroll = hideTopBarOnScroll,
                        rounded = topBarRounded,
                        followGlass = topBarGlassTheme,
                        adaptiveTint = topBarAdaptiveTint,
                        statusBar = statusBarMode,
                        style = chromeStyle,
                        greeting = customGreeting,
                        showSearch = showSearchButton
                    )
                    "welcome" -> GreetingSettingsPreview(customGreeting, greetingEffectStyle)
                }
            }
            when (section) {
                "style" -> item {
                    SettingsGroup(title = stringResource(R.string.nav_custom_nav_group)) {
                        if (showCompactOnlySettings) {
                            SettingsCompactChoices(
                                options = listOf(
                                    SettingsOption(NavigationStyle.BOTTOM, stringResource(R.string.settings_preview_nav_bottom),
                                        stringResource(R.string.nav_custom_style_bottom_desc)),
                                    SettingsOption(NavigationStyle.CAPSULE, stringResource(R.string.settings_preview_nav_capsule),
                                        stringResource(R.string.nav_custom_style_capsule_desc))
                                ),
                                selected = navigationStyle,
                                onSelect = { scope.launch { settingsRepository.setNavigationStyle(it) } },
                                modifier = rememberHighlightModifier("nav_style", highlightKey)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        GroupSubheading(text = stringResource(R.string.nav_custom_label_mode_title))
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCompactChoices(
                            options = NavigationLabelMode.entries.map { SettingsOption(it, stringResource(it.labelRes)) },
                            selected = navigationLabelMode,
                            onSelect = { mode ->
                                scope.launch { settingsRepository.setNavigationLabelMode(mode) }
                            },
                            modifier = rememberHighlightModifier("label_mode", highlightKey)
                        )
                    }
                }
                "entries" -> item {
                    SettingsGroup(title = stringResource(R.string.nav_custom_entries_title)) {
                        GroupSubheading(text = stringResource(R.string.nav_custom_content_title))
                        Spacer(modifier = Modifier.height(4.dp))
                        Column(modifier = rememberHighlightModifier("content", highlightKey)) {
                            SettingsTileGrid(3) { tile ->
                                SettingsCheckTile(
                                    title = stringResource(R.string.nav_custom_show_favorites),
                                    icon = AppIcon.FAVORITE,
                                    modifier = tile,
                                    description = stringResource(R.string.nav_custom_show_favorites_desc),
                                    checked = showFavorites,
                                    onChange = { scope.launch { settingsRepository.setShowFavorites(it) } }
                                )
                                SettingsCheckTile(
                                    title = stringResource(R.string.nav_custom_show_timeline),
                                    icon = AppIcon.HISTORY,
                                    modifier = tile,
                                    description = stringResource(R.string.nav_custom_show_timeline_desc),
                                    checked = showTimeline,
                                    onChange = { scope.launch { settingsRepository.setShowTimeline(it) } }
                                )
                                SettingsCheckTile(
                                    title = stringResource(R.string.nav_custom_show_schedule),
                                    icon = AppIcon.CALENDAR_MONTH,
                                    modifier = tile,
                                    description = stringResource(R.string.nav_custom_show_schedule_desc),
                                    checked = showSchedule,
                                    onChange = { scope.launch { settingsRepository.setShowSchedule(it) } }
                                )
                            }
                        }
                        if (showCompactOnlySettings) {
                            GroupDivider()
                            GroupSubheading(text = stringResource(R.string.nav_custom_fab_title))
                            Spacer(modifier = Modifier.height(8.dp))
                            SettingsCompactChoices(
                                options = listOf(
                                    SettingsOption(FabLocation.BOTTOM_RIGHT, stringResource(R.string.settings_preview_fab_corner),
                                        stringResource(R.string.nav_custom_fab_bottom_right_desc)),
                                    SettingsOption(FabLocation.TOP_BAR, stringResource(R.string.settings_deck_top),
                                        stringResource(R.string.nav_custom_fab_top_bar_desc)),
                                    SettingsOption(FabLocation.NAV_BAR, stringResource(R.string.settings_deck_nav),
                                        stringResource(R.string.nav_custom_fab_nav_bar_desc))
                                ),
                                selected = fabLocation,
                                onSelect = { scope.launch { settingsRepository.setFabLocation(it) } },
                                modifier = rememberHighlightModifier("fab", highlightKey)
                            )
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
                "top" -> item {
                    SettingsGroup(title = stringResource(R.string.nav_custom_topbar_title), modifier = rememberHighlightModifier("topbar", highlightKey)) {
                        SettingsTileGrid(3) { tile ->
                            SettingsCheckTile(
                                icon = AppIcon.VERTICAL_ALIGN_TOP,
                                title = stringResource(R.string.nav_custom_hide_topbar_on_scroll),
                                description = stringResource(R.string.nav_custom_hide_topbar_on_scroll_desc),
                                checked = hideTopBarOnScroll,
                                onChange = { scope.launch { settingsRepository.setHideTopBarOnScrollEnabled(it) } },
                                modifier = tile.then(rememberHighlightModifier("hide_topbar", highlightKey))
                            )
                            SettingsCheckTile(
                                icon = AppIcon.FULLSCREEN,
                                title = stringResource(R.string.nav_custom_topbar_rounded),
                                description = stringResource(R.string.nav_custom_topbar_rounded_desc),
                                checked = topBarRounded,
                                onChange = { scope.launch { settingsRepository.setTopBarRounded(it) } },
                                modifier = tile.then(rememberHighlightModifier("topbar_rounded", highlightKey))
                            )
                            SettingsCheckTile(
                                icon = AppIcon.BOTTOM_NAVIGATION,
                                title = stringResource(R.string.nav_custom_topbar_glass),
                                description = stringResource(R.string.nav_custom_topbar_glass_desc),
                                checked = topBarGlassTheme,
                                onChange = { scope.launch { settingsRepository.setTopBarGlassThemeEnabled(it) } },
                                modifier = tile.then(rememberHighlightModifier("topbar_glass", highlightKey))
                            )
                        }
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
                            SettingsSwitchRow(
                                icon = AppIcon.BRIGHTNESS_HIGH,
                                title = stringResource(R.string.nav_custom_topbar_adaptive_tint),
                                description = stringResource(R.string.nav_custom_topbar_adaptive_tint_desc),
                                checked = topBarAdaptiveTint,
                                showDescription = true,
                                onCheckedChange = {
                                    scope.launch { settingsRepository.setTopBarAdaptiveTintEnabled(it) }
                                },
                                modifier = rememberHighlightModifier("topbar_adaptive_tint", highlightKey)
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
                                SettingsCompactChoices(
                                    options = StatusBarMode.entries.map { SettingsOption(it, stringResource(it.labelRes)) },
                                    selected = statusBarMode,
                                    onSelect = { scope.launch { settingsRepository.setStatusBarMode(it) } }
                                )
                            }
                        }

                    }
                }
                "welcome" -> item {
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
                            SettingsCompactChoices(
                                options = GreetingEffectStyle.entries.map { SettingsOption(it, stringResource(it.labelRes)) },
                                selected = greetingEffectStyle,
                                onSelect = { scope.launch { settingsRepository.setGreetingEffectStyle(it) } },
                                modifier = rememberHighlightModifier("typing_effect", highlightKey)
                            )
                            CustomGreetingField(
                                customGreeting = customGreeting,
                                onGreetingChange = { scope.launch { settingsRepository.setCustomGreeting(it) } },
                                onFocus = {
                                    scope.launch {
                                        // 略延迟避开键盘弹出动画与输入框自带 bringIntoView 的滚动竞争
                                        delay(250)
                                        listState.animateScrollToItem(1)
                                    }
                                }
                            )
                        }
                    }
                }
            }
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
