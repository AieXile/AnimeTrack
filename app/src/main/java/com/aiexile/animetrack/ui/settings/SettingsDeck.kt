package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import com.aiexile.animetrack.ui.components.settings.SettingsOption
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.chrome.AppScaffoldPadding
import com.aiexile.animetrack.ui.components.settings.SettingsOptionHost
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter

internal data class SettingsSection(val id: String, @param:StringRes val label: Int, val icon: AppIcon)

@Composable
internal fun SettingsDeck(
    chrome: AppScaffoldPadding,
    sections: List<SettingsSection>,
    highlightedSection: String? = null,
    highlightKey: String? = null,
    highlightedItem: Int? = null,
    initialSection: String? = null,
    content: LazyListScope.(String, LazyListState) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(highlightedSection ?: initialSection ?: sections.first().id) }
    val displayed = sections.firstOrNull { it.id == selected }?.id ?: sections.first().id
    val holder = rememberSaveableStateHolder()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(highlightedSection, highlightKey) {
        if (highlightedSection != null && highlightedSection != displayed) {
            focusManager.clearFocus()
            selected = highlightedSection
        }
    }
    SettingsOptionHost(Modifier.fillMaxSize(), chrome.topInset, chrome.bottomInset, chrome.sources) {
        Column(
            modifier = Modifier.fillMaxSize().then(chrome.layout).padding(top = chrome.content.calculateTopPadding()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (sections.size > 1) DeckTabs(
                sections = sections,
                selected = displayed,
                onSelect = {
                    if (it != displayed) {
                        focusManager.clearFocus()
                        selected = it
                    }
                },
                modifier = Modifier.widthIn(max = 800.dp).padding(horizontal = 16.dp, vertical = 8.dp)
            )
            AnimatedContent(
                targetState = displayed,
                modifier = Modifier.weight(1f).widthIn(max = 800.dp).fillMaxWidth().clipToBounds(),
                transitionSpec = {
                    val previous = sections.indexOfFirst { it.id == initialState }
                    val next = sections.indexOfFirst { it.id == targetState }
                    val direction = if (next > previous) SlideDirection.Start else SlideDirection.End
                    slideIntoContainer(direction, animationSpec = tween(260)) togetherWith
                        slideOutOfContainer(direction, animationSpec = tween(260))
                },
                label = "settings section"
            ) { sectionId ->
                holder.SaveableStateProvider(sectionId) {
                    val list = rememberLazyListState()
                    val isCurrent = sectionId == displayed
                    LaunchedEffect(isCurrent, highlightedSection, highlightKey, highlightedItem) {
                        if (isCurrent && sectionId == highlightedSection && highlightedItem != null) {
                            list.scrollToItem(highlightedItem)
                        }
                    }
                    LazyColumn(
                        state = list,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp, top = 8.dp,
                            bottom = chrome.content.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) { content(sectionId, list) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeckTabs(
    sections: List<SettingsSection>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier
) {
    BoxWithConstraints(modifier.fillMaxWidth().selectableGroup()) {
        val fontScale = LocalDensity.current.fontScale
        val minimumTabWidth = 62.dp * fontScale.coerceAtLeast(1f)
        val columns = (maxWidth / minimumTabWidth).toInt().coerceIn(1, sections.size)
        val tileWidth = with(LocalDensity.current) {
            // Round down in pixels so equal-width cells and the gaps fit the same row.
            ((constraints.maxWidth - 6.dp.roundToPx() * (columns - 1)) / columns).toDp()
        }
        FlowRow(
            maxItemsInEachRow = columns,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sections.forEach { section ->
                val active = selected == section.id
                val colors = MaterialTheme.colorScheme
                val background = if (active) colors.primary else colors.surfaceContainerLow
                val color = if (active) colors.onPrimary else colors.onSurfaceVariant
                val shape = SquircleShape(16.dp)
                Column(
                    modifier = Modifier.width(tileWidth).fillMaxRowHeight()
                        .clip(shape)
                        .background(background)
                        .border(1.dp, if (active) colors.primary else Color.Transparent, shape)
                        .selectable(active, role = Role.Tab) { onSelect(section.id) }
                        .heightIn(min = 58.dp)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Icon(rememberAppIconPainter(section.icon), null, Modifier.size(19.dp), tint = color)
                    Text(
                        stringResource(section.label),
                        color = color,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsTileGrid(
    preferredColumns: Int,
    minimumCellWidth: Dp = 88.dp,
    spacing: Dp = 8.dp,
    content: @Composable (Modifier) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val minimumColumn = minimumCellWidth * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val columns = ((maxWidth + spacing) / (minimumColumn + spacing)).toInt().coerceIn(1, preferredColumns)
        val width = with(LocalDensity.current) {
            ((constraints.maxWidth - spacing.roundToPx() * (columns - 1)) / columns).toDp()
        }
        FlowRow(
            maxItemsInEachRow = columns,
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) { content(Modifier.width(width).fillMaxRowHeight()) }
    }
}

@Composable
internal fun SettingsCheckTile(
    title: String,
    icon: AppIcon,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val shape = SquircleShape(18.dp)
    val selected = checked && enabled
    val ink = when {
        !enabled -> colors.onSurfaceVariant.copy(alpha = 0.55f)
        selected -> colors.onPrimaryContainer
        else -> colors.onSurface
    }
    SettingsTileLabel(
        title = title,
        icon = icon,
        color = ink,
        description = description,
        modifier = Modifier.clip(shape)
            .background(if (selected) colors.primaryContainer else colors.surface)
            .then(modifier)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) colors.primary else colors.outlineVariant,
                shape
            )
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 64.dp)
    )
}

@Composable
internal fun <T> SettingsInlineChoices(
    options: List<SettingsOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            val active = option.value == selected
            val colors = MaterialTheme.colorScheme
            val shape = SquircleShape(14.dp)
            val foreground = when {
                !option.enabled -> colors.onSurfaceVariant.copy(alpha = 0.55f)
                active -> colors.onPrimary
                else -> colors.onSurface
            }
            Box(
                modifier = Modifier.fillMaxWidth().clip(shape)
                    .background(if (active) colors.primary else colors.surface)
                    .border(1.dp, if (active) colors.primary else Color.Transparent, shape)
                    .selectable(active, enabled = option.enabled, role = Role.RadioButton) { onSelect(option.value) }
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    option.label,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp),
                    color = foreground,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
                option.supportingText?.let {
                    SettingsDescriptionButton(
                        title = option.label,
                        description = it,
                        modifier = Modifier.align(Alignment.TopEnd).padding(2.dp),
                        tint = foreground
                    )
                }
            }
        }
    }
}

@Composable
internal fun <T> SettingsCompactChoices(
    options: List<SettingsOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val reserveHintSpace = options.any { it.supportingText != null }
    Column(modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SettingsTileGrid(options.size) { tile ->
            options.forEach { option ->
                val active = option.value == selected
                val shape = SquircleShape(12.dp)
                val fill = if (active) colors.primary else colors.surface
                val ink = when {
                    !option.enabled -> (if (active) colors.onPrimary else colors.onSurfaceVariant).copy(alpha = 0.55f)
                    active -> colors.onPrimary
                    else -> colors.onSurface
                }
                SettingsTileLabel(
                    title = option.label,
                    color = ink,
                    description = option.supportingText,
                    reserveHintSpace = reserveHintSpace,
                    modifier = tile.clip(shape).background(fill)
                        .border(1.dp, if (active) colors.primary else colors.outlineVariant, shape)
                        .selectable(active, enabled = option.enabled, role = Role.RadioButton) { onSelect(option.value) }
                        .heightIn(min = 48.dp)
                )
            }
        }
    }
}
