package com.aiexile.animetrack.data

import android.util.Log
import androidx.room.withTransaction
import com.aiexile.animetrack.BuildConfig
import com.aiexile.animetrack.data.network.AniChClient
import com.aiexile.animetrack.data.network.AniChMetadata
import com.aiexile.animetrack.data.network.BangumiSearchFilter
import com.aiexile.animetrack.data.network.BangumiSearchRequest
import com.aiexile.animetrack.data.network.BangumiSubject
import com.aiexile.animetrack.data.network.BangumiSubjectDetail
import com.aiexile.animetrack.data.network.BangumiImageUrlResolver
import com.aiexile.animetrack.data.network.CoverDownloader
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.data.network.RetrofitClient
import com.aiexile.animetrack.data.network.TmdbTvDetail
import com.aiexile.animetrack.data.network.TmdbTvShow
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import com.aiexile.animetrack.model.SearchResult
import com.aiexile.animetrack.model.SearchSource
import com.aiexile.animetrack.data.sync.SubscriptionMerger
import com.aiexile.animetrack.data.sync.AniChImportChoice
import com.aiexile.animetrack.data.sync.AniChImportResult
import com.aiexile.animetrack.data.sync.AniChBackfillResult
import com.aiexile.animetrack.data.sync.AniChPreviewChangedException
import com.aiexile.animetrack.data.sync.needsAniChMetadata
import com.aiexile.animetrack.data.sync.previewAniChImport
import com.aiexile.animetrack.data.sync.toLocalAnime
import com.aiexile.animetrack.data.sync.withAniChMetadata
import com.aiexile.animetrack.data.sync.SubscriptionSyncService
import com.aiexile.animetrack.data.sync.SubscriptionTombstoneApplier
import com.aiexile.animetrack.data.sync.WebDAVAutoSyncManager
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.di.ImportBannerState
import com.aiexile.animetrack.ui.home.SeriesMatcher
import com.aiexile.animetrack.util.RatingUtils
import com.aiexile.animetrack.util.cleanSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

interface AnimeRepository {

    /** 事务成功后才发送已有条目的进度变化。新增、元数据更新不触发首页定位。 */
    val progressChanges: Flow<Anime>

    fun getAllAnimes(): Flow<List<Anime>>

    /** 只读卡片，修改和删除前按 id 获取完整实体。 */
    fun observeCards(): Flow<List<Anime>>

    fun getAnimesByStatus(status: AnimeStatus): Flow<List<Anime>>

    /** 按状态分组统计数量，供个人页追番统计栏使用 */
    fun getStatusCounts(): Flow<List<StatusCount>>

    /** 清空本机全部追番数据（注销账号后按用户选择执行） */
    suspend fun deleteAllAnimes()

    suspend fun getAnimeById(id: Int): Anime?

    fun observeAnimeById(id: Int): Flow<Anime?>

    suspend fun insertAnime(anime: Anime): Long

    suspend fun updateAnime(anime: Anime)

    /** 返回改动前的完整记录，供卡片同步和日志使用。 */
    suspend fun changeWatchStatus(id: Int, status: AnimeStatus): Anime?

    /**
     * 纯本地更新：只写入数据库并通知本地同步（WebDAV），不触发后端订阅同步。
     * 适用于封面本地化、简介/开播信息回填、完结状态重算等内部字段变更。
     * @return 更新前的旧数据（不存在则为 null），便于调用方按需比对。
     */
    suspend fun updateAnimeInternal(anime: Anime): Anime?

    /**
     * 批量更新番剧（单事务写库）：与逐条调用 [updateAnime] 的最终状态与副作用一致
     * （WebDAV 通知合并为一次、完结统计逐条比对、去抖 reassign、逐条条件性后端同步），
     * 但只触发一次 Room 失效，避免启动期批量同步时 N 次事务引发 N 次列表重算。
     */
    suspend fun batchUpdateAnimes(animes: List<Anime>)

    /**
     * 批量纯本地更新（单事务写库）：与逐条调用 [updateAnimeInternal] 一致
     * （仅 WebDAV 通知 + 完结统计 + 标题变化 reassign，不触发后端同步）。
     * @return 与入参顺序对应的旧数据列表（不存在则为 null）
     */
    suspend fun batchUpdateAnimesInternal(animes: List<Anime>): List<Anime?>

    /**
     * 批量写入手动排序位置（单事务）。纯本地 UI 偏好：
     * 不触发后端订阅同步、完结统计与 WebDAV 通知。
     */
    suspend fun updateManualOrders(orders: List<Pair<Int, Int>>)

    /**
     * 手动触发后端订阅同步（POST /subscriptions/add）。
     * 供 ViewModel 在防抖后统一调用，避免逐集更新时频繁请求后端。
     */
    fun syncAnimeToServer(anime: Anime)

    /** 标记「Bangumi 未关联」详情页提示已展示（同一部番剧仅提示一次） */
    suspend fun markBangumiMatchHintShown(id: Int)

    suspend fun deleteAnime(anime: Anime)

    /**
     * 同标题重复卡清理前置：把 [duplicate] 的同步身份落到 [keeper]。
     *
     * 本地缺 remoteSyncId / serverSubscriptionId 时直接补齐，并把被删卡的稳定键
     * 作为 supersededKeys 上传，服务端据此把两行别名合并到保留行。
     */
    suspend fun handoffDuplicateIdentity(keeper: Anime, duplicate: Anime)

    /**
     * 同标题重复卡清理：只删本地行，不走上行删除。
     *
     * 服务端那一行已在 [handoffDuplicateIdentity] 中并入保留行；
     * 若再发 remove，会按别名解析到保留行，把保留卡也删掉。
     */
    suspend fun deleteDuplicateAnimeLocally(anime: Anime)

    suspend fun getAnimeByTitle(title: String): Anime?

    suspend fun getAnimeByBangumiId(bangumiId: Int): Anime?

    suspend fun insertAnimes(animes: List<Anime>)

    /**
     * 批量插入番剧（单事务），并保留与单条 insertAnime 等价的副作用：
     * - remoteCoverUrl 计算
     * - WebDAV 通知
     * - usageStats 自增
     * - 单次去抖 reassignSeriesKeys
     * - 逐条 syncSubscriptionToServer
     * @param syncToBangumi 用户主动添加时设为 true；从远端拉取时不回写 Bangumi
     * @return 与入参顺序对应的插入结果 ID 列表（OnConflict IGNORE 时为 -1）
     */
    suspend fun batchInsertAnimes(animes: List<Anime>, syncToBangumi: Boolean = false): List<Long>

    suspend fun importAniChCollection(choices: List<AniChImportChoice>): AniChImportResult

    suspend fun backfillAniChMetadata(): AniChBackfillResult

    suspend fun getAnimesWithoutCover(): List<Anime>

    suspend fun searchBangumi(query: String): List<BangumiSubject>

    suspend fun searchTmdb(query: String): List<SearchResult>

