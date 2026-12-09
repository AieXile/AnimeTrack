package com.aiexile.animetrack.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import android.net.Uri
import com.aiexile.animetrack.ui.icons.AppIcon
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import com.aiexile.animetrack.ui.components.SquircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.ImportResult
import com.aiexile.animetrack.ui.components.ImportPreviewDialog
import com.aiexile.animetrack.data.SettingsRepository
import com.aiexile.animetrack.ui.components.chrome.AppScaffold
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.ui.settings.duplicate.DuplicateCleanupDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataManageScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit,
    onNavigateWebDAV: () -> Unit = {},
    onNavigateAniChImport: () -> Unit = {}
) {
    val viewModel: DataManageViewModel = viewModel(factory = DataManageViewModel.Factory())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val importResult by viewModel.importResult.collectAsStateWithLifecycle()
    val duplicateCount by viewModel.duplicateCount.collectAsStateWithLifecycle()
    val exportMarkdown by viewModel.exportMarkdown.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadConfig()
    }

    var showImportGuide by remember { mutableStateOf(false) }
    var showDuplicateCleanup by remember { mutableStateOf(false) }
    var localImportResult by remember { mutableStateOf<ImportResult?>(null) }
    var localDuplicateCount by remember { mutableStateOf(0) }
    var pendingContent by remember { mutableStateOf<String?>(null) }

    val importGuideSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val content = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader().readText()
            }
            content?.let { text ->
                pendingContent = text
                viewModel.parseMarkdown(text)
            }
        }
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri: Uri? ->
        uri?.let {
            if (exportMarkdown != null) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(exportMarkdown!!.toByteArray(Charsets.UTF_8))
                    }
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = context.getString(R.string.data_manage_export_success),
                            duration = SnackbarDuration.Short
                        )
                    }
                } catch (e: Exception) {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = context.getString(R.string.data_manage_export_failed, e.message ?: ""),
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        }
        viewModel.clearExportMarkdown()
    }

    LaunchedEffect(exportMarkdown) {
        if (exportMarkdown != null) {
            createDocLauncher.launch("AnimeTrack_backup.md")
        }
    }

    importResult?.let { result ->
        if (localImportResult == null) {
            localImportResult = result
            localDuplicateCount = duplicateCount
        }
    }

    if (localImportResult != null) {
        ImportPreviewDialog(
            importResult = localImportResult!!,
            duplicateCount = localDuplicateCount,
            onConfirm = {
                val content = pendingContent
                localImportResult = null
                localDuplicateCount = 0
                pendingContent = null
                viewModel.resetImportState()
                content?.let { viewModel.importAnimesAndSync(it) }
            },
            onDismiss = {
                localImportResult = null
                localDuplicateCount = 0
                pendingContent = null
                viewModel.resetImportState()
            }
        )
    }

    if (showImportGuide) {
        ImportMarkdownSheet(
            sheetState = importGuideSheetState,
            onDismiss = { showImportGuide = false },
            onSelectFile = {
                showImportGuide = false
                fileLauncher.launch(arrayOf("text/markdown", "text/plain", "*/*"))
            },
            onImport = { content ->
                showImportGuide = false
                if (content.isNotBlank()) {
                    pendingContent = content
                    viewModel.parseMarkdown(content)
                }
            }
        )
    }

    if (showDuplicateCleanup) {
        DuplicateCleanupDialog(onDismiss = { showDuplicateCleanup = false })
    }

    AppScaffold(
        title = stringResource(R.string.settings_data_manage),
        onBack = onBack,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        }
    ) { chrome ->
        val highlightKey = rememberSettingsHighlight(Routes.DATA_MANAGE)
        SettingsDeck(
            chrome,
            listOf(SettingsSection("data", R.string.settings_data_manage, AppIcon.STORAGE))
        ) { _, _ ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SettingsActionCard(
                        title = stringResource(R.string.data_manage_webdav_sync),
                        description = stringResource(R.string.data_manage_webdav_sync_subtitle),
                        icon = AppIcon.CLOUD_UPLOAD,
                        onClick = onNavigateWebDAV,
                        modifier = rememberHighlightModifier("webdav", highlightKey),
                        descriptionAsHint = true
                    )
                    SettingsGroup(title = stringResource(R.string.data_manage_import_export)) {
                        SettingsActionCard(
                            title = stringResource(R.string.anich_import_title),
                            description = stringResource(R.string.anich_import_subtitle),
                            icon = AppIcon.FILE_OPEN,
                            onClick = onNavigateAniChImport,
                            descriptionAsHint = true
                        )
                        SettingsTileGrid(2) { tile ->
                        SettingsActionCard(
                            title = stringResource(R.string.data_manage_import_markdown),
                            description = stringResource(R.string.data_manage_import_markdown_subtitle),
                            icon = AppIcon.FILE_OPEN,
                            onClick = { showImportGuide = true },
                            modifier = tile.then(rememberHighlightModifier("import", highlightKey)),
                            compact = true,
                            descriptionAsHint = true
                        )
                        SettingsActionCard(
                            title = stringResource(R.string.data_manage_export_data),
                            description = stringResource(R.string.data_manage_export_data_subtitle),
                            icon = AppIcon.FILE_DOWNLOAD,
                            onClick = { viewModel.prepareExport() },
                            modifier = tile.then(rememberHighlightModifier("export", highlightKey)),
                            compact = true,
                            descriptionAsHint = true
                        )
                    }
                }
                SettingsGroup(title = stringResource(R.string.settings_deck_organize)) {
                    SettingsTileGrid(2) { tile ->
                    SettingsActionCard(
                        title = stringResource(R.string.data_manage_backfill_info),
                        description = stringResource(R.string.data_manage_backfill_info_subtitle),
                        icon = AppIcon.SYNC,
                        onClick = { viewModel.backfillMissingInfo() },
                        modifier = tile.then(rememberHighlightModifier("backfill", highlightKey)),
                        compact = true,
                        descriptionAsHint = true
                    )
                    SettingsActionCard(
                        title = stringResource(R.string.duplicate_cleanup_title),
                        description = stringResource(R.string.duplicate_cleanup_entry_subtitle),
                        icon = AppIcon.DELETE,
                        onClick = { showDuplicateCleanup = true },
                        modifier = tile.then(rememberHighlightModifier("duplicate_cleanup", highlightKey)),
                        compact = true,
                        descriptionAsHint = true
                    )
                }
            }
        }
    }
}
}
}
