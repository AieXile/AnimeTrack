package com.aiexile.animetrack.ui.settings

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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.icons.AppIcon
import kotlinx.coroutines.launch

@Composable
internal fun DeveloperNotesSheet(onDismiss: () -> Unit, viewModel: DeveloperNotesViewModel = viewModel()) {
    var requestedInitialPage by rememberSaveable { mutableStateOf(false) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        if (!requestedInitialPage || (!state.hasLoaded && !state.loadFailed)) {
            viewModel.refresh()
            requestedInitialPage = true
        }
    }
    DeveloperNotesSheetContent(state, onDismiss, viewModel::refresh, viewModel::setLiked)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DeveloperNotesSheetContent(
    state: DeveloperNotesState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onSetLiked: (String, Boolean) -> Unit
) {
    var noteId by rememberSaveable { mutableStateOf<String?>(null) }
    val note = state.notes.firstOrNull { it.id == noteId }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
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
            if (noteId != null) {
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
            if (noteId == null) {
                state.notes.forEach { item ->
                    SettingsActionCard(
                        title = item.title,
                        description = item.summary.ifBlank { null },
                        onClick = { noteId = item.id }
                    )
                }
                when {
                    state.loadFailed -> DeveloperNotesLoadError(onRetry)
                    state.loading || !state.hasLoaded -> Text(stringResource(R.string.common_loading))
                    state.notes.isEmpty() -> Text(stringResource(R.string.developer_notes_empty))
                }
            } else if (note != null) {
                SettingsSectionHeading(
                    title = note.title,
                    subtitle = note.summary.ifBlank { null }
                )
                Text(note.body, style = MaterialTheme.typography.bodyLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconToggleButton(
                        checked = note.liked,
                        enabled = !state.loading && !state.updatingLike,
                        onCheckedChange = { onSetLiked(note.id, it) }
                    ) {
                        AppIcon(
                            if (note.liked) AppIcon.FAVORITE_FILLED else AppIcon.FAVORITE,
                            stringResource(if (note.liked) R.string.developer_note_unlike else R.string.developer_note_like)
                        )
                    }
                    Text(
                        stringResource(R.string.developer_note_likes, note.likeCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.likeFailedId == note.id) {
                    Text(stringResource(R.string.developer_note_like_failed), color = MaterialTheme.colorScheme.error)
                }
            } else {
                when {
                    state.loadFailed -> DeveloperNotesLoadError(onRetry)
                    state.loading || !state.hasLoaded -> Text(stringResource(R.string.common_loading))
                    else -> Text(stringResource(R.string.developer_note_unavailable))
                }
            }
        }
    }
}

@Composable
private fun DeveloperNotesLoadError(onRetry: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.developer_notes_load_failed),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onRetry) { Text(stringResource(R.string.common_retry)) }
    }
}
