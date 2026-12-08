package com.aiexile.animetrack.ui.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlin.math.abs
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import com.aiexile.animetrack.data.DeveloperNoteReactions
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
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

        compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(notes))
        val notesNode = compose.onNodeWithText(notes).assertIsDisplayed()
        val aboutNode = compose.onNodeWithText(about).assertIsDisplayed()
        assertTrue(notesNode.fetchSemanticsNode().boundsInRoot.center.x < aboutNode.fetchSemanticsNode().boundsInRoot.center.x)

        notesNode.performClick()
        compose.onNodeWithText(text(R.string.developer_notes_subtitle)).assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.common_close)).performClick()
        compose.onNodeWithText(text(R.string.developer_notes_subtitle)).assertDoesNotExist()
        aboutNode.performClick()
        compose.runOnIdle { assertEquals(Routes.ABOUT, openedRoute) }
    }

    @Test
    fun developerNoteCanBeLikedAndReturnsToListBeforeClosing() {
        val reactions = object : DeveloperNoteReactions {
            override val likedNoteIds = MutableStateFlow(emptySet<String>())

            override suspend fun setLiked(noteId: String, liked: Boolean) {
                likedNoteIds.value = if (liked) likedNoteIds.value + noteId else likedNoteIds.value - noteId
            }
        }
        compose.setContent {
            var open by remember { mutableStateOf(true) }
            MaterialTheme {
                if (open) DeveloperNotesSheet(reactions, onDismiss = { open = false })
            }
        }

        compose.onNodeWithText(text(R.string.developer_note_playback_title)).performClick()
        compose.onNodeWithText(text(R.string.developer_note_source_1_0)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.developer_note_playback_body)).assertExists()
        compose.onNodeWithContentDescription(text(R.string.developer_note_like)).performClick()
        compose.onNodeWithContentDescription(text(R.string.developer_note_unlike)).assertExists()
        compose.runOnIdle { assertEquals(setOf("playback-1-0"), reactions.likedNoteIds.value) }
        compose.onNodeWithContentDescription(text(R.string.common_back)).performClick()
        compose.onNodeWithText(text(R.string.developer_note_playback_title)).assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.common_close)).performClick()
        compose.onNodeWithText(text(R.string.developer_note_playback_title)).assertDoesNotExist()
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
        compose.setContent {
            MaterialTheme {
                SharedTransitionLayout {
                    val shared = this
                    val nav = rememberNavController()
                    SideEffect { isSharedTransitionActive = { shared.isTransitionActive } }
                    NavHost(
                        nav, startDestination = Routes.MAIN,
                        enterTransition = { fadeIn(tween(SettingsTileTransitionMillis)) },
                        exitTransition = { fadeOut(tween(SettingsTileTransitionMillis)) }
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
                                Box(Modifier.fillMaxSize()) { Text("Account destination") }
                            }
                        }
                    }
                }
            }
        }

        val account = compose.onAllNodesWithText(text(R.string.settings_section_account_sync)).onLast()
        account.assertIsDisplayed()
        compose.mainClock.autoAdvance = false
        account.performClick()
        compose.mainClock.advanceTimeBy(112)
        compose.runOnIdle { assertTrue(isSharedTransitionActive()) }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Account destination").assertIsDisplayed()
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
        compose.onNodeWithText(text(R.string.features_card_info_left)).assertIsDisplayed()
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
    fun compactTileDescriptionOpensByClickAndLongPressWithoutToggling() {
        var changes = 0
        val title = text(R.string.features_today_update_reminder)
        val description = text(R.string.features_today_update_reminder_desc)
        val label = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.settings_show_description, title)
        compose.setContent {
            MaterialTheme {
                SettingsTileGrid(2) { tile ->
                    SettingsCheckTile(
                        title = title,
                        icon = AppIcon.CALENDAR_CLOCK,
                        checked = true,
                        onChange = { changes++ },
                        modifier = tile,
                        description = description
                    )
                }
            }
        }
        val hint = compose.onNodeWithContentDescription(label)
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
        }
    }

    private fun assertSameRow(left: Int, right: Int) {
        val first = compose.onNodeWithText(text(left)).fetchSemanticsNode().boundsInRoot
        val second = compose.onNodeWithText(text(right)).fetchSemanticsNode().boundsInRoot
        assertTrue("Expected adjacent cards, got " + first + " and " + second,
            first.center.x < second.center.x && abs(first.top - second.top) < 2)
    }

    private fun text(res: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(res)
}
