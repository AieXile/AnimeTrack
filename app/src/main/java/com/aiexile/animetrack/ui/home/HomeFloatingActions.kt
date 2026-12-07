package com.aiexile.animetrack.ui.home

import androidx.compose.animation.AnimatedVisibility

import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import com.aiexile.animetrack.ui.components.SquircleShape
import com.aiexile.animetrack.ui.components.AppLiquidGlassFab
import com.aiexile.animetrack.ui.components.LiquidGlassKind
import com.aiexile.animetrack.ui.components.directionalFabShadow
import com.aiexile.animetrack.ui.components.fabBlurModifier
import com.aiexile.animetrack.ui.components.liquidGlassSpec
import com.hakim.liquify.liquify
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.aiexile.animetrack.R
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.aiexile.animetrack.data.FabLocation
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.ui.components.AdvancedBlurConfig
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

/**
 * 主页浮动按钮组（独立 Composable，用于在 SharedTransitionLayout 外层渲染，
 * 避免转场期间被共享元素 Overlay 遮盖）。
 */
@Composable
fun HomeFloatingActions(
    fabLocation: FabLocation,
    isCapsuleNav: Boolean,
    showScrollToTop: Boolean,
    onScrollToTop: () -> Unit,
    onAddClick: () -> Unit,
    hazeState: HazeState,
    style: ChromeStyle,
    blurConfig: AdvancedBlurConfig = AdvancedBlurConfig.DEFAULT,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {

    val colorScheme = MaterialTheme.colorScheme

    // 「导航栏旁」的加号与回到顶部按钮由 MainOverlay 的胶囊分支渲染。
    if (fabLocation == FabLocation.NAV_BAR && isCapsuleNav) return

    val advancedBlurEnabled = style == ChromeStyle.HAZE
    // 液态玻璃模式优先生效（与悬浮胶囊/顶栏 FAB 一致）
    val liquidBackdrop = backdrop.takeIf { style == ChromeStyle.LIQUID_GLASS }
    // 常规悬浮按钮的玻璃规格：保持轻模糊的通透感（「导航栏旁」按钮槽另用 CapsuleCompanion）
    val fabGlassSpec = liquidGlassSpec(LiquidGlassKind.Fab)
    val fabContainerColor = if (advancedBlurEnabled) Color.Transparent else colorScheme.surfaceContainer
    val fabBlur = fabBlurModifier(hazeState, advancedBlurEnabled && liquidBackdrop == null, blurConfig)
    val fabElevation = if (advancedBlurEnabled) {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        )
    } else {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation()
    }

    val fabOffsetY = if (isCapsuleNav) (-56).dp else 0.dp
    val fabEndPadding = 24.dp
    val fabBottomPadding = if (isCapsuleNav) 36.dp else 84.dp

    if (fabLocation == FabLocation.BOTTOM_RIGHT) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
                .offset(y = fabOffsetY)
                .navigationBarsPadding()
                .padding(end = fabEndPadding, bottom = fabBottomPadding)
        ) {
            AnimatedVisibility(
                visible = showScrollToTop,
                enter = scaleIn(
                    initialScale = 0.3f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
                exit = fadeOut(tween(100, easing = FastOutSlowInEasing)) +
                    scaleOut(
                        targetScale = 0.8f,
                        animationSpec = tween(100, easing = FastOutSlowInEasing)
                    )
            ) {
                if (liquidBackdrop != null) {
                    AppLiquidGlassFab(
                        backdrop = liquidBackdrop,
                        spec = fabGlassSpec,
                        onClick = onScrollToTop
                    ) {
                        Icon(
                            painter = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
                            contentDescription = stringResource(R.string.home_scroll_to_top),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    ScrollToTopFab(onClick = onScrollToTop, containerColor = fabContainerColor, blurModifier = fabBlur, elevation = fabElevation)
                }
            }
            if (liquidBackdrop != null) {
                AppLiquidGlassFab(
                    backdrop = liquidBackdrop,
                    spec = fabGlassSpec,
                    onClick = onAddClick
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.ADD),
                        contentDescription = stringResource(R.string.home_add_anime),
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                androidx.compose.material3.FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = fabContainerColor,
                    contentColor = colorScheme.primary,
                    shape = SquircleShape(16.dp),
                    elevation = fabElevation,
                    modifier = Modifier
                        .directionalFabShadow(shape = SquircleShape(16.dp))
                        .then(fabBlur)
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.ADD),
                        contentDescription = stringResource(R.string.home_add_anime),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    } else {
        AnimatedVisibility(
            visible = showScrollToTop,
            enter = scaleIn(
                initialScale = 0.3f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            exit = fadeOut(tween(100, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 0.8f,
                    animationSpec = tween(100, easing = FastOutSlowInEasing)
                ),
            modifier = modifier
                .offset(y = fabOffsetY)
                .navigationBarsPadding()
                .padding(end = fabEndPadding, bottom = fabBottomPadding)
        ) {
            if (liquidBackdrop != null) {
                AppLiquidGlassFab(
                    backdrop = liquidBackdrop,
                    spec = fabGlassSpec,
                    onClick = onScrollToTop
                ) {
                    Icon(
                        painter = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
                        contentDescription = stringResource(R.string.home_scroll_to_top),
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                ScrollToTopFab(onClick = onScrollToTop, containerColor = fabContainerColor, blurModifier = fabBlur, elevation = fabElevation)
            }
        }
    }
}

/**
 * 主页「回到顶部」小按钮（普通 / 毛玻璃档）：圆角与主 FAB 一致，
 * 液态玻璃档由 [AppLiquidGlassFab] 渲染。
 */
@Composable
private fun ScrollToTopFab(
    onClick: () -> Unit,
    containerColor: Color,
    blurModifier: Modifier,
    elevation: androidx.compose.material3.FloatingActionButtonElevation,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.FloatingActionButton(
        onClick = onClick,
        containerColor = containerColor,
        contentColor = MaterialTheme.colorScheme.primary,
        shape = SquircleShape(16.dp),
        elevation = elevation,
        modifier = modifier
            .directionalFabShadow(shape = SquircleShape(16.dp))
            .then(blurModifier)
    ) {
        Icon(
            painter = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
            contentDescription = stringResource(R.string.home_scroll_to_top),
            modifier = Modifier.size(24.dp)
        )
    }
}

/** 「导航栏旁」加号按钮尺寸：52dp 略小于胶囊高（54dp），视觉与导航栏统一 */
internal val BesideNavFabSize = 52.dp

/** 「导航栏旁」按钮与胶囊的水平间隔 */
internal val BesideNavFabGap = 12.dp

/** 「导航栏旁」按钮槽预留宽度：按钮 + 间隔（胶囊收窄总宽） */
internal val BesideNavFabSlotWidth = BesideNavFabSize + BesideNavFabGap

/** 「导航栏旁」按钮槽底边距：胶囊底边距 24dp + 半高差 (54 - 52)/2 */
internal val BesideNavSlotBottomPadding = 25.dp

/** 按钮完全合入胶囊右端时的缩放比与内缩距离（小于 54dp 胶囊高，避免边缘鼓包） */
internal const val BesideNavParkedScale = 0.72f
internal val BesideNavParkedInset = 14.dp

/**
 * 「导航栏旁」添加按钮的融合形变布局：固定占位 52dp，仅在测量/放置期读取 [progress]，
 * 在 0（合入胶囊右端内）到 1（展开到胶囊右侧 12dp 处）之间连续缩放与位移，零逐帧重组，
 * 并同步更新 [LiquidGlassGroup] 所需的真实布局坐标与边界。
 */
internal fun Modifier.besideNavFabMorphLayout(
    progress: () -> Float
): Modifier = layout { measurable, _ ->
    val p = progress().coerceIn(0f, 1f)
    val fabSizePx = BesideNavFabSize.roundToPx()
    val sizePx = lerp(fabSizePx * BesideNavParkedScale, fabSizePx.toFloat(), p)
        .roundToInt()
        .coerceAtLeast(1)
    val placeable = measurable.measure(Constraints.fixed(sizePx, sizePx))
    layout(fabSizePx, fabSizePx) {
        val centerShift = (fabSizePx - sizePx) / 2f
        val insetX = BesideNavParkedInset.toPx() * (1f - p)
        placeable.placeRelative(
            x = (centerShift - insetX).roundToInt(),
            y = centerShift.roundToInt()
        )
    }
}

/**
 * 「导航栏旁」添加番剧按钮（仅负责加号按钮本体，配合 [LiquidGlassGroup] 实现 Metaball
 * 流体融合进出；普通 / 毛玻璃档复刻同款从胶囊右端滑出/收回的运动轨迹）。
 */
@Composable
fun BesideNavAddFab(
    progress: () -> Float,
    enabled: Boolean,
    onAddClick: () -> Unit,
    hazeState: HazeState,
    style: ChromeStyle,
    blurConfig: AdvancedBlurConfig = AdvancedBlurConfig.DEFAULT,
    backdrop: Backdrop? = null,
    useLiquifyGroup: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val advancedBlurEnabled = style == ChromeStyle.HAZE
    val liquidBackdrop = backdrop.takeIf { style == ChromeStyle.LIQUID_GLASS }
    val slotGlassSpec = liquidGlassSpec(LiquidGlassKind.CapsuleCompanion)
    val containerColor = if (advancedBlurEnabled) Color.Transparent else colorScheme.surfaceContainer
    val fabBlur = fabBlurModifier(hazeState, advancedBlurEnabled && liquidBackdrop == null, blurConfig, SquircleShape(100.dp))
    val fabElevation = if (advancedBlurEnabled) {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        )
    } else {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation()
    }

    val iconModifier = Modifier
        .size(24.dp)
        .graphicsLayer {
            val p = progress().coerceIn(0f, 1f)
            val fade = ((p - 0.35f) / 0.45f).coerceIn(0f, 1f)
            alpha = fade
            val s = 0.55f + 0.45f * fade
            scaleX = s
            scaleY = s
        }

    Box(modifier = modifier.besideNavFabMorphLayout(progress)) {
        if (useLiquifyGroup && style == ChromeStyle.LIQUID_GLASS) {
            val shape = remember { Capsule() }
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .liquify(
                        shape = shape,
                        dragging = enabled,
                        interactiveHighlight = enabled
                    )
                    .clip(shape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onAddClick
                    )
            ) {
                Icon(
                    painter = rememberAppIconPainter(AppIcon.ADD),
                    contentDescription = stringResource(R.string.home_add_anime),
                    tint = colorScheme.primary,
                    modifier = iconModifier
                )
            }
        } else if (liquidBackdrop != null) {
            AppLiquidGlassFab(
                backdrop = liquidBackdrop,
                spec = slotGlassSpec,
                onClick = onAddClick,
                enabled = enabled,
                fabSize = BesideNavFabSize,
                shape = RoundedCornerShape(BesideNavFabSize / 2),
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    painter = rememberAppIconPainter(AppIcon.ADD),
                    contentDescription = stringResource(R.string.home_add_anime),
                    modifier = iconModifier
                )
            }
        } else {
            BesideNavCircleFab(
                icon = rememberAppIconPainter(AppIcon.ADD),
                contentDescription = stringResource(R.string.home_add_anime),
                onClick = { if (enabled) onAddClick() },
                containerColor = containerColor,
                blurModifier = fabBlur,
                elevation = fabElevation,
                iconModifier = iconModifier,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = progress().coerceIn(0f, 1f)
                        alpha = (p / 0.35f).coerceIn(0f, 1f)
                    }
            )
        }
    }
}

/**
 * 「导航栏旁」回到顶部小按钮：独立于 [LiquidGlassGroup] 之外原地显隐，
 * 避免纵向与加号/胶囊产生多余液桥粘连。
 */
@Composable
fun BesideNavScrollToTopFab(
    visible: Boolean,
    onScrollToTop: () -> Unit,
    hazeState: HazeState,
    style: ChromeStyle,
    blurConfig: AdvancedBlurConfig = AdvancedBlurConfig.DEFAULT,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val advancedBlurEnabled = style == ChromeStyle.HAZE
    val liquidBackdrop = backdrop.takeIf { style == ChromeStyle.LIQUID_GLASS }
    val slotGlassSpec = liquidGlassSpec(LiquidGlassKind.CapsuleCompanion)
    val containerColor = if (advancedBlurEnabled) Color.Transparent else colorScheme.surfaceContainer
    val fabBlur = fabBlurModifier(hazeState, advancedBlurEnabled && liquidBackdrop == null, blurConfig, SquircleShape(100.dp))
    val fabElevation = if (advancedBlurEnabled) {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        )
    } else {
        androidx.compose.material3.FloatingActionButtonDefaults.elevation()
    }

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.3f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ),
        exit = fadeOut(tween(100, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 0.8f,
                animationSpec = tween(100, easing = FastOutSlowInEasing)
            ),
        modifier = modifier
    ) {
        if (liquidBackdrop != null) {
            AppLiquidGlassFab(
                backdrop = liquidBackdrop,
                spec = slotGlassSpec,
                onClick = onScrollToTop,
                fabSize = BesideNavFabSize,
                shape = RoundedCornerShape(BesideNavFabSize / 2)
            ) {
                Icon(
                    painter = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
                    contentDescription = stringResource(R.string.home_scroll_to_top),
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            BesideNavCircleFab(
                icon = rememberAppIconPainter(AppIcon.VERTICAL_ALIGN_TOP),
                contentDescription = stringResource(R.string.home_scroll_to_top),
                onClick = onScrollToTop,
                containerColor = containerColor,
                blurModifier = fabBlur,
                elevation = fabElevation,
                modifier = Modifier.size(BesideNavFabSize)
            )
        }
    }
}

/** 「导航栏旁」按钮槽的单个圆形按钮（52dp 全圆角 Squircle，普通/高级模糊态共用） */
@Composable
private fun BesideNavCircleFab(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color,
    blurModifier: Modifier,
    elevation: androidx.compose.material3.FloatingActionButtonElevation,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier.size(24.dp)
) {
    val shape = SquircleShape(100.dp)
    androidx.compose.material3.FloatingActionButton(
        onClick = onClick,
        containerColor = containerColor,
        contentColor = MaterialTheme.colorScheme.primary,
        shape = shape,
        elevation = elevation,
        modifier = modifier
            .directionalFabShadow(shape = shape)
            .then(blurModifier)
    ) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            modifier = iconModifier
        )
    }
}
