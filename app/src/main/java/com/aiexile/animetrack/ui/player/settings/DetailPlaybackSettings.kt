package com.aiexile.animetrack.ui.player.settings

import com.aiexile.animetrack.ui.settings.SettingsToggleCard
import com.aiexile.animetrack.ui.components.settings.SettingsOptionRow
import kotlinx.coroutines.CoroutineScope
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.domain.externalplayer.ExternalPlayMode
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import com.aiexile.animetrack.ui.settings.SettingsGroup
import com.aiexile.animetrack.ui.settings.rememberHighlightModifier
import kotlinx.coroutines.launch

@Composable
internal fun DetailPlaybackSettings(
    settingsRepository: SettingsRepository,
    highlightKey: String?,
    scope: CoroutineScope
) {
    val detailPlayEntryVisible by settingsRepository.detailPlayEntryVisible.collectAsStateWithLifecycle(false)
    val externalPlayMode by settingsRepository.externalPlayMode.collectAsStateWithLifecycle(ExternalPlayMode.AUTO)

    val externalPlayModeOptions = listOf(
        SettingsOption(
            value = ExternalPlayMode.AUTO,
            label = stringResource(R.string.features_external_play_mode_auto),
            supportingText = stringResource(R.string.features_external_play_mode_auto_desc)
        ),
        SettingsOption(
            value = ExternalPlayMode.BUILT_IN,
            label = stringResource(R.string.features_external_play_mode_builtin),
            supportingText = stringResource(R.string.features_external_play_mode_builtin_desc)
        ),
        SettingsOption(
            value = ExternalPlayMode.ANIMEKO,
            label = stringResource(R.string.features_external_play_mode_animeko),
            supportingText = stringResource(R.string.features_external_play_mode_animeko_desc)
        ),
        SettingsOption(
            value = ExternalPlayMode.BILIBILI,
            label = stringResource(R.string.features_external_play_mode_bilibili),
            supportingText = stringResource(R.string.features_external_play_mode_bilibili_desc)
        ),
        SettingsOption(
            value = ExternalPlayMode.ASK,
            label = stringResource(R.string.features_external_play_mode_ask),
            supportingText = stringResource(R.string.features_external_play_mode_ask_desc)
        )
    )

    SettingsGroup(title = stringResource(R.string.features_external_player)) {
        SettingsToggleCard(
            icon = AppIcon.PLAY_CIRCLE,
            title = stringResource(R.string.features_external_player_visible),
            description = stringResource(R.string.features_external_player_visible_desc),
            checked = detailPlayEntryVisible,
            onCheckedChange = {
                scope.launch { settingsRepository.setDetailPlayEntryVisible(it) }
            },
            modifier = rememberHighlightModifier("external_player_entry", highlightKey)
        )
        SettingsOptionRow(
            title = stringResource(R.string.features_external_play_mode),
            subtitle = stringResource(R.string.features_external_play_mode_desc),
            options = externalPlayModeOptions,
            selected = externalPlayMode,
            onSelected = { mode ->
                scope.launch { settingsRepository.setExternalPlayMode(mode) }
            },
            modifier = rememberHighlightModifier("external_play_mode", highlightKey)
        )
    }
}
