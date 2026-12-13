package com.aiexile.animetrack.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnimeListQueryTest {
    @Test fun listProjectionStatusAndWidgetTotals() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AnimeDatabase::class.java).build()
        try {
            val dao = db.animeDao()
            assertEquals(0, dao.widgetTotals().totalWatchedEpisodes)
            assertTrue(dao.observeListRows().first().isEmpty())
            val first = Anime(
                id = 1, title = "A", totalEpisodes = 12, watchedEpisodes = 3,
                status = AnimeStatus.WATCHING, rating = 3f, notes = "备注",
                summary = "简介", remoteSyncId = "sync", isPinned = true, isFavorite = true,
                airWeekday = 2, airDate = "2020-12-01", aniChId = 123, seriesKey = "group"
            )
            val second = first.copy(id = 2, title = "B", isPinned = false, aniChId = null,
                hasNewUpdate = true, airDate = null)
            dao.insertAnimes(listOf(first, second))
            val rows = dao.observeListRows().first()
            assertEquals(listOf(2, 1), rows.map { it.id })
            assertEquals(first.copy(notes = "", summary = null, remoteSyncId = null), rows.last().asCard())
            assertEquals(listOf(1, 2), dao.watchingForWidget().map { it.id })
            assertEquals(listOf("2020-12-01"), dao.airingDates(2))
            val (old, completed) = checkNotNull(dao.changeWatchStatus(1, AnimeStatus.COMPLETED, 100))
            assertEquals(first, old)
            assertEquals(first.copy(status = AnimeStatus.COMPLETED, isFinished = true,
                watchedEpisodes = 12, lastProgressAt = 100, finishDate = 100), completed)
            assertEquals(completed, dao.getAnimeById(1))
            val totals = dao.widgetTotals()
            assertEquals(1, totals.completed)
            assertEquals(1, totals.watching)
            assertEquals(1, totals.pendingUpdates)
            assertEquals(15, totals.totalWatchedEpisodes)
            assertTrue(dao.airingDates(2).isEmpty())
            dao.changeWatchStatus(1, AnimeStatus.PLANNED, 200)
            assertEquals(100L, dao.getAnimeById(1)?.finishDate)
            assertNull(dao.changeWatchStatus(3, AnimeStatus.COMPLETED, 300))
        } finally {
            db.close()
        }
    }
}
