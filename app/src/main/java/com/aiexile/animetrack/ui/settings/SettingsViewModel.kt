package com.aiexile.animetrack.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aiexile.animetrack.data.AnimeRepository
import com.aiexile.animetrack.data.ExportAnimeService
import com.aiexile.animetrack.data.remote.FeedbackRepository
import com.aiexile.animetrack.data.ImportResult
import com.aiexile.animetrack.data.MarkdownParser
import com.aiexile.animetrack.data.auth.AuthManager
import com.aiexile.animetrack.data.auth.BilibiliAuthManager
import com.aiexile.animetrack.data.auth.UserAuthManager
import com.aiexile.animetrack.data.sse.SseClient
import com.aiexile.animetrack.data.sse.SseEventTypes
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import com.aiexile.animetrack.util.cleanSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val importResult: ImportResult? = null,
    val duplicateCount: Int = 0,
    val isImporting: Boolean = false,
    val isSyncing: Boolean = false,
    val syncProgress: String? = null,
    val syncedCount: Int = 0,
    val totalToSync: Int = 0,
    val syncCompleted: Boolean = false,
    val exportMarkdown: String? = null
)

class SettingsViewModel(
    private val animeRepository: AnimeRepository,
    private val settingsRepository: com.aiexile.animetrack.data.SettingsRepository,
    private val authManager: AuthManager,
    private val bilibiliAuthManager: BilibiliAuthManager,
    private val userAuthManager: UserAuthManager,
    private val feedbackRepository: FeedbackRepository,
    private val sseClient: SseClient
) : ViewModel() {

    companion object {
        private const val TAG = "SettingsViewModel"
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    // ---- 登录状态（登录卡片副标题 / 反馈红点）：统一在 ViewModel 里取数 ----
    val userLoggedIn: StateFlow<Boolean> = userAuthManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val bangumiLoggedIn: StateFlow<Boolean> = authManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val bilibiliLoggedIn: StateFlow<Boolean> = bilibiliAuthManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val userTokenExpired: StateFlow<Boolean> = userAuthManager.tokenExpired
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val bangumiTokenExpired: StateFlow<Boolean> = authManager.tokenExpired
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val bilibiliTokenExpired: StateFlow<Boolean> = bilibiliAuthManager.tokenExpired
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // ---- 账号头像：设置页账号磁贴直接展示，避免必须进入账号页才能看到 ----
    val userAvatar: StateFlow<String?> = userAuthManager.avatar
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val bangumiAvatar: StateFlow<String?> = authManager.userAvatar
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val bilibiliAvatar: StateFlow<String?> = bilibiliAuthManager.userAvatar
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _feedbackUnread = MutableStateFlow(false)
    val feedbackUnread: StateFlow<Boolean> = _feedbackUnread.asStateFlow()

    init {
        // 退出登录即熄灭红点
        viewModelScope.launch {
            userAuthManager.isLoggedIn.collect { loggedIn ->
                if (!loggedIn) _feedbackUnread.value = false
            }
        }
        // SSE 管理员回复事件：停留设置页期间红点实时亮起
        viewModelScope.launch {
            sseClient.events
                .filter { it.type == SseEventTypes.FEEDBACK_REPLY }
                .collect { refreshFeedbackUnread() }
        }
    }

    /** 记录最近进入的设置入口，供设置页快捷 chip 动态排序。 */
    fun recordRecentSetting(id: String) {
        viewModelScope.launch { settingsRepository.recordRecentSetting(id) }
    }

    /** 保存设置页 Bento 磁贴顺序。 */
    fun saveSettingsTileOrder(ids: List<String>) {
        viewModelScope.launch { settingsRepository.setSettingsTileOrder(ids) }
    }

    private var bigTileEntranceClaimed = false

    /**
     * Bento 大卡的入场弹跳只在首次进入设置页时播放一次：
     * 首个组合的大卡领取播放资格，之后的页面切换、搜索进出、磁贴提升都不再重播。
     */
    fun claimBigTileEntrance(): Boolean {
        if (bigTileEntranceClaimed) return false
        bigTileEntranceClaimed = true
        return true
    }

    private var pendingTileAnimationId: String? = null

    /** 记录刚刚点开的磁贴：返回设置页时只让这张卡播放入场缩放。 */
    fun markTileOpening(id: String) {
        pendingTileAnimationId = id
    }

    /** 消费一次返回动画目标：切页签等非子页返回不会重复播放。 */
    fun consumeTileOpening(): String? {
        val id = pendingTileAnimationId
        pendingTileAnimationId = null
        return id
    }

    /** 页面恢复时刷新「反馈有新回复」红点（与原实现一致：登录态才查） */
    fun refreshFeedbackUnread() {
        viewModelScope.launch {
            if (!userAuthManager.isLoggedIn.first()) {
                _feedbackUnread.value = false
                return@launch
            }
            _feedbackUnread.value = feedbackRepository.hasNewReplies()
        }
    }

    val tmdbApiKey: StateFlow<String?> = settingsRepository.tmdbApiKey
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun setTmdbApiKey(key: String) {
        viewModelScope.launch {
            settingsRepository.setTmdbApiKey(key)
        }
    }
    
    fun parseMarkdown(content: String) {
        val result = MarkdownParser.parse(content)
        
        var duplicateCount = 0
        viewModelScope.launch {
            for (parsed in result.animes) {
                val existing = animeRepository.getAnimeByTitle(parsed.title)
                if (existing != null) {
                    duplicateCount++
                }
            }
            _uiState.value = _uiState.value.copy(
                importResult = result,
                duplicateCount = duplicateCount
            )
        }
    }
    
    fun importAnimesAndSync(content: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isImporting = true)
            
            val result = MarkdownParser.parse(content)
            val animesToInsert = mutableListOf<Anime>()
            
            Log.d(TAG, "Parsed ${result.animes.size} animes from markdown")
            
            for (parsed in result.animes) {
                val existing = animeRepository.getAnimeByTitle(parsed.title)
                if (existing == null) {
                    animesToInsert.add(MarkdownParser.toAnimeEntity(parsed))
                } else {
                    Log.d(TAG, "Skipping duplicate: ${parsed.title}")
                }
            }
            
            Log.d(TAG, "Inserting ${animesToInsert.size} new animes")
            
            val insertedAnimes = mutableListOf<Anime>()
            for (anime in animesToInsert) {
                val id = animeRepository.insertAnime(anime)
                insertedAnimes.add(anime.copy(id = id.toInt()))
                Log.d(TAG, "Inserted: ${anime.title} with id=$id")
            }
            
            _uiState.value = _uiState.value.copy(isImporting = false)
            
            animeRepository.syncCoversInBackground(insertedAnimes)
        }
    }
    
    private suspend fun tryFetchSummary(bangumiId: Int): String? {
        return animeRepository.fetchBangumiDetail(bangumiId)?.summary?.cleanSummary()
    }
    
    fun resetSyncCompleted() {
        _uiState.value = _uiState.value.copy(syncCompleted = false)
    }
    
    private fun cleanTitleAndExtractNote(title: String): Pair<String, String> {
        val parenIndex = title.indexOf("(")
        val bracketIndex = title.indexOf("（")
        
        val splitIndex = when {
            parenIndex >= 0 && bracketIndex >= 0 -> minOf(parenIndex, bracketIndex)
            parenIndex >= 0 -> parenIndex
            bracketIndex >= 0 -> bracketIndex
            else -> -1
        }
        
        return if (splitIndex > 0) {
            val cleanTitle = title.substring(0, splitIndex).trim()
            val note = title.substring(splitIndex + 1)
                .removeSuffix(")")
                .removeSuffix("）")
                .trim()
            Pair(cleanTitle, note)
        } else {
            Pair(title.trim(), "")
        }
    }
    
    fun resetImportState() {
        _uiState.value = _uiState.value.copy(
            importResult = null,
            duplicateCount = 0
        )
    }

    fun prepareExport() {
        viewModelScope.launch {
            val animes = animeRepository.getAllAnimes().first()
            val markdown = ExportAnimeService.exportToMarkdown(animes)
            _uiState.value = _uiState.value.copy(exportMarkdown = markdown)
        }
    }

    fun clearExportMarkdown() {
        _uiState.value = _uiState.value.copy(exportMarkdown = null)
    }
    
    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                AppContainer.getAnimeRepository(),
                AppContainer.getSettingsRepository(),
                AppContainer.getAuthManager(),
                AppContainer.getBilibiliAuthManager(),
                AppContainer.getUserAuthManager(),
                AppContainer.getFeedbackRepository(),
                AppContainer.getSseClient()
            ) as T
        }
    }
}
