package com.aiexile.animetrack.ui.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlin.math.abs
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import com.aiexile.animetrack.ui.navigation.enterTransition
import com.aiexile.animetrack.ui.navigation.exitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aiexile.animetrack.di.AppContainer
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.NavigationLabelMode
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.network.DeveloperNote
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import com.aiexile.animetrack.ui.components.chrome.LocalTileEntering
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.ui.navigation.buildMainPages
import com.aiexile.animetrack.ui.navigation.rememberMainPager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsOrganizationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun moreFooterKeepsDeveloperNotesOnTheLeftAndAboutOnTheRight() {
        var openedRoute: String? = null
        val notes = text(R.string.developer_notes_title)
        val about = text(R.string.settings_about)
        compose.setContent {
            MaterialTheme {
                SettingsScreen(
                    showBottomBar = false,
                    onNavigateAbout = { openedRoute = Routes.ABOUT },
                    onOpenAnnouncements = {},
                    onNavigateToScreen = { openedRoute = it }
                )
            }
        }

        tapSettingsTitleFiveTimes()
        compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(notes))
        val notesNode = compose.onNodeWithText(notes).assertIsDisplayed()
        val aboutNode = compose.onNodeWithText(about).assertIsDisplayed()
        assertTrue(notesNode.fetchSemanticsNode().boundsInRoot.center.x < aboutNode.fetchSemanticsNode().boundsInRoot.center.x)

        notesNode.performClick()
        compose.onNodeWithContentDescription(text(R.string.common_close)).assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.common_close)).performClick()
        compose.onNodeWithContentDescription(text(R.string.common_close)).assertDoesNotExist()
        aboutNode.performClick()
        compose.runOnIdle { assertEquals(Routes.ABOUT, openedRoute) }
    }

    @Test
    fun developerNoteCanBeLikedAndReturnsToListBeforeClosing() {
        val note = DeveloperNote("test-note", "Test note", "Summary", "Note body", false, 0)
        var notesState by mutableStateOf(DeveloperNotesState(notes = listOf(note), hasLoaded = true))
        compose.setContent {
            var open by remember { mutableStateOf(true) }
            MaterialTheme {
                if (open) {
                    DeveloperNotesSheetContent(
                        state = notesState,
                        onDismiss = { open = false },
                        onRetry = {},
                        onSetLiked = { id, liked ->
                            assertEquals(note.id, id)
                            notesState = notesState.copy(notes = listOf(note.copy(liked = liked, likeCount = 1)))
                        }
                    )
                }
            }
        }

        compose.onNodeWithText(note.title).performClick()
        compose.onNodeWithText(note.body).assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.developer_note_like)).performClick()
        compose.onNodeWithContentDescription(text(R.string.developer_note_unlike)).assertExists()
        compose.runOnIdle { assertTrue(notesState.notes.single().liked) }
        compose.onNodeWithContentDescription(text(R.string.common_back)).performClick()
        compose.onNodeWithText(note.title).assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.common_close)).performClick()
        compose.onNodeWithText(note.title).assertDoesNotExist()
    }

    @Test
    fun homeReminderPreviewSwitchesTheSameSlotFromFeedbackToUpdates() {
        val feedback = text(R.string.feedback_unread_pill)
        val updates = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.home_today_updates_format, 2)
        val markRead = text(R.string.settings_preview_mark_read)
        val restoreUnread = text(R.string.settings_preview_restore_unread)
        var showUpdates by mutableStateOf(true)
        var showReplies by mutableStateOf(true)
        compose.setContent {
            MaterialTheme {
                HomeSettingsPreview(false, false, false, updates = showUpdates, replies = showReplies)
            }
        }

        val feedbackNode = compose.onNodeWithText(feedback).assertIsDisplayed()
        val feedbackBounds = feedbackNode.fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText(updates).assertDoesNotExist()
        compose.onNodeWithText(markRead).performClick()
        compose.onNodeWithText(feedback).assertDoesNotExist()
        val updateBounds = compose.onNodeWithText(updates).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(abs(feedbackBounds.center.x - updateBounds.center.x) <= 1f)
        assertTrue(abs(feedbackBounds.center.y - updateBounds.center.y) <= 1f)
        compose.onNodeWithText(restoreUnread).performClick()
        feedbackNode.assertIsDisplayed()

        compose.runOnIdle { showReplies = false }
        compose.onNodeWithText(updates).assertIsDisplayed()
        compose.onNodeWithText(markRead).assertDoesNotExist()
        compose.runOnIdle { showUpdates = false }
        compose.onNodeWithText(updates).assertDoesNotExist()
        compose.onNodeWithText(feedback).assertDoesNotExist()
        compose.runOnIdle { showReplies = true }
        feedbackNode.assertIsDisplayed()
        compose.onNodeWithText(markRead).assertDoesNotExist()
    }

    @Test
    fun aNewSearchUpdatesTheAlreadyOpenSettingsPane() {
        compose.setContent {
            Text(rememberSettingsHighlight(Routes.APPEARANCE, durationMillis = 30_000L) ?: "none")
        }

        compose.runOnIdle { SettingsHighlightBus.request(Routes.APPEARANCE, "card_info_left") }
        compose.onNodeWithText("card_info_left").assertIsDisplayed()
        compose.runOnIdle { SettingsHighlightBus.request(Routes.APPEARANCE, "card_info_right") }
        compose.onNodeWithText("card_info_right").assertIsDisplayed()
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun accountCardHasAMatchingSharedDestinationOnItsVeryFirstTap() {
        var isSharedTransitionActive = { false }
        var entering = { false }
        var goBack = { false }
        compose.setContent {
            MaterialTheme {
                SharedTransitionLayout {
                    val shared = this
                    val nav = rememberNavController()
                    SideEffect {
                        isSharedTransitionActive = { shared.isTransitionActive }
                        goBack = { nav.popBackStack() }
                    }
                    NavHost(
                        nav, startDestination = Routes.MAIN,
                        enterTransition = { enterTransition() },
                        exitTransition = { exitTransition() }
                    ) {
                        composable(Routes.MAIN) { entry ->
                            val source = remember(entry, this) { SettingsTileTransitionSource(shared, this, entry) }
                            CompositionLocalProvider(LocalSettingsTileTransition provides source) {
                                SettingsScreen(
                                    showBottomBar = false,
                                    onNavigateAbout = {},
                                    onOpenAnnouncements = {},
                                    onNavigateLogin = { nav.navigate(Routes.LOGIN) },
                                    onNavigateToScreen = {}
                                )
                            }
                        }
                        composable(Routes.LOGIN) { entry ->
                            SettingsTilePage(entry, nav.previousBackStackEntry, shared, this) {
                                val isEntering = LocalTileEntering.current
                                SideEffect { entering = isEntering }
                                Box(Modifier.fillMaxSize().background(Color.Red)) { Text("Account destination") }
                            }
                        }
                    }
                }
            }
        }

        tapSettingsTitleFiveTimes()
        val account = compose.onAllNodesWithText(text(R.string.settings_section_account_sync)).onLast()
        account.assertIsDisplayed()
        val anchorY = account.fetchSemanticsNode().boundsInRoot.center.y.toInt()
        fun destinationTint(): Float {
            val frame = compose.onRoot().captureToImage().toPixelMap()
            // 红色测试页只应在展开边界内淡入，减去底部颜色以排除整屏淡入。
            val inside = frame[frame.width / 2, anchorY]
            val outside = frame[frame.width / 2, frame.height * 99 / 100]
            return (inside.red - inside.green) - (outside.red - outside.green)
        }
        compose.mainClock.autoAdvance = false
        account.performClick()
        compose.mainClock.advanceTimeBy(80)
        compose.runOnIdle {
            assertTrue(isSharedTransitionActive())
            assertTrue(entering())
        }
        // 前 105 ms 由原卡片展开，随后二级页才逐渐显现。
        assertTrue(destinationTint() < 0.2f)
        compose.mainClock.advanceTimeBy(128)
        assertTrue(destinationTint() in 0.2f..0.95f)
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Account destination").assertIsDisplayed()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle {
            assertTrue(!entering())
            assertTrue(!isSharedTransitionActive())
            assertTrue(goBack())
        }
        compose.mainClock.advanceTimeBy(80)
        compose.runOnIdle { assertTrue(isSharedTransitionActive()) }
        val returningTint = destinationTint()
        assertTrue(returningTint > 0.2f)
        compose.mainClock.advanceTimeBy(128)
        assertTrue(destinationTint() < 0.2f)
        compose.mainClock.autoAdvance = true
        compose.onAllNodesWithText(text(R.string.settings_section_account_sync)).onLast().assertIsDisplayed()
        compose.onNodeWithText("Account destination").assertDoesNotExist()
    }

    @Test
    fun settingsDefaultsToClassicAndSwitchesOnlyAfterFiveTapsAndTheSweep() {
        compose.setContent {
            MaterialTheme {
                SettingsScreen(
                    showBottomBar = false,
                    onNavigateAbout = {},
                    onOpenAnnouncements = {},
                    onNavigateToScreen = {}
                )
            }
        }
        val title = compose.onNodeWithText(text(R.string.settings_title))
        val classicLogin = compose.onNodeWithText(text(R.string.settings_login))
        val edit = compose.onNodeWithContentDescription(text(R.string.settings_edit_layout))
        classicLogin.assertIsDisplayed()
        repeat(4) { title.performClick() }
        edit.assertDoesNotExist()
        compose.mainClock.autoAdvance = false
        try {
            title.performClick()
            compose.mainClock.advanceTimeBy(300)
            classicLogin.assertIsDisplayed()
            edit.assertDoesNotExist()
            compose.mainClock.advanceTimeBy(900)
        } finally {
            compose.mainClock.autoAdvance = true
        }
        edit.assertIsDisplayed()
        tapSettingsTitleFiveTimes()
        classicLogin.assertIsDisplayed()
        edit.assertDoesNotExist()
    }

    @Test
    fun settingsLayoutChoiceSurvivesReopeningThePage() {
        val repository = AppContainer.getSettingsRepository()
        val previousLayout = runBlocking { repository.settingsBentoLayout.first() }
        var showSettings by mutableStateOf(true)
        try {
            runBlocking { repository.setSettingsBentoLayout(false) }
            compose.setContent {
                MaterialTheme {
                    if (showSettings) {
                        SettingsScreen(
                            showBottomBar = false,
                            onNavigateAbout = {},
                            onOpenAnnouncements = {},
                            onNavigateToScreen = {},
                            settingsRepository = repository
                        )
                    }
                }
            }
            compose.onNodeWithText(text(R.string.settings_login)).assertIsDisplayed()
            tapSettingsTitleFiveTimes()
            compose.waitUntil(timeoutMillis = 5_000) { repository.cachedSettingsBentoLayout() }
            val edit = compose.onNodeWithContentDescription(text(R.string.settings_edit_layout))
            edit.assertIsDisplayed()

            compose.runOnIdle { showSettings = false }
            compose.onNodeWithText(text(R.string.settings_title)).assertDoesNotExist()
            compose.runOnIdle { showSettings = true }
            edit.assertIsDisplayed()
        } finally {
            runBlocking { repository.setSettingsBentoLayout(previousLayout) }
        }
    }

    @Test
    fun classicFontEntryOpensTypographyWithoutRequestingSearchHighlight() {
        var route by mutableStateOf<String?>(null)
        compose.setContent {
            MaterialTheme {
                if (route == Routes.FONT_SETTINGS) {
                    AppearanceScreen(
                        AppContainer.getSettingsRepository(),
                        onBack = { route = null },
                        onOpenDeviceFontPicker = {},
                        startOnTypography = true
                    )
                } else {
                    SettingsScreen(
                        showBottomBar = false,
                        onNavigateAbout = {},
                        onOpenAnnouncements = {},
                        onNavigateToScreen = { route = it }
                    )
                }
            }
        }
        compose.onNodeWithText(text(R.string.settings_font)).assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(Routes.FONT_SETTINGS, route)
            assertNull(SettingsHighlightBus.consume(Routes.APPEARANCE))
        }
        compose.onNodeWithText(text(R.string.settings_type_sample)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.appearance_mode_title)).assertDoesNotExist()
    }

    @Test
    fun webDavChoiceGroupsLeaveSpaceAfterTheirHeadings() {
        compose.setContent {
            MaterialTheme {
                WebDAVSyncScreen(AppContainer.getSettingsRepository(), onBack = {})
            }
        }

        val minimumGap = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics.density * 7
        fun assertGap(heading: Int, choice: Int) {
            val label = compose.onNodeWithText(text(heading)).fetchSemanticsNode().boundsInRoot
            val button = compose.onNodeWithText(text(choice)).fetchSemanticsNode().boundsInRoot
            assertTrue(button.top - label.bottom >= minimumGap)
        }
        assertGap(R.string.webdav_sync_strategy_affects_restore, R.string.webdav_sync_format_json)
        assertGap(R.string.webdav_sync_restore_mode, R.string.webdav_sync_restore_overwrite)
    }

    @Test
    fun compactNavigationPreviewPlacesAddBesideSearchWhenSetToTopBar() {
        var location by mutableStateOf(FabLocation.TOP_BAR)
        compose.setContent {
            MaterialTheme {
                NavigationBarSettingsPreview(
                    compact = true,
                    style = NavigationStyle.CAPSULE,
                    labels = NavigationLabelMode.ICON_ONLY,
                    fab = location,
                    showFavorites = true,
                    showTimeline = false,
                    showSchedule = true,
                    chromeStyle = ChromeStyle.STANDARD,
                    greeting = "Hello",
                    showSearch = true
                )
            }
        }
        val search = compose.onNodeWithContentDescription(text(R.string.common_search)).fetchSemanticsNode().boundsInRoot
        val add = compose.onNodeWithContentDescription(text(R.string.home_add_anime))
        val topAdd = add.fetchSemanticsNode().boundsInRoot
        assertTrue(topAdd.left > search.right && abs(topAdd.center.y - search.center.y) < 2)
        compose.runOnIdle { location = FabLocation.BOTTOM_RIGHT }
        assertTrue(add.fetchSemanticsNode().boundsInRoot.top > search.bottom)
    }

    @Test
    fun appearanceTabsReplaceThePanelAndEditTypographyAtTheSameLevel() {
        compose.setContent {
            MaterialTheme {
                AppearanceScreen(AppContainer.getSettingsRepository(), onBack = {}, onOpenDeviceFontPicker = {})
            }
        }

        compose.onNodeWithText(text(R.string.appearance_mode_title)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.settings_customize_nav)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.settings_deck_text)).performClick()
        compose.onNodeWithText(text(R.string.settings_type_sample)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.appearance_mode_title)).assertDoesNotExist()
        compose.runOnIdle { SettingsHighlightBus.request(Routes.APPEARANCE, "card_info_left") }
        assertSameRow(R.string.features_card_info_left, R.string.features_card_info_right)
        listOf(R.string.features_card_info_left, R.string.features_card_info_right).forEach { label ->
            val title = text(label)
            compose.onNodeWithText(title).assertIsDisplayed().performClick()
            val menu = compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, title))
            menu.assertIsDisplayed()
            compose.onNode(isDialog()).assertDoesNotExist()
            pressBack()
            menu.assertDoesNotExist()
        }
    }

    @Test
    fun dataActionsArePairedOnTheSameScreen() {
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1f)) {
                    DataManageScreen(AppContainer.getSettingsRepository(), onBack = {})
                }
            }
        }

        assertSameRow(R.string.data_manage_import_markdown, R.string.data_manage_export_data)
        assertSameRow(R.string.data_manage_backfill_info, R.string.duplicate_cleanup_title)
        val importTitle = text(R.string.data_manage_import_markdown)
        val description = text(R.string.data_manage_import_markdown_subtitle)
        val hintLabel = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.settings_show_description, importTitle)
        val card = compose.onNodeWithText(importTitle).fetchSemanticsNode().boundsInRoot
        val hint = compose.onNodeWithContentDescription(hintLabel)
        val corner = hint.fetchSemanticsNode().boundsInRoot
        assertTrue(corner.center.x > card.center.x && corner.center.y < card.center.y)
        compose.onNodeWithText(description).assertDoesNotExist()
        hint.performClick()
        compose.onNodeWithText(description).assertIsDisplayed()
    }

    @Test
    fun homeControlsUseThreeColumnsAndShareTheirPageWithReminders() {
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1f)) {
                    FeaturesScreen(AppContainer.getSettingsRepository(), onBack = {}, onNavigateUpdateNotification = {})
                }
            }
        }

        assertSameRow(R.string.settings_deck_home_alerts, R.string.settings_deck_tracking)
        assertSameRow(R.string.features_search_button, R.string.settings_short_schedule)
        assertSameRow(R.string.settings_short_schedule, R.string.settings_short_broadcast)
        compose.onNodeWithText(text(R.string.features_today_update_reminder)).assertExists()
        compose.onNodeWithText(text(R.string.settings_preview_title)).assertIsDisplayed()
    }

    @Test
    fun switchRowAlwaysDisplaysItsDescription() {
        val title = text(R.string.features_crash_report)
        val description = text(R.string.features_crash_report_desc)
        compose.setContent {
            MaterialTheme {
                SettingsSwitchRow(title = title, description = description, checked = true, onCheckedChange = {})
            }
        }
        val switch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
        compose.onNode(hasText(title) and hasText(description) and switch).assertIsDisplayed()
        val hintLabel = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.settings_show_description, title)
        compose.onNodeWithContentDescription(hintLabel).assertDoesNotExist()
    }

    @Test
    fun compactChoiceDescriptionOpensByClickAndLongPressWithoutSelecting() {
        var changes = 0
        val title = text(R.string.settings_preview_nav_bottom)
        val description = text(R.string.nav_custom_style_bottom_desc)
        val label = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.settings_show_description, title)
        compose.setContent {
            MaterialTheme {
                SettingsCompactChoices(
                    options = listOf(SettingsOption("bottom", title, description), SettingsOption("capsule", "Capsule")),
                    selected = "capsule",
                    onSelect = { changes++ }
                )
            }
        }
        val hint = compose.onNodeWithContentDescription(label)
        val labelBounds = compose.onNodeWithText(title, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val choiceBounds = compose.onNode(
            hasText(title) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        ).fetchSemanticsNode().boundsInRoot
        assertTrue(abs(labelBounds.center.x - choiceBounds.center.x) < 2)
        assertTrue(abs(labelBounds.center.y - choiceBounds.center.y) < 2)
        compose.onNodeWithText(description).assertDoesNotExist()
        hint.performClick()
        compose.onNodeWithText(description).assertIsDisplayed()
        pressBack()
        compose.onNodeWithText(description).assertDoesNotExist()
        hint.performTouchInput { longClick() }
        compose.onNodeWithText(description).assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, changes) }
    }

    @Test
    fun settingsStaysSelectedWhenEntriesAreAddedWhilePagerIsDetached() {
        var showExtraTabs by mutableStateOf(false)
        var showPager by mutableStateOf(true)
        lateinit var pager: PagerState
        compose.setContent {
            val (pagesState, state) = rememberMainPager(
                buildMainPages(showFavorites = showExtraTabs, showTimeline = showExtraTabs, showSchedule = true)
            )
            val pages by pagesState
            SideEffect { pager = state }
            if (showPager) {
                HorizontalPager(state = state, key = { pages.getOrNull(it)?.route ?: it }) { page ->
                    pages.getOrNull(page)?.let { Text(it.route) }
                }
            }
        }

        compose.runOnIdle { pager.requestScrollToPage(2) }
        compose.onNodeWithText("settings").assertIsDisplayed()
        compose.runOnIdle { showPager = false }
        compose.runOnIdle { showExtraTabs = true }
        compose.runOnIdle { showPager = true }
        compose.onNodeWithText("settings").assertIsDisplayed()
        compose.runOnIdle { assertEquals(4, pager.settledPage) }
        compose.runOnIdle { showExtraTabs = false }
        compose.onNodeWithText("settings").assertIsDisplayed()
        compose.runOnIdle { assertEquals(2, pager.settledPage) }
    }

    @Test
    fun allFourNavigationSectionsHaveASmallPreview() {
        compose.setContent {
            MaterialTheme {
                NavigationCustomizeScreen(AppContainer.getSettingsRepository(), onBack = {})
            }
        }

        listOf(
            R.string.settings_deck_nav, R.string.settings_deck_entries, R.string.settings_deck_top, R.string.settings_deck_greeting
        ).forEach { label ->
            val tab = compose.onNode(hasText(text(label)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            tab.performClick()
            compose.onNodeWithText(text(R.string.settings_preview_title)).assertIsDisplayed()
            if (label == R.string.settings_deck_top) {
                compose.onNodeWithText("9:41").assertDoesNotExist()
                compose.onNodeWithText("5G").assertDoesNotExist()
            }
        }
    }

    private fun assertSameRow(left: Int, right: Int) {
        val first = compose.onNodeWithText(text(left)).fetchSemanticsNode().boundsInRoot
        val second = compose.onNodeWithText(text(right)).fetchSemanticsNode().boundsInRoot
        assertTrue("Expected adjacent cards, got " + first + " and " + second,
            first.center.x < second.center.x && abs(first.top - second.top) < 2)
    }

    private fun tapSettingsTitleFiveTimes() {
        val title = compose.onNodeWithText(text(R.string.settings_title))
        repeat(5) { title.performClick() }
        compose.waitForIdle()
    }

    private fun text(res: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(res)
}
