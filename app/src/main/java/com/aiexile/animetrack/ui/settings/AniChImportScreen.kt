package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.sync.AniChImportChoice
import com.aiexile.animetrack.data.sync.AniChPreview
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.ui.components.AppOutlinedTextField
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.player.components.formatDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AniChImportScreen(onBack: () -> Unit) {
    val viewModel: AniChImportViewModel = viewModel(factory = AniChImportViewModel.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AppScaffold(title = stringResource(R.string.anich_import_title), onBack = onBack) { chrome ->
        LazyColumn(
            modifier = chrome.layout.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = chrome.content.calculateTopPadding() + 16.dp,
                bottom = chrome.content.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.loading || state.saving) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            state.error?.let { error ->
                item { Text(stringResource(error), color = MaterialTheme.colorScheme.error) }
            }
            val preview = state.preview
            if (preview == null) {
                item {
                    Text(stringResource(R.string.anich_import_description))
                }
                item {
                    AppOutlinedTextField(
                        value = account,
                        onValueChange = { account = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.loading,
                        label = { Text(stringResource(R.string.anich_import_account)) },
                        singleLine = true
                    )
                }
                item {
                    AppOutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.loading,
                        label = { Text(stringResource(R.string.anich_import_password)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                }
                item {
                    Button(
                        enabled = account.isNotBlank() && password.isNotEmpty() && !state.loading,
                        onClick = {
                            viewModel.fetch(account, password)
                            password = ""
                        }
                    ) { Text(stringResource(R.string.anich_import_fetch)) }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.result?.let { result ->
                            Text(stringResource(
                                R.string.anich_import_result, result.added, result.updated, result.linked, result.resumed
                            ))
                        }
                        if (state.cloud?.resumes == null) {
                            Text(stringResource(R.string.anich_import_history_unavailable))
                        }
                        Text(
                            if (preview.isEmpty()) stringResource(R.string.anich_import_empty)
                            else stringResource(R.string.anich_import_selected, state.selected.size, preview.size)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = state.selected.isNotEmpty() && !state.saving,
                                onClick = viewModel::apply
                            ) { Text(stringResource(R.string.anich_import_apply)) }
                            TextButton(enabled = !state.saving, onClick = viewModel::reset) {
                                Text(stringResource(R.string.anich_import_fetch_again))
                            }
                        }
                    }
                }
                items(preview, key = { it.entry.id }) { row ->
                    AniChPreviewRow(row, state.selected[row.entry.id], !state.saving) { target ->
                        viewModel.toggle(row, target)
                    }
                }
            }
        }
    }
}

@Composable
private fun AniChPreviewRow(
    preview: AniChPreview,
    choice: AniChImportChoice?,
    enabled: Boolean,
    onToggle: (Anime?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(preview.entry.title, style = MaterialTheme.typography.titleMedium)
        preview.entry.status?.let { status ->
            Text(status.displayName, style = MaterialTheme.typography.bodySmall)
        }
        preview.entry.resume?.let { resume ->
            Text(
                stringResource(R.string.anich_resume_position, resume.episode, formatDuration(resume.positionSeconds * 1000)),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        when {
            preview.alreadyImported -> Text(stringResource(R.string.anich_import_unchanged))
            preview.linked != null -> AniChOption(
                label = if (preview.hasStatusUpdate) {
                    stringResource(R.string.anich_import_update_status, preview.linked.status.displayName)
                } else {
                    stringResource(R.string.anich_import_update_resume)
                },
                selected = choice != null,
                enabled = enabled,
                onToggle = { onToggle(preview.linked) }
            )
            else -> {
                if (preview.candidates.isNotEmpty()) {
                    Text(stringResource(R.string.anich_import_match_hint))
                }
                for (candidate in preview.candidates) {
                    val details = listOfNotNull(
                        candidate.airDate,
                        candidate.totalEpisodes.takeIf { it > 0 }?.let {
                            stringResource(R.string.anich_import_episodes, it)
                        },
                        candidate.status.displayName
                    ).joinToString(" · ")
                    AniChOption(
                        label = stringResource(R.string.anich_import_link_existing, candidate.title, details),
                        selected = choice?.target?.id == candidate.id,
                        enabled = enabled,
                        onToggle = { onToggle(candidate) }
                    )
                }
                AniChOption(
                    label = stringResource(R.string.anich_import_add_new),
                    selected = choice != null && choice.target == null,
                    enabled = enabled,
                    onToggle = { onToggle(null) }
                )
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun AniChOption(label: String, selected: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = selected,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = { onToggle() }
        ).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = selected, enabled = enabled, onCheckedChange = null)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
