package com.deltafiles.app.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deltafiles.app.data.model.ParsedSaveDocument
import com.deltafiles.app.data.repository.SaveRepository
import com.deltafiles.app.ui.components.LoadingOverlay
import com.deltafiles.app.ui.i18n.LocalAppI18n
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.navigation.AdaptiveScaffold
import com.deltafiles.app.ui.screens.home.SaveSelectionScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SaveEditorScreen(
    gameFolderUri: Uri?,
    currentFiles: List<String>,
    onExitEditor: () -> Unit,
    onEditingChanged: (Boolean) -> Unit,
    updateChecking: Boolean,
    onCheckUpdates: () -> Unit
) {
    val context = LocalContext.current
    val i18n = LocalAppI18n.current
    val scope = rememberCoroutineScope()
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var document by remember { mutableStateOf<ParsedSaveDocument?>(null) }
    var isDirty by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    val fallbackSaveFiles = remember(currentFiles) {
        currentFiles
            .filter { it.startsWith("filech", ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
    }
    var discoveredSaveFiles by remember(gameFolderUri) { mutableStateOf(fallbackSaveFiles) }

    LaunchedEffect(gameFolderUri, currentFiles) {
        val folderUri = gameFolderUri
        if (folderUri == null) {
            discoveredSaveFiles = fallbackSaveFiles
        } else {
            var directFiles = emptyList<String>()
            for (attempt in 0..2) {
                directFiles = withContext(Dispatchers.IO) {
                    SaveRepository(context, folderUri).listSaveFileNames().getOrDefault(emptyList())
                }
                if (directFiles.isNotEmpty()) break
                if (attempt < 2) delay(120)
            }
            discoveredSaveFiles = if (directFiles.isNotEmpty()) directFiles else fallbackSaveFiles
        }
    }
    val saveFiles = if (discoveredSaveFiles.isNotEmpty()) discoveredSaveFiles else fallbackSaveFiles

    LaunchedEffect(selectedFileName) {
        onEditingChanged(selectedFileName != null)
    }
    DisposableEffect(Unit) {
        onDispose { onEditingChanged(false) }
    }

    fun closeCurrentSave() {
        showUnsavedDialog = false
        selectedFileName = null
        document = null
        isDirty = false
        loadError = null
    }

    fun requestCloseCurrentSave() {
        if (isDirty) showUnsavedDialog = true else closeCurrentSave()
    }

    if (selectedFileName == null) {
        SaveSelectionScreen(
            saveFiles = saveFiles,
            gameFolderUri = gameFolderUri,
            context = context,
            onSaveSelected = { selectedFileName = it }
        )
        return
    }

    BackHandler(enabled = selectedFileName != null && !saving) {
        if (showUnsavedDialog) showUnsavedDialog = false else requestCloseCurrentSave()
    }

    val folder = gameFolderUri
    if (folder == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(tr("editor.noFolder", "Game folder permission is unavailable."))
        }
        return
    }
    val repository = remember(folder) { SaveRepository(context, folder) }

    fun saveCurrent(exitAfterSave: Boolean = false) {
        val snapshot = document ?: return
        if (!isDirty) {
            if (exitAfterSave) closeCurrentSave()
            return
        }
        scope.launch {
            saving = true
            val result = withContext(Dispatchers.IO) { repository.save(snapshot) }
            saving = false
            if (result.isSuccess) {
                isDirty = false
                Toast.makeText(
                    context,
                    i18n.text("toast.saveSuccess", "Save written."),
                    Toast.LENGTH_SHORT
                ).show()
                if (exitAfterSave) closeCurrentSave()
            } else {
                Toast.makeText(
                    context,
                    i18n.text(
                        "toast.saveFailed",
                        "Failed to write save: ${result.exceptionOrNull()?.message}"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(selectedFileName) {
        val fileName = selectedFileName ?: return@LaunchedEffect
        loading = true
        loadError = null
        isDirty = false
        val result = withContext(Dispatchers.IO) { repository.load(fileName) }
        document = result.getOrNull()
        isDirty = false
        loadError = result.exceptionOrNull()?.message
        loading = false
    }

    Box(Modifier.fillMaxSize()) {
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator()
                    Text(tr("editor.loading", "Loading save…"))
                }
            }

            loadError != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        tr("editor.openFailed", "Could not open this save."),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = { closeCurrentSave() },
                        shape = MaterialTheme.shapes.extraSmall
                    ) { Text(tr("common.back", "Back")) }
                }
            }

            document != null -> {
                val current = document!!
                AdaptiveScaffold(
                    fileName = current.save.meta.fileName,
                    save = current.save,
                    onSaveChange = { newSave ->
                        document = current.copy(save = newSave)
                        isDirty = true
                    },
                    onBack = { requestCloseCurrentSave() },
                    onSave = { saveCurrent() },
                    hasUnsavedChanges = isDirty,
                    updateChecking = updateChecking,
                    onCheckUpdates = onCheckUpdates
                )
            }
        }
        LoadingOverlay(saving, tr("editor.saving", "Saving…"))
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text(tr("editor.unsavedTitle", "Unsaved changes")) },
            text = {
                Text(
                    tr(
                        "editor.unsavedMessage",
                        "This save has changes that have not been written. What do you want to do?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = { saveCurrent(exitAfterSave = true) },
                    enabled = !saving,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(tr("editor.saveAndExit", "Save and exit"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { closeCurrentSave() },
                        enabled = !saving
                    ) {
                        Text(tr("editor.discardAndExit", "Discard and exit"))
                    }
                    TextButton(
                        onClick = { showUnsavedDialog = false },
                        enabled = !saving
                    ) {
                        Text(tr("common.cancel", "Cancel"))
                    }
                }
            }
        )
    }
}
