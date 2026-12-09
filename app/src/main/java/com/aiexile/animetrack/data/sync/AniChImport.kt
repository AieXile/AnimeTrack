package com.aiexile.animetrack.data.sync

import com.aiexile.animetrack.data.network.AniChEntry
import com.aiexile.animetrack.data.network.AniChMetadata
import com.aiexile.animetrack.model.AniChResume
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.util.normalizeTitleForMatch
import com.aiexile.animetrack.util.weekdayFromAirDate
import java.util.UUID

internal data class AniChPreview(
    val entry: AniChEntry,
    val linked: Anime?,
    val candidates: List<Anime>
) {
    val hasStatusUpdate: Boolean
        get() = entry.status != null && linked?.status != entry.status

    val hasResumeUpdate: Boolean
        get() = entry.resume?.isNewerThan(linked?.aniChResume) == true

    val alreadyImported: Boolean
        get() = linked != null && !hasStatusUpdate && !hasResumeUpdate
}

data class AniChImportChoice(
    val entry: AniChEntry,
    val expectedLinkedId: Int?,
    val expectedCandidateIds: Set<Int>,
    val target: Anime?
)

data class AniChImportResult(val added: Int, val updated: Int, val linked: Int, val resumed: Int)

data class AniChBackfillResult(val updated: Int, val failed: Int)

internal class AniChPreviewChangedException : IllegalStateException()

internal fun previewAniChImport(
    entries: List<AniChEntry>,
    local: List<Anime>,
    resumes: Map<Long, AniChResume> = emptyMap()
): List<AniChPreview> {
    val byAniChId = local.mapNotNull { anime -> anime.aniChId?.let { it to anime } }.toMap()
    val byRemoteId = local.filter { it.aniChId == null && it.remoteSyncId != null }
        .associateBy { it.remoteSyncId }
    val byTitle = local.filter { it.aniChId == null }.groupBy { normalizeTitleForMatch(it.title) }
    val followedIds = entries.mapTo(hashSetOf()) { it.id }
    val playbackOnly = resumes.mapNotNull { (id, resume) ->
        if (id in followedIds) return@mapNotNull null
        val anime = byAniChId[id] ?: byRemoteId[aniChRemoteId(id)] ?: return@mapNotNull null
        AniChEntry(
            id = id,
            title = anime.title,
            status = null,
            totalEpisodes = anime.totalEpisodes,
            coverUrl = anime.coverUrl,
            resume = resume
        )
    }
    return (entries + playbackOnly).map { item ->
        val entry = item.copy(resume = resumes[item.id] ?: item.resume)
        val linked = byAniChId[entry.id] ?: byRemoteId[aniChRemoteId(entry.id)]
        val candidates = if (linked == null && entry.status != null) {
            val title = normalizeTitleForMatch(entry.title)
            if (title.isEmpty()) emptyList() else byTitle[title].orEmpty()
        } else {
            emptyList()
        }
        AniChPreview(entry, linked, candidates)
    }
}

internal fun aniChRemoteId(id: Long): String =
    UUID.nameUUIDFromBytes("AnimeTrack:anich:$id".toByteArray(Charsets.UTF_8)).toString()

internal fun AniChEntry.toLocalAnime(metadata: AniChMetadata? = null): Anime = Anime(
    title = title,
    totalEpisodes = totalEpisodes,
    watchedEpisodes = 0,
    status = requireNotNull(status),
    rating = null,
    notes = "",
    coverUrl = coverUrl,
    remoteSyncId = aniChRemoteId(id),
    aniChId = id,
    aniChResume = resume
).withAniChMetadata(metadata)

internal fun Anime.needsAniChMetadata(): Boolean =
    coverUrl.isNullOrBlank() || summary.isNullOrBlank() || airDate.isNullOrBlank() || totalEpisodes <= 0

internal fun Anime.withAniChMetadata(metadata: AniChMetadata?): Anime {
    if (metadata == null) return this
    val releaseDate = airDate?.takeIf(String::isNotBlank) ?: metadata.airDate
    val total = totalEpisodes.takeIf { it > 0 } ?: metadata.totalEpisodes ?: 0
    val released = currentEpisodes.takeIf { it > 0 } ?: metadata.airedEpisodes?.let {
        if (total > 0) it.coerceAtMost(total) else it
    } ?: 0
    return copy(
        airDate = releaseDate,
        airWeekday = airWeekday ?: weekdayFromAirDate(releaseDate),
        totalEpisodes = total,
        currentEpisodes = released,
        isFinished = airingStatusOverride?.let { !it } ?: (isFinished || metadata.finished),
        summary = summary?.takeIf(String::isNotBlank) ?: metadata.summary,
        coverUrl = coverUrl?.takeIf(String::isNotBlank) ?: metadata.coverUrl
    )
}
