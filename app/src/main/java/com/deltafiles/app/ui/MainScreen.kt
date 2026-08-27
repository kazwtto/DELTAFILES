package com.deltafiles.app.ui

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.deltafiles.app.R
import com.deltafiles.app.StorageUtils
import com.deltafiles.app.data.update.UpdateCheckResult
import com.deltafiles.app.data.update.UpdateInfo
import com.deltafiles.app.data.update.UpdateManager
import com.deltafiles.app.ui.components.AssetImage
import com.deltafiles.app.ui.components.LoadingOverlay
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.*
import com.deltafiles.app.ui.screens.backups.BackupEntry
import com.deltafiles.app.ui.screens.backups.BackupsScreen
import com.deltafiles.app.ui.screens.files.FileEntry
import com.deltafiles.app.ui.screens.files.FilesScreen
import com.deltafiles.app.ui.screens.settings.SettingsScreen
import com.deltafiles.app.ui.settings.LocalAnimationsEnabled
import com.deltafiles.app.ui.settings.getAutomaticUpdateChecks
import com.deltafiles.app.ui.settings.markAutomaticUpdateCheck
import com.deltafiles.app.ui.settings.saveAutomaticUpdateChecks
import com.deltafiles.app.ui.settings.shouldRunAutomaticUpdateCheck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

enum class RootPage(val titleKey: String, val fallback: String, val icon: Int) {
    FILES("nav.files", "Files", R.drawable.tenna_files),
    BACKUPS("nav.backups", "Backups", R.drawable.tenna_backups),
    EDITOR("nav.editor", "Editor", R.drawable.tenna_editor),
    SETTINGS("nav.settings", "Settings", R.drawable.tenna_settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    gameFolderUri: Uri?,
    onRequestPermission: () -> Unit,
    onFolderAccessLost: () -> Unit,
    accentName: String,
    themeName: String,
    animationsEnabled: Boolean,
    onAccentChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onAnimationsChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var language by remember { mutableStateOf(getSavedLanguage(context)) }
    val i18n = remember(language) { loadI18n(context, language) }

    CompositionLocalProvider(
        LocalAppI18n provides i18n,
        LocalAnimationsEnabled provides animationsEnabled
    ) {
        var page by remember { mutableStateOf(RootPage.FILES) }
        var editorActive by remember { mutableStateOf(false) }
        var files by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
        var backups by remember { mutableStateOf<List<BackupEntry>>(emptyList()) }
        var busyMessage by remember { mutableStateOf<String?>(null) }
        var pendingBackupExport by remember { mutableStateOf<File?>(null) }
        var automaticUpdateChecks by remember { mutableStateOf(getAutomaticUpdateChecks(context)) }
        var updateChecking by remember { mutableStateOf(false) }
        var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
        var updateDialogInfo by remember { mutableStateOf<UpdateInfo?>(null) }

        suspend fun reload() {
            val loaded = withContext(Dispatchers.IO) {
                val root = gameFolderUri?.let { DocumentFile.fromTreeUri(context, it) }
                val gameFilesResult = if (root == null) {
                    Result.failure(IllegalStateException("Game folder is unavailable"))
                } else {
                    runCatching {
                        root.listFiles()
                            .filter { it.isFile && StorageUtils.shouldShowGameFile(it.name) }
                            .mapNotNull { file ->
                                file.name?.let { name ->
                                    FileEntry(
                                        name = name,
                                        size = file.length(),
                                        modified = file.lastModified(),
                                        isSave = name.startsWith("filech", ignoreCase = true)
                                    )
                                }
                            }
                            .sortedWith(compareByDescending<FileEntry> { it.isSave }.thenBy { it.name.lowercase() })
                    }
                }

                val backupEntries = StorageUtils.listBackups(context).map { dir ->
                    val children = dir.listFiles()?.filter {
                        it.isFile && StorageUtils.shouldShowGameFile(it.name)
                    }.orEmpty()
                    BackupEntry(
                        file = dir,
                        fileCount = children.size,
                        size = children.sumOf { it.length() },
                        modified = dir.lastModified()
                    )
                }
                Triple(gameFilesResult.getOrDefault(emptyList()), backupEntries, gameFilesResult.isSuccess)
            }
            files = loaded.first
            backups = loaded.second
            if (!loaded.third) onFolderAccessLost()
        }

        fun openUrl(url: String) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }.onFailure {
                Toast.makeText(context, i18n.text("updates.openFailed", "Could not open the link."), Toast.LENGTH_SHORT).show()
            }
        }

