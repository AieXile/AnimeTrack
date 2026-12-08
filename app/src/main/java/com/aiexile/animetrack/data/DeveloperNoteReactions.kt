package com.aiexile.animetrack.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal interface DeveloperNoteReactions {
    val likedNoteIds: Flow<Set<String>>
    suspend fun setLiked(noteId: String, liked: Boolean)
}

private val Context.developerNoteStore by preferencesDataStore(name = "developer_note_reactions")
private val likedNotesKey = stringSetPreferencesKey("liked_notes")

internal class LocalDeveloperNoteReactions(context: Context) : DeveloperNoteReactions {
    private val store = context.applicationContext.developerNoteStore

    override val likedNoteIds: Flow<Set<String>> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[likedNotesKey].orEmpty() }

    override suspend fun setLiked(noteId: String, liked: Boolean) {
        store.edit { preferences ->
            val noteIds = preferences[likedNotesKey].orEmpty()
            preferences[likedNotesKey] = if (liked) noteIds + noteId else noteIds - noteId
        }
    }
}
