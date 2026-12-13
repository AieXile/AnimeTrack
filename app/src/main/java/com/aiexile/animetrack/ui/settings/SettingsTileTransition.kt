package com.aiexile.animetrack.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import com.aiexile.animetrack.ui.components.chrome.LocalTileEntering
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry

internal const val SettingsTileRouteKey = "settings_tile_route"
internal const val SettingsTileTransitionMillis = 360
private val TileEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

@OptIn(ExperimentalSharedTransitionApi::class)
internal class SettingsTileTransitionSource(
    val sharedScope: SharedTransitionScope,
    val visibilityScope: AnimatedVisibilityScope,
    val entry: NavBackStackEntry
) {
    fun select(route: String?) {
        entry.savedStateHandle[SettingsTileRouteKey] = route
    }
}

internal val LocalSettingsTileTransition = staticCompositionLocalOf<SettingsTileTransitionSource?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun BoxScope.SettingsTileAnchor(source: SettingsTileTransitionSource?, route: String) {
    if (source != null) {
        SettingsTileSurface(source.sharedScope, source.visibilityScope, route, isPage = false)
    }
}

// 只有卡片底色进入共享层。两页正文保持原尺寸，由导航层交叉淡入淡出。
// sharedElement 始终绘制进入端，因此正向和返回分别使用各自的进入进度。
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BoxScope.SettingsTileSurface(
    shared: SharedTransitionScope,
    visibility: AnimatedVisibilityScope,
    route: String,
    isPage: Boolean
) {
    val color = MaterialTheme.colorScheme.surfaceContainerLow
    val state = with(shared) { rememberSharedContentState("settings_tile_$route") }
    val progress = visibility.transition.animateFloat(
        transitionSpec = { tween(SettingsTileTransitionMillis, easing = LinearEasing) },
        label = "settingsTileSurface"
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    val bounds = with(shared) {
        Modifier.sharedElement(
            sharedContentState = state,
            animatedVisibilityScope = visibility,
            boundsTransform = BoundsTransform { _, _ -> tween(SettingsTileTransitionMillis, easing = TileEasing) }
        )
    }
    Spacer(Modifier.matchParentSize().then(bounds).drawBehind {
        if (state.isMatchFound && shared.isTransitionActive) {
            val t = progress.value
            val corner = 22.dp.toPx() * if (isPage) 1f - t else t
            drawRoundRect(color, cornerRadius = CornerRadius(corner), alpha = 2f * t * (1f - t))
        }
    })
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun SettingsTilePage(
    entry: NavBackStackEntry,
    previousEntry: NavBackStackEntry?,
    sharedScope: SharedTransitionScope,
    visibilityScope: AnimatedVisibilityScope,
    content: @Composable () -> Unit
) {
    val route = entry.destination.route
    val fromTile = remember(entry) {
        route != null && previousEntry?.savedStateHandle?.get<String>(SettingsTileRouteKey) == route
    }
    if (fromTile && route != null) {
        val entering = remember(visibilityScope) {
            { visibilityScope.transition.currentState == EnterExitState.PreEnter }
        }
        Box(Modifier.fillMaxSize()) {
            SettingsTileSurface(sharedScope, visibilityScope, route, isPage = true)
            CompositionLocalProvider(LocalTileEntering provides entering) { content() }
        }
    } else {
        content()
    }
}

@Composable
internal fun rememberSettingsTileEntranceScale(
    playEntrance: Boolean,
    startEntrance: Boolean,
    delayMillis: Long
): State<Float> {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(startEntrance) {
        if (startEntrance) {
            delay(delayMillis)
            started = true
        }
    }
    return animateFloatAsState(
        targetValue = if (playEntrance && !started) 0.9f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "settingsTileEntranceScale"
    )
}
