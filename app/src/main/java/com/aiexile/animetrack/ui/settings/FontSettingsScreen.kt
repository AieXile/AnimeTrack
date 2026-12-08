package com.aiexile.animetrack.ui.settings

import kotlinx.coroutines.CoroutineScope
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.AppLanguage
import com.aiexile.animetrack.data.FontFamilyType
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.data.font.DeviceFontSelection
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import kotlinx.coroutines.launch

@Composable
internal fun TypographySettings(
    settingsRepository: SettingsRepository,
    onOpenDeviceFontPicker: () -> Unit,
    highlightKey: String?,
    scope: CoroutineScope
) {
    val context = LocalContext.current

    val fontFamily by settingsRepository.fontFamilyFlow.collectAsStateWithLifecycle(initialValue = FontFamilyType.SYSTEM.name)
    val deviceFontSelection by settingsRepository.deviceFontSelectionFlow.collectAsStateWithLifecycle(
        initialValue = DeviceFontSelection()
    )
    val appLanguage by settingsRepository.appLanguageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.SIMPLIFIED_CHINESE.name)

    val currentFontType = remember(fontFamily) {
        val parsed = runCatching { FontFamilyType.valueOf(fontFamily) }
            .getOrDefault(FontFamilyType.SYSTEM)
        // 旧 CUSTOM 已迁移到本机字体；迁移尚未完成的首帧也按本机字体展示
        if (parsed == FontFamilyType.CUSTOM) FontFamilyType.DEVICE else parsed
    }
    val currentLanguage = remember(appLanguage) {
        runCatching { AppLanguage.valueOf(appLanguage) }.getOrDefault(AppLanguage.SIMPLIFIED_CHINESE)
    }

    val systemFontDesc = stringResource(R.string.font_system_default_desc)
    val misansFontDesc = stringResource(R.string.font_misans_desc)
    val deviceFontNotSelectedDesc = stringResource(R.string.font_device_not_selected)
    val deviceFontDisplayName = deviceFontSelection.familyName.takeIf { it.isNotBlank() }

    // 字体候选：旧「自定义字体」已合并进本机字体，不再单独展示
    val fontOptions = FontFamilyType.entries
        .filterNot { it == FontFamilyType.CUSTOM }
        .map { type ->
            SettingsOption(
                value = type,
                label = type.displayName,
                supportingText = when (type) {
                    FontFamilyType.SYSTEM -> systemFontDesc
                    FontFamilyType.MISANS -> misansFontDesc
                    FontFamilyType.DEVICE -> deviceFontDisplayName ?: deviceFontNotSelectedDesc
                    FontFamilyType.CUSTOM -> deviceFontDisplayName ?: deviceFontNotSelectedDesc
                },
                enabled = type != FontFamilyType.DEVICE || deviceFontSelection.isConfigured
            )
        }
    val languageOptions = AppLanguage.entries.map {
        SettingsOption(value = it, label = it.displayName)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsGroup(
            title = stringResource(R.string.font_title),
            modifier = rememberHighlightModifier("font", highlightKey)
        ) {
            Text(
                text = stringResource(R.string.settings_type_sample),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(8.dp)
            )
            SettingsInlineChoices(
                options = fontOptions,
                selected = currentFontType,
                onSelect = { scope.launch { settingsRepository.setFontFamily(it) } }
            )
            SettingsActionCard(
                title = stringResource(R.string.font_device_title),
                description = deviceFontDisplayName ?: deviceFontNotSelectedDesc,
                icon = AppIcon.FONT_DOWNLOAD,
                onClick = onOpenDeviceFontPicker,
                modifier = rememberHighlightModifier("device_font", highlightKey)
            )
        }
        SettingsGroup(
            title = stringResource(R.string.font_language_title),
            modifier = rememberHighlightModifier("language", highlightKey)
        ) {
            SettingsCompactChoices(
                options = languageOptions,
                selected = currentLanguage,
                onSelect = { language ->
                    if (currentLanguage != language) {
                        scope.launch {
                            settingsRepository.setAppLanguage(language)
                            (context as? android.app.Activity)?.recreate()
                        }
                    }
                }
            )
        }
    }
}
