package com.aiexile.animetrack.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import com.aiexile.animetrack.ui.settings.SettingsTileRouteKey
import com.aiexile.animetrack.ui.settings.SettingsTileTransitionMillis

private const val ANIM_DURATION = 300
private const val ANIM_DURATION_NO_SHARED = 200
private val ANIM_EASING = FastOutSlowInEasing

/** 详情页入场延迟：主页顶栏收拢、导航栏下滑离场约需 200ms，
 *  详情页内容先保持透明，等主界面外壳走掉大半再淡入，避免两套顶栏交叠出现 */
private const val DETAIL_ENTER_DELAY = 100

private val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(durationMillis = ANIM_DURATION, easing = ANIM_EASING)
private val fadeSpec = tween<Float>(durationMillis = ANIM_DURATION, easing = ANIM_EASING)
private val scaleSpec = tween<Float>(durationMillis = ANIM_DURATION, easing = ANIM_EASING)

/** 页内侧边面板（右侧半透明抽屉）进出场时长 */
const val SIDE_PANEL_ANIM_DURATION = 250

/** 页内侧边面板进入动画：从右滑入 + 淡入（播放器字幕/音轨选择等） */
fun sidePanelEnter(): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(SIDE_PANEL_ANIM_DURATION, easing = ANIM_EASING)
    ) { fullWidth -> fullWidth } +
        fadeIn(animationSpec = tween(SIDE_PANEL_ANIM_DURATION - 80))

/** 页内侧边面板退出动画：向右滑出 + 淡出 */
fun sidePanelExit(): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(SIDE_PANEL_ANIM_DURATION, easing = ANIM_EASING)
    ) { fullWidth -> fullWidth } +
        fadeOut(animationSpec = tween((SIDE_PANEL_ANIM_DURATION * 0.6).toInt()))

/** 判断是否为沉浸式全屏页（播放器 / WebDAV 浏览），使用独立的垂直推拉转场。
 *  同时供 NavHost 容器背景切换使用：黑色页面互转时容器底色需为黑，避免缩放淡入露白闪。 */
internal fun isImmersiveRoute(route: String?): Boolean {
    if (route == null) return false
    return route == Routes.PLAYER || route == Routes.WEBDAV_BROWSE
}

/** 设置页进入动画：从右侧滑入 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.enterSettings() =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = slideSpec
    )

/** 设置页退出动画：缩小 + 淡出 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.exitSettings() =
    scaleOut(targetScale = 0.95f, animationSpec = scaleSpec) +
        fadeOut(targetAlpha = 0.7f, animationSpec = fadeSpec)

/** 设置页返回时进入动画：放大 + 淡入 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.enterFromSettings() =
    scaleIn(initialScale = 0.95f, animationSpec = scaleSpec) +
        fadeIn(
            initialAlpha = 0.0f,
            animationSpec = tween(durationMillis = ANIM_DURATION, delayMillis = 80, easing = ANIM_EASING)
        )

/** 主设置页 → 子页面：主设置页只淡出。
 *  整页缩放会让视觉重心落在设置页的大卡上，点任何小卡都像「大卡在播退出动效」。 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.exitMainSettings() =
    fadeOut(targetAlpha = 0.7f, animationSpec = fadeSpec)

/** 子页面 → 主设置页：只淡入，避免大卡看起来被重新放大一次 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.enterMainSettings() =
    fadeIn(
        initialAlpha = 0.0f,
        animationSpec = tween(durationMillis = ANIM_DURATION, easing = ANIM_EASING)
    )

/** 设置页返回时退出动画：向右滑出 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.exitToSettings() =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = slideSpec
    )

/** 判断是否为 Main 路由（带参数时 destination.route 为 "main?pageIndex={pageIndex}"） */
private fun isMainRoute(route: String?): Boolean {
    if (route == null) return false
    return route == Routes.MAIN || route.startsWith("${Routes.MAIN}?")
}

/** 判断是否为详情页路由 */
private fun isDetailRoute(route: String?): Boolean {
    if (route == null) return false
    return route.startsWith("animeDetail")
}

