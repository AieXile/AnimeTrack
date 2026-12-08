package com.aiexile.animetrack.ui.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import com.aiexile.animetrack.ui.components.SquircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R

@Composable
fun SettingsGroup(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    container: Boolean = true,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SettingsSectionHeading(title, subtitle, Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp))
        if (container) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = SquircleShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) { content() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        }
    }
}

@Composable
internal fun SettingsSectionHeading(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun SettingsActionCard(
    title: String,
    icon: AppIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    compact: Boolean = false,
    descriptionAsHint: Boolean = false
) {
    val shape = SquircleShape(18.dp)
    val colors = MaterialTheme.colorScheme
    val hint = description.takeIf { descriptionAsHint }
    val supportingText = description.takeUnless { descriptionAsHint }
    val action = Modifier.clip(shape)
        .background(if (compact) colors.surface else colors.surfaceContainerLow)
        .then(modifier)
        .border(1.dp, if (compact) colors.outlineVariant else Color.Transparent, shape)
        .clickable(role = Role.Button, onClick = onClick)
        .heightIn(min = 64.dp)
    if (compact && supportingText == null) {
        SettingsTileLabel(
            title = title, icon = icon, color = colors.onSurface, description = hint, modifier = action
        )
    } else {
        Box(action.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 14.dp, end = if (hint == null) 14.dp else 36.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsActionIcon(icon)
                SettingsCardLabel(title, supportingText, Modifier.weight(1f))
                Icon(rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT), null, tint = colors.onSurfaceVariant)
            }
            if (hint != null) {
                SettingsDescriptionButton(title, hint, Modifier.align(Alignment.TopEnd).padding(2.dp))
            }
        }
    }
}

@Composable
private fun SettingsActionIcon(icon: AppIcon) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(40.dp).clip(SquircleShape(12.dp)).background(colors.surface),
        contentAlignment = Alignment.Center
    ) {
        Icon(rememberAppIconPainter(icon), null, tint = colors.onSurface)
    }
}

@Composable
internal fun SettingsTileLabel(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: AppIcon? = null,
    description: String? = null,
    reserveHintSpace: Boolean = description != null
) {
    Box(modifier, contentAlignment = if (icon == null) Alignment.Center else Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                start = 8.dp, end = 8.dp, top = if (icon == null && reserveHintSpace) 28.dp else 8.dp, bottom = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) Icon(rememberAppIconPainter(icon), null, Modifier.size(22.dp), tint = color)
            Text(title, color = color, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        }
        if (description != null) {
            SettingsDescriptionButton(
                title = title,
                description = description,
                modifier = Modifier.align(Alignment.TopEnd).padding(2.dp),
                tint = color.copy(alpha = color.alpha * 0.72f)
            )
        }
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: AppIcon? = null,
    showDescription: Boolean = false
) {
    val hint = description.takeUnless { showDescription }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(start = 4.dp, end = if (hint == null) 4.dp else 36.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (icon != null) Icon(rememberAppIconPainter(icon), null, Modifier.size(21.dp))
            SettingsCardLabel(title, description.takeIf { showDescription }, Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        if (hint != null) {
            SettingsDescriptionButton(title, hint, Modifier.align(Alignment.TopEnd).padding(2.dp))
        }
    }
}

@Composable
internal fun SettingsDescriptionButton(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    var visible by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            modifier = Modifier.size(28.dp).combinedClickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = { visible = true },
                onLongClick = { visible = true }
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                rememberAppIconPainter(AppIcon.ERROR),
                stringResource(R.string.settings_show_description, title),
                Modifier.size(15.dp),
                tint = tint
            )
        }
        DropdownMenu(
            expanded = visible,
            onDismissRequest = { visible = false },
            shape = SquircleShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                description,
                modifier = Modifier.widthIn(max = 248.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SettingsCardLabel(title: String, description: String?, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
