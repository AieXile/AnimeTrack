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

    var tileEntranceClaimed = false
        private set

    /**
     * 磁贴入场弹跳每次进程只播一次：
     * 首次组合 Bento 区时领取播放资格，所有磁贴各自弹跳一次；
     * 之后的页面切换、搜索进出、磁贴提升都不再重播。
     */
    fun claimTileEntrance(): Boolean {
        if (tileEntranceClaimed) return false
        tileEntranceClaimed = true
        return true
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
