package com.aiexile.animetrack.ui.settings

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.DeveloperNoteReactions
import com.aiexile.animetrack.ui.icons.AppIcon
import java.io.IOException
import kotlinx.coroutines.launch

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DeveloperNotesSheet(reactions: DeveloperNoteReactions, onDismiss: () -> Unit) {
    var noteId by rememberSaveable { mutableStateOf<String?>(null) }
    val note = developerNotes.firstOrNull { it.id == noteId }
    val likedIds by reactions.likedNoteIds.collectAsStateWithLifecycle(initialValue = null)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(noteId) { scrollState.scrollTo(0) }
    val close = {
        scope.launch {
            sheetState.hide()
            if (!sheetState.isVisible) onDismiss()
        }
        Unit
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (note != null) {
                IconButton(onClick = { noteId = null }) {
                    AppIcon(AppIcon.ARROW_BACK, stringResource(R.string.common_back))
                }
            }
            Text(
                stringResource(R.string.developer_notes_title),
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = close) {
                AppIcon(AppIcon.CLOSE, stringResource(R.string.common_close))
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp)
                .verticalScroll(scrollState).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (note == null) {
                Text(stringResource(R.string.developer_notes_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
                developerNotes.forEach { item ->
                    SettingsActionCard(
                        title = stringResource(item.title),
                        description = stringResource(item.summary),
                        icon = AppIcon.COLLECTIONS_BOOKMARK,
                        onClick = { noteId = item.id }
                    )
                }
            } else {
                SettingsSectionHeading(
                    title = stringResource(note.title),
                    subtitle = stringResource(R.string.developer_note_source_1_0)
                )
                Text(stringResource(note.body), style = MaterialTheme.typography.bodyLarge)
                val liked = likedIds?.contains(note.id) == true
                IconToggleButton(
                    checked = liked,
                    enabled = likedIds != null,
                    onCheckedChange = { value ->
                        scope.launch {
                            try {
                                reactions.setLiked(note.id, value)
                            } catch (_: IOException) {
                                Toast.makeText(context, R.string.common_error, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    AppIcon(
                        if (liked) AppIcon.FAVORITE_FILLED else AppIcon.FAVORITE,
                        stringResource(if (liked) R.string.developer_note_unlike else R.string.developer_note_like)
                    )
                }
            }
        }
    }
}
