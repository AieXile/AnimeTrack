package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.navigation.Routes
import kotlinx.coroutines.launch

@Composable
internal fun SettingsHelpScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit,
    onNavigateWidgetGuide: () -> Unit,
    onNavigateFeedback: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val crashReportEnabled by settingsRepository.crashReportEnabled.collectAsStateWithLifecycle(true)
    val highlightKey = rememberSettingsHighlight(Routes.SETTINGS_HELP)

    AppScaffold(title = stringResource(R.string.settings_help), onBack = onBack) { chrome ->
        Column(
            modifier = Modifier.fillMaxSize().then(chrome.layout)
                .verticalScroll(rememberScrollState()).padding(chrome.content).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsActionCard(
                title = stringResource(R.string.settings_widgets),
                icon = AppIcon.DEVICES,
                onClick = onNavigateWidgetGuide
            )
            SettingsActionCard(
                title = stringResource(R.string.settings_feedback),
                icon = AppIcon.FEEDBACK,
                onClick = onNavigateFeedback
            )
            SettingsGroup(title = stringResource(R.string.features_help_improve), container = false) {
                SettingsSwitchRow(
                    title = stringResource(R.string.features_crash_report),
                    description = stringResource(R.string.features_crash_report_desc),
                    checked = crashReportEnabled,
                    onCheckedChange = { scope.launch { settingsRepository.setCrashReportEnabled(it) } },
                    modifier = rememberHighlightModifier("crash_report", highlightKey)
                )
            }
        }
    }
}
