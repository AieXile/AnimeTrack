package com.aiexile.animetrack.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchProgressRulesTest {
    @Test
    fun `无既有进度时从第一集开始连续计算`() {
        assertEquals(0, WatchProgressRules.advanceCount(emptySet(), 0))
        assertEquals(2, WatchProgressRules.advanceCount(setOf(1, 2, 5), 0))
        assertEquals(4, WatchProgressRules.advanceCount(setOf(1, 2, 3, 4), 0))
    }

    @Test
    fun `有既有进度时从下一集继续推进`() {
        assertEquals(7, WatchProgressRules.advanceCount(setOf(6, 7), 5))
        assertEquals(6, WatchProgressRules.advanceCount(setOf(1, 2, 3, 4, 5, 6), 5))
    }

    @Test
    fun `只缺一集时后续连续看完两集可以恢复进度`() {
        assertEquals(10, WatchProgressRules.advanceCount((2..10).toSet(), 0))
        assertEquals(9, WatchProgressRules.advanceCount(setOf(6, 8, 9), 5))
    }

    @Test
    fun `单集跳看和连续缺集都不会推进缺口`() {
        assertEquals(5, WatchProgressRules.advanceCount(setOf(7), 5))
        assertEquals(0, WatchProgressRules.advanceCount(setOf(10), 0))
        assertEquals(5, WatchProgressRules.advanceCount(setOf(8, 9, 10), 5))
        assertEquals(5, WatchProgressRules.advanceCount(setOf(7, 9), 5))
    }

    @Test
    fun `每集跳过九十秒片头和片尾仍能从零推进到十集`() {
        val completed = mutableSetOf<Int>()
        var count = 0
        for (episode in 1..10) {
            val finished = WatchProgressRules.isCompleted(
                positionMs = 1_350_000,
                durationMs = 1_440_000,
                watchedMs = 1_260_000
            )
            if (finished) completed.add(episode)
            count = WatchProgressRules.advanceCount(completed, count)
            assertEquals(episode, count)
        }
    }

    @Test
    fun `有效观看八成或进度九成且有效观看六成才算完成`() {
        assertTrue(WatchProgressRules.isCompleted(800, 1_000, 800))
        assertFalse(WatchProgressRules.isCompleted(800, 1_000, 799))
        assertTrue(WatchProgressRules.isCompleted(900, 1_000, 600))
        assertFalse(WatchProgressRules.isCompleted(899, 1_000, 600))
        assertFalse(WatchProgressRules.isCompleted(900, 1_000, 599))
    }

    @Test
    fun `直接拖到片尾不算完成`() {
        assertFalse(
            WatchProgressRules.isCompleted(
                positionMs = 1_440_000,
                durationMs = 1_440_000,
                watchedMs = 5_000
            )
        )
    }

    @Test
    fun `自然播完或有效观看达到阈值算完成`() {
        assertTrue(
            WatchProgressRules.isCompleted(
                positionMs = 1_440_000,
                durationMs = 1_440_000,
                watchedMs = 1_400_000
            )
        )
        assertTrue(
            WatchProgressRules.isCompleted(
                positionMs = 100_000,
                durationMs = 1_440_000,
                watchedMs = 1_300_000
            )
        )
    }

    @Test
    fun `看过大部分再快进结尾仍算完成`() {
        assertTrue(
            WatchProgressRules.isCompleted(
                positionMs = 1_440_000,
                durationMs = 1_440_000,
                watchedMs = 900_000
            )
        )
    }

    @Test
    fun `时长未知时不做完成判定`() {
        assertFalse(WatchProgressRules.isCompleted(0, 0, 0))
    }
}
