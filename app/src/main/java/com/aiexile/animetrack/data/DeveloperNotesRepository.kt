package com.aiexile.animetrack.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aiexile.animetrack.data.network.DeveloperNote
import com.aiexile.animetrack.data.network.DeveloperNoteLikeRequest
import com.aiexile.animetrack.data.network.DeveloperNoteLikeResponse
import com.aiexile.animetrack.data.network.RetrofitClient
import java.io.IOException
import kotlinx.coroutines.flow.first

private val Context.developerNoteStore by preferencesDataStore(name = "developer_note_reactions")
private val visitorTokenKey = stringPreferencesKey("visitor_token")
private const val RECENT_NOTE_LIMIT = 3

internal class DeveloperNotesRepository(context: Context) {
    private val store = context.applicationContext.developerNoteStore
    private val api = RetrofitClient.developerNotesApi

    suspend fun listRecentNotes(): List<DeveloperNote> {
        val token = store.data.first()[visitorTokenKey]
        val response = api.listNotes(token, limit = RECENT_NOTE_LIMIT)
        saveVisitorToken(response.visitorToken, token)
        return response.notes
    }

    suspend fun setLiked(noteId: String, liked: Boolean): DeveloperNoteLikeResponse {
        val token = store.data.first()[visitorTokenKey] ?: throw IOException("No developer note visitor token")
        return api.setLiked(token, noteId, DeveloperNoteLikeRequest(liked))
            .also { saveVisitorToken(it.visitorToken, token) }
    }

    private suspend fun saveVisitorToken(token: String?, previousToken: String?) {
        if (token.isNullOrBlank()) throw IOException("Missing developer note visitor token")
        if (previousToken != token) {
            store.edit { it[visitorTokenKey] = token }
        }
    }
}
