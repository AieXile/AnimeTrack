package com.aiexile.animetrack.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.icons.AppIcon

private data class DeveloperNote(
    val id: String,
    @StringRes val title: Int,
    @StringRes val summary: Int,
    @StringRes val body: Int
)

// Short reads adapted from the project's published v1.0.0 changelog in update/.
private val developerNotes = listOf(
    DeveloperNote(
        "playback-1-0",
        R.string.developer_note_playback_title,
        R.string.developer_note_playback_summary,
        R.string.developer_note_playback_body
    ),
    DeveloperNote(
        "collections-1-0",
        R.string.developer_note_collections_title,
        R.string.developer_note_collections_summary,
        R.string.developer_note_collections_body
    )
)

@Composable
internal fun DeveloperNotesScreen(onBack: () -> Unit, onOpenNote: (String) -> Unit) {
    DeveloperNotePage(stringResource(R.string.developer_notes_title), onBack) {
        SettingsSectionHeading(stringResource(R.string.developer_notes_subtitle))
        developerNotes.forEach { note ->
            SettingsActionCard(
                title = stringResource(note.title),
                description = stringResource(note.summary),
                icon = AppIcon.COLLECTIONS_BOOKMARK,
                onClick = { onOpenNote(note.id) }
            )
        }
    }
}

@Composable
internal fun DeveloperNoteScreen(noteId: String?, onBack: () -> Unit) {
    val note = developerNotes.firstOrNull { it.id == noteId }
    DeveloperNotePage(stringResource(R.string.developer_notes_title), onBack) {
        if (note == null) {
            Text(stringResource(R.string.developer_note_unavailable))
        } else {
            SettingsSectionHeading(
                title = stringResource(note.title),
                subtitle = stringResource(R.string.developer_note_source_1_0)
            )
            Text(stringResource(note.body), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun DeveloperNotePage(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    AppScaffold(title = title, onBack = onBack) { chrome ->
        Box(
            modifier = Modifier.fillMaxSize().then(chrome.layout)
                .verticalScroll(rememberScrollState()).padding(chrome.content),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) { content() }
        }
    }
}
