package com.aiexile.animetrack.ui.settings

import kotlinx.coroutines.flow.first
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.model.ProxyType
import com.aiexile.animetrack.ui.components.AppOutlinedTextField
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.components.dialogBlurBehind
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.navigation.Routes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BangumiProxyScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Bangumi 镜像数据源：对所有用户开放，开关直接生效
    val mirrorEnabled by settingsRepository.bangumiMirrorEnabledFlow.collectAsStateWithLifecycle(initialValue = false)

    // Bangumi 反向代理
    val proxyEnabled by settingsRepository.bangumiProxyEnabledFlow.collectAsStateWithLifecycle(initialValue = false)
    val proxyHost by settingsRepository.bangumiProxyHostFlow.collectAsStateWithLifecycle(initialValue = SettingsRepository.DEFAULT_BANGUMI_PROXY_HOST)

    // 网络代理（WEB / SOCKS5）
    val httpProxyEnabled by settingsRepository.httpProxyEnabledFlow.collectAsStateWithLifecycle(initialValue = false)
    val httpProxyHost by settingsRepository.httpProxyHostFlow.collectAsStateWithLifecycle(initialValue = SettingsRepository.DEFAULT_HTTP_PROXY_HOST)
    val httpProxyPort by settingsRepository.httpProxyPortFlow.collectAsStateWithLifecycle(initialValue = SettingsRepository.DEFAULT_HTTP_PROXY_PORT)
    val httpProxyType by settingsRepository.httpProxyTypeFlow.collectAsStateWithLifecycle(initialValue = ProxyType.HTTP)
    val httpProxyUsername by settingsRepository.httpProxyUsernameFlow.collectAsStateWithLifecycle(initialValue = SettingsRepository.DEFAULT_HTTP_PROXY_USERNAME)
    val httpProxyPassword by settingsRepository.httpProxyPasswordFlow.collectAsStateWithLifecycle(initialValue = SettingsRepository.DEFAULT_HTTP_PROXY_PASSWORD)

    var showBangumiHostDialog by remember { mutableStateOf(false) }
    var bangumiHostInput by remember { mutableStateOf("") }

    // 表单本地输入态：失焦时保存到 DataStore，避免逐字符异步写导致的回显延迟与光标跳动
    var serverInput by remember { mutableStateOf("") }
    var portInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        serverInput = settingsRepository.httpProxyHost
        portInput = if (settingsRepository.httpProxyPort > 0) settingsRepository.httpProxyPort.toString() else ""
        usernameInput = settingsRepository.httpProxyUsername
        passwordInput = settingsRepository.httpProxyPassword
    }
    val portInvalid = portInput.isNotEmpty() &&
        (portInput.toIntOrNull() == null || portInput.toIntOrNull() !in 1..65535)

    // 代理协议：从两行单选收成一行当前值 + 选项弹层，描述进菜单副文案
    val proxyTypeOptions = listOf(
        SettingsOption(
            value = ProxyType.HTTP,
            label = stringResource(R.string.bangumi_proxy_protocol_web),
            supportingText = stringResource(R.string.bangumi_proxy_protocol_web_desc)
        ),
        SettingsOption(
            value = ProxyType.SOCKS5,
            label = stringResource(R.string.bangumi_proxy_protocol_socks5),
            supportingText = stringResource(R.string.bangumi_proxy_protocol_socks5_desc)
        )
    )

    // 搜索定位：高亮目标分组并滚动到位
    val highlightKey = rememberSettingsHighlight(Routes.BANGUMI_PROXY)
    var tmdbInput by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(highlightKey) {
        if (highlightKey == "tmdb") tmdbInput = settingsRepository.tmdbApiKey.first().orEmpty()
    }
    tmdbInput?.let { initialValue ->
        TmdbApiKeyDialog(
            initialValue = initialValue,
            onDismiss = { tmdbInput = null },
            onSave = { key -> scope.launch { settingsRepository.setTmdbApiKey(key) } }
        )
    }
    val highlightedSection = when (highlightKey) {
        "tmdb", "mirror", "reverse_proxy" -> "sources"
        "http_proxy" -> "proxy"
        else -> null
    }

    AppScaffold(title = stringResource(R.string.settings_proxy), onBack = onBack) { chrome ->
        SettingsDeck(
            chrome,
            listOf(
                SettingsSection("sources", R.string.settings_deck_sources, AppIcon.CLOUD),
                SettingsSection("proxy", R.string.settings_deck_proxy, AppIcon.TUNE)
            ),
            highlightedSection,
            highlightKey,
            highlightedItem = if (highlightKey == "reverse_proxy") 2 else null
        ) { section, _ ->
            when (section) {
                "sources" -> {
                    item {
                        SettingsActionCard(
                            title = stringResource(R.string.settings_tmdb_short),
                            icon = AppIcon.KEY,
                            onClick = { scope.launch { tmdbInput = settingsRepository.tmdbApiKey.first().orEmpty() } },
                            modifier = rememberHighlightModifier("tmdb", highlightKey),
                            description = stringResource(R.string.settings_tmdb_status_hint)
                        )
                    }

                    item {
                        SettingsGroup(
                            title = stringResource(R.string.bangumi_mirror_group),
                            modifier = rememberHighlightModifier("mirror", highlightKey),
                            container = false
                        ) {
                            SettingsSwitchRow(
                                icon = AppIcon.CLOUD_DOWNLOAD,
                                title = stringResource(R.string.bangumi_mirror_enable),
                                description = stringResource(R.string.bangumi_mirror_desc),
                                checked = mirrorEnabled,
                                onCheckedChange = { scope.launch { settingsRepository.setBangumiMirrorEnabled(it) } }
                            )
                        }
                    }

                    item {
                        SettingsGroup(
                            title = stringResource(R.string.bangumi_proxy_reverse_group),
                            modifier = rememberHighlightModifier("reverse_proxy", highlightKey)
                        ) {
                            Column {
                                HostItem(
                                    host = proxyHost,
                                    onClick = {
                                        bangumiHostInput = proxyHost
                                        showBangumiHostDialog = true
                                    }
                                )
                                SettingsSwitchRow(
                                    icon = AppIcon.LINK,
                                    title = stringResource(R.string.bangumi_proxy_enable_reverse),
                                    description = if (proxyHost.isBlank()) {
                                        stringResource(R.string.bangumi_proxy_set_address_first)
                                    } else {
                                        stringResource(R.string.bangumi_proxy_reverse_desc, proxyHost)
                                    },
                                    checked = proxyEnabled,
                                    onCheckedChange = { scope.launch { settingsRepository.setBangumiProxyEnabled(it) } }
                                )
                            }
                        }
                    }
                }
                "proxy" -> {
                    item {
                        SettingsGroup(
                            title = stringResource(R.string.bangumi_proxy_http_group),
                            modifier = rememberHighlightModifier("http_proxy", highlightKey)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingsSwitchRow(
                                    icon = AppIcon.TUNE,
                                    title = stringResource(R.string.bangumi_proxy_enable_http),
                                    description = if (httpProxyHost.isBlank() || httpProxyPort !in 1..65535) {
                                        stringResource(R.string.bangumi_proxy_set_address_first)
                                    } else {
                                        stringResource(R.string.bangumi_proxy_http_desc, "${httpProxyHost}:${httpProxyPort}")
                                    },
                                    checked = httpProxyEnabled,
                                    onCheckedChange = { scope.launch { settingsRepository.setHttpProxyEnabled(it) } }
                                )


                                SettingsSectionHeading(stringResource(R.string.bangumi_proxy_protocol_title))
                                SettingsInlineChoices(
                                    options = proxyTypeOptions,
                                    selected = httpProxyType,
                                    onSelect = { type ->
                                        scope.launch { settingsRepository.setHttpProxyType(type) }
                                    }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                AppOutlinedTextField(
                                    value = serverInput,
                                    onValueChange = { serverInput = it },
                                    label = { Text(stringResource(R.string.bangumi_proxy_server)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focus ->
                                            if (!focus.isFocused && serverInput != settingsRepository.httpProxyHost) {
                                                scope.launch { settingsRepository.setHttpProxyHost(serverInput) }
                                            }
                                        }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                AppOutlinedTextField(
                                    value = portInput,
                                    onValueChange = { portInput = it.filter(Char::isDigit).take(5) },
                                    label = { Text(stringResource(R.string.bangumi_proxy_port)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    isError = portInvalid,
                                    supportingText = if (portInvalid) {
                                        { Text(stringResource(R.string.bangumi_proxy_port_invalid)) }
                                    } else {
                                        null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focus ->
                                            if (!focus.isFocused) {
                                                val port = portInput.toIntOrNull()
                                                val newPort = when {
                                                    portInput.isEmpty() -> 0
                                                    port != null && port in 1..65535 -> port
                                                    else -> return@onFocusChanged // 非法非空输入不保存
                                                }
                                                if (newPort != settingsRepository.httpProxyPort) {
                                                    scope.launch { settingsRepository.setHttpProxyPort(newPort) }
                                                }
                                            }
                                        }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                AppOutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = { usernameInput = it },
                                    label = { Text(stringResource(R.string.bangumi_proxy_username)) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focus ->
                                            if (!focus.isFocused && usernameInput != settingsRepository.httpProxyUsername) {
                                                scope.launch { settingsRepository.setHttpProxyUsername(usernameInput) }
                                            }
                                        }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                AppOutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text(stringResource(R.string.bangumi_proxy_password)) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focus ->
                                            if (!focus.isFocused && passwordInput != settingsRepository.httpProxyPassword) {
                                                scope.launch { settingsRepository.setHttpProxyPassword(passwordInput) }
                                            }
                                        }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                ShareItem(
                                    enabled = httpProxyHost.isNotBlank() && httpProxyPort in 1..65535,
                                    onClick = {
                                        val scheme = if (httpProxyType == ProxyType.SOCKS5) "socks5" else "http"
                                        val shareText = buildString {
                                            append(scheme).append("://")
                                            if (httpProxyUsername.isNotBlank()) {
                                                append(httpProxyUsername)
                                                if (httpProxyPassword.isNotBlank()) append(":").append(httpProxyPassword)
                                                append("@")
                                            }
                                            append(httpProxyHost).append(":").append(httpProxyPort)
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, null))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBangumiHostDialog) {
        AlertDialog(
            onDismissRequest = { showBangumiHostDialog = false },
            modifier = Modifier.dialogBlurBehind(),
            shape = SquircleShape(24.dp),
            title = { Text(stringResource(R.string.bangumi_proxy_dialog_title)) },
            text = {
                AppOutlinedTextField(
                    value = bangumiHostInput,
                    onValueChange = { bangumiHostInput = it },
                    label = { Text(stringResource(R.string.bangumi_proxy_domain)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            settingsRepository.setBangumiProxyHost(bangumiHostInput)
                        }
                        showBangumiHostDialog = false
                    }
                ) { Text(stringResource(R.string.common_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showBangumiHostDialog = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }
}

@Composable
private fun HostItem(
    host: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.bangumi_proxy_domain_label),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = host.ifBlank { stringResource(R.string.common_not_set) },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onClick) { Text(stringResource(R.string.bangumi_proxy_modify)) }
    }
}

/** 分享代理配置入口行 */
@Composable
private fun ShareItem(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(
            icon = AppIcon.SHARE,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = stringResource(R.string.bangumi_proxy_share),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        )
    }
}
