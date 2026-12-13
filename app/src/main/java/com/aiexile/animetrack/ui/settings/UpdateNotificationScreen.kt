package com.aiexile.animetrack.ui.settings

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.aiexile.animetrack.ui.icons.AppIcon
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.aiexile.animetrack.data.notification.NotificationHelper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.dialogBlurBehind
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.auth.UserAuthManager
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.data.notification.UpdateNotificationManager
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.data.network.RetrofitClient
import com.aiexile.animetrack.data.network.UpdatePushSettingsRequest
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.util.TimeZoneHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateNotificationScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit,
    userAuthManager: UserAuthManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enabled by settingsRepository.updateNotificationEnabled
        .collectAsStateWithLifecycle(settingsRepository.cachedUpdateNotificationEnabled())
    val hour by settingsRepository.updateNotificationHour.collectAsStateWithLifecycle(9)
    val minute by settingsRepository.updateNotificationMinute.collectAsStateWithLifecycle(0)

    val isLoggedIn by userAuthManager.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)

    var showTimePicker by remember { mutableStateOf(false) }

    // 搜索定位：高亮目标项并滚动到位
    val highlightKey = rememberSettingsHighlight(Routes.UPDATE_NOTIFICATION)
    val listState = rememberLazyListState()
    val highlightAnchors = mapOf("toggle" to 1, "time" to 2)

    // 只在本机没有选择时继承账号设置，离线改过的开关和时间以本机为准。
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn && !settingsRepository.hasReminderSelection()) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.userAuthApi.getPushSettings()
                }
                if (response.success && response.settings != null) {
                    val settings = response.settings
                    val beijingHour = TimeZoneHelper.utcHourToBeijing(settings.preferredHour)
                    UpdateNotificationManager.configure(
                        context, settings.dailyPushEnabled, beijingHour, settings.preferredMinute, fromCloud = true
                    )
                }
            } catch (e: Exception) {
                // 拉取失败时页面停留在本地设置：留痕以区分「服务端没存」与「本地没拉下来」
                AppLogManager.w("Notification", "拉取服务端推送设置失败", e)
            }
        }
    }

    // 预设时间选项
    data class PresetTime(val hour: Int, val minute: Int, val label: String)
    val presetTimes = listOf(
        PresetTime(9, 0, stringResource(R.string.update_notif_morning_9)),
        PresetTime(12, 0, stringResource(R.string.update_notif_noon_12)),
        PresetTime(19, 0, stringResource(R.string.update_notif_evening_7))
    )
    val isCustomTime = presetTimes.none { it.hour == hour && it.minute == minute }

    // 同步推送设置到后端
    fun syncPushSettingsToServer(pushEnabled: Boolean, dailyPushEnabled: Boolean, beijingHour: Int, beijingMinute: Int) {
        if (!isLoggedIn) return
        scope.launch(Dispatchers.IO) {
            try {
                RetrofitClient.userAuthApi.updatePushSettings(
                    UpdatePushSettingsRequest(
                        pushEnabled = pushEnabled,
                        dailyPushEnabled = dailyPushEnabled,
                        preferredHour = TimeZoneHelper.beijingHourToUtc(beijingHour),
                        preferredMinute = beijingMinute
                    )
                )
            } catch (e: Exception) {
                // 不同步到服务端意味着「换机后推送时间对不上」，必须留痕
                AppLogManager.w("Notification", "同步推送设置到服务端失败", e)
            }
        }
    }

    fun saveReminder(active: Boolean, h: Int, m: Int) {
        UpdateNotificationManager.configure(context, active, h, m)
        syncPushSettingsToServer(active, active, h, m)
    }

    // 自定义时间选择器
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            modifier = Modifier.dialogBlurBehind(),
            shape = SquircleShape(24.dp),
            title = {
                Text(
                    text = stringResource(R.string.update_notif_select_time),
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        saveReminder(enabled, timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.common_ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimePicker = false }
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    var blocked by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        blocked = !NotificationHelper.canPost(context)
    }

    // Android 13+ 通知权限请求
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { blocked = !NotificationHelper.canPost(context) }

    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            )
            if (status != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    AppScaffold(
        title = stringResource(R.string.update_notif_title),
        onBack = onBack
    ) { chrome ->
        // 玻璃档滚动定位需补偿顶栏高度，避免目标项被顶栏遮挡
        LaunchedEffect(highlightKey) {
            highlightAnchors[highlightKey]?.let {
                listState.animateScrollToItem(it, chrome.scrollCompensation)
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(chrome.layout)
                .padding(horizontal = 16.dp),
            contentPadding = chrome.content,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            item {
                SettingsSwitchRow(
                    title = stringResource(R.string.update_notif_anime_update),
                    description = stringResource(R.string.update_notif_anime_update_desc),
                    icon = AppIcon.NOTIFICATIONS,
                    checked = enabled,
                    modifier = Modifier.fillMaxWidth().then(rememberHighlightModifier("toggle", highlightKey)),
                    onCheckedChange = { isChecked ->
                        saveReminder(isChecked, hour, minute)
                        if (isChecked) requestNotificationPermission()
                    }
                )
            }

            if (enabled) {
                item {
                    SettingsGroup(
                        title = stringResource(R.string.update_notif_time),
                        subtitle = stringResource(R.string.update_notif_time_desc),
                        modifier = rememberHighlightModifier("time", highlightKey)
                    ) {
                        val colors = MaterialTheme.colorScheme
                        Text(
                            text = "%02d:%02d".format(hour, minute),
                            modifier = Modifier.fillMaxWidth().clip(SquircleShape(14.dp))
                                .background(colors.primaryContainer).padding(12.dp),
                            style = MaterialTheme.typography.displaySmall,
                            textAlign = TextAlign.Center,
                            color = colors.onPrimaryContainer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetTimes.forEach { preset ->
                                val selected = hour == preset.hour && minute == preset.minute
                                val shape = SquircleShape(12.dp)
                                Text(
                                    text = preset.label,
                                    modifier = Modifier.weight(1f).clip(shape)
                                        .background(if (selected) colors.primary else colors.surface)
                                        .border(1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
                                        .selectable(selected, role = Role.RadioButton) {
                                            saveReminder(enabled, preset.hour, preset.minute)
                                        }
                                        .heightIn(min = 48.dp).padding(8.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.onPrimary else colors.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        SettingsActionCard(
                            title = if (isCustomTime) {
                                stringResource(R.string.update_notif_custom_time_format, hour, minute)
                            } else {
                                stringResource(R.string.update_notif_custom_time)
                            },
                            icon = AppIcon.CALENDAR_CLOCK,
                            onClick = { showTimePicker = true }
                        )
                    }
                }
                if (blocked) {
                    item {
                        SettingsActionCard(
                            title = stringResource(R.string.update_notif_blocked),
                            description = stringResource(R.string.update_notif_open_settings),
                            icon = AppIcon.NOTIFICATIONS,
                            onClick = {
                                val appEnabled = androidx.core.app.NotificationManagerCompat
                                    .from(context).areNotificationsEnabled()
                                val action = if (appEnabled) Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS
                                    else Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                val settings = Intent(action).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    if (appEnabled) putExtra(Settings.EXTRA_CHANNEL_ID, NotificationHelper.CHANNEL_ID)
                                }
                                runCatching { context.startActivity(settings) }.recoverCatching {
                                    context.startActivity(Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    ))
                                }.onFailure { AppLogManager.w("Notification", "无法打开系统通知设置", it) }
                            }
                        )
                    }
                }
            }
        }
    }
}
