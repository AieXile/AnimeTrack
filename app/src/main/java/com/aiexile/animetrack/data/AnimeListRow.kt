package com.aiexile.animetrack.data

import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus

/** 首页和时间线共用的只读投影。详情、同步、导出仍读取完整实体。 */
data class AnimeListRow(
    val id: Int,
    val title: String,
    val totalEpisodes: Int,
    val watchedEpisodes: Int,
    val status: AnimeStatus,
    val rating: Float?,
    val startDate: Long?,
    val finishDate: Long?,
    val coverUrl: String?,
    val airDate: String?,
    val bangumiId: Int?,
    val airWeekday: Int?,
    val isFinished: Boolean,
    val currentEpisodes: Int,
    val hasNewUpdate: Boolean,
    val seriesKey: String?,
    val seasonNumber: Int?,
    val lastProgressAt: Long?,
    val isPinned: Boolean,
    val isFavorite: Boolean,
    val manualOrder: Int?,
    val aniChId: Long?
) {
    /** 适配现有卡片组件。禁止将展示快照写回数据库。 */
    fun asCard() = Anime(
        notes = "",
        id = id,
        title = title,
        totalEpisodes = totalEpisodes,
        watchedEpisodes = watchedEpisodes,
        status = status,
        rating = rating,
        startDate = startDate,
        finishDate = finishDate,
        coverUrl = coverUrl,
        airDate = airDate,
        bangumiId = bangumiId,
        airWeekday = airWeekday,
        isFinished = isFinished,
        currentEpisodes = currentEpisodes,
        hasNewUpdate = hasNewUpdate,
        seriesKey = seriesKey,
        seasonNumber = seasonNumber,
        lastProgressAt = lastProgressAt,
        isPinned = isPinned,
        isFavorite = isFavorite,
        manualOrder = manualOrder,
        aniChId = aniChId
    )
}