    /** TMDB 原始搜索结果，供标题精确匹配等需要 original_name 的场景使用 */
    suspend fun searchTmdbTvShows(query: String): List<TmdbTvShow>

    suspend fun searchAll(query: String): List<SearchResult>

    suspend fun getTmdbTvDetail(tmdbId: Int): TmdbTvDetail

    suspend fun fetchBangumiDetail(bangumiId: Int): BangumiSubjectDetail?

    /** 获取 Bangumi 条目详情（不捕获异常，供调用方区分失败原因） */
    suspend fun getBangumiSubjectDetail(bangumiId: Int): BangumiSubjectDetail

    suspend fun getAnimeByTmdbId(tmdbId: Int): Anime?

    fun getAiringAnimes(): Flow<List<Anime>>

    suspend fun getAiringAnimesList(): List<Anime>

    suspend fun getAiringAnimesWithBangumiId(): List<Anime>

    /** 全部连载中且关联 Bangumi 的番剧（组件后台同步的全量更新检查入口） */
    suspend fun getAiringAnimesWithBangumiIdAll(): List<Anime>

    suspend fun clearNewUpdate(id: Int)

    /**
     * 设置/取消置顶。置顶的卡片固定排在主界面列表最前，不受筛选/排序影响。
     * 纯本地字段变更，不触发后端订阅同步，但会通知 WebDAV 备份。
     */
    suspend fun setPinned(id: Int, isPinned: Boolean)

    /** 收藏页数据源：仅已收藏番剧，最近添加的在前 */
    fun getFavoriteAnimes(): Flow<List<Anime>>

    /**
     * 设置/取消收藏。收藏仅本地有效：不触发后端订阅同步，但会通知 WebDAV 备份。
     */
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    /**
     * 重新识别所有番剧的 seriesKey 并持久化。
     * 在添加/删除番剧或 app 启动时调用，避免每次列表刷新都重新匹配标题。
     */
    suspend fun reassignSeriesKeys()

    fun downloadCoverAsync(animeId: Int, coverUrl: String?, bangumiId: Int?, tmdbId: Int?)

    /**
     * 启动期封面自愈：扫描全库修复因清理缓存/文件误删导致的封面异常。
     * - coverUrl 为本地路径但文件缺失（清理工具误删 filesDir）→ 用 remoteCoverUrl 重新本地化，无源则置空
     * - coverUrl 为空串脏数据 → 同上处理
     * - coverUrl 为网络 URL（本地化失败残留）→ 幂等重触发本地化（文件已存在时仅回写路径，不发网络请求）
     * 由 Application.onCreate 挂载，进程级仅执行一次。
     */
    fun healMissingCoversAsync()

    /**
     * 在应用级协程中补全番剧封面/简介等信息，不会因 ViewModel 销毁而中断。
     * @param animesToSync 指定补全列表；空列表时自动捞取所有无封面的番剧
     * @param notifySuccess 全部成功时是否发送全局横幅（手动触发场景为 true，导入/启动自动补全静默）
     */
    fun syncCoversInBackground(
        animesToSync: List<Anime> = emptyList(),
        notifySuccess: Boolean = false
    )

    /**
     * 启动时检查是否存在元数据缺失的番剧（无封面），存在且距上次自动补全超过 24 小时则触发补全。
     * 覆盖场景：导入时网络不可达（如未挂代理）导致 Bangumi 匹配失败，恢复网络后重启应用自动补齐。
     */
    fun triggerCoverBackfillIfNeeded()

    /**
     * 从后端同步订阅列表到本地数据库。
     * - 仅更新订阅状态字段（isSubscribed、isFinished、airWeekday）
     * - 不覆盖番剧的完整信息（标题、封面、集数等）
     * - 本地不存在的番剧跳过（不插入）
     * - 同步失败静默处理，不影响用户使用
     */
    suspend fun syncSubscriptionsFromServer()

    /**
     * 在应用级协程中触发订阅同步（脱离 UI 生命周期，避免登录后 UI 切换导致协程被取消）。
     */
    fun triggerSyncSubscriptionsFromServer()

    /**
     * 防抖触发订阅同步：3 秒内多次调用只执行最后一次，正在执行时跳过新请求。
     * 适用于批量导入/同步后触发（Bilibili 同步、Markdown 导入、WebDAV 恢复）。
     */
    fun triggerSyncSubscriptionsFromServerDebounced()

    /**
     * 只从后端拉取订阅列表合并到本地（不上传本地数据）。
     * 适用于 App 冷启动 / 从后台切回前台，避免每次都上传所有本地数据。
     */
    fun triggerPullSubscriptionsFromServer()
}

