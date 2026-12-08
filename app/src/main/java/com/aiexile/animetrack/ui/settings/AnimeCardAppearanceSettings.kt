package com.aiexile.animetrack.ui.settings

import kotlinx.coroutines.CoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.dialogBlurBehind
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.CardInfoField
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import kotlinx.coroutines.launch

@Composable
internal fun AnimeCardAppearanceSettings(
    settingsRepository: SettingsRepository,
    highlightKey: String?,
    scope: CoroutineScope
) {
    val statusBadgeTransitionMode by settingsRepository.statusBadgeTransitionMode
        .collectAsStateWithLifecycle(settingsRepository.cachedStatusBadgeTransitionMode())
    val cardInfoLeftField by settingsRepository.cardInfoLeftField
        .collectAsStateWithLifecycle(settingsRepository.cachedCardInfoLeftField())
    val cardInfoRightField by settingsRepository.cardInfoRightField
        .collectAsStateWithLifecycle(settingsRepository.cachedCardInfoRightField())
    val cardCoverFullyRounded by settingsRepository.cardCoverFullyRounded
        .collectAsStateWithLifecycle(settingsRepository.cachedCardCoverFullyRounded())

    val cardInfoFieldOptions = listOf(
        SettingsOption(value = CardInfoField.PROGRESS, label = stringResource(R.string.card_field_progress)),
        SettingsOption(value = CardInfoField.RATING, label = stringResource(R.string.card_field_rating)),
        SettingsOption(value = CardInfoField.AIR_DATE, label = stringResource(R.string.card_field_air_date)),
        SettingsOption(value = CardInfoField.AIR_WEEKDAY, label = stringResource(R.string.card_field_air_weekday)),
        SettingsOption(value = CardInfoField.UNWATCHED, label = stringResource(R.string.card_field_unwatched)),
        SettingsOption(value = CardInfoField.NONE, label = stringResource(R.string.card_field_none))
    )

    var editingLeft by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val colors = MaterialTheme.colorScheme
    val coverShape = RoundedCornerShape(
        topStart = 16.dp, topEnd = 16.dp,
        bottomStart = if (cardCoverFullyRounded) 16.dp else 0.dp,
        bottomEnd = if (cardCoverFullyRounded) 16.dp else 0.dp
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsGroup(
            title = stringResource(R.string.settings_anime_cards),
            subtitle = stringResource(R.string.settings_live_card_hint)
        ) {
            Box(
                Modifier.fillMaxWidth().height(92.dp)
                    .then(rememberHighlightModifier("card_cover_fully_rounded", highlightKey))
                    .clip(coverShape)
                    .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer)))
                    .border(1.dp, colors.outlineVariant, coverShape)
                    .toggleable(cardCoverFullyRounded, role = Role.Switch) {
                        scope.launch { settingsRepository.setCardCoverFullyRounded(it) }
                    }
                    .padding(12.dp)
            ) {
                Icon(
                    rememberAppIconPainter(AppIcon.IMAGE), null,
                    Modifier.align(Alignment.TopEnd).size(28.dp), tint = colors.onPrimaryContainer
                )
                Text(
                    stringResource(R.string.features_card_cover_fully_rounded),
                    modifier = Modifier.align(Alignment.BottomStart),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardFieldSlot(
                    title = stringResource(R.string.features_card_info_left),
                    value = cardInfoFieldOptions.firstOrNull { it.value == cardInfoLeftField }?.label ?: cardInfoLeftField.name,
                    onClick = { editingLeft = true },
                    modifier = Modifier.weight(1f).then(rememberHighlightModifier("card_info_left", highlightKey))
                )
                CardFieldSlot(
                    title = stringResource(R.string.features_card_info_right),
                    value = cardInfoFieldOptions.firstOrNull { it.value == cardInfoRightField }?.label ?: cardInfoRightField.name,
                    onClick = { editingLeft = false },
                    modifier = Modifier.weight(1f).then(rememberHighlightModifier("card_info_right", highlightKey))
                )
            }
        }

        SettingsGroup(title = stringResource(R.string.settings_deck_motion)) {
            StatusBadgeTransitionSetting(
                selected = statusBadgeTransitionMode,
                onSelected = { mode -> scope.launch { settingsRepository.setStatusBadgeTransitionMode(mode) } },
                modifier = rememberHighlightModifier("status_badge_transition", highlightKey).padding(8.dp)
            )
        }
    }

    editingLeft?.let { left ->
        AlertDialog(
            onDismissRequest = { editingLeft = null },
            modifier = Modifier.dialogBlurBehind(),
            shape = SquircleShape(24.dp),
            title = { Text(stringResource(if (left) R.string.features_card_info_left else R.string.features_card_info_right)) },
            text = {
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    SettingsInlineChoices(
                        options = cardInfoFieldOptions,
                        selected = if (left) cardInfoLeftField else cardInfoRightField,
                        onSelect = { field ->
                            scope.launch {
                                if (left) settingsRepository.setCardInfoLeftField(field)
                                else settingsRepository.setCardInfoRightField(field)
                            }
                            editingLeft = null
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { editingLeft = null }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun CardFieldSlot(title: String, value: String, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = SquircleShape(14.dp)
    Column(
        modifier = Modifier.clip(shape)
            .background(colors.surfaceContainerHigh)
            .then(modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Icon(rememberAppIconPainter(AppIcon.UNFOLD_MORE), null, Modifier.size(17.dp))
        }
    }
}
