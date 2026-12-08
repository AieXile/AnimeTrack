package com.aiexile.animetrack.ui.settings

import kotlinx.coroutines.CoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.CardInfoField
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import com.aiexile.animetrack.ui.components.settings.SettingsOptionRow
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
                    .toggleable(
                        value = cardCoverFullyRounded,
                        interactionSource = null,
                        indication = null,
                        role = Role.Switch
                    ) {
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
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.onPrimaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val fieldCard = Modifier.clip(SquircleShape(14.dp))
                    .background(colors.surfaceContainerHigh)
                    .heightIn(min = 60.dp)
                SettingsOptionRow(
                    title = stringResource(R.string.features_card_info_left),
                    options = cardInfoFieldOptions,
                    selected = cardInfoLeftField,
                    onSelected = { field -> scope.launch { settingsRepository.setCardInfoLeftField(field) } },
                    modifier = Modifier.weight(1f).then(fieldCard)
                        .then(rememberHighlightModifier("card_info_left", highlightKey)),
                    verticalPadding = 10.dp,
                    stacked = true
                )
                SettingsOptionRow(
                    title = stringResource(R.string.features_card_info_right),
                    options = cardInfoFieldOptions,
                    selected = cardInfoRightField,
                    onSelected = { field -> scope.launch { settingsRepository.setCardInfoRightField(field) } },
                    modifier = Modifier.weight(1f).then(fieldCard)
                        .then(rememberHighlightModifier("card_info_right", highlightKey)),
                    verticalPadding = 10.dp,
                    stacked = true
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
}