class AnimeRepositoryImpl(
    private val animeDao: AnimeDao,
    private val context: android.content.Context
) : AnimeRepository {

    /**
     * 订阅同步编排（单条读写、全量同步、拉取、待删除补偿）。
     * lazy 以避免构造期泄漏 this；合并/墓碑规则分别见 [SubscriptionMerger]、
     * [SubscriptionTombstoneApplier]，此处只负责调度顺序。
     */
    private val subscriptionSyncService by lazy {
        SubscriptionSyncService(animeDao, this, appScope, ::computeRemoteCoverUrl)
    }

    /** 封面本地化写库合批队列：key=animeId，value=最新 coverUrl（flush 前合并同 id 的更新） */
    private val pendingCoverUrlUpdates = ConcurrentHashMap<Int, String>()
    private val coverBatcherStarted = AtomicBoolean(false)

    @Volatile
    private var seriesRelations: Map<Int, List<BangumiSeriesResolver.SubjectRelation>> = emptyMap()
    private val seriesRecomputeMutex = Mutex()
    private val seriesRelationRequests by lazy {
        // 合并同步期间的触发，但在本轮结束后重查新添加/重新匹配的条目。
        Channel<Unit>(Channel.CONFLATED).also { requests ->
            appScope.launch {
                val sync = BangumiSeriesRelationSync(fetchRelations = ::fetchSeriesRelations)
                for (request in requests) {
                    val ids = animeDao.seriesSubjectIds().toSet()
                    sync.sync(ids) { snapshot ->
                        seriesRelations = snapshot
                        recomputeAndPersistSeriesKeys()
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "AnimeTrack"
        private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        // 下载封面并发上限。启动期可考虑后续优化为动态调整（如启动期 2、空闲期 3），
        // 但 Semaphore 无法动态调整且重建会丢失排队任务，当前保持固定 3。
        private val downloadSemaphore = Semaphore(3)
        /** 订阅同步互斥锁、防抖标志与重试参数在 SubscriptionSyncService 内 */
        /** reassignSeriesKeys 防抖延迟，批量增删时只执行最后一次 */
        private const val REASSIGN_DEBOUNCE_MS = 1000L
        /** Bangumi 关系拉取间隔（毫秒），与封面补全节奏一致，避免触发限流 */
        private const val RELATIONS_FETCH_INTERVAL_MS = 700L
        /** 封面本地化写库合批 flush 延迟：短时间内的多次封面更新合并为一次事务写库 */
        private const val COVER_BATCH_FLUSH_MS = 300L
        /** reassignSeriesKeys 防抖 Job（在 appScope 上调度，cancel/replace 安全） */
        @Volatile
        private var reassignSeriesKeysJob: Job? = null
    }

    private val progressEvents = MutableSharedFlow<Anime>(
        extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val progressChanges: Flow<Anime> = progressEvents

    // 首页与时间线重叠订阅时只执行一次 Room 查询，最后一个订阅退出后释放快照。
    private val cards by lazy {
        flow {
            var previous: List<AnimeListRow>? = null
            var cards = emptyList<Anime>()
            animeDao.observeListRows().collect { rows ->
                val old = previous
                if (old == rows) return@collect
                // 两次查询都按 id 降序排列，线性归并，插入或删除也能复用未变化的卡片。
                var i = 0
                cards = rows.map { row ->
                    while (old != null && i < old.size && old[i].id > row.id) i++
                    if (old != null && i < old.size && old[i] == row) cards[i] else row.asCard()
                }
                previous = rows
                emit(cards)
            }
        }.shareIn(appScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), replay = 1)
    }

    override fun observeCards(): Flow<List<Anime>> = cards

    override fun getAllAnimes(): Flow<List<Anime>> {
        if (BuildConfig.DEBUG) Log.d(TAG, "getAllAnimes: Getting all animes from DAO")
        return animeDao.getAllAnimes()
    }

    override fun getAnimesByStatus(status: AnimeStatus): Flow<List<Anime>> {
        return animeDao.getAnimesByStatus(status)
    }

    override fun getStatusCounts(): Flow<List<StatusCount>> {
        return animeDao.getStatusCounts()
    }

    override suspend fun deleteAllAnimes() {
        val database = AnimeDatabase.getDatabase(context)
        database.withTransaction {
            database.favoriteFolderDao().deleteFolders()
            animeDao.deleteAllAnimes()
        }
    }

    override suspend fun getAnimeById(id: Int): Anime? {
        return animeDao.getAnimeById(id)
    }

    override fun observeAnimeById(id: Int): Flow<Anime?> {
        return animeDao.observeAnimeById(id)
    }

    override suspend fun insertAnime(anime: Anime): Long {
        if (BuildConfig.DEBUG) Log.d(TAG, "insertAnime: Inserting anime - $anime")
        // 如果 coverUrl 是远程 URL，保存其可公开访问版本到 remoteCoverUrl
        // coverUrl 后续会被本地化（下载到本地路径），remoteCoverUrl 保留用于同步到后端
        val animeToInsert = (anime.remoteCoverUrl?.let { anime } ?: run {
            val remoteUrl = computeRemoteCoverUrl(anime.coverUrl) ?: return@run anime
            anime.copy(remoteCoverUrl = remoteUrl)
        }).let {
            // 添加视为一次「修改」：把添加时刻写入 lastProgressAt（已有值时保留）。
            // 主列表按「最后修改时间」排序（lastProgressAt 回退 startDate），
            // 若不写入则新番剧只能按 startDate 排序，会被之前改过状态/进度的番剧长期压在后面
            it.copy(lastProgressAt = it.lastProgressAt ?: System.currentTimeMillis())
        }
        val id = animeDao.insertAnime(animeToInsert)
        if (BuildConfig.DEBUG) Log.d(TAG, "insertAnime: Inserted with id=$id")
        // 用户操作时间线：新增是否落库、是否带 Bangumi 绑定，直接决定后续同步行为
        if (id > 0) {
            AppLogManager.i(
                TAG,
                "新增番剧: ${animeToInsert.title} (id=$id, bangumiId=${animeToInsert.bangumiId})"
            )
        } else {
            AppLogManager.w(TAG, "新增番剧写入失败（返回 id=$id）: ${animeToInsert.title}")
        }
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
        if (id > 0) {
            com.aiexile.animetrack.di.AppContainer.getUsageStatsRepository().incrementAddedAnime()
            triggerReassignSeriesKeysDebounced()
            // 同步订阅到后端。必须带上刚落库的 id：上传回写的 remoteSyncId /
            // serverSubscriptionId 都按本地 id 更新，id=0 会静默写成空，导致这条
            // 服务端订阅在本地没有身份键，其他设备删除后墓碑匹配不到、卡片删不掉
            subscriptionSyncService.syncSubscriptionToServer(
                animeToInsert.copy(id = id.toInt()),
                isAdd = true,
                explicitAdd = true
            )
            syncAddedAnimeToBangumi(animeToInsert)
        }
        return id
    }

    private fun syncAddedAnimeToBangumi(anime: Anime) {
        val bangumiId = anime.bangumiId ?: return
        appScope.launch {
            val syncManager = com.aiexile.animetrack.di.AppContainer.getSyncManager()
            if (anime.watchedEpisodes > 0) {
                syncManager.pushProgressThenStatus(bangumiId, anime.watchedEpisodes, anime.status)
            } else {
                syncManager.pushStatusToRemote(bangumiId, anime.status)
            }
        }
    }

    override suspend fun updateAnimeInternal(anime: Anime): Anime? {
        // 与批量路径共用单事务实现，副作用一致
        return batchUpdateAnimesInternal(listOf(anime)).firstOrNull()
    }

    override suspend fun batchUpdateAnimesInternal(animes: List<Anime>): List<Anime?> {
        if (animes.isEmpty()) return emptyList()
        val database = AnimeDatabase.getDatabase(context)
        // 单事务内读取旧值并写入：N 次写库只触发一次 Room 失效（一次列表重算）
        val oldAnimes = database.withTransaction {
            animes.map { anime -> updateAnimePreservingFavorite(anime) }
        }
        // 副作用在事务外执行（与 batchInsertAnimes 一致）
        notifyBatchUpdates(animes, oldAnimes)
        return oldAnimes
    }

    private suspend fun notifyBatchUpdates(animes: List<Anime>, oldAnimes: List<Anime?>) {
        var completedCount = 0
        var seriesMatchChanged = false
        var progressTarget: Anime? = null
        for (index in animes.indices) {
            val old = oldAnimes[index]
            val anime = animes[index]
            progressTarget = selectProgressTarget(progressTarget, old, anime)
            // 检测状态变为已看完时记录完结统计
            if (old != null && old.status != AnimeStatus.COMPLETED && anime.status == AnimeStatus.COMPLETED) {
                completedCount++
            }
            // 标题或 Bangumi 匹配变化时重新识别系列
            if (old != null && (old.title != anime.title || old.bangumiId != anime.bangumiId)) {
                seriesMatchChanged = true
            }
        }
        progressTarget?.let(progressEvents::tryEmit)
        if (completedCount > 0) {
            val usageStats = com.aiexile.animetrack.di.AppContainer.getUsageStatsRepository()
            repeat(completedCount) { usageStats.incrementCompletedAnime() }
        }
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
        if (seriesMatchChanged) {
            triggerReassignSeriesKeysDebounced()
        }
    }

    /** 避免从旧的详情快照写回时覆盖收藏及刚导入的续播位置。 */
    private suspend fun updateAnimePreservingFavorite(anime: Anime): Anime? {
        val old = animeDao.getAnimeById(anime.id) ?: return null
        val aniChId = anime.aniChId ?: old.aniChId
        val resume = old.aniChResume?.takeIf {
            old.aniChId == aniChId && it.isNewerThan(anime.aniChResume)
        } ?: anime.aniChResume
        animeDao.updateAnime(anime.copy(isFavorite = old.isFavorite, aniChId = aniChId, aniChResume = resume))
        return old
    }

    override suspend fun batchUpdateAnimes(animes: List<Anime>) {
        if (animes.isEmpty()) return
        val oldAnimes = batchUpdateAnimesInternal(animes)
        syncBatchUpdates(animes, oldAnimes)
    }

    private fun syncBatchUpdates(animes: List<Anime>, oldAnimes: List<Anime?>) {
        // 仅当用户可见字段变化时才同步到后端（与 updateAnime 逐条行为一致）
        for ((old, anime) in oldAnimes.zip(animes)) {
            if (shouldSyncToServer(old, anime)) {
                subscriptionSyncService.syncSubscriptionToServer(anime, isAdd = true, oldAnime = old)
            }
        }
    }

    override suspend fun changeWatchStatus(id: Int, status: AnimeStatus): Anime? {
        val (old, updated) = animeDao.changeWatchStatus(id, status, System.currentTimeMillis()) ?: return null
        notifyBatchUpdates(listOf(updated), listOf(old))
        syncUpdate(updated, old)
        return old
    }

    override suspend fun updateAnime(anime: Anime) {
        syncUpdate(anime, updateAnimeInternal(anime))
    }

    private fun syncUpdate(anime: Anime, oldAnime: Anime?) {
        // 仅当用户可见字段变化时才同步到后端，避免封面/简介等内部回填触发无谓的 POST
        if (shouldSyncToServer(oldAnime, anime)) {
            AppLogManager.i(
                TAG,
                "更新并同步: ${anime.title}, 进度 ${oldAnime?.watchedEpisodes}→${anime.watchedEpisodes}, " +
                    "状态 ${oldAnime?.status}→${anime.status}"
            )
            subscriptionSyncService.syncSubscriptionToServer(anime, isAdd = true, oldAnime = oldAnime)
        }
    }

    override suspend fun updateManualOrders(orders: List<Pair<Int, Int>>) {
        if (orders.isEmpty()) return
        animeDao.updateManualOrders(orders)
    }

    override fun syncAnimeToServer(anime: Anime) {
        subscriptionSyncService.syncSubscriptionToServer(anime, isAdd = true)
    }

    override suspend fun markBangumiMatchHintShown(id: Int) {
        animeDao.markBangumiMatchHintShown(id)
    }

    /**
     * 判断本次更新是否需要同步到后端。
     * 仅关注用户可见/后端关心的字段：状态、观看进度、评分、备注、标题、完结状态、Bangumi 绑定。
     * oldAnime 为 null（新数据或查不到）时保守返回 true。
     *
     * isFinished 纳入比对的原因：后端用 isAiring(0/1) 表示连载状态，
     * 当本地因拉取到 Bangumi infobox「播放结束」而把 isFinished 翻为 true 时，
     * 需要触发 syncSubscriptionToServer 把 isAiring 更新为 0。
     *
     * bangumiId 纳入比对的原因：详情页搜索重新匹配只改 bangumiId（封面/简介等元数据
     * 回填不触发同步），若不上传，服务器上仍是旧标识（'0'/UUID/旧本地 id）的寄生行，
     * 重启拉取合并时按旧标题/无效 id 匹配失败，会插入"幽灵卡片"（旧名、无元数据）。
     */
    private fun shouldSyncToServer(oldAnime: Anime?, newAnime: Anime): Boolean {
        if (oldAnime == null) return true
        return oldAnime.status != newAnime.status
                || oldAnime.watchedEpisodes != newAnime.watchedEpisodes
                || oldAnime.rating != newAnime.rating
                || oldAnime.notes != newAnime.notes
                || oldAnime.title != newAnime.title
                || oldAnime.isFinished != newAnime.isFinished
                || oldAnime.bangumiId != newAnime.bangumiId
    }

    override suspend fun deleteAnime(anime: Anime) {
        // 墓碑先落盘（挂起写库完成才继续）：网络删除失败或进程在请求发出前被杀时，
        // 下次同步前按墓碑补偿重试，防止服务器残留行合并时被重新插回本地（复活）
        AppLogManager.i(TAG, "删除番剧: ${anime.title} (id=${anime.id}, bangumiId=${anime.bangumiId})")
        subscriptionSyncService.recordPendingDeletions(anime)
        // 先同步取消订阅到后端
        subscriptionSyncService.syncSubscriptionToServer(anime, isAdd = false)
        animeDao.deleteAnime(anime)
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
        triggerReassignSeriesKeysDebounced()
    }

    override suspend fun handoffDuplicateIdentity(keeper: Anime, duplicate: Anime) {
        AppLogManager.i(
            TAG,
            "重复卡身份移交: ${duplicate.title} (id=${duplicate.id}) -> ${keeper.title} (id=${keeper.id})"
        )
        var merged = keeper
        if (merged.remoteSyncId == null) {
            merged = merged.copy(remoteSyncId = duplicate.remoteSyncId)
        }
        if (merged.serverSubscriptionId == null) {
            merged = merged.copy(serverSubscriptionId = duplicate.serverSubscriptionId)
        }
        if (merged != keeper) {
            updateAnimeInternal(merged)
        }
        // 以被删卡作为 oldAnime 上传保留卡：被删卡的稳定键进入 supersededKeys，
        // 服务端把两条订阅别名合并到保留行
        subscriptionSyncService.syncSubscriptionToServer(
            anime = merged,
            isAdd = true,
            oldAnime = duplicate,
            explicitAdd = true
        )
    }

    override suspend fun deleteDuplicateAnimeLocally(anime: Anime) {
        AppLogManager.i(TAG, "清理同标题重复卡: ${anime.title} (id=${anime.id})")
        animeDao.deleteAnime(anime)
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
        triggerReassignSeriesKeysDebounced()
    }

    override suspend fun getAnimeByTitle(title: String): Anime? {
        return animeDao.getAnimeByTitle(title)
    }

    override suspend fun getAnimeByBangumiId(bangumiId: Int): Anime? {
        return animeDao.getAnimeByBangumiId(bangumiId)
    }

    override suspend fun insertAnimes(animes: List<Anime>) {
        animeDao.insertAnimes(animes)
    }

    override suspend fun batchInsertAnimes(animes: List<Anime>, syncToBangumi: Boolean): List<Long> {
        if (animes.isEmpty()) return emptyList()
        val animesToInsert = prepareBatchInserts(animes)
        val database = AnimeDatabase.getDatabase(context)
        val ids = database.withTransaction {
            animesToInsert.map { animeDao.insertAnime(it) }
        }
        notifyBatchInserts(animesToInsert, ids, syncToBangumi)
        return ids
    }

    private fun prepareBatchInserts(animes: List<Anime>): List<Anime> {
        // 与单条 insertAnime 一致：保存可公开访问的远程封面 URL；
        // 并把添加时刻写入 lastProgressAt（批内按序递增毫秒，保持导入顺序），
        // 使主列表「最后修改时间」排序对同步新增的番剧同样生效
        val baseTime = System.currentTimeMillis()
        return animes.mapIndexed { index, anime ->
            val withRemoteCover = anime.remoteCoverUrl?.let { anime } ?: run {
                val remoteUrl = computeRemoteCoverUrl(anime.coverUrl) ?: return@run anime
                anime.copy(remoteCoverUrl = remoteUrl)
            }
            withRemoteCover.copy(lastProgressAt = withRemoteCover.lastProgressAt ?: baseTime + index)
        }
    }

    private suspend fun notifyBatchInserts(
        animesToInsert: List<Anime>,
        ids: List<Long>,
        syncToBangumi: Boolean
    ) {
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
        // 仅对成功插入的项触发副作用（与单条 insertAnime 的 id > 0 判断一致）
        val successAnimes = mutableListOf<Anime>()
        for ((anime, id) in animesToInsert.zip(ids)) {
            if (id > 0) {
                com.aiexile.animetrack.di.AppContainer.getUsageStatsRepository().incrementAddedAnime()
                // 回填落库 id：后续上传要用它回写 remoteSyncId / serverSubscriptionId
                successAnimes.add(anime.copy(id = id.toInt()))
            }
        }
        if (successAnimes.isNotEmpty()) {
            // 单次去抖触发 reassignSeriesKeys，不在事务内调用
            triggerReassignSeriesKeysDebounced()
            // 同步订阅到后端（批量，与单条 insertAnime 行为一致）
            successAnimes.forEach { anime ->
                subscriptionSyncService.syncSubscriptionToServer(anime, isAdd = true, explicitAdd = true)
                if (syncToBangumi) syncAddedAnimeToBangumi(anime)
            }
        }
    }

    private val aniChClient by lazy { AniChClient() }

    override suspend fun importAniChCollection(choices: List<AniChImportChoice>): AniChImportResult {
        val missing = choices.filter { it.entry.status != null && it.target?.needsAniChMetadata() != false }
            .map { it.entry.id }
        val metadata = aniChClient.fetchMetadata(missing)
        // Finish the post-commit notifications even if the settings page is closed while saving.
        return withContext(NonCancellable) { persistAniChCollection(choices, metadata) }
    }

    private suspend fun persistAniChCollection(
        choices: List<AniChImportChoice>,
        metadata: Map<Long, AniChMetadata>
    ): AniChImportResult {
        val inserted = mutableListOf<Anime>()
        val insertedIds = mutableListOf<Long>()
        val updated = mutableListOf<Anime>()
        val previous = mutableListOf<Anime>()
        val targets = hashSetOf<Int>()
        val database = AnimeDatabase.getDatabase(context)
        database.withTransaction {
            val entries = choices.map { it.entry }
            if (entries.map { it.id }.toSet().size != entries.size) throw AniChPreviewChangedException()
            val previews = previewAniChImport(entries, animeDao.getAllAnimesList())
            val newEntries = mutableListOf<Anime>()
            val now = System.currentTimeMillis()
            for ((choice, preview) in choices.zip(previews)) {
                if (choice.expectedLinkedId != preview.linked?.id ||
                    choice.expectedCandidateIds != preview.candidates.map { it.id }.toSet()
                ) throw AniChPreviewChangedException()
                val entry = choice.entry
                val chosen = choice.target
                if (chosen == null) {
                    if (preview.linked != null || entry.status == null) throw AniChPreviewChangedException()
                    newEntries += entry.toLocalAnime(metadata[entry.id])
                    continue
                }
                val target = preview.linked?.takeIf { it.id == chosen.id }
                    ?: preview.candidates.firstOrNull { it.id == chosen.id }
                    ?: throw AniChPreviewChangedException()
                if (!targets.add(target.id) || (entry.status != null && target.status != chosen.status)) {
                    throw AniChPreviewChangedException()
                }
                val status = entry.status ?: target.status
                val statusChanged = target.status != status
                val resume = entry.resume?.takeIf { it.isNewerThan(target.aniChResume) } ?: target.aniChResume
                val merged = target.copy(
                    status = status,
                    lastProgressAt = if (statusChanged) now else target.lastProgressAt,
                    aniChId = entry.id,
                    aniChResume = resume
                ).withAniChMetadata(metadata[entry.id])
                if (merged == target) continue
                animeDao.updateAnime(merged)
                previous += target
                updated += merged
            }
            inserted += prepareBatchInserts(newEntries)
            for (anime in inserted) {
                val id = animeDao.insertAnime(anime)
                if (id <= 0) throw AniChPreviewChangedException()
                insertedIds += id
            }
        }
        if (inserted.isNotEmpty()) notifyBatchInserts(inserted, insertedIds, syncToBangumi = false)
        if (updated.isNotEmpty()) {
            notifyBatchUpdates(updated, previous)
            syncBatchUpdates(updated, previous)
        }
        val changes = updated.zip(previous)
        return AniChImportResult(
            added = inserted.size,
            updated = changes.count { (new, old) -> new.status != old.status },
            linked = changes.count { (new, old) -> new.aniChId != old.aniChId },
            resumed = inserted.count { it.aniChResume != null } +
                changes.count { (new, old) -> new.aniChResume != old.aniChResume }
        )
    }

    override suspend fun backfillAniChMetadata(): AniChBackfillResult {
        val pending = animeDao.getAllAnimesList().filter { it.aniChId != null && it.needsAniChMetadata() }
        if (pending.isEmpty()) return AniChBackfillResult(0, 0)
        val metadata = aniChClient.fetchMetadata(pending.mapNotNull { it.aniChId })
        val database = AnimeDatabase.getDatabase(context)
        return withContext(NonCancellable) {
            val changed = database.withTransaction {
                pending.mapNotNull { expected ->
                    val local = animeDao.getAnimeById(expected.id) ?: return@mapNotNull null
                    if (local.aniChId != expected.aniChId) return@mapNotNull null
                    val merged = local.withAniChMetadata(metadata[local.aniChId])
                    if (merged == local) return@mapNotNull null
                    val updated = merged.copy(
                        remoteCoverUrl = merged.remoteCoverUrl ?: computeRemoteCoverUrl(merged.coverUrl)
                    )
                    animeDao.updateAnime(updated)
                    local to updated
                }
            }
            if (changed.isNotEmpty()) {
                notifyBatchUpdates(changed.map { it.second }, changed.map { it.first })
                syncBatchUpdates(changed.map { it.second }, changed.map { it.first })
            }
            AniChBackfillResult(changed.size, pending.count { it.aniChId !in metadata })
        }
    }

    override suspend fun getAnimesWithoutCover(): List<Anime> {
        return animeDao.getAnimesWithoutCover()
    }

    override suspend fun searchBangumi(query: String): List<BangumiSubject> {
        val response = RetrofitClient.bangumiApi.searchSubjects(
            BangumiSearchRequest(
                keyword = query,
                sort = "match",
                filter = BangumiSearchFilter(type = listOf(2))
            )
        )
        return response.data
    }

    override suspend fun searchTmdb(query: String): List<SearchResult> {
        return searchTmdbTvShows(query).map { show ->
            SearchResult(
                source = SearchSource.TMDB,
                sourceId = show.id,
                title = show.name,
                coverUrl = show.coverUrl,
                episodeCount = null,
                airDate = show.firstAirDate,
                rating = show.voteAverage,
                summary = show.overview,
                episodeCountText = show.episodeCountText
            )
        }
    }

    override suspend fun searchTmdbTvShows(query: String): List<TmdbTvShow> {
        return RetrofitClient.tmdbApi.searchTv(query = query).results
    }

    override suspend fun searchAll(query: String): List<SearchResult> {
        val bangumiResults = try {
            val response = RetrofitClient.bangumiApi.searchSubjects(
                BangumiSearchRequest(
                    keyword = query,
                    sort = "match",
                    filter = BangumiSearchFilter(type = listOf(2))
                )
            )
            response.data.map { subject ->
                SearchResult(
                    source = SearchSource.BANGUMI,
                    sourceId = subject.id,
                    title = subject.displayName,
                    coverUrl = subject.coverUrl,
                    episodeCount = subject.episodeCount,
                    airDate = subject.date,
                    rating = subject.score?.toFloat(),
                    summary = subject.summary,
                    episodeCountText = subject.episodeCountText
                )
            }
        } catch (e: Exception) {
            AppLogManager.e(TAG, "Bangumi search failed in searchAll", e)
            emptyList()
        }

        val tmdbResults = try {
            searchTmdb(query)
        } catch (e: Exception) {
            AppLogManager.e(TAG, "TMDB search failed in searchAll", e)
            emptyList()
        }

        return bangumiResults + tmdbResults
    }

    override suspend fun getTmdbTvDetail(tmdbId: Int): TmdbTvDetail {
        return RetrofitClient.tmdbApi.getTvDetail(tmdbId)
    }

    override suspend fun fetchBangumiDetail(bangumiId: Int): BangumiSubjectDetail? {
        return try {
            RetrofitClient.bangumiApi.getSubjectDetail(bangumiId)
        } catch (e: Exception) {
            AppLogManager.e(TAG, "Failed to fetch Bangumi detail for bangumiId: $bangumiId", e)
            null
        }
    }

    override suspend fun getBangumiSubjectDetail(bangumiId: Int): BangumiSubjectDetail {
        return RetrofitClient.bangumiApi.getSubjectDetail(bangumiId)
    }

    override suspend fun getAnimeByTmdbId(tmdbId: Int): Anime? {
        return animeDao.getAnimeByTmdbId(tmdbId)
    }

    override fun getAiringAnimes(): Flow<List<Anime>> {
        return animeDao.getAiringAnimes()
    }

    override suspend fun getAiringAnimesList(): List<Anime> {
        return animeDao.getAiringAnimesList()
    }

    override suspend fun getAiringAnimesWithBangumiId(): List<Anime> {
        return animeDao.getAiringAnimesWithBangumiId()
    }

    override suspend fun getAiringAnimesWithBangumiIdAll(): List<Anime> {
        return animeDao.getAiringAnimesWithBangumiIdAll()
    }

    override suspend fun clearNewUpdate(id: Int) {
        animeDao.clearNewUpdate(id)
    }

    override suspend fun setPinned(id: Int, isPinned: Boolean) {
        animeDao.setPinned(id, isPinned)
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
    }

    override fun getFavoriteAnimes(): Flow<List<Anime>> {
        return animeDao.getFavoriteAnimes()
    }

    override suspend fun setFavorite(id: Int, isFavorite: Boolean) {
        val database = AnimeDatabase.getDatabase(context)
        database.withTransaction {
            animeDao.setFavorite(id, isFavorite)
            if (!isFavorite) database.favoriteFolderDao().removeAnimeFromFolders(id)
        }
        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
    }

    /**
     * 防抖触发 reassignSeriesKeys：[REASSIGN_DEBOUNCE_MS] 内多次调用只执行最后一次。
     * 适用于 insertAnime/updateAnime/deleteAnime 等可能连续触发的场景，
     * 避免 SeriesMatcher 全表扫描重复执行。
     *
     * 注意：cancel + 重新赋值在协程模型下是安全的（Job.cancel 是非阻塞的）。
     * 即便存在轻微竞态（两次并发调用各自 launch），reassignSeriesKeys 本身是幂等的，
     * 最坏情况只是多执行一次，不会产生数据不一致。
     */
    fun triggerReassignSeriesKeysDebounced() {
        reassignSeriesKeysJob?.cancel()
        reassignSeriesKeysJob = appScope.launch {
            delay(REASSIGN_DEBOUNCE_MS)
            reassignSeriesKeys()
        }
    }

    override suspend fun reassignSeriesKeys() {
        recomputeAndPersistSeriesKeys()
        seriesRelationRequests.trySend(Unit)
    }

    private suspend fun recomputeAndPersistSeriesKeys() = seriesRecomputeMutex.withLock {
        val allAnimes = animeDao.getAllAnimesList()
        if (allAnimes.isEmpty()) return@withLock
        val snapshot = seriesRelations
        val updated = withContext(Dispatchers.Default) {
            val assignments = BangumiSeriesResolver.resolve(allAnimes, snapshot)
            SeriesMatcher.assignSeriesKeys(allAnimes, assignments, snapshot)
        }
        val changed = allAnimes.zip(updated).filter { (old, new) ->
            old.seriesKey != new.seriesKey || old.seasonNumber != new.seasonNumber
        }
        if (changed.isNotEmpty()) {
            AnimeDatabase.getDatabase(context).withTransaction {
                for ((old, new) in changed) {
                    animeDao.updateSeriesAssignment(old.id, old.title, old.bangumiId, new.seriesKey, new.seasonNumber)
                }
            }
        }
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "reassignSeriesKeys: processed ${allAnimes.size}, updated ${changed.size}, relationCache=${snapshot.size}")
        }
    }

    private suspend fun fetchSeriesRelations(subjectId: Int): List<BangumiSeriesResolver.SubjectRelation>? {
        val relations = try {
            RetrofitClient.bangumiApi.getSubjectRelations(subjectId).filter { it.isAnime }.map {
                BangumiSeriesResolver.SubjectRelation(it.id, it.displayName, it.relation.orEmpty(), it.isAnime)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogManager.w(TAG, "拉取条目关联关系失败: subjectId=$subjectId", e)
            null
        }
        delay(RELATIONS_FETCH_INTERVAL_MS)
        return relations
    }

    override fun downloadCoverAsync(animeId: Int, coverUrl: String?, bangumiId: Int?, tmdbId: Int?) {
        if (coverUrl.isNullOrBlank()) return
        if (bangumiId == null && tmdbId == null) return

        // 本地路径但文件已不存在（清理工具误删 filesDir 等）：优先用 remoteCoverUrl 重新本地化，
        // 无恢复来源时置空 coverUrl 使 UI 显示占位图，而非加载失败空白
        if (coverUrl.startsWith("/") || coverUrl.startsWith("file://")) {
            val localFile = java.io.File(coverUrl.removePrefix("file://"))
            if (!localFile.exists() || localFile.length() == 0L) {
                appScope.launch {
                    try {
                        recoverMissingLocalCover(animeId)
                    } catch (e: Exception) {
                        AppLogManager.e(TAG, "Failed to recover missing cover: animeId=$animeId", e)
                    }
                }
            }
            return
        }

        appScope.launch {
            downloadSemaphore.withPermit {
                try {
                    val localPath = if (bangumiId != null) {
                        CoverDownloader.downloadAndLocalize(
                            context = context,
                            coverUrl = coverUrl,
                            bangumiId = bangumiId
                        ) ?: return@withPermit
                    } else {
                        CoverDownloader.downloadAndLocalizeById(
                            context = context,
                            coverUrl = coverUrl,
                            id = tmdbId!!,
                            prefix = "tmdb"
                        ) ?: return@withPermit
                    }

                    if (localPath != coverUrl) {
                        // 合批写库：等待 flush worker 统一写入，避免逐张封面触发列表重算
                        pendingCoverUrlUpdates[animeId] = localPath
                        ensureCoverBatcherStarted()
                        if (BuildConfig.DEBUG) Log.d(TAG, "Cover localized async: animeId=$animeId")
                    }
                } catch (e: Exception) {
                    AppLogManager.w(TAG, "封面下载失败: animeId=$animeId", e)
                }
            }
        }
    }

    /**
     * 恢复本地封面文件丢失的条目（清理工具误删 filesDir、空串脏数据等）。
     * 优先用 insertAnime 时保存的 remoteCoverUrl 重新本地化；无恢复来源时
     * 将 coverUrl 置为 null，使 UI 显示占位图而非加载失败空白。
     */
    private suspend fun recoverMissingLocalCover(animeId: Int) {
        val anime = animeDao.getAnimeById(animeId) ?: return
        val remote = anime.remoteCoverUrl?.takeIf {
            it.isNotBlank() && !it.startsWith("/") && !it.startsWith("file://")
        }
        if (remote != null && (anime.bangumiId != null || anime.tmdbId != null)) {
            // 先回写网络 URL 让 UI 立即恢复显示，再重新走本地化（幂等：文件已存在则仅回写路径）
            pendingCoverUrlUpdates[animeId] = remote
            ensureCoverBatcherStarted()
            downloadCoverAsync(animeId, remote, anime.bangumiId, anime.tmdbId)
            Log.i(TAG, "Local cover file missing, recovering from remoteCoverUrl: animeId=$animeId")
        } else {
            animeDao.updateCoverUrl(animeId, null)
            AppLogManager.w(TAG, "Local cover file missing and no remote source, reset coverUrl to null: animeId=$animeId")
        }
    }

    override fun healMissingCoversAsync() {
        appScope.launch {
            try {
                val animes = animeDao.getAllAnimesList()
                var healed = 0
                for (anime in animes) {
                    val cover = anime.coverUrl ?: continue
                    val isLocalPath = cover.startsWith("/") || cover.startsWith("file://")
                    when {
                        // 空串脏数据：直接按「源丢失」恢复
                        cover.isBlank() -> {
                            recoverMissingLocalCover(anime.id)
                            healed++
                        }
                        // 本地路径：文件缺失时恢复
                        isLocalPath -> {
                            val file = java.io.File(cover.removePrefix("file://"))
                            if (!file.exists() || file.length() == 0L) {
                                recoverMissingLocalCover(anime.id)
                                healed++
                            }
                        }
                        // 网络 URL：本地化失败的历史残留，幂等重触发
                        // （文件已存在则 localizeTo 直接返回本地路径并回写，不发网络请求）
                        anime.bangumiId != null || anime.tmdbId != null -> {
                            downloadCoverAsync(anime.id, cover, anime.bangumiId, anime.tmdbId)
                            healed++
                        }
                    }
                }
                if (healed > 0) {
                    Log.i(TAG, "Cover heal on launch: processed $healed/${animes.size} animes")
                }
            } catch (e: Exception) {
                AppLogManager.w(TAG, "启动期封面自愈扫描失败", e)
            }
        }
    }

    /**
     * 启动封面本地化写库合批 worker：将 [COVER_BATCH_FLUSH_MS] 窗口内完成的多次
     * updateCoverUrl 合并为单事务写库，避免每次封面下载完成都触发一次 Room 失效
     * 与主线程列表重算（启动期多张封面并发下载时尤其明显）。
     */
    private fun ensureCoverBatcherStarted() {
        if (!coverBatcherStarted.compareAndSet(false, true)) return
        appScope.launch {
            while (true) {
                if (pendingCoverUrlUpdates.isEmpty()) {
                    delay(COVER_BATCH_FLUSH_MS)
                    continue
                }
                val batch = pendingCoverUrlUpdates.toMap()
                // 按「key+值」精确移除：toMap 与移除之间新入队的更新（同 key 更新值）
                // 不会被误清，留待下一轮 flush
                batch.forEach { (id, url) -> pendingCoverUrlUpdates.remove(id, url) }
                try {
                    val database = AnimeDatabase.getDatabase(context)
                    database.withTransaction {
                        batch.forEach { (id, url) -> animeDao.updateCoverUrl(id, url) }
                    }
                } catch (e: Exception) {
                    AppLogManager.e(TAG, "Cover batch update failed", e)
                }
            }
        }
    }

    override fun syncCoversInBackground(
        animesToSync: List<Anime>,
        notifySuccess: Boolean
    ) {
        appScope.launch {
            val animesWithoutCover = if (animesToSync.isNotEmpty()) {
                animesToSync.reversed()
            } else {
                animeDao.getAnimesWithoutCover().reversed()
            }

            if (animesWithoutCover.isEmpty()) return@launch

            if (BuildConfig.DEBUG) Log.d(TAG, "Background cover sync: ${animesWithoutCover.size} animes to process")

            var count = 0
            for (anime in animesWithoutCover) {
                try {
                    val parenIndex = anime.title.indexOf("(")
                    val bracketIndex = anime.title.indexOf("（")
                    val splitIndex = when {
                        parenIndex >= 0 && bracketIndex >= 0 -> minOf(parenIndex, bracketIndex)
                        parenIndex >= 0 -> parenIndex
                        bracketIndex >= 0 -> bracketIndex
                        else -> -1
                    }
                    val cleanTitle = if (splitIndex > 0) anime.title.substring(0, splitIndex).trim() else anime.title.trim()
                    val extractedNote = if (splitIndex > 0) {
                        anime.title.substring(splitIndex + 1).removeSuffix(")").removeSuffix("）").trim()
                    } else ""

                    val results = searchBangumi(cleanTitle)
                    val bestMatch = results.firstOrNull()

                    if (bestMatch != null) {
                        val detail = fetchBangumiDetail(bestMatch.id)

                        val summary = detail?.summary?.cleanSummary() ?: bestMatch.summary

                        val apiEps = detail?.eps
                        val apiTotalEps = detail?.totalEpisodes

                        val mainEps = if (apiEps != null && apiEps > 0) apiEps else 0
                        val allEps = if (apiTotalEps != null && apiTotalEps > 0) apiTotalEps else 0

                        val finalTotalEpisodes = when {
                            mainEps > 0 -> mainEps
                            allEps > 0 -> allEps
                            else -> anime.totalEpisodes
                        }
                        val finalCurrentEpisodes = if (mainEps > 0 || allEps > 0) 0 else anime.currentEpisodes

                        val newWatchedEpisodes = if (
                            anime.status == AnimeStatus.COMPLETED
                            && anime.watchedEpisodes == 0
                            && finalTotalEpisodes > 0
                        ) finalTotalEpisodes else anime.watchedEpisodes

                        val updatedAnime = anime.copy(
                            title = cleanTitle,
                            coverUrl = bestMatch.coverUrl,
                            // 源评分（10 分制）转 5 分制；本地已有评分（含手动打分）时不覆盖
                            rating = anime.rating ?: RatingUtils.sourceScoreToRating(detail?.score ?: bestMatch.score),
                            totalEpisodes = finalTotalEpisodes,
                            currentEpisodes = finalCurrentEpisodes,
                            watchedEpisodes = newWatchedEpisodes,
                            summary = summary,
                            bangumiId = bestMatch.id,
                            airDate = detail?.date ?: anime.airDate,
                            airWeekday = detail?.airWeekday ?: anime.airWeekday,
                            notes = if (extractedNote.isNotEmpty()) extractedNote else anime.notes
                        )

                        // 本地补齐资料，保留用户在查询期间修改的收藏状态
                        AnimeDatabase.getDatabase(context).withTransaction {
                            updateAnimePreservingFavorite(updatedAnime)
                        }
                        WebDAVAutoSyncManager.getInstance().notifyDataChanged()
                        downloadCoverAsync(
                            animeId = updatedAnime.id,
                            coverUrl = updatedAnime.coverUrl,
                            bangumiId = updatedAnime.bangumiId,
                            tmdbId = updatedAnime.tmdbId
                        )
                        count++
                        if (BuildConfig.DEBUG) Log.d(TAG, "Background sync: synced ${anime.title}")
                    }

                    delay(800)
                } catch (e: Exception) {
                    AppLogManager.e(TAG, "Background sync failed for: ${anime.title}", e)
                }
            }

            if (count > 0) {
                // 标题可能变化，统一重算 seriesKey；并只触发一次防抖同步，避免 N 次网络请求
                reassignSeriesKeys()
                triggerSyncSubscriptionsFromServerDebounced()
            }

            if (BuildConfig.DEBUG) Log.d(TAG, "Background cover sync complete: $count/${animesWithoutCover.size}")

            // 补全结果反馈：失败（网络不可达或无匹配）时全局横幅提示，恢复途径见文案；
            // 全部成功时仅手动触发场景提示，导入/启动自动补全保持静默
            val failedCount = animesWithoutCover.size - count
            if (failedCount > 0) {
                AppLogManager.w(TAG, "番剧信息补全失败 $failedCount/${animesWithoutCover.size} 部（Bangumi 匹配失败或网络不可达）")
                AppContainer.importBanner.value = ImportBannerState(
                    loading = false,
                    text = "$failedCount 部番剧信息补全失败（访问 Bangumi 需代理），恢复网络后重启应用将自动重试",
                    isError = true
                )
            } else if (notifySuccess) {
                AppContainer.importBanner.value = ImportBannerState(
                    loading = false,
                    text = "已补全 ${animesWithoutCover.size} 部番剧信息"
                )
            }
        }
    }

    override fun triggerCoverBackfillIfNeeded() {
        appScope.launch {
            try {
                val settings = AppContainer.getSettingsRepository()
                val last = settings.lastCoverBackfillTime.first()
                // 24 小时节流：网络持续不可达时避免每次启动都发起一轮必败请求
                if (System.currentTimeMillis() - last < 24 * 60 * 60 * 1000L) return@launch

                val pending = animeDao.getAnimesWithoutCover()
                if (pending.isEmpty()) return@launch

                settings.setLastCoverBackfillTime(System.currentTimeMillis())
                if (BuildConfig.DEBUG) Log.d(TAG, "Cover backfill on launch: ${pending.size} animes pending")
                syncCoversInBackground()
            } catch (e: Exception) {
                AppLogManager.w(TAG, "启动补全检查失败", e)
            }
        }
    }

    /**
     * 计算远程封面 URL（可公开访问）。
     * - lain.bgm.tv URL → 镜像开启时自有服务器反代，关闭时 wsrv.nl
     * - 其他 http/https URL → 原样返回
     * - 本地路径/null → null
     */
    private fun computeRemoteCoverUrl(coverUrl: String?): String? {
        val url = coverUrl ?: return null
        return when {
            url.contains("lain.bgm.tv") -> BangumiImageUrlResolver.resolve(url)
            url.startsWith("http://") || url.startsWith("https://") -> url
            else -> null
        }
    }

    override suspend fun syncSubscriptionsFromServer() {
        subscriptionSyncService.syncSubscriptionsFromServer()
    }

    override fun triggerSyncSubscriptionsFromServer() {
        subscriptionSyncService.triggerSyncSubscriptionsFromServer()
    }

    override fun triggerSyncSubscriptionsFromServerDebounced() {
        subscriptionSyncService.triggerSyncSubscriptionsFromServerDebounced()
    }

    override fun triggerPullSubscriptionsFromServer() {
        subscriptionSyncService.triggerPullSubscriptionsFromServer()
    }
}

/** 原列表按 id 降序，批量更新只定位其中第一个，避免连续跳转。 */
internal fun selectProgressTarget(current: Anime?, old: Anime?, updated: Anime): Anime? = when {
    old == null || old.lastProgressAt == updated.lastProgressAt -> current
    current == null || updated.id > current.id -> updated
    else -> current
}
