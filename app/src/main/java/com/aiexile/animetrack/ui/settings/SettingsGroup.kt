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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.aiexile.animetrack.ui.components.SquircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsGroup(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SettingsSectionHeading(title, subtitle, Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp))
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
    compact: Boolean = false
) {
    val shape = SquircleShape(18.dp)
    val colors = MaterialTheme.colorScheme
    val action = Modifier.clip(shape)
        .background(if (compact) colors.surface else colors.surfaceContainerLow)
        .then(modifier)
        .border(1.dp, if (compact) colors.outlineVariant else Color.Transparent, shape)
        .clickable(role = Role.Button, onClick = onClick)
        .heightIn(min = 64.dp)
        .padding(horizontal = 14.dp, vertical = 10.dp)
    if (compact) {
        Column(action, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsActionIcon(icon)
            SettingsCardLabel(title, description, Modifier)
        }
    } else {
        Row(
            modifier = action.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsActionIcon(icon)
            SettingsCardLabel(title, description, Modifier.weight(1f))
            Icon(
                rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT),
                contentDescription = null,
                tint = colors.onSurfaceVariant
            )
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
internal fun SettingsToggleCard(
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: AppIcon? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SquircleShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .then(modifier)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 64.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) Icon(rememberAppIconPainter(icon), null, Modifier.size(21.dp))
        SettingsCardLabel(title, description, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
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
