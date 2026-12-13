package com.aiexile.animetrack.ui.home

import com.aiexile.animetrack.data.selectProgressTarget
import com.aiexile.animetrack.data.ListSortMode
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

    @Test fun incrementalUpdatesMatchFreshSortWithTiesAndModeChanges() {
        val cache = HomeOrderCache()
        var rows = (100 downTo 1).map { anime(it).copy(title = "Sample ${it % 4}") }
        for (mode in ListSortMode.entries) {
            cache.sort(rows, mode)
            repeat(35) { step ->
                rows = rows.map { row ->
                    if ((row.id + step) % 19 != 0) row
                    else row.copy(
                        lastProgressAt = (step % 3).toLong(),
                        isPinned = !row.isPinned,
                        title = "Sample ${step % 4}",
                        status = AnimeStatus.entries[step % AnimeStatus.entries.size],
                        finishDate = (step % 5).toLong(), manualOrder = step % 4
                    )
                }
                assertEquals(HomeOrderCache().sort(rows, mode), cache.sort(rows, mode))
            }
            rows = rows.drop(1)
            assertEquals(HomeOrderCache().sort(rows, mode), cache.sort(rows, mode))
        }
    }

    @Test fun groupCacheUpdatesMembersAndInvalidatesOnRegroupOrReorder() {
        val cache = SeriesMatcher.GroupCache()
        val a = anime(3).copy(seriesKey = "a")
        val b = anime(2).copy(seriesKey = "a")
        val c = anime(1)
        val original = cache.group(listOf(a, c, b))
        val updated = listOf(a, c, b.copy(watchedEpisodes = 2))
        val result = cache.group(updated)
        assertSame(original.last(), result.last())
        assertEquals(SeriesMatcher.groupAnimeList(updated), result)
        for (rows in listOf(updated.reversed(), listOf(a, c, b.copy(seriesKey = null)), listOf(a))) {
            assertEquals(SeriesMatcher.groupAnimeList(rows), cache.group(rows))
        }
    }
}
