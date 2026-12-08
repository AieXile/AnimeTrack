package com.aiexile.animetrack.ui.player.settings

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.settings.SettingsPreviewWindow
import com.aiexile.animetrack.ui.settings.SettingsCheckTile
import com.aiexile.animetrack.ui.settings.SettingsSwitchRow
import kotlinx.coroutines.CoroutineScope
import com.aiexile.animetrack.ui.settings.rememberHighlightModifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.aiexile.animetrack.ui.settings.SettingsTileGrid
import com.aiexile.animetrack.ui.settings.SettingsDescriptionButton
import com.aiexile.animetrack.ui.settings.SettingsSectionHeading
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.settings.SettingsGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.icons.AppIcon
import kotlinx.coroutines.launch

/** 默认播放速度候选：0.5x – 2.0x */
private val DefaultSpeedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

/** 长按加速速度候选：1.5x – 5.0x */
private val LongPressSpeedOptions = listOf(1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f, 5.0f)

@Composable
internal fun PlayerPreferencePanel(
    section: String,
    settingsRepository: SettingsRepository,
    highlightKey: String?,
    scope: CoroutineScope
) {

    val defaultSpeed by settingsRepository.playerDefaultSpeed.collectAsStateWithLifecycle(initialValue = 1f)
    val defaultVideoScale by settingsRepository.playerDefaultVideoScale.collectAsStateWithLifecycle(
        initialValue = settingsRepository.cachedPlayerDefaultVideoScale()
    )
    val autoLandscape by settingsRepository.playerAutoLandscape.collectAsStateWithLifecycle(initialValue = false)
    val hardwareAcceleration by settingsRepository.playerHardwareAcceleration.collectAsStateWithLifecycle(initialValue = true)
    val rememberPosition by settingsRepository.playerRememberPosition.collectAsStateWithLifecycle(initialValue = true)
    val autoPlayNext by settingsRepository.playerAutoPlayNext.collectAsStateWithLifecycle(initialValue = true)
    val updateProgressOnComplete by settingsRepository.playerUpdateProgressOnComplete.collectAsStateWithLifecycle(initialValue = true)
    val longPressSpeed by settingsRepository.playerLongPressSpeed.collectAsStateWithLifecycle(initialValue = 2f)

    when (section) {
        "speed" -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PlaybackPreferencesPreview(defaultSpeed, longPressSpeed, rememberPosition, autoPlayNext, updateProgressOnComplete)
            SettingsGroup(title = stringResource(R.string.settings_player_speed), container = false) {
                SpeedChoices(
                    title = stringResource(R.string.player_settings_default_speed),
                    options = DefaultSpeedOptions,
                    modifier = rememberHighlightModifier("default_speed", highlightKey),
                    selected = defaultSpeed,
                    onSelect = { speed -> scope.launch { settingsRepository.setPlayerDefaultSpeed(speed) } }
                )
                SpeedChoices(
                    title = stringResource(R.string.player_settings_long_press_speed),
                    description = stringResource(R.string.player_settings_long_press_speed_hint),
                    options = LongPressSpeedOptions,
                    modifier = rememberHighlightModifier("long_press_speed", highlightKey),
                    selected = longPressSpeed,
                    onSelect = { speed -> scope.launch { settingsRepository.setPlayerLongPressSpeed(speed) } }
                )
            }
        }
        "picture" -> SettingsGroup(title = stringResource(R.string.settings_player_picture)) {
            PictureChoices(
                modifier = rememberHighlightModifier("scale", highlightKey),
                selected = defaultVideoScale,
                onSelect = { scale -> scope.launch { settingsRepository.setPlayerDefaultVideoScale(scale) } }
            )
            SettingsTileGrid(2) { tile ->
                SettingsCheckTile(
                    modifier = tile.then(rememberHighlightModifier("landscape", highlightKey)),
                    icon = AppIcon.SCREEN_ROTATION,
                    title = stringResource(R.string.player_auto_landscape),
                    description = stringResource(R.string.player_settings_auto_landscape_hint),
                    checked = autoLandscape,
                    onChange = { enabled ->
                        scope.launch { settingsRepository.setPlayerAutoLandscape(enabled) }
                    }
                )
                SettingsCheckTile(
                    modifier = tile.then(rememberHighlightModifier("hardware", highlightKey)),
                    icon = AppIcon.MEMORY,
                    title = stringResource(R.string.player_settings_hardware_acceleration),
                    description = stringResource(R.string.player_settings_hardware_acceleration_hint),
                    checked = hardwareAcceleration,
                    onChange = { enabled ->
                        scope.launch { settingsRepository.setPlayerHardwareAcceleration(enabled) }
                    }
                )
            }
        }
        "progress" -> SettingsGroup(title = stringResource(R.string.settings_player_continuity), container = false) {
            SettingsSwitchRow(
                modifier = rememberHighlightModifier("remember_position", highlightKey),
                icon = AppIcon.BOOKMARKS,
                title = stringResource(R.string.player_settings_remember_position),
                description = stringResource(R.string.player_settings_remember_position_hint),
                checked = rememberPosition,
                onCheckedChange = { enabled ->
                    scope.launch { settingsRepository.setPlayerRememberPosition(enabled) }
                }
            )

            SettingsSwitchRow(
                modifier = rememberHighlightModifier("auto_next", highlightKey),
                icon = AppIcon.SKIP_NEXT,
                title = stringResource(R.string.player_settings_auto_play_next),
                description = stringResource(R.string.player_settings_auto_play_next_hint),
                checked = autoPlayNext,
                onCheckedChange = { enabled ->
                    scope.launch { settingsRepository.setPlayerAutoPlayNext(enabled) }
                }
            )

            SettingsSwitchRow(
                modifier = rememberHighlightModifier("update_progress", highlightKey),
                icon = AppIcon.SYNC,
                title = stringResource(R.string.player_settings_update_progress),
                description = stringResource(R.string.player_settings_update_progress_hint),
                checked = updateProgressOnComplete,
                onCheckedChange = { enabled ->
                    scope.launch { settingsRepository.setPlayerUpdateProgressOnComplete(enabled) }
                }
            )
        }
    }
}

