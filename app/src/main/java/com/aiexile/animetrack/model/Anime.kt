package com.aiexile.animetrack.model

import androidx.compose.runtime.Immutable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AnimeStatus(val displayName: String) {
    WATCHING("正在观看"),
    COMPLETED("已看完"),
    PLANNED("计划观看"),
    DROPPED("已弃番")
}

@Entity(
    tableName = "anime",
    indices = [
        Index(value = ["bangumiId"], unique = true),
        Index(value = ["tmdbId"], unique = true),
        Index(value = ["aniChId"], unique = true),
        Index(value = ["title"]),
        Index(value = ["coverUrl"]),
        Index(value = ["isFinished", "status"]),
        Index(value = ["seriesKey"])
    ]
)
@Immutable
data class Anime(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val totalEpisodes: Int,
    val watchedEpisodes: Int,
    val status: AnimeStatus,
    val rating: Float?,
    val notes: String,
    val startDate: Long? = null,
    val finishDate: Long? = null,
    val coverUrl: String? = null,
    val airDate: String? = null,
    /** 番剧完结日期（yyyy-MM-dd）。来自 Bangumi infobox「播放结束」字段，仅番剧完结后才会被填充。null 表示未拉取过或番剧尚未完结。 */
    val airEndDate: String? = null,
    val summary: String? = null,
    val bangumiId: Int? = null,
    val airWeekday: Int? = null,
    val isFinished: Boolean = false,
    val currentEpisodes: Int = 0,
    val hasNewUpdate: Boolean = false,
    val syncRemarks: String? = null,
    val tmdbId: Int? = null,
    /** 系列分组标识；关系分组可带 ID 前缀以区分同名作品。null 表示未识别为系列。 */
    val seriesKey: String? = null,
    /**
     * 由关系链或已知系列得出的显式季序（1-based；99=剧场版/外传/总集篇等特殊类型，排所有正季后）。
     * null 表示没有显式季序，堆叠排序回退到标题正则（extractSeasonNumber）+ airDate。
     */
    val seasonNumber: Int? = null,
    /** 远程封面 URL（wsrv.nl 代理或原始 URL），用于同步到后端。coverUrl 被本地化后仍保留此值。 */
    val remoteCoverUrl: String? = null,
    /** 是否已从 API 获取过简介。true 表示已尝试获取（无论 summary 是否为空），null/false 表示尚未获取。 */
    val summaryFetched: Boolean? = null,
    /**
     * 用户手动覆盖的连载状态。null 表示按 [computeIsFinished] 自动判定；
     * true 表示强制视为「连载中」（isFinished=false），false 表示强制视为「已完结」（isFinished=true）。
     * 用于详情页编辑界面允许用户手动修正系统自动判定的完结状态。
     */
    val airingStatusOverride: Boolean? = null,
    /**
     * 最近一次修改进度 / 状态的时间戳（添加番剧时也写入，作为「最近修改」排序键）。
     * 用于主界面自动排序的区块内部排序（最近修改的排前面）；null 表示从未更新过。
     */
    val lastProgressAt: Long? = null,
    /** 用户手动置顶。置顶的卡片固定排在列表最前，不受筛选/排序影响。 */
    val isPinned: Boolean = false,
    /** 是否已收藏。收藏的番剧展示在「收藏」页，仅本地有效，不参与服务器订阅同步。 */
    val isFavorite: Boolean = false,
    /**
     * 跨设备稳定的远程同步 ID（UUID）。bangumiId 为空的番剧（手动添加/B站同步）
     * 上传订阅时用作服务端 animeId，替代仅本设备稳定的本地自增 id，避免多设备
     * 拉取合并时因 ID 语义错位产生重复记录。bangumiId 非空的番剧不使用此字段。
     */
    val remoteSyncId: String? = null,
    /**
     * 服务端权威订阅 ID（subscription_id）。由订阅 v2 接口下发/回写，
     * 用于跨设备精确匹配同一订阅（服务端合并后旧行键会变，但此 ID 不变）。
     * null 表示尚未从 v2 接口拿到（旧服务端 / 尚未同步）。
     */
    val serverSubscriptionId: String? = null,
    /**
     * 是否已展示过「Bangumi 未关联」详情页提示遮罩（bangumiId 为空/为 0 时首次进入触发）。
     * 同一部番剧仅提示一次；删除后重新添加会重新提示。
     */
    val bangumiMatchHintShown: Boolean = false,
    /**
     * 用户手动排序的全局位置（0 起，越小越靠前）。null 表示从未参与过手动排序
     * （手动添加 / 同步新增 / 备份恢复的条目），排序时视为最新条目排在最前
     * （置顶之后、已设置条目之前），同组按 lastProgressAt/startDate 降序兜底。
     * 仅本地有效，不参与服务器订阅同步。
     */
    val manualOrder: Int? = null,
    /**
     * B 站番剧 season_id。B 站同步的条目在同步时直接写入；
     * 按标题匹配成功时也会回写，用于详情页一键直达 B 站播放页。
     * 仅本地有效，不参与服务器订阅同步。
     */
    val bilibiliSeasonId: Int? = null,
    /** 用户确认的 AniCh 条目关联，仅本地和 SQLite 备份使用。 */
    val aniChId: Long? = null,
    @Embedded(prefix = "aniChResume_")
    val aniChResume: AniChResume? = null
) {
    val progress: Float
        get() = if (totalEpisodes > 0) watchedEpisodes.toFloat() / totalEpisodes else 0f

    val progressPercent: Int
        get() = (progress * 100).toInt()

    val effectiveMaxEpisodes: Int
        get() = if (totalEpisodes > 0) totalEpisodes else if (currentEpisodes > 0) currentEpisodes else 0
}
