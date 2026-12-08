package com.aiexile.animetrack.ui.components

import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SharedCoverCornerAnimationTest {

    @Test
    fun homeCornersKeepTheOriginalTimeWindowWithSmallerFrameToFrameChanges() {
        for ((start, end) in listOf(0f to 1f, 1f to 0f)) {
            val original = TargetBasedAnimation(SharedCoverProgressSpring, Float.VectorConverter, start, end)
            val corners = TargetBasedAnimation(HomeCoverCornerAnimation, Float.VectorConverter, start, end)

            assertEquals(original.durationNanos, corners.durationNanos)
            assertEquals(start, corners.getValueFromNanos(0L), 0f)
            assertEquals(end, corners.getValueFromNanos(corners.durationNanos), 0f)

            val frameInterval = 1_000_000_000L / 60
            val frameTimes = 0L..corners.durationNanos step frameInterval
            val originalPeak = frameTimes.maxOf { frame ->
                abs(original.getValueFromNanos(frame + frameInterval) - original.getValueFromNanos(frame))
            }
            val cornerPeak = frameTimes.maxOf { frame ->
                abs(corners.getValueFromNanos(frame + frameInterval) - corners.getValueFromNanos(frame))
            }
            assertTrue("60 Hz 最大逐帧变化应至少降低 40%", cornerPeak <= originalPeak * 0.60f)
        }
    }
}
