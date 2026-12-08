package com.aiexile.animetrack.ui.settings

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapNotNull
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.ui.components.SquircleShape
import kotlinx.coroutines.delay

/**
 * 设置搜索定位总线：搜索结果点击后暂存「目标路由 + 定位 key」，
 * 子页面进入组合时消费并高亮定位到对应设置项。
 *
 * 采用内存单例而非路由参数传递，避免查询参数侵入现有
 * pane 路由匹配与返回栈逻辑（isPaneRoute 按首段路由名匹配）。
 */
object SettingsHighlightBus {
    internal class Request(val route: String, val key: String?)
    private val pending = MutableStateFlow<Request?>(null)

    fun request(route: String, key: String?) {
        pending.value = Request(route, key)
    }

    internal fun consume(route: String): Request? {
        val request = pending.value ?: return null
        return request.takeIf { it.route == route && pending.compareAndSet(it, null) }
    }

    internal fun observe(route: String) = pending.mapNotNull { consume(route) }
}

/**
 * 页面级高亮 hook：进入页面首次组合时同步消费总线请求（保证同周期内
 * 分区组件能依据结果定位初始面板），
 * 高亮持续 [durationMillis] 后自动消除。
 */
@Composable
fun rememberSettingsHighlight(route: String, durationMillis: Long = 2600L): String? {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var request by remember(route) { mutableStateOf(SettingsHighlightBus.consume(route)) }
    LaunchedEffect(route, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            SettingsHighlightBus.observe(route).collect { request = it }
        }
    }
    LaunchedEffect(request, durationMillis) {
        if (request != null) {
            delay(durationMillis)
            request = null
        }
    }
    return request?.key
}

/**
 * 行级高亮背景：当 itemKey 与当前高亮 key 匹配时，
 * 渲染呼吸脉冲的 primaryContainer 背景，便于用户一眼定位。
 */
@Composable
fun rememberHighlightModifier(itemKey: String?, highlightKey: String?): Modifier {
    if (itemKey == null || itemKey != highlightKey) return Modifier
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(itemKey) {
        // 页面先滚动到分组，等目标布局完成后再把具体选项移入视口。
        delay(450)
        bringIntoView.bringIntoView()
    }
    val transition = rememberInfiniteTransition(label = "searchHighlight")
    val alpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "highlightAlpha"
    )
    return Modifier
        .bringIntoViewRequester(bringIntoView)
        .background(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = alpha),
            shape = SquircleShape(10.dp)
        )
        .border(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
            shape = SquircleShape(10.dp)
        )
}
