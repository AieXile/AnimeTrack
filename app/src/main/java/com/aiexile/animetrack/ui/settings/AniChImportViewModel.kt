package com.aiexile.animetrack.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.AnimeRepository
import com.aiexile.animetrack.data.network.AniChClient
import com.aiexile.animetrack.data.network.AniChCloudCollection
import com.aiexile.animetrack.data.network.AniChLoginException
import com.aiexile.animetrack.data.sync.AniChImportChoice
import com.aiexile.animetrack.data.sync.AniChImportResult
import com.aiexile.animetrack.data.sync.AniChPreview
import com.aiexile.animetrack.data.sync.AniChPreviewChangedException
import com.aiexile.animetrack.data.sync.previewAniChImport
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.model.Anime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal data class AniChImportState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val cloud: AniChCloudCollection? = null,
    val preview: List<AniChPreview>? = null,
    val selected: Map<Long, AniChImportChoice> = emptyMap(),
    val error: Int? = null,
    val result: AniChImportResult? = null
)

internal class AniChImportViewModel(
    private val repository: AnimeRepository,
    private val client: AniChClient = AniChClient()
) : ViewModel() {
    private val _state = MutableStateFlow(AniChImportState())
    val state = _state.asStateFlow()

    fun fetch(account: String, password: String) {
        if (_state.value.loading || _state.value.saving) return
        _state.value = AniChImportState(loading = true)
        viewModelScope.launch {
            try {
                _state.value = createPreview(client.fetchCollection(account.trim(), password))
            } catch (error: CancellationException) {
                throw error
            } catch (error: AniChLoginException) {
                _state.value = AniChImportState(error = R.string.anich_import_login_failed)
            } catch (error: Exception) {
                _state.value = AniChImportState(error = R.string.anich_import_load_failed)
            }
        }
    }

    fun toggle(preview: AniChPreview, target: Anime?) {
        val current = _state.value
        if (current.loading || current.saving) return
        val id = preview.entry.id
        val previous = current.selected[id]
        val selected = when {
            previous != null && previous.target?.id == target?.id -> current.selected - id
            else -> current.selected.filterValues { target == null || it.target?.id != target.id } +
                (id to preview.choice(target))
        }
        _state.value = current.copy(selected = selected, error = null, result = null)
    }

    fun apply() {
        val current = _state.value
        val cloud = current.cloud ?: return
        if (current.loading || current.saving || current.selected.isEmpty()) return
        _state.value = current.copy(saving = true, error = null)
        viewModelScope.launch {
            try {
                val result = repository.importAniChCollection(current.selected.values.toList())
                _state.value = createPreview(cloud)
                    .copy(selected = emptyMap(), result = result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: AniChPreviewChangedException) {
                _state.value = createPreview(cloud)
                    .copy(error = R.string.anich_import_preview_changed)
            } catch (error: Exception) {
                _state.value = current.copy(error = R.string.anich_import_save_failed)
            }
        }
    }

    fun reset() {
        if (!_state.value.saving && !_state.value.loading) _state.value = AniChImportState()
    }

    private suspend fun createPreview(cloud: AniChCloudCollection): AniChImportState {
        val preview = previewAniChImport(cloud.entries, repository.getAllAnimes().first(), cloud.resumes.orEmpty())
        val selected = preview.filter {
            (it.linked == null && it.candidates.isEmpty() && it.entry.status != null) ||
                (it.linked != null && !it.hasStatusUpdate && it.hasResumeUpdate)
        }.associate { it.entry.id to it.choice(it.linked) }
        return AniChImportState(cloud = cloud, preview = preview, selected = selected)
    }

    private fun AniChPreview.choice(target: Anime?) = AniChImportChoice(
        entry = entry,
        expectedLinkedId = linked?.id,
        expectedCandidateIds = candidates.map { it.id }.toSet(),
        target = target
    )

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AniChImportViewModel(AppContainer.getAnimeRepository()) as T
        }
    }
}
