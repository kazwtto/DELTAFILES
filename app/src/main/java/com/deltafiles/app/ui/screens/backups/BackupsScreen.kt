package com.deltafiles.app.ui.screens.backups

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.tr
import java.io.File
import java.text.DateFormat
import java.util.Date

data class BackupEntry(
    val file: File,
    val fileCount: Int,
    val size: Long,
    val modified: Long
)

@Composable
fun BackupsScreen(
    backups: List<BackupEntry>,
    onCreate: (String) -> Unit,
    onRestore: (File) -> Unit,
    onDelete: (File) -> Unit,
    onDownload: (File) -> Unit,
    onExportCurrent: () -> Unit,
    onImportZip: () -> Unit
) {
    var showNewBackup by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var restoreCandidate by remember { mutableStateOf<File?>(null) }
    var deleteCandidate by remember { mutableStateOf<File?>(null) }
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 840

    if (landscape) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BackupDescription()
            if (wideLandscape) {
                BackupActionsLandscape(
                    onNew = { showNewBackup = true },
                    onImportZip = onImportZip,
                    onExportCurrent = onExportCurrent
                )
            } else {
                BackupActions(
                    onNew = { showNewBackup = true },
                    onImportZip = onImportZip,
                    onExportCurrent = onExportCurrent
                )
            }
            if (backups.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyBackupsState { showNewBackup = true }
                }
            } else if (wideLandscape) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    gridItems(backups, key = { it.file.absolutePath }) { backup ->
                        BackupRow(
                            backup = backup,
                            onRestore = { restoreCandidate = backup.file },
                            onDownload = { onDownload(backup.file) },
                            onDelete = { deleteCandidate = backup.file }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(backups, key = { it.file.absolutePath }) { backup ->
                        BackupRow(
                            backup = backup,
                            onRestore = { restoreCandidate = backup.file },
                            onDownload = { onDownload(backup.file) },
                            onDelete = { deleteCandidate = backup.file }
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { BackupDescription() }
            item {
                BackupActions(
                    onNew = { showNewBackup = true },
                    onImportZip = onImportZip,
                    onExportCurrent = onExportCurrent
                )
            }
            if (backups.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().heightIn(min = 300.dp), contentAlignment = Alignment.Center) {
                        EmptyBackupsState { showNewBackup = true }
                    }
                }
            } else {
                items(backups, key = { it.file.absolutePath }) { backup ->
                    BackupRow(
                        backup = backup,
                        onRestore = { restoreCandidate = backup.file },
                        onDownload = { onDownload(backup.file) },
                        onDelete = { deleteCandidate = backup.file }
                    )
                }
            }
        }
    }

    if (showNewBackup) {
        AlertDialog(
            onDismissRequest = { showNewBackup = false },
            title = { Text(tr("backups.new", "New backup")) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("backups.name", "Backup name")) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraSmall
                )
            },
            confirmButton = {
                Button(
                    onClick = { onCreate(name.trim()); name = ""; showNewBackup = false },
                    shape = MaterialTheme.shapes.extraSmall
                ) { Text(tr("backups.create", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showNewBackup = false }) { Text(tr("common.cancel", "Cancel")) } }
        )
    }

    restoreCandidate?.let { candidate ->
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text(tr("backups.restore", "Restore backup")) },
            text = { Text(tr("backups.restoreConfirm", "Replace the current game files with this backup?")) },
            confirmButton = {
                Button(
                    onClick = { onRestore(candidate); restoreCandidate = null },
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    TennaIcon(R.drawable.tenna_reload, null, Modifier.size(17.dp), LocalContentColor.current)
                    Spacer(Modifier.width(5.dp))
                    Text(tr("backups.restore", "Restore"))
                }
            },
            dismissButton = { TextButton(onClick = { restoreCandidate = null }) { Text(tr("common.cancel", "Cancel")) } }
        )
    }

    deleteCandidate?.let { candidate ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text(tr("backups.delete", "Delete backup")) },
            text = { Text(tr("backups.deleteConfirm", "Delete this backup permanently?")) },
            confirmButton = {
                Button(
                    onClick = { onDelete(candidate); deleteCandidate = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    TennaIcon(R.drawable.tenna_trash, null, Modifier.size(17.dp), LocalContentColor.current)
                    Spacer(Modifier.width(5.dp))
                    Text(tr("backups.delete", "Delete"))
                }
            },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text(tr("common.cancel", "Cancel")) } }
        )
    }
}

