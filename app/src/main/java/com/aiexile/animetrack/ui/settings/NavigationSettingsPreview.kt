package com.aiexile.animetrack.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.GreetingEffectStyle
import com.aiexile.animetrack.data.NavigationLabelMode
import com.aiexile.animetrack.data.NavigationStyle
import com.aiexile.animetrack.data.StatusBarMode
import com.aiexile.animetrack.ui.components.BottomNavItem
import com.aiexile.animetrack.ui.components.LiquidGlassKind
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.bottomNavItems
import com.aiexile.animetrack.ui.components.chrome.LocalAdvancedBlurConfig
import com.aiexile.animetrack.ui.components.liquidGlassSpec
import com.aiexile.animetrack.ui.home.GreetingText
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.onboarding.MiniPhonePreview

@Composable
internal fun NavigationBarSettingsPreview(
    compact: Boolean,
    style: NavigationStyle,
    labels: NavigationLabelMode,
    fab: FabLocation,
    showFavorites: Boolean,
    showTimeline: Boolean,
    showSchedule: Boolean,
    chromeStyle: ChromeStyle,
    greeting: String,
    showSearch: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val destinations = bottomNavItems.filter {
        when (it) {
            BottomNavItem.Favorites -> showFavorites
            BottomNavItem.Timeline -> showTimeline
            BottomNavItem.Schedule -> showSchedule
            else -> true
        }
    }
    val position = fab.resolveFor(style)
    SettingsPreviewWindow {
        if (compact) {
            MiniPhonePreview(
                navigationStyle = style,
                labelMode = labels,
                chromeStyle = chromeStyle,
                height = 224.dp,
                modifier = Modifier.fillMaxWidth(),
                items = destinations,
                fabLocation = position,
                header = {
                    PreviewHomeHeader(greeting, showSearch, Modifier.padding(end = if (position == FabLocation.TOP_BAR) 36.dp else 0.dp))
                    PreviewHomeActions()
                }
            ) { PreviewHomeCards(Modifier.fillMaxSize().padding(bottom = 4.dp)) }
        } else {
            Row(
                Modifier.fillMaxWidth().clip(SquircleShape(14.dp)).background(colors.surfaceContainerLow)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.clip(SquircleShape(12.dp)).background(colors.surface).padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    destinations.forEach { item ->
                        val selected = item == BottomNavItem.Home
                        val tint = if (selected) colors.primary else colors.onSurfaceVariant
                        val label = stringResource(item.titleRes)
                        Column(
                            modifier = Modifier.background(
                                if (selected) colors.secondaryContainer else Color.Transparent, SquircleShape(8.dp)
                            ).padding(horizontal = 4.dp, vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (labels != NavigationLabelMode.TEXT_ONLY) {
                                Icon(
                                    rememberAppIconPainter(if (selected) item.selectedIcon else item.icon),
                                    label.takeIf { labels == NavigationLabelMode.ICON_ONLY },
                                    Modifier.size(14.dp), tint
                                )
                            }
                            if (labels != NavigationLabelMode.ICON_ONLY) {
                                Text(label, color = tint, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    PreviewHomeHeader(greeting, showSearch)
                    PreviewHomeCards(Modifier.fillMaxWidth().height(101.dp))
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
    style: ChromeStyle,
    greeting: String,
    showSearch: Boolean
) {
    var simulateScroll by rememberSaveable { mutableStateOf(false) }
    val hidden = simulateScroll && hideOnScroll
    val colors = MaterialTheme.colorScheme
    val effectiveStyle = if (followGlass) style else ChromeStyle.STANDARD
    val bar = when (effectiveStyle) {
        ChromeStyle.STANDARD -> colors.surface
        ChromeStyle.HAZE -> colors.surfaceContainerHigh.copy(alpha = LocalAdvancedBlurConfig.current.backgroundColorAlpha)
            .compositeOver(colors.surfaceContainerLow)
        ChromeStyle.LIQUID_GLASS -> {
            val spec = liquidGlassSpec(LiquidGlassKind.Bar)
            val backdrop = if (adaptiveTint) colors.surfaceContainerHighest else colors.surfaceContainerLow
            spec.containerColor.compositeOver(backdrop)
        }
    }
    val shape = RoundedCornerShape(bottomStart = if (rounded) 18.dp else 0.dp, bottomEnd = if (rounded) 18.dp else 0.dp)
    SettingsPreviewWindow(
        actionLabel = if (hideOnScroll) stringResource(
            if (hidden) R.string.settings_preview_reset_scroll else R.string.settings_preview_scroll
        ) else null,
        onAction = { simulateScroll = !simulateScroll }
    ) {
        Column(
            Modifier.fillMaxWidth().clip(SquircleShape(15.dp)).background(colors.surfaceContainerLow)
        ) {
            val statusBackground = when (statusBar) {
                StatusBarMode.SOLID -> colors.surface
                StatusBarMode.SCRIM -> colors.surface.copy(alpha = 0.8f)
                else -> Color.Transparent
            }
            val headerBackground = if (hidden && statusBar == StatusBarMode.SCRIM) {
                Modifier.background(Brush.verticalGradient(listOf(statusBackground, statusBackground.copy(alpha = 0f))))
            } else {
                Modifier.background(if (hidden) statusBackground else bar)
            }
            Column(
                Modifier.fillMaxWidth().clip(if (hidden) RoundedCornerShape(0.dp) else shape)
                    .then(headerBackground)
                    .then(
                        if (!hidden && effectiveStyle == ChromeStyle.LIQUID_GLASS && rounded) {
                            Modifier.border(1.dp, colors.surface.copy(alpha = 0.72f), shape)
                        } else Modifier
                    )
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("9:41", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("5G", style = MaterialTheme.typography.labelSmall)
                        Box(
                            Modifier.clip(SquircleShape(3.dp)).background(colors.onSurface)
                                .padding(horizontal = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("77", color = colors.surface, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                AnimatedVisibility(visible = !hidden) { PreviewHomeHeader(greeting, showSearch) }
            }
            PreviewHomeActions()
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
private fun PreviewHomeHeader(greeting: String, showSearch: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            greeting.ifBlank { "Hello" },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showSearch) {
            Icon(rememberAppIconPainter(AppIcon.SEARCH), null, Modifier.size(18.dp), tint = colors.onSurface)
        }
    }
}

@Composable
private fun PreviewHomeActions() {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            rememberAppIconPainter(AppIcon.ACCOUNT_CIRCLE), null,
            Modifier.size(21.dp).background(colors.secondaryContainer, CircleShape), tint = colors.onSecondaryContainer
        )
        Icon(rememberAppIconPainter(AppIcon.LIST_ARROW), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
    }
}

@Composable
private fun PreviewHomeCards(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = SquircleShape(10.dp)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        val gradients = listOf(
            colors.primaryContainer to colors.tertiaryContainer,
            colors.secondaryContainer to colors.surfaceVariant,
            colors.tertiaryContainer to colors.secondaryContainer
        )
        gradients.forEach { (start, end) ->
            Column(
                Modifier.weight(1f).fillMaxHeight().clip(shape)
                    .background(colors.surface).border(0.5.dp, colors.outlineVariant, shape)
            ) {
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .background(Brush.linearGradient(listOf(start, end)))
                )
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(Modifier.fillMaxWidth(0.72f).height(4.dp).background(colors.onSurfaceVariant, CircleShape))
                    Box(Modifier.fillMaxWidth(0.42f).height(3.dp).background(colors.outlineVariant, CircleShape))
                }
            }
        }
    }
}
