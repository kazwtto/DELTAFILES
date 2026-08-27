package com.deltafiles.app.ui.screens.files

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.ui.components.AssetImage
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx
import java.text.DateFormat
import java.util.Date

data class FileEntry(
    val name: String,
    val size: Long,
    val modified: Long,
    val isSave: Boolean
)

@Composable
fun FilesScreen(
    files: List<FileEntry>,
    onRefresh: () -> Unit,
    onChangeFolder: () -> Unit
) {
    val saves = remember(files) { files.filter { it.isSave } }
    val grouped = remember(saves) { saves.groupBy { chapterFromFileName(it.name) ?: 1 }.toSortedMap() }
    var expandedChapter by remember(grouped.keys) { mutableStateOf<Int?>(null) }
    var showChangeFolderWarning by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 840

    if (landscape) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilesSummaryCard(
                savesCount = saves.size,
                onRefresh = onRefresh,
                onChangeFolder = { showChangeFolderWarning = true }
            )
            if (grouped.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { EmptyFilesState() }
            } else if (wideLandscape) {
                ChapterGrid(
                    grouped = grouped,
                    expandedChapter = expandedChapter,
                    onExpandedChapterChange = { expandedChapter = it },
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            } else {
                ChapterList(
                    grouped = grouped,
                    expandedChapter = expandedChapter,
                    onExpandedChapterChange = { expandedChapter = it },
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            FilesSummaryCard(
                savesCount = saves.size,
                onRefresh = onRefresh,
                onChangeFolder = { showChangeFolderWarning = true }
            )
            if (grouped.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { EmptyFilesState() }
            } else {
                ChapterList(
                    grouped = grouped,
                    expandedChapter = expandedChapter,
                    onExpandedChapterChange = { expandedChapter = it },
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
        }
    }

    if (showChangeFolderWarning) {
        AlertDialog(
            onDismissRequest = { showChangeFolderWarning = false },
            title = { Text(tr("files.changeFolderWarningTitle", "Change save folder?")) },
            text = {
                Text(
                    tr(
                        "files.changeFolderWarning",
                        "Changing the selected folder changes which game files DELTAFILES reads and edits. Existing local backups will not be deleted."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = { showChangeFolderWarning = false; onChangeFolder() },
                    shape = MaterialTheme.shapes.extraSmall
                ) { Text(tr("files.changeFolderConfirm", "Choose folder")) }
            },
            dismissButton = {
                TextButton(onClick = { showChangeFolderWarning = false }) { Text(tr("common.cancel", "Cancel")) }
            }
        )
    }
}

@Composable
private fun FilesSummaryCard(
    savesCount: Int,
    onRefresh: () -> Unit,
    onChangeFolder: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TennaIcon(R.drawable.tenna_save, null, Modifier.size(30.dp), MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text("$savesCount ${tr("files.summary", "save files detected")}", style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("files.subtitle", "Save files recognized by DELTAFILES are grouped by chapter."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onChangeFolder,
                    modifier = Modifier.height(38.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(horizontal = 9.dp)
                ) {
                    TennaIcon(R.drawable.tenna_folder, null, Modifier.size(17.dp), LocalContentColor.current)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("files.changeFolder", "Change folder"))
                }
                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(38.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    TennaIcon(R.drawable.tenna_reload, tr("files.refresh", "Refresh"), Modifier.size(18.dp), LocalContentColor.current)
                }
            }
        }
    }
}

@Composable
private fun ChapterGrid(
    grouped: Map<Int, List<FileEntry>>,
    expandedChapter: Int?,
    onExpandedChapterChange: (Int?) -> Unit,
    modifier: Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 4.dp)
    ) {
        grouped.forEach { (chapter, chapterFiles) ->
            item(key = "chapter-grid-$chapter") {
                ChapterTray(
                    chapter = chapter,
                    files = chapterFiles.sortedBy { it.name },
                    expanded = expandedChapter == chapter,
                    onToggle = {
                        onExpandedChapterChange(if (expandedChapter == chapter) null else chapter)
                    }
                )
            }
        }
    }
}

@Composable
private fun ChapterList(
    grouped: Map<Int, List<FileEntry>>,
    expandedChapter: Int?,
    onExpandedChapterChange: (Int?) -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(bottom = 4.dp)
    ) {
        grouped.forEach { (chapter, chapterFiles) ->
            item(key = "chapter-$chapter") {
                ChapterTray(
                    chapter = chapter,
                    files = chapterFiles.sortedBy { it.name },
                    expanded = expandedChapter == chapter,
                    onToggle = {
                        onExpandedChapterChange(if (expandedChapter == chapter) null else chapter)
                    }
                )
            }
        }
    }
}

@Composable
private fun ChapterTray(
    chapter: Int,
    files: List<FileEntry>,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (expanded) 0.54f else 0.32f)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle)
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssetImage(
                    path = "deltarune/chapters/${chapter.coerceIn(1, 5)}.png",
                    contentDescription = chapterTitle(chapter),
                    modifier = Modifier.size(38.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tx(chapterTitle(chapter)), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${tr("common.chapter", "Chapter")} $chapter • ${files.size} ${tr("editor.savesCount", "saves")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TennaIcon(
                    if (expanded) R.drawable.tenna_chevron_down else R.drawable.tenna_chevron_left,
                    null,
                    Modifier.size(21.dp),
                    MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val content: @Composable () -> Unit = {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    files.forEachIndexed { index, file ->
                        FileRow(file)
                        if (index != files.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            if (expanded) {
                content()
            }
        }
    }
}

@Composable
private fun EmptyFilesState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(20.dp)
    ) {
        TennaIcon(R.drawable.tenna_files, null, Modifier.size(44.dp), MaterialTheme.colorScheme.primary)
        Text(tr("files.emptyTitle", "No game files"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("files.empty", "No supported save files were found in the selected folder."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FileRow(file: FileEntry) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.width(3.dp).height(38.dp).background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(9.dp))
        TennaIcon(R.drawable.tenna_savepoint, null, Modifier.size(22.dp))
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(file.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            val date = if (file.modified > 0) {
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(file.modified))
            } else "—"
            Text(
                "${formatBytes(file.size)}  •  $date",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun chapterFromFileName(name: String): Int? =
    Regex("filech(\\d+)_", RegexOption.IGNORE_CASE).find(name)?.groupValues?.getOrNull(1)?.toIntOrNull()

private fun chapterTitle(chapter: Int): String = when (chapter) {
    1 -> "The Beginning"
    2 -> "A Cyber's World"
    3 -> "Late Night"
    4 -> "Prophecy"
    5 -> "Festival Day"
    else -> "Chapter $chapter"
}

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
    else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
}
