package com.aiexile.animetrack.ui.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.ResizeMode.Companion.scaleToBounds
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.chrome.LocalTileEntering
import kotlinx.coroutines.delay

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
internal fun settingsTileBounds(source: SettingsTileTransitionSource?, route: String): Modifier {
    if (source == null) return Modifier
    // 首次点击前就把卡片本身注册为起点，让卡片内容随边界一起展开。
    return with(source.sharedScope) { tileBounds(route, source.visibilityScope, isPage = false) }
}

@OptIn(ExperimentalSharedTransitionApi::class)
private val TileBoundsTransform = BoundsTransform { _, _ ->
    tween(SettingsTileTransitionMillis, easing = TileEasing)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.tileBounds(
    route: String,
    visibility: AnimatedVisibilityScope,
    isPage: Boolean
): Modifier {
    val clip = if (isPage) {
        val radius = visibility.transition.animateDp(
            transitionSpec = { tween(SettingsTileTransitionMillis, easing = TileEasing) },
            label = "settingsTileCorner"
        ) { if (it == EnterExitState.Visible) 0.dp else 22.dp }
        val shape = remember(radius) {
            object : Shape {
                override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
                    SquircleShape(radius.value).createOutline(size, layoutDirection, density)
            }
        }
        OverlayClip(shape)
    } else {
        OverlayClip(RectangleShape)
    }
    return Modifier.sharedBounds(
        sharedContentState = rememberSharedContentState("settings_tile_$route"),
        animatedVisibilityScope = visibility,
        boundsTransform = TileBoundsTransform,
        enter = fadeIn(tween(durationMillis = if (isPage) 220 else 155, delayMillis = if (isPage) 105 else 45)),
        exit = fadeOut(tween(durationMillis = if (isPage) 185 else 165)),
        resizeMode = scaleToBounds(ContentScale.FillBounds),
        clipInOverlayDuringTransition = clip
    )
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
        val bounds = with(sharedScope) { tileBounds(route, visibilityScope, isPage = true) }
        Box(Modifier.fillMaxSize().then(bounds)) {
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
