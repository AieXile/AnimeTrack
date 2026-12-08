package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter

internal data class ClassicSettingsEntry(
    val id: String,
    val title: String,
    val icon: AppIcon,
    val subtitle: String? = null,
    val showBadge: Boolean = false,
    val onClick: () -> Unit
)

internal fun LazyListScope.classicSettingsEntries(entries: List<ClassicSettingsEntry>) {
    items(entries, key = { it.id }) { entry -> ClassicSettingsCard(entry) }
}

/** 正式版 v1.0.0 的单列入口卡片。 */
@Composable
private fun ClassicSettingsCard(entry: ClassicSettingsEntry) {
    val colors = MaterialTheme.colorScheme
    val shape = SquircleShape(16.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .shadow(2.dp, shape, spotColor = colors.outlineVariant)
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = entry.onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(rememberAppIconPainter(entry.icon), null, Modifier.size(24.dp), tint = colors.primary)
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(
                entry.title,
                color = colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            entry.subtitle?.let { subtitle ->
                Text(
                    subtitle,
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (entry.showBadge) {
            Box(Modifier.padding(end = 6.dp).size(8.dp).background(colors.error, CircleShape))
        }
        Icon(
            rememberAppIconPainter(AppIcon.KEYBOARD_ARROW_RIGHT),
            null,
            Modifier.size(24.dp),
            tint = colors.outline
        )
    }
}
