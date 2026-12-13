package com.aiexile.animetrack.ui.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.ResizeMode
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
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
internal fun BoxScope.SettingsTileAnchor(source: SettingsTileTransitionSource?, route: String) {
    if (source == null) return
    // 只提供卡片的位置，原卡片留在设置页，避免转场中重复绘制卡片内容。
    with(source.sharedScope) {
        Spacer(Modifier.matchParentSize().sharedBounds(
            sharedContentState = rememberSharedContentState("settings_tile_$route"),
            animatedVisibilityScope = source.visibilityScope,
            boundsTransform = TileBoundsTransform,
            enter = EnterTransition.None,
            exit = ExitTransition.None
        ))
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
private val TileBoundsTransform = BoundsTransform { _, _ ->
    tween(SettingsTileTransitionMillis, easing = TileEasing)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.tilePageBounds(
    route: String,
    visibility: AnimatedVisibilityScope,
    page: Constraints
): Modifier {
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
    // 两个方向都由二级页绘制不透明的共享层，按原比例缩放并裁去轮廓外的内容。
    return Modifier.sharedBounds(
        sharedContentState = rememberSharedContentState("settings_tile_$route"),
        animatedVisibilityScope = visibility,
        boundsTransform = TileBoundsTransform,
        enter = EnterTransition.None,
        exit = ExitTransition.None,
        resizeMode = ResizeMode.RemeasureToBounds
    ).clip(shape).layout { measurable, bounds ->
        // 在同一局部坐标系裁剪和缩放，避免共享层位移时沿用上一帧的全屏裁剪路径。
        val child = measurable.measure(page)
        val width = bounds.maxWidth
        val height = bounds.maxHeight
        val scale = maxOf(width.toFloat() / child.width, height.toFloat() / child.height)
        layout(width, height) {
            child.placeWithLayer(((width - child.width * scale) / 2).toInt(), 0) {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = scale
                scaleY = scale
            }
        }
    }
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
        BoxWithConstraints(Modifier.fillMaxSize(), propagateMinConstraints = true) {
            val page = constraints
            val bounds = with(sharedScope) { tilePageBounds(route, visibilityScope, page) }
            Box(bounds.background(MaterialTheme.colorScheme.surface)) {
                CompositionLocalProvider(LocalTileEntering provides entering) { content() }
            }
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