        fun checkUpdates(manual: Boolean) {
            if (updateChecking) return
            scope.launch {
                updateChecking = true
                val result = withContext(Dispatchers.IO) { UpdateManager.check(context) }
                updateResult = result
                updateChecking = false
                markAutomaticUpdateCheck(context)
                when (result) {
                    is UpdateCheckResult.Available -> updateDialogInfo = result.info
                    is UpdateCheckResult.Error -> if (manual) {
                        Toast.makeText(context, i18n.text("updates.failed", "Could not check for updates."), Toast.LENGTH_SHORT).show()
                    }
                    is UpdateCheckResult.UpToDate -> if (manual) {
                        Toast.makeText(context, i18n.text("updates.upToDate", "DELTAFILES is up to date."), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        LaunchedEffect(gameFolderUri) {
            if (gameFolderUri != null) {
                busyMessage = i18n.text("files.loading", "Reading files…")
                reload()
                busyMessage = null
            }
        }

        LaunchedEffect(automaticUpdateChecks) {
            if (automaticUpdateChecks && shouldRunAutomaticUpdateCheck(context)) {
                val result = withContext(Dispatchers.IO) { UpdateManager.check(context) }
                updateResult = result
                markAutomaticUpdateCheck(context)
                if (result is UpdateCheckResult.Available) updateDialogInfo = result.info
            }
        }

        val exportCurrentFolderLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip")
        ) { uri ->
            if (uri != null && gameFolderUri != null) {
                scope.launch {
                    busyMessage = i18n.text("backups.loading", "Working with backups…")
                    val ok = withContext(Dispatchers.IO) {
                        val root = DocumentFile.fromTreeUri(context, gameFolderUri)
                        root != null && StorageUtils.exportGameFolderToZip(context, root, uri)
                    }
                    busyMessage = null
                    Toast.makeText(
                        context,
                        i18n.text(if (ok) "toast.exportSuccess" else "toast.exportFailed", if (ok) "ZIP exported." else "Failed to export ZIP."),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val exportSingleBackupLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip")
        ) { uri ->
            val backup = pendingBackupExport
            pendingBackupExport = null
            if (uri != null && backup != null) {
                scope.launch {
                    busyMessage = i18n.text("backups.loading", "Working with backups…")
                    val ok = withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            StorageUtils.exportBackupToZip(backup, output)
                        } ?: false
                    }
                    busyMessage = null
                    Toast.makeText(
                        context,
                        i18n.text(if (ok) "toast.backupDownloaded" else "toast.exportFailed", if (ok) "Backup downloaded." else "Failed to export ZIP."),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val importZipLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null && gameFolderUri != null) {
                scope.launch {
                    busyMessage = i18n.text("backups.loading", "Working with backups…")
                    val ok = withContext(Dispatchers.IO) {
                        val root = DocumentFile.fromTreeUri(context, gameFolderUri)
                        root != null && StorageUtils.importZipToGameFolder(context, uri, root)
                    }
                    reload()
                    busyMessage = null
                    Toast.makeText(
                        context,
                        i18n.text(if (ok) "toast.importSuccess" else "toast.importFailed", if (ok) "ZIP imported." else "Failed to import ZIP."),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        if (gameFolderUri == null) {
            Scaffold(topBar = { RootHeader(title = tr("nav.files", "Files")) }) { padding ->
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TennaIcon(R.drawable.tenna_folder, null, Modifier.size(44.dp), MaterialTheme.colorScheme.primary)
                        Text(
                            tr("files.permission", "Folder access is required to read DELTARUNE saves."),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onRequestPermission, shape = MaterialTheme.shapes.extraSmall) {
                            Text(tr("files.grant", "Grant access"))
                        }
                    }
                }
            }
            return@CompositionLocalProvider
        }

        val content: @Composable (RootPage) -> Unit = { target ->
            when (target) {
                RootPage.FILES -> FilesScreen(
                    files = files,
                    onRefresh = {
                        scope.launch {
                            busyMessage = i18n.text("files.loading", "Reading files…")
                            reload()
                            busyMessage = null
                        }
                    },
                    onChangeFolder = onRequestPermission
                )

                RootPage.EDITOR -> SaveEditorScreen(
                    gameFolderUri = gameFolderUri,
                    currentFiles = files.map { it.name },
                    onExitEditor = {
                        editorActive = false
                        page = RootPage.FILES
                    },
                    onEditingChanged = { editorActive = it },
                    updateChecking = updateChecking,
                    onCheckUpdates = { checkUpdates(manual = true) }
                )

                RootPage.BACKUPS -> BackupsScreen(
                    backups = backups,
                    onCreate = { requestedName ->
                        scope.launch {
                            val finalName = requestedName.ifBlank {
                                SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
                            }
                            busyMessage = i18n.text("backups.loading", "Working with backups…")
                            val ok = withContext(Dispatchers.IO) {
                                val root = DocumentFile.fromTreeUri(context, gameFolderUri)
                                root != null && StorageUtils.backupFiles(context, root, finalName)
                            }
                            reload()
                            busyMessage = null
                            Toast.makeText(context, i18n.text(if (ok) "toast.backupCreated" else "toast.backupCreateFailed", if (ok) "Backup created." else "Failed to create backup."), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onRestore = { backup ->
                        scope.launch {
                            busyMessage = i18n.text("backups.loading", "Working with backups…")
                            val ok = withContext(Dispatchers.IO) {
                                val root = DocumentFile.fromTreeUri(context, gameFolderUri)
                                root != null && StorageUtils.restoreBackup(context, backup, root)
                            }
                            reload()
                            busyMessage = null
                            Toast.makeText(context, i18n.text(if (ok) "toast.backupRestored" else "toast.backupRestoreFailed", if (ok) "Backup restored." else "Failed to restore backup."), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDelete = { backup ->
                        scope.launch {
                            busyMessage = i18n.text("backups.loading", "Working with backups…")
                            val ok = withContext(Dispatchers.IO) { StorageUtils.deleteBackup(backup) }
                            reload()
                            busyMessage = null
                            Toast.makeText(context, i18n.text(if (ok) "toast.backupDeleted" else "toast.backupDeleteFailed", if (ok) "Backup deleted." else "Failed to delete backup."), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDownload = { backup ->
                        pendingBackupExport = backup
                        exportSingleBackupLauncher.launch("${backup.name}.zip")
                    },
                    onExportCurrent = { exportCurrentFolderLauncher.launch("DeltaruneFiles.zip") },
                    onImportZip = { importZipLauncher.launch(arrayOf("application/zip", "application/octet-stream")) }
                )

                RootPage.SETTINGS -> SettingsScreen(
                    language = language,
                    onLanguageChange = { code -> saveLanguage(context, code); language = code },
                    accentName = accentName,
                    onAccentChange = onAccentChange,
                    themeName = themeName,
                    onThemeChange = onThemeChange,
                    animationsEnabled = animationsEnabled,
                    onAnimationsChange = onAnimationsChange,
                    automaticUpdateChecks = automaticUpdateChecks,
                    onAutomaticUpdateChecksChange = { enabled ->
                        automaticUpdateChecks = enabled
                        saveAutomaticUpdateChecks(context, enabled)
                    },
                    onOpenUrl = ::openUrl
                )
            }
        }

        val showRootChrome = !(page == RootPage.EDITOR && editorActive)
        Scaffold(
            topBar = {
                if (showRootChrome) {
                    RootHeader(title = tr(page.titleKey, page.fallback))
                }
            },
            bottomBar = {
                if (showRootChrome && !landscape) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.height(66.dp)
                    ) {
                        RootPage.values().forEach { item ->
                            val selected = item == page
                            NavigationBarItem(
                                selected = selected,
                                onClick = { editorActive = false; page = item },
                                icon = {
                                    TennaIcon(
                                        item.icon,
                                        tr(item.titleKey, item.fallback),
                                        Modifier.size(22.dp),
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = { Text(tr(item.titleKey, item.fallback), style = MaterialTheme.typography.labelSmall) },
                                alwaysShowLabel = true
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showRootChrome) padding else PaddingValues())
            ) {
                if (landscape) {
                    if (showRootChrome) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.widthIn(min = 78.dp)
                        ) {
                            Spacer(Modifier.height(6.dp))
                            RootPage.values().forEach { item ->
                                val selected = item == page
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { editorActive = false; page = item },
                                    icon = {
                                        TennaIcon(
                                            item.icon,
                                            tr(item.titleKey, item.fallback),
                                            Modifier.size(22.dp),
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    label = { Text(tr(item.titleKey, item.fallback), style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    }
                }

                Box(Modifier.weight(1f).fillMaxHeight()) {
                    // Keep the editor in a stable composition slot while a save opens/closes.
                    // Moving it between animated/root-chrome branches resets its local selected-save state.
                    if (page == RootPage.EDITOR) {
                        content(page)
                    } else if (animationsEnabled) {
                        Crossfade(targetState = page, animationSpec = tween(180)) { target ->
                            content(target)
                        }
                    } else {
                        content(page)
                    }
                }
            }
        }

        LoadingOverlay(
            visible = busyMessage != null,
            message = busyMessage ?: i18n.text("common.loading", "Loading…")
        )

        updateDialogInfo?.let { info ->
            AlertDialog(
                onDismissRequest = { updateDialogInfo = null },
                title = { Text(tr("updates.availableTitle", "Update available")) },
                text = {
                    Text(
                        "${tr("updates.currentVersion", "Current version")}: ${info.currentVersion}\n" +
                            "${tr("updates.latestVersion", "Latest version")}: ${info.latestVersion}\n\n" +
                            tr("updates.available", "A new DELTAFILES release is available.")
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { updateDialogInfo = null; openUrl(info.releaseUrl) },
                        shape = MaterialTheme.shapes.extraSmall
                    ) { Text(tr("updates.openRelease", "Open release")) }
                },
                dismissButton = {
                    TextButton(onClick = { updateDialogInfo = null }) { Text(tr("common.close", "Close")) }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RootHeader(title: String) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val headerIconSize = (screenWidth * 0.075f).coerceIn(30f, 44f).dp
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssetImage(
                        path = "deltarune/ui/save.png",
                        contentDescription = null,
                        modifier = Modifier.size(headerIconSize)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
