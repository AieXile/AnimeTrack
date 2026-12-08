package com.aiexile.animetrack.ui.settings

import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebDAVAutoSyncScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val autoSyncEnabled by settingsRepository.webdavAutoSyncEnabled.collectAsStateWithLifecycle(false)
    val onDataChange by settingsRepository.webdavAutoSyncOnDataChange.collectAsStateWithLifecycle(true)
    val onAppOpen by settingsRepository.webdavAutoSyncOnAppOpen.collectAsStateWithLifecycle(false)
    val scheduled by settingsRepository.webdavAutoSyncScheduled.collectAsStateWithLifecycle(false)
    val interval by settingsRepository.webdavAutoSyncInterval.collectAsStateWithLifecycle(2)
    val wifiOnly by settingsRepository.webdavAutoSyncWifiOnly.collectAsStateWithLifecycle(true)
    val useCustomStrategy by settingsRepository.webdavAutoSyncUseCustomStrategy.collectAsStateWithLifecycle(false)
    val backupStrategy by settingsRepository.webdavAutoSyncBackupStrategy.collectAsStateWithLifecycle(0)

    // 同步间隔 / 备份格式：都是「一行一个当前值」的单选，收成选项弹层
    val intervalOptions = listOf(
        SettingsOption(0, stringResource(R.string.webdav_auto_interval_6h)),
        SettingsOption(1, stringResource(R.string.webdav_auto_interval_12h)),
        SettingsOption(2, stringResource(R.string.webdav_auto_interval_daily))
    )
    val formatOptions = listOf(
        SettingsOption(
            value = 0,
            label = stringResource(R.string.webdav_auto_format_json),
            supportingText = stringResource(R.string.webdav_auto_format_json_desc)
        ),
        SettingsOption(
            value = 1,
            label = stringResource(R.string.webdav_auto_format_zip),
            supportingText = stringResource(R.string.webdav_auto_format_zip_desc)
        )
    )

    AppScaffold(title = stringResource(R.string.webdav_auto_title), onBack = onBack) { chrome ->
        SettingsDeck(
            chrome,
            listOf(
                SettingsSection("sync", R.string.webdav_auto_title, AppIcon.SYNC)
            )
        ) { _, _ ->
                    item {
                        SettingsSwitchRow(
                            title = stringResource(R.string.webdav_auto_enable),
                            description = stringResource(R.string.webdav_auto_enable_desc),
                            icon = AppIcon.SYNC,
                            checked = autoSyncEnabled,
                            onCheckedChange = { scope.launch { settingsRepository.setWebdavAutoSyncEnabled(it) } }
                        )
                    }
                    item {
                        SettingsGroup(
                            title = stringResource(R.string.webdav_auto_trigger_section),
                            subtitle = if (autoSyncEnabled) null else stringResource(R.string.webdav_auto_enable_first)
                        ) {
                            SettingsTileGrid(3) { tile ->
                                SettingsCheckTile(
                                    title = stringResource(R.string.webdav_auto_trigger_data_change),
                                    description = stringResource(R.string.webdav_auto_trigger_data_change_desc),
                                    icon = AppIcon.STORAGE,
                                    enabled = autoSyncEnabled,
                                    checked = onDataChange,
                                    onChange = { scope.launch { settingsRepository.setWebdavAutoSyncOnDataChange(it) } },
                                    modifier = tile
                                )
                                SettingsCheckTile(
                                    title = stringResource(R.string.webdav_auto_trigger_app_open),
                                    description = stringResource(R.string.webdav_auto_trigger_app_open_desc),
                                    icon = AppIcon.HOME,
                                    enabled = autoSyncEnabled,
                                    checked = onAppOpen,
                                    onChange = { scope.launch { settingsRepository.setWebdavAutoSyncOnAppOpen(it) } },
                                    modifier = tile
                                )
                                SettingsCheckTile(
                                    title = stringResource(R.string.webdav_auto_trigger_scheduled),
                                    description = stringResource(R.string.webdav_auto_trigger_scheduled_desc),
                                    icon = AppIcon.CALENDAR_CLOCK,
                                    enabled = autoSyncEnabled,
                                    checked = scheduled,
                                    onChange = { scope.launch { settingsRepository.setWebdavAutoSyncScheduled(it) } },
                                    modifier = tile
                                )
                            }
                            if (scheduled && autoSyncEnabled) {
                                SettingsSectionHeading(stringResource(R.string.webdav_auto_sync_interval))
                                SettingsCompactChoices(intervalOptions, interval, onSelect = { value ->
                                    scope.launch { settingsRepository.setWebdavAutoSyncInterval(value) }
                                })
                            }
                        }
                    }
                item {
                    SettingsGroup(
                        title = stringResource(R.string.webdav_auto_strategy_section),
                        subtitle = if (autoSyncEnabled) null else stringResource(R.string.webdav_auto_enable_first),
                        container = false
                    ) {
                        SettingsSwitchRow(
                            title = stringResource(R.string.webdav_auto_wifi_only),
                            description = stringResource(R.string.webdav_auto_wifi_only_desc),
                            icon = AppIcon.CLOUD,
                            checked = wifiOnly,
                            enabled = autoSyncEnabled,
                            onCheckedChange = { scope.launch { settingsRepository.setWebdavAutoSyncWifiOnly(it) } }
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.webdav_auto_custom_strategy),
                            description = stringResource(
                                if (useCustomStrategy) R.string.webdav_auto_custom_strategy_on
                                else R.string.webdav_auto_custom_strategy_off
                            ),
                            icon = AppIcon.TUNE,
                            checked = useCustomStrategy,
                            enabled = autoSyncEnabled,
                            onCheckedChange = { scope.launch { settingsRepository.setWebdavAutoSyncUseCustomStrategy(it) } }
                        )
                        if (useCustomStrategy && autoSyncEnabled) {
                            SettingsSectionHeading(stringResource(R.string.webdav_auto_backup_format))
                            SettingsInlineChoices(formatOptions, backupStrategy, onSelect = { value ->
                                scope.launch { settingsRepository.setWebdavAutoSyncBackupStrategy(value) }
                            })
                        }
                    }
                }
        }
    }
}
