package com.aiexile.animetrack.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.GreetingEffectStyle
import com.aiexile.animetrack.data.NavigationLabelMode
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.StatusBarMode
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.home.GreetingText
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter

@Composable
internal fun NavigationBarSettingsPreview(
    compact: Boolean,
    style: NavigationStyle,
    labels: NavigationLabelMode,
    fab: FabLocation,
    showFavorites: Boolean,
    showTimeline: Boolean,
    showSchedule: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val destinations = buildList {
        add(AppIcon.HOME to R.string.nav_home)
        if (showFavorites) add(AppIcon.FAVORITE to R.string.nav_app_favorites)
        if (showTimeline) add(AppIcon.HISTORY to R.string.nav_timeline)
        if (showSchedule) add(AppIcon.CALENDAR_MONTH to R.string.nav_schedule)
        add(AppIcon.SETTINGS to R.string.nav_settings)
    }
    val position = fab.resolveFor(style)
    SettingsPreviewWindow {
        val frame = Modifier.fillMaxWidth()
            .clip(SquircleShape(13.dp)).background(colors.surfaceContainerLow)
        if (!compact) {
            Row(frame.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.clip(SquircleShape(12.dp))
                        .background(colors.surface).padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    destinations.forEachIndexed { index, (icon, label) ->
                        PreviewDestination(icon, stringResource(label), labels, selected = index == 0)
                    }
                }
                PreviewContentLines(Modifier.weight(1f).padding(12.dp))
            }
        } else {
            Column(frame) {
                Box(Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 10.dp)) {
                    PreviewContentLines(Modifier.align(Alignment.CenterStart).fillMaxWidth(0.55f))
                    if (position != FabLocation.NAV_BAR) {
                        PreviewAddButton(
                            Modifier.align(
                                if (position == FabLocation.TOP_BAR) Alignment.TopEnd else Alignment.BottomEnd
                            ).padding(vertical = 3.dp)
                        )
                    }
                }
                val inset = if (style == NavigationStyle.CAPSULE) 6.dp else 0.dp
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = inset, end = inset, bottom = inset),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f)
                            .clip(SquircleShape(if (style == NavigationStyle.CAPSULE) 24.dp else 0.dp))
                            .background(colors.surface)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        destinations.forEachIndexed { index, (icon, label) ->
                            PreviewDestination(icon, stringResource(label), labels, index == 0, Modifier.weight(1f))
                        }
                    }
                    if (position == FabLocation.NAV_BAR) PreviewAddButton()
                }
            }
        }
    }
}

@Composable
internal fun TopBarSettingsPreview(
    hideOnScroll: Boolean,
    rounded: Boolean,
    followGlass: Boolean,
    adaptiveTint: Boolean,
    statusBar: StatusBarMode,
    style: ChromeStyle
) {
    var simulateScroll by rememberSaveable { mutableStateOf(false) }
    val hidden = simulateScroll && hideOnScroll
    val colors = MaterialTheme.colorScheme
    val effectiveStyle = if (followGlass) style else ChromeStyle.STANDARD
    val bar by animateColorAsState(
        when (effectiveStyle) {
            ChromeStyle.STANDARD -> colors.surface
            ChromeStyle.HAZE -> colors.surface.copy(alpha = 0.82f)
            ChromeStyle.LIQUID_GLASS -> colors.surface.copy(alpha = if (adaptiveTint) 0.83f else 0.56f)
        },
        label = "top bar preview"
    )
    SettingsPreviewWindow(
        actionLabel = if (hideOnScroll) stringResource(
            if (hidden) R.string.settings_preview_reset_scroll else R.string.settings_preview_scroll
        ) else null,
        onAction = { simulateScroll = !simulateScroll }
    ) {
        Column(
            Modifier.fillMaxWidth().clip(SquircleShape(14.dp))
                .background(Brush.horizontalGradient(listOf(colors.surfaceContainerHigh, colors.secondaryContainer))),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val statusBackground = when {
                !hidden -> colors.surface.copy(alpha = 0.35f)
                statusBar == StatusBarMode.SOLID -> colors.surface
                statusBar == StatusBarMode.SCRIM -> colors.surface.copy(alpha = 0.65f)
                else -> Color.Transparent
            }
            Row(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(statusBackground,
                        if (hidden && statusBar == StatusBarMode.SCRIM) Color.Transparent else statusBackground)))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("9:41", style = MaterialTheme.typography.labelSmall)
                Icon(rememberAppIconPainter(AppIcon.BRIGHTNESS_HIGH), null, Modifier.size(12.dp))
            }
            AnimatedVisibility(visible = !hidden) {
                val shape = RoundedCornerShape(if (rounded) 12.dp else 0.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = if (rounded) 5.dp else 0.dp)
                        .clip(shape).background(bar)
                        .border(1.dp, if (effectiveStyle == ChromeStyle.LIQUID_GLASS) colors.surface else Color.Transparent, shape)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.nav_home), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Icon(rememberAppIconPainter(AppIcon.SEARCH), null, Modifier.size(15.dp))
                }
            }
            PreviewContentLines(Modifier.fillMaxWidth(0.68f).padding(horizontal = 10.dp, vertical = 5.dp))
        }
    }
}

@Composable
internal fun GreetingSettingsPreview(greeting: String, style: GreetingEffectStyle) {
    var replay by rememberSaveable { mutableIntStateOf(0) }
    val sample = greeting.ifBlank { stringResource(R.string.settings_preview_greeting) }
    SettingsPreviewWindow(
        actionLabel = if (style == GreetingEffectStyle.NONE) null else stringResource(R.string.settings_preview_replay),
        onAction = { replay++ }
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(SquircleShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            key(sample, style, replay) {
                GreetingText(sample, style, shouldAnimate = true, onAnimated = {})
            }
        }
    }
}

@Composable
private fun PreviewDestination(
    icon: AppIcon,
    label: String,
    mode: NavigationLabelMode,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.onPrimary else colors.onSurfaceVariant
    Column(
        modifier = modifier.clip(SquircleShape(10.dp))
            .background(if (selected) colors.primary else Color.Transparent)
            .padding(horizontal = 1.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (mode != NavigationLabelMode.TEXT_ONLY) {
            Icon(rememberAppIconPainter(icon), label.takeIf { mode == NavigationLabelMode.ICON_ONLY }, Modifier.size(13.dp), tint)
        }
        if (mode != NavigationLabelMode.ICON_ONLY) {
            Text(label, color = tint, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PreviewAddButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            rememberAppIconPainter(AppIcon.ADD), stringResource(R.string.home_add_anime),
            Modifier.size(13.dp), MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun PreviewContentLines(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(colors.outlineVariant))
        Box(Modifier.fillMaxWidth(0.62f).height(4.dp).clip(CircleShape).background(colors.outlineVariant))
        Spacer(Modifier.width(1.dp))
    }
}