/** 判断详情页是否使用 sharedElement 动画（通过 coverUrl 参数区分） */
private fun hasSharedElement(entry: NavBackStackEntry): Boolean {
    return entry.arguments?.getString("coverUrl") != null
}

/** 判断是否为设置子页面路由（不含详情页） */
private fun isSettingsSubRoute(route: String?): Boolean {
    if (route == null) return false
    return route in Routes.settingsSubRoutes
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isSettingsTileTransition(): Boolean {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return when {
        isMainRoute(from) && isSettingsSubRoute(to) ->
            initialState.savedStateHandle.get<String>(SettingsTileRouteKey) == to
        isMainRoute(to) && isSettingsSubRoute(from) ->
            targetState.savedStateHandle.get<String>(SettingsTileRouteKey) == from
        else -> false
    }
}

internal enum class NavigationPushPull { FORWARD, BACKWARD }

/** 只在详情和播放器共享同一个番剧封面键时保留 Morph。 */
internal fun canMorphPlayerCover(detailAnimeId: Int, playerAnimeId: Int, detailPrefix: String?, playerPrefix: String?): Boolean =
    detailAnimeId > 0 && detailAnimeId == playerAnimeId && playerPrefix != null && detailPrefix.orEmpty() == playerPrefix

internal fun navigationPushPull(from: String?, to: String?, playerCoverMorph: Boolean = false): NavigationPushPull? {
    if (from == null || to == null) return null
    val detailPlayerForward = isDetailRoute(from) && to == Routes.PLAYER
    val detailPlayerBack = from == Routes.PLAYER && isDetailRoute(to)
    if (playerCoverMorph && (detailPlayerForward || detailPlayerBack)) return null
    return when {
        detailPlayerForward || (from to to) in Routes.secondaryTransitions ||
            (isMainRoute(from) && isImmersiveRoute(to)) -> NavigationPushPull.FORWARD
        detailPlayerBack || (to to from) in Routes.secondaryTransitions ||
            (isImmersiveRoute(from) && isMainRoute(to)) -> NavigationPushPull.BACKWARD
        else -> null
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.navigationPushPull(): NavigationPushPull? {
    val from = initialState.destination.route
    val to = targetState.destination.route
    val player = when (Routes.PLAYER) {
        from -> initialState
        to -> targetState
        else -> null
    }
    val detail = when {
        isDetailRoute(from) -> initialState
        isDetailRoute(to) -> targetState
        else -> null
    }
    val morph = player != null && detail != null && canMorphPlayerCover(
        detail.arguments?.getInt("animeId") ?: 0,
        player.arguments?.getInt("animeId") ?: 0,
        detail.arguments?.getString("sharedKeyPrefix"),
        player.arguments?.getString("sharedKeyPrefix")
    )
    return navigationPushPull(from, to, morph)
}

/**
 * 全局进入动画：根据目标路由和来源路由决定进入动画
 */
fun AnimatedContentTransitionScope<NavBackStackEntry>.enterTransition(): EnterTransition {
    val fromRoute = initialState.destination.route
    val toRoute = targetState.destination.route

    if (isSettingsTileTransition()) {
        return fadeIn(tween(SettingsTileTransitionMillis, easing = ANIM_EASING))
    }

    when (navigationPushPull()) {
        NavigationPushPull.FORWARD -> return enterSettings()
        NavigationPushPull.BACKWARD -> return enterFromSettings()
        null -> Unit
    }
    return when {
        // 详情页 ↔ 播放器：封面由共享元素 Morph 成小窗，页面本身只做淡入淡出，
        // 延迟一点淡入，让飞行的封面先到位（与主页→详情的节奏一致）
        isDetailRoute(fromRoute) && isImmersiveRoute(toRoute) ->
            fadeIn(
                animationSpec = tween(
                    durationMillis = ANIM_DURATION,
                    delayMillis = DETAIL_ENTER_DELAY,
                    easing = ANIM_EASING
                )
            )

        isImmersiveRoute(fromRoute) && isDetailRoute(toRoute) ->
            fadeIn(animationSpec = tween(durationMillis = ANIM_DURATION))

        // 引导页 → 主页：瞬间切换
        isMainRoute(fromRoute) && toRoute == Routes.ONBOARDING ->
            fadeIn(animationSpec = tween(0))

        // 主页 → 详情页：fadeIn 配合 sharedElement 飞入动画。
        // 详情页内容延迟淡入（共享元素飞行不受影响，绘制在转场 Overlay 层）：
        // 先让主页顶栏收起、导航栏下滑，再由详情页顶栏/返回按钮等接上
        isDetailRoute(toRoute) -> {
            val duration = if (hasSharedElement(targetState)) ANIM_DURATION else ANIM_DURATION_NO_SHARED
            fadeIn(
                animationSpec = tween(
                    durationMillis = duration,
                    delayMillis = DETAIL_ENTER_DELAY,
                    easing = ANIM_EASING
                )
            )
        }

        // 详情页 → 主页：fadeIn 配合 sharedElement 飞出动画
        isDetailRoute(fromRoute) && isMainRoute(toRoute) -> {
            val duration = if (hasSharedElement(initialState)) ANIM_DURATION else ANIM_DURATION_NO_SHARED
            fadeIn(animationSpec = tween(duration))
        }

        // 主页 → 设置子页面
        isMainRoute(fromRoute) && isSettingsSubRoute(toRoute) ->
            enterSettings()

        // 设置子页面 → 主页
        isSettingsSubRoute(fromRoute) && isMainRoute(toRoute) ->
            enterMainSettings()

        // 设置子页面之间的过渡（如从 Login 返回时经过其他设置页）
        isSettingsSubRoute(fromRoute) && isSettingsSubRoute(toRoute) ->
            enterSettings()

        else -> fadeIn(animationSpec = tween(300))
    }
}

/**
 * 全局退出动画：根据目标路由和来源路由决定退出动画
 */
fun AnimatedContentTransitionScope<NavBackStackEntry>.exitTransition(): ExitTransition {
    val fromRoute = initialState.destination.route
    val toRoute = targetState.destination.route

    if (isSettingsTileTransition()) {
        return fadeOut(tween(SettingsTileTransitionMillis, easing = ANIM_EASING))
    }

    when (navigationPushPull()) {
        NavigationPushPull.FORWARD -> return exitSettings()
        NavigationPushPull.BACKWARD -> return exitToSettings()
        null -> Unit
    }
    return when {
        // 详情页 ↔ 播放器：页面淡出，封面由共享元素飞回详情页
        isDetailRoute(fromRoute) && isImmersiveRoute(toRoute) ->
            fadeOut(animationSpec = tween(durationMillis = ANIM_DURATION, easing = ANIM_EASING))

        isImmersiveRoute(fromRoute) && isDetailRoute(toRoute) ->
            fadeOut(animationSpec = tween(durationMillis = ANIM_DURATION))

        // 引导页 → 主页：瞬间切换
        isMainRoute(fromRoute) && toRoute == Routes.ONBOARDING ->
            fadeOut(animationSpec = tween(0))

        // 详情页退出：fadeOut 配合 sharedElement 飞出动画
        isDetailRoute(fromRoute) -> {
            val duration = if (hasSharedElement(initialState)) ANIM_DURATION else ANIM_DURATION_NO_SHARED
            fadeOut(animationSpec = tween(duration))
        }

        // 进入详情页时主页退出：fadeOut 配合 sharedElement 飞入动画
        isDetailRoute(toRoute) -> {
            val duration = if (hasSharedElement(targetState)) ANIM_DURATION else ANIM_DURATION_NO_SHARED
            fadeOut(animationSpec = tween(duration))
        }

        // 主页 → 设置子页面
        isMainRoute(fromRoute) && isSettingsSubRoute(toRoute) ->
            exitMainSettings()

        // 设置子页面 → 主页
        isSettingsSubRoute(fromRoute) && isMainRoute(toRoute) ->
            exitToSettings()

        // 设置子页面之间的过渡
        isSettingsSubRoute(fromRoute) && isSettingsSubRoute(toRoute) ->
            exitSettings()

        else -> fadeOut(animationSpec = tween(300))
    }
}