@Composable
private fun SpeedChoices(
    title: String,
    options: List<Float>,
    selected: Float,
    onSelect: (Float) -> Unit,
    description: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (description != null) SettingsDescriptionButton(title, description)
        }
        Box(Modifier.fillMaxWidth().selectableGroup()) {
            SettingsTileGrid(preferredColumns = (options.size + 1) / 2, minimumCellWidth = 60.dp) { tile ->
                options.forEach { option ->
                    val active = selected == option
                    val shape = SquircleShape(12.dp)
                    Box(
                        modifier = tile.clip(shape)
                            .background(if (active) colors.primaryContainer else colors.surfaceContainerLow)
                            .border(1.dp, if (active) colors.primary else colors.outlineVariant, shape)
                            .selectable(active, role = Role.RadioButton) { onSelect(option) }
                            .defaultMinSize(minHeight = 48.dp).padding(horizontal = 4.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${option}×",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) colors.onPrimaryContainer else colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PictureChoices(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = listOf(R.string.player_scale_fit, R.string.player_scale_fill, R.string.player_scale_crop)
    val colors = MaterialTheme.colorScheme
    SettingsSectionHeading(stringResource(R.string.player_settings_default_video_scale))
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            val shape = SquircleShape(12.dp)
            Column(
                modifier = Modifier.weight(1f).clip(shape)
                    .background(if (active) colors.primary else colors.surface)
                    .border(1.dp, if (active) colors.primary else colors.outlineVariant, shape)
                    .selectable(active, role = Role.RadioButton) { onSelect(index) }
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(42.dp).clip(SquircleShape(6.dp))
                        .background(colors.surface).border(1.dp, colors.outline, SquircleShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.fillMaxWidth(if (index == 0) 0.72f else 1f)
                            .fillMaxHeight(if (index == 0) 0.64f else 1f)
                            .background(colors.primary.copy(alpha = 0.35f))
                    )
                    Box(
                        Modifier.fillMaxWidth(if (index == 2) 0.62f else 0.4f).height(2.dp)
                            .background(colors.onSurfaceVariant)
                    )
                }
                Text(
                    stringResource(label),
                    color = if (active) colors.onPrimary else colors.onSurface,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlaybackPreferencesPreview(
    defaultSpeed: Float,
    longPressSpeed: Float,
    resume: Boolean,
    autoNext: Boolean,
    updateProgress: Boolean
) {
    val colors = MaterialTheme.colorScheme
    SettingsPreviewWindow {
        Column(
            modifier = Modifier.fillMaxWidth().clip(SquircleShape(14.dp))
                .background(colors.inverseSurface).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(rememberAppIconPainter(AppIcon.PLAY_CIRCLE), null, Modifier.size(22.dp), colors.inverseOnSurface)
                Text(
                    stringResource(R.string.settings_preview_speed, defaultSpeed.toString(), longPressSpeed.toString()),
                    color = colors.inverseOnSurface,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Box(Modifier.fillMaxWidth().height(4.dp).clip(SquircleShape(2.dp))
                .background(colors.inverseOnSurface.copy(alpha = 0.28f))) {
                if (resume) Box(Modifier.fillMaxWidth(0.38f).fillMaxHeight().background(colors.inverseOnSurface))
            }
            if (resume || autoNext || updateProgress) {
                val active = buildList {
                    if (resume) add(stringResource(R.string.settings_preview_resume))
                    if (autoNext) add(stringResource(R.string.settings_preview_next))
                    if (updateProgress) add(stringResource(R.string.settings_preview_track))
                }
                Text(active.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = colors.inverseOnSurface)
            }
        }
    }
}
