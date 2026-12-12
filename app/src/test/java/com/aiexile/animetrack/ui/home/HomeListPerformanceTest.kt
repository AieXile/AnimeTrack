package com.aiexile.animetrack.ui.home

import com.aiexile.animetrack.data.selectProgressTarget
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class HomeListPerformanceTest {
    private fun anime(id: Int, pinned: Boolean = false) = Anime(
        id = id, title = "Sample $id", totalEpisodes = 12, watchedEpisodes = 1,
        status = AnimeStatus.WATCHING, rating = null, notes = "", isPinned = pinned
    )

    @Test fun searchPreservesBaseOrderAndIgnoresTemporaryPins() {
        val rows = listOf(anime(1), anime(2, true), anime(3, true), anime(4)).pinnedFirst()
        assertSame(rows, applyHomeSearch(rows, "", emptySet()))
        assertEquals(listOf(2, 3, 1, 4), applyHomeSearch(rows, "sAMp", setOf(3L, 4L)).map { it.id })
        assertEquals(listOf(3, 2, 4, 1), applyHomeSearch(rows, " ", setOf(3L, 4L)).map { it.id })
        assertEquals(listOf(1), applyHomeSearch(rows, "1", setOf(2L)).map { it.id })
    }

    @Test fun singleSeasonSearchDoesNotBringBackOtherSeasons() {
        val rows = (1..3).map { anime(it).copy(seriesKey = "Sample") }
        val items = SeriesMatcher.groupAnimeList(applyHomeSearch(rows, "2", emptySet()))
        assertEquals(listOf(AnimeListItem.Single(rows[1])), items)
    }

    @Test fun onlyExistingProgressChangesCauseOneScrollPerBatch() {
        val old = anime(1)
        val changed = old.copy(lastProgressAt = 123L)
        assertNull(selectProgressTarget(null, null, changed))
        assertNull(selectProgressTarget(null, old, old.copy(coverUrl = "new")))
        assertSame(changed, selectProgressTarget(null, old, changed))
        val higher = changed.copy(id = 8)
        assertSame(higher, selectProgressTarget(changed, anime(8), higher))
        assertSame(higher, selectProgressTarget(higher, old, changed))
    }
}
