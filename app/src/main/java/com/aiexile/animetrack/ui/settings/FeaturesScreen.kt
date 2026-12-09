package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.RatingStandard
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import com.aiexile.animetrack.ui.home.HomeReminderPill
import com.aiexile.animetrack.ui.navigation.Routes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturesScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit,
    onNavigateUpdateNotification: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()

    val autoCompleteEnabled by settingsRepository.autoCompleteEnabled.collectAsStateWithLifecycle(true)
    val completedToastEnabled by settingsRepository.completedToastEnabled.collectAsStateWithLifecycle(true)
    val showSearchButton by settingsRepository.showSearchButton.collectAsStateWithLifecycle(true)
    val showUpdateBanner by settingsRepository.showUpdateBanner.collectAsStateWithLifecycle(true)
    val feedbackReplyPillEnabled by settingsRepository.feedbackReplyPillEnabled.collectAsStateWithLifecycle(true)
    val showCalendarButton by settingsRepository.showCalendarButton.collectAsStateWithLifecycle(true)
    val showDailyBroadcastButton by settingsRepository.showDailyBroadcastButton.collectAsStateWithLifecycle(true)
    val seriesStackEnabled by settingsRepository.seriesStackEnabled.collectAsStateWithLifecycle(false)
    val ratingStandard by settingsRepository.ratingStandard.collectAsStateWithLifecycle(RatingStandard.SOURCE)
    val ratingOptions = listOf(
        SettingsOption(
            value = RatingStandard.SOURCE,
            label = stringResource(R.string.features_rating_standard_source),
            supportingText = stringResource(R.string.features_rating_standard_source_desc)
        ),
        SettingsOption(
            value = RatingStandard.MANUAL,
            label = stringResource(R.string.features_rating_standard_manual),
            supportingText = stringResource(R.string.features_rating_standard_manual_desc)
        )
    )

    val highlightKey = rememberSettingsHighlight(Routes.FEATURES)
    val updateNotificationVisible by settingsRepository.updateNotificationVisible
        .collectAsStateWithLifecycle(settingsRepository.cachedUpdateNotificationVisible())
    val highlightedSection = when (highlightKey) {
        "search_button", "calendar_button", "daily_broadcast_button",
        "update_reminder", "feedback_reply_reminder" -> "home"
        "series_stack", "auto_complete", "celebration", "rating" -> "tracking"
        else -> null
    }

    AppScaffold(title = stringResource(R.string.settings_features), onBack = onBack) { chrome ->
        SettingsDeck(
            chrome,
            listOf(
                SettingsSection("home", R.string.settings_deck_home_alerts, AppIcon.HOME),
                SettingsSection("tracking", R.string.settings_deck_tracking, AppIcon.BOOKMARKS)
            ),
            highlightedSection,
            highlightKey
        ) { section, _ ->
            when (section) {
                "home" -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeSettingsPreview(
                            search = showSearchButton,
                            calendar = showCalendarButton,
                            broadcasts = showDailyBroadcastButton,
                            updates = showUpdateBanner,
                            replies = feedbackReplyPillEnabled
                        )
                        SettingsSectionHeading(stringResource(R.string.settings_deck_home))
                        SettingsTileGrid(3) { tile ->
                            SettingsCheckTile(
                                title = stringResource(R.string.features_search_button),
                                checked = showSearchButton,
                                onChange = { scope.launch { settingsRepository.setShowSearchButton(it) } },
                                icon = AppIcon.SEARCH,
                                modifier = tile.then(rememberHighlightModifier("search_button", highlightKey))
                            )
                            SettingsCheckTile(
                                title = stringResource(R.string.settings_short_schedule),
                                checked = showCalendarButton,
                                onChange = { scope.launch { settingsRepository.setShowCalendarButton(it) } },
                                icon = AppIcon.CALENDAR_MONTH,
                                modifier = tile.then(rememberHighlightModifier("calendar_button", highlightKey))
                            )
                            SettingsCheckTile(
                                title = stringResource(R.string.settings_short_broadcast),
                                checked = showDailyBroadcastButton,
                                onChange = { scope.launch { settingsRepository.setShowDailyBroadcastButton(it) } },
                                icon = AppIcon.DAILY_BROADCAST,
                                modifier = tile.then(rememberHighlightModifier("daily_broadcast_button", highlightKey))
                            )
                        }
                        SettingsSectionHeading(stringResource(R.string.settings_deck_reminders))
                        SettingsTileGrid(2) { tile ->
                            SettingsCheckTile(
                                title = stringResource(R.string.features_today_update_reminder),
                                description = stringResource(R.string.features_today_update_reminder_desc),
                                checked = showUpdateBanner,
                                onChange = { scope.launch { settingsRepository.setShowUpdateBanner(it) } },
                                icon = AppIcon.CALENDAR_CLOCK,
                                modifier = tile.then(rememberHighlightModifier("update_reminder", highlightKey))
                            )
                            SettingsCheckTile(
                                title = stringResource(R.string.features_feedback_reply_reminder),
                                description = stringResource(R.string.features_feedback_reply_reminder_desc),
                                checked = feedbackReplyPillEnabled,
                                onChange = { scope.launch { settingsRepository.setFeedbackReplyPillEnabled(it) } },
                                icon = AppIcon.FEEDBACK,
                                modifier = tile.then(rememberHighlightModifier("feedback_reply_reminder", highlightKey))
                            )
                        }
                        if (updateNotificationVisible) {
                            SettingsActionCard(
                                title = stringResource(R.string.settings_update_notification),
                                icon = AppIcon.NOTIFICATIONS,
                                onClick = onNavigateUpdateNotification
                            )
                        }
                    }
                }
                "tracking" -> {
                    item {
                        SettingsTileGrid(3) { tile ->
                            SettingsCheckTile(
                                title = stringResource(R.string.features_series_stack),
                                description = stringResource(R.string.features_series_stack_desc),
                                checked = seriesStackEnabled,
                                onChange = { scope.launch { settingsRepository.setSeriesStackEnabled(it) } },
                                icon = AppIcon.COLLECTIONS_BOOKMARK,
                                modifier = tile.then(rememberHighlightModifier("series_stack", highlightKey))
                            )
                            SettingsCheckTile(
                                title = stringResource(R.string.features_auto_complete),
                                description = stringResource(R.string.features_auto_complete_desc),
                                checked = autoCompleteEnabled,
                                onChange = { scope.launch { settingsRepository.setAutoCompleteEnabled(it) } },
                                icon = AppIcon.CHECK_CIRCLE,
                                modifier = tile.then(rememberHighlightModifier("auto_complete", highlightKey))
                            )
                            SettingsCheckTile(
                                title = stringResource(R.string.features_completed_celebration),
                                description = stringResource(R.string.features_completed_celebration_desc),
                                checked = completedToastEnabled,
                                onChange = { scope.launch { settingsRepository.setCompletedToastEnabled(it) } },
                                icon = AppIcon.STAR_SHINE,
                                modifier = tile.then(rememberHighlightModifier("celebration", highlightKey))
                            )
                        }
                    }
                    item {
                        SettingsGroup(
                            title = stringResource(R.string.features_rating),
                            subtitle = stringResource(R.string.features_rating_standard_notice),
                            modifier = rememberHighlightModifier("rating", highlightKey)
                        ) {
                            SettingsInlineChoices(ratingOptions, ratingStandard, onSelect = { standard ->
                                scope.launch { settingsRepository.setRatingStandard(standard) }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeSettingsPreview(search: Boolean, calendar: Boolean, broadcasts: Boolean, updates: Boolean, replies: Boolean) {
    val colors = MaterialTheme.colorScheme
    var feedbackRead by rememberSaveable(updates, replies) { mutableStateOf(false) }
    val feedbackActionLabel = if (updates && replies) {
        stringResource(if (feedbackRead) R.string.settings_preview_restore_unread else R.string.settings_preview_mark_read)
    } else null
    SettingsPreviewWindow(
        actionLabel = feedbackActionLabel,
        onAction = { feedbackRead = !feedbackRead }
    ) {
        Column(
            Modifier.fillMaxWidth().clip(SquircleShape(14.dp)).background(colors.surfaceContainerLow).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.nav_home), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                if (search) Icon(rememberAppIconPainter(AppIcon.SEARCH),
                    stringResource(R.string.features_search_button), Modifier.size(16.dp))
            }
            PreviewHomeActions {
                HomeReminderPill(
                    showUnreadFeedback = replies && !feedbackRead,
                    todayUpdateCount = 2.takeIf { updates }
                )
            }
            if (calendar || broadcasts) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.settings_preview_board), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    if (calendar) Icon(rememberAppIconPainter(AppIcon.CALENDAR_MONTH),
                        stringResource(R.string.features_calendar_preview_button), Modifier.size(16.dp))
                    if (broadcasts) Icon(rememberAppIconPainter(AppIcon.DAILY_BROADCAST),
                        stringResource(R.string.features_daily_broadcast_button), Modifier.size(16.dp))
                }
            }
        }
    }
}
