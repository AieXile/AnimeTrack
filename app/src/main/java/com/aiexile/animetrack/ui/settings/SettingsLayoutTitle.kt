package com.aiexile.animetrack.ui.settings

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.ui.components.ShimmerSweepDurationMs
import com.aiexile.animetrack.ui.components.ShimmerSweepEnd
import com.aiexile.animetrack.ui.components.ShimmerSweepStart
import com.aiexile.animetrack.ui.components.rememberAnimatedShimmerBrush

@Composable
internal fun SettingsLayoutTitle(title: String, onToggle: suspend () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    var sweeping by remember { mutableStateOf(false) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val progress = remember { Animatable(ShimmerSweepEnd) }
    val toggle by rememberUpdatedState(onToggle)
    val color = LocalContentColor.current
    val style = MaterialTheme.typography.headlineSmall
    val brush = rememberAnimatedShimmerBrush(size, color).takeIf { sweeping }

    LaunchedEffect(sweeping) {
        if (sweeping) {
            try {
                progress.snapTo(ShimmerSweepStart)
                progress.animateTo(
                    ShimmerSweepEnd,
                    tween(ShimmerSweepDurationMs, easing = FastOutSlowInEasing)
                )
                toggle()
            } finally {
                sweeping = false
            }
        }
    }

    Text(
        text = title,
        color = color,
        fontWeight = FontWeight.SemiBold,
        style = if (brush != null) style.copy(brush = brush) else style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.clickable(interactionSource = null, indication = null) {
            if (!sweeping) {
                val now = SystemClock.uptimeMillis()
                taps = if (now - lastTap <= 800L) taps + 1 else 1
                lastTap = now
                if (taps == 5) {
                    taps = 0
                    sweeping = true
                }
            }
        }.padding(vertical = 6.dp)
            .onSizeChanged { size = it }
            .drawWithContent {
                brush?.updateProgress(progress.value)
                drawContent()
            }
    )
}
