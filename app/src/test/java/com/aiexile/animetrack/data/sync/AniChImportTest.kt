package com.aiexile.animetrack.data.sync

import com.aiexile.animetrack.data.network.AniChEntry
import com.aiexile.animetrack.data.network.AniChMetadata
import com.aiexile.animetrack.model.AniChResume
import com.aiexile.animetrack.model.AnimeStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AniChImportTest {
    private val entry = AniChEntry(10, "示例番剧", AnimeStatus.WATCHING, 12, null)

    @Test
    fun rememberedIdentityTakesPriorityOverTitle() {
        val local = entry.toLocalAnime().copy(id = 2, title = "手动改名", watchedEpisodes = 8)
        val sameTitle = local.copy(id = 1, title = entry.title, aniChId = null, remoteSyncId = null)
        val preview = previewAniChImport(listOf(entry), listOf(sameTitle, local)).single()

        assertEquals(local, preview.linked)
        assertTrue(preview.alreadyImported)
        assertTrue(preview.candidates.isEmpty())
    }

    @Test
    fun sameNameRemakesRequireConfirmationAndKeepBothCandidates() {
        val older = entry.toLocalAnime().copy(id = 1, aniChId = null, remoteSyncId = null, airDate = "2001-01-01")
        val newer = older.copy(id = 2, airDate = "2026-02-02")
        val preview = previewAniChImport(listOf(entry), listOf(older, newer)).single()

        assertNull(preview.linked)
        assertFalse(preview.alreadyImported)
        assertEquals(listOf(older, newer), preview.candidates)
    }

    @Test
    fun restoredSubscriptionMatchesWithoutLocalAniChColumn() {
        val local = entry.toLocalAnime().copy(id = 15, aniChId = null, status = AnimeStatus.COMPLETED)
        val preview = previewAniChImport(listOf(entry), listOf(local)).single()

        assertEquals(local, preview.linked)
        assertFalse(preview.alreadyImported)
        assertEquals(0, entry.toLocalAnime().watchedEpisodes)
        assertNull(entry.toLocalAnime().bangumiId)
    }

    @Test
    fun fillsMissingMetadataWithoutTreatingAiredEpisodesAsWatched() {
        val detail = AniChMetadata("2026-11-26", 12, 12, true, "AniCh 简介", "https://example.org/cover")
        val imported = entry.toLocalAnime(detail)
        assertEquals(12, imported.currentEpisodes)
        assertEquals(0, imported.watchedEpisodes)
        assertEquals("2026-11-26", imported.airDate)
        assertTrue(imported.isFinished)

        val local = entry.toLocalAnime().copy(
            watchedEpisodes = 3,
            currentEpisodes = 6,
            summary = "本地简介",
            notes = "自己的笔记",
            airingStatusOverride = true
        )
        val merged = local.withAniChMetadata(detail)

        assertEquals(6, merged.currentEpisodes)
        assertEquals(3, merged.watchedEpisodes)
        assertEquals("本地简介", merged.summary)
        assertEquals("自己的笔记", merged.notes)
        assertFalse(merged.isFinished)
    }

    @Test
    fun syncsResumeOnlyForLinkedAnimeOutsideTheCollection() {
        val local = entry.toLocalAnime().copy(id = 5, watchedEpisodes = 2)
        val recent = AniChResume("4", 81, 500)
        val preview = previewAniChImport(emptyList(), listOf(local), mapOf(10L to recent, 20L to recent)).single()

        assertEquals(local, preview.linked)
        assertNull(preview.entry.status)
        assertEquals(recent, preview.entry.resume)
        assertFalse(preview.hasStatusUpdate)
        assertTrue(preview.hasResumeUpdate)
        assertFalse(preview.alreadyImported)
    }

    @Test
    fun comparesResumeTimestampsAcrossReplaysAndRepeatedImports() {
        val local = entry.toLocalAnime().copy(id = 5, aniChResume = AniChResume("4", 81, 500))
        val older = AniChResume("7", 300, 400)
        val replay = AniChResume("1", 5, 600)

        val repeated = previewAniChImport(listOf(entry), listOf(local), mapOf(10L to older)).single()
        val updated = previewAniChImport(listOf(entry), listOf(local), mapOf(10L to replay)).single()

        assertTrue(repeated.alreadyImported)
        assertTrue(updated.hasResumeUpdate)
        assertEquals(replay, updated.entry.resume)
        assertEquals(0, entry.copy(resume = replay).toLocalAnime().watchedEpisodes)
    }
}