@Composable
private fun BackupDescription() {
    Text(
        tr("backups.subtitle", "Create, download, import, restore or delete backups of your saves."),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun BackupActions(onNew: () -> Unit, onImportZip: () -> Unit, onExportCurrent: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BackupToolbarButton(
            label = tr("backups.new", "New backup"),
            icon = R.drawable.tenna_backups,
            onClick = onNew,
            modifier = Modifier.fillMaxWidth(),
            filled = true
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BackupToolbarButton(
                label = tr("backups.import", "Import ZIP"),
                icon = R.drawable.tenna_upload,
                onClick = onImportZip,
                modifier = Modifier.weight(1f)
            )
            BackupToolbarButton(
                label = tr("backups.exportCurrent", "Export current files"),
                icon = R.drawable.tenna_download,
                onClick = onExportCurrent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BackupActionsLandscape(onNew: () -> Unit, onImportZip: () -> Unit, onExportCurrent: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BackupToolbarButton(
            label = tr("backups.new", "New backup"),
            icon = R.drawable.tenna_backups,
            onClick = onNew,
            modifier = Modifier.weight(1f),
            filled = true
        )
        BackupToolbarButton(
            label = tr("backups.import", "Import ZIP"),
            icon = R.drawable.tenna_upload,
            onClick = onImportZip,
            modifier = Modifier.weight(1f)
        )
        BackupToolbarButton(
            label = tr("backups.exportCurrent", "Export current files"),
            icon = R.drawable.tenna_download,
            onClick = onExportCurrent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EmptyBackupsState(onNew: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(20.dp)
    ) {
        TennaIcon(R.drawable.tenna_archive, null, Modifier.size(54.dp), MaterialTheme.colorScheme.primary)
        Text(tr("backups.emptyTitle", "No backups yet"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("backups.emptyHint", "Create a backup to keep a separate copy of your DELTAFILES saves."),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Button(onClick = onNew, shape = MaterialTheme.shapes.extraSmall) {
            TennaIcon(R.drawable.tenna_backups, null, Modifier.size(18.dp), LocalContentColor.current)
            Spacer(Modifier.width(6.dp))
            Text(tr("backups.new", "New backup"))
        }
    }
}

@Composable
private fun BackupToolbarButton(
    label: String,
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    if (filled) {
        Button(
            onClick = onClick,
            modifier = modifier.height(46.dp),
            shape = MaterialTheme.shapes.extraSmall,
            contentPadding = PaddingValues(horizontal = 7.dp)
        ) {
            TennaIcon(icon, null, Modifier.size(18.dp), LocalContentColor.current)
            Spacer(Modifier.width(5.dp))
            Text(label, maxLines = 1)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(46.dp),
            shape = MaterialTheme.shapes.extraSmall,
            contentPadding = PaddingValues(horizontal = 7.dp)
        ) {
            TennaIcon(icon, null, Modifier.size(18.dp), LocalContentColor.current)
            Spacer(Modifier.width(5.dp))
            Text(label, maxLines = 1)
        }
    }
}

@Composable
private fun BackupRow(
    backup: BackupEntry,
    onRestore: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TennaIcon(R.drawable.tenna_archive, null, Modifier.size(28.dp), MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(backup.file.name, style = MaterialTheme.typography.titleSmall)
                    val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(backup.modified))
                    Text(
                        "${backup.fileCount} ${tr("backups.filesUnit", "files")} • ${formatBytes(backup.size)} • $date",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f).height(39.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    TennaIcon(R.drawable.tenna_reload, null, Modifier.size(16.dp), LocalContentColor.current)
                    Spacer(Modifier.width(4.dp))
                    Text(tr("backups.restore", "Restore"))
                }
                OutlinedButton(
                    onClick = onDownload,
                    modifier = Modifier.weight(1f).height(39.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    TennaIcon(R.drawable.tenna_download, null, Modifier.size(16.dp), LocalContentColor.current)
                    Spacer(Modifier.width(4.dp))
                    Text(tr("backups.download", "Download"))
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).height(39.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    TennaIcon(R.drawable.tenna_trash, null, Modifier.size(16.dp), MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(4.dp))
                    Text(tr("backups.delete", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
    else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
}
