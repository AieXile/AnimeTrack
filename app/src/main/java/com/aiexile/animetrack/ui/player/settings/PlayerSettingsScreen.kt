package com.aiexile.animetrack.ui.player.settings

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.Arrangement
import com.aiexile.animetrack.ui.settings.SettingsDeck
import com.aiexile.animetrack.ui.settings.SettingsSection
import com.aiexile.animetrack.ui.settings.SettingsActionCard
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.ui.settings.rememberSettingsHighlight
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.player.guide.PlaybackGuideAction
import com.aiexile.animetrack.ui.player.guide.PlaybackGuidePage
import com.aiexile.animetrack.ui.player.guide.PlaybackGuideScaffold
import com.aiexile.animetrack.ui.player.guide.PlaybackGuideStep
import com.aiexile.animetrack.ui.player.guide.rememberPlaybackGuide
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSettingsScreen(
    onBack: () -> Unit,
    onNavigateToMediaLibrary: () -> Unit = {},
    onNavigateToLocalMedia: () -> Unit = {},
    onNavigateToWebPlayback: () -> Unit = {},
    onNavigateToWebDAVBrowse: () -> Unit = {},
    onNavigateToPlayerWebDavConfig: () -> Unit = {},
    settingsRepository: SettingsRepository
) {
    val scope = rememberCoroutineScope()
    val playerWebdavUrl by settingsRepository.playerWebdavUrl.collectAsStateWithLifecycle(initialValue = "")
    val webDavConfigured by remember(settingsRepository) {
        settingsRepository.playerWebdavDirectoryConfig.map { it != null }
    }.collectAsStateWithLifecycle(initialValue = null)
    val highlightKey = rememberSettingsHighlight(Routes.PLAYER_SETTINGS)
    val allowAutomaticGuide = remember { highlightKey == null }
    val guide = rememberPlaybackGuide(
        PlaybackGuidePage.OVERVIEW,
        ready = webDavConfigured != null && allowAutomaticGuide,
        settingsRepository = settingsRepository
    )
    val webDavStep = if (webDavConfigured == true) {
        PlaybackGuideStep(R.string.webdav_library_title, R.string.player_guide_overview_webdav)
    } else {
        PlaybackGuideStep(R.string.player_webdav_server, R.string.player_guide_webdav_setup)
    }

    PlaybackGuideScaffold(
        guide = guide,
        steps = listOf(
            PlaybackGuideStep(R.string.media_library_title, R.string.player_guide_overview_library),
            PlaybackGuideStep(R.string.local_media_title, R.string.player_guide_overview_local),
            PlaybackGuideStep(R.string.web_playback_title, R.string.player_guide_overview_web),
            webDavStep
        ),
        title = stringResource(R.string.settings_playback),
        onBack = onBack,
        actions = { PlaybackGuideAction(guide::start) }
    ) { chrome ->
        val highlightedSection = when {
            guide.index >= 0 -> "media"
            highlightKey == "external_player_entry" || highlightKey == "external_play_mode" -> "picture"
            highlightKey in setOf("speed", "default_speed", "long_press_speed") -> "playback"
            highlightKey in setOf("scale", "landscape", "hardware") -> "picture"
            highlightKey in setOf("remember_position", "auto_next", "update_progress") -> "playback"
            else -> null
        }
        SettingsDeck(
            chrome,
            listOf(
                SettingsSection("media", R.string.settings_deck_media, AppIcon.COLLECTIONS_BOOKMARK),
                SettingsSection("playback", R.string.settings_deck_playback, AppIcon.SPEED),
                SettingsSection("picture", R.string.settings_deck_picture_detail, AppIcon.FULLSCREEN)
            ),
            highlightedSection,
            highlightKey
        ) { section, _ ->
            when (section) {
                "media" -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsActionCard(
                            icon = AppIcon.COLLECTIONS_BOOKMARK,
                            title = stringResource(R.string.media_library_title),
                            description = stringResource(R.string.media_library_subtitle),
                            onClick = onNavigateToMediaLibrary,
                            modifier = guide.anchor(R.string.media_library_title)
                        )

                        SettingsActionCard(
                            icon = AppIcon.INSERT_DRIVE_FILE,
                            title = stringResource(R.string.local_media_title),
                            description = stringResource(R.string.player_local_media_subtitle),
                            onClick = onNavigateToLocalMedia,
                            modifier = guide.anchor(R.string.local_media_title)
                        )

                        SettingsActionCard(
                            icon = AppIcon.LINK,
                            title = stringResource(R.string.web_playback_title),
                            description = stringResource(R.string.web_playback_entry_subtitle),
                            onClick = onNavigateToWebPlayback,
                            modifier = guide.anchor(R.string.web_playback_title)
                        )

                        if (webDavConfigured == true) {
                            SettingsActionCard(
                                icon = AppIcon.FOLDER_OPEN,
                                title = stringResource(R.string.webdav_library_title),
                                description = stringResource(R.string.player_webdav_browse_desc),
                                onClick = onNavigateToWebDAVBrowse,
                                modifier = guide.anchor(R.string.webdav_library_title)
                            )
                        }

                        SettingsActionCard(
                            icon = AppIcon.CLOUD,
                            title = stringResource(R.string.player_webdav_server),
                            description = if (playerWebdavUrl.isBlank()) {
                                stringResource(R.string.player_webdav_setup_subtitle)
                            } else {
                                playerWebdavUrl
                            },
                            onClick = onNavigateToPlayerWebDavConfig,
                            modifier = guide.anchor(R.string.player_webdav_server)
                        )
                    }
                }
                "playback" -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PlayerPreferencePanel("speed", settingsRepository, highlightKey, scope)
                        PlayerPreferencePanel("progress", settingsRepository, highlightKey, scope)
                    }
                }
                "picture" -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PlayerPreferencePanel("picture", settingsRepository, highlightKey, scope)
                        DetailPlaybackSettings(settingsRepository, highlightKey, scope)
                    }
                }
            }
        }
    }
}
