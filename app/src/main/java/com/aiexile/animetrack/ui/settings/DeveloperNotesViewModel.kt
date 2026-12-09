package com.aiexile.animetrack.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aiexile.animetrack.data.DeveloperNotesRepository
import com.aiexile.animetrack.data.network.DeveloperNote
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal data class DeveloperNotesState(
    val notes: List<DeveloperNote> = emptyList(),
    val hasLoaded: Boolean = false,
    val loading: Boolean = false,
    val loadFailed: Boolean = false,
    val updatingLike: Boolean = false,
    val likeFailedId: String? = null
)

internal class DeveloperNotesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DeveloperNotesRepository(application)
    private val _uiState = MutableStateFlow(DeveloperNotesState())
    val uiState = _uiState.asStateFlow()

    fun refresh() {
        val state = _uiState.value
        if (state.loading || state.updatingLike) return

        _uiState.update { it.copy(loading = true, loadFailed = false) }
        viewModelScope.launch {
            try {
                val notes = repository.listRecentNotes()
                _uiState.update { it.copy(notes = notes, hasLoaded = true) }
            } catch (error: Exception) {
                if (!error.isRequestFailure()) throw error
                _uiState.update { it.copy(loadFailed = true) }
            } finally {
                _uiState.update { it.copy(loading = false) }
            }
        }
    }

    fun setLiked(noteId: String, liked: Boolean) {
        val state = _uiState.value
        if (state.loading || state.updatingLike || state.notes.none { it.id == noteId }) return

        _uiState.update { it.copy(updatingLike = true, likeFailedId = null) }
        viewModelScope.launch {
            try {
                val response = repository.setLiked(noteId, liked)
                _uiState.update { state ->
                    state.copy(notes = state.notes.map { note ->
                        if (note.id == noteId) note.copy(liked = response.liked, likeCount = response.likeCount) else note
                    })
                }
            } catch (error: Exception) {
                if (!error.isRequestFailure()) throw error
                if (error is HttpException && error.code() == 404) {
                    _uiState.update { it.copy(notes = it.notes.filterNot { note -> note.id == noteId }) }
                } else {
                    _uiState.update { it.copy(likeFailedId = noteId) }
                }
            } finally {
                _uiState.update { it.copy(updatingLike = false) }
            }
        }
    }

    private fun Exception.isRequestFailure(): Boolean = this is IOException || this is HttpException || this is JsonParseException
}
