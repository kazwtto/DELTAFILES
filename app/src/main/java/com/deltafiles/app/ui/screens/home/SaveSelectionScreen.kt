package com.deltafiles.app.ui.screens.home

import android.content.res.Configuration
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.deltafiles.app.R
import com.deltafiles.app.ui.components.AssetImage
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.AppI18n
import com.deltafiles.app.ui.i18n.LocalAppI18n
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.roundToLong

private data class ChapterPresentation(
    val title: String,
    val subtitle: String,
    val accent: Color
)

@Composable
fun SaveSelectionScreen(
    saveFiles: List<String>,
    gameFolderUri: Uri?,
    context: Context,
    onSaveSelected: (String) -> Unit
) {
    val groupedSaves = remember(saveFiles) {
        saveFiles.groupBy { fileName ->
            Regex("filech(\\d+)_", RegexOption.IGNORE_CASE)
                .find(fileName)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
        }.toSortedMap()
    }
    var expandedChapter by remember(groupedSaves.keys) { mutableStateOf<Int?>(null) }
    val documentsByName by produceState<Map<String, DocumentFile>>(
        initialValue = emptyMap(),
        gameFolderUri,
        saveFiles
    ) {
        value = withContext(Dispatchers.IO) {
            val root = gameFolderUri?.let { DocumentFile.fromTreeUri(context, it) }
            root?.listFiles()
                ?.filter { it.isFile && it.name in saveFiles }
                ?.mapNotNull { file -> file.name?.let { it to file } }
                ?.toMap()
                .orEmpty()
        }
    }

    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 840
    if (landscape) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                tr("editor.chooseChapterHint", "Choose a chapter, then open one of its saves."),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (groupedSaves.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptySaveSelection()
                }
            } else if (wideLandscape) {
                val chapters = groupedSaves.entries.toList()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(chapters, key = { it.key }) { (chapter, files) ->
                        ChapterTray(
                            chapter = chapter,
                            files = files.sorted(),
                            expanded = expandedChapter == chapter,
                            onToggle = { expandedChapter = if (expandedChapter == chapter) null else chapter },
                            documentsByName = documentsByName,
                            context = context,
                            onSaveSelected = onSaveSelected
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    groupedSaves.forEach { (chapter, files) ->
                        item(key = "landscape-chapter-$chapter") {
                            ChapterTray(
                                chapter = chapter,
                                files = files.sorted(),
                                expanded = expandedChapter == chapter,
                                onToggle = { expandedChapter = if (expandedChapter == chapter) null else chapter },
                                documentsByName = documentsByName,
                                context = context,
                                onSaveSelected = onSaveSelected
                            )
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            item {
                Text(
                    tr("editor.chooseChapterHint", "Choose a chapter, then open one of its saves."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (groupedSaves.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().heightIn(min = 230.dp), contentAlignment = Alignment.Center) {
                        EmptySaveSelection()
                    }
                }
            }

            groupedSaves.forEach { (chapter, files) ->
                item(key = "chapter-$chapter") {
                    ChapterTray(
                        chapter = chapter,
                        files = files.sorted(),
                        expanded = expandedChapter == chapter,
                        onToggle = { expandedChapter = if (expandedChapter == chapter) null else chapter },
                        documentsByName = documentsByName,
                        context = context,
                        onSaveSelected = onSaveSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySaveSelection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TennaIcon(R.drawable.tenna_save, null, Modifier.size(46.dp), MaterialTheme.colorScheme.primary)
        Text(tr("editor.noSavesTitle", "No saves found"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("editor.noSaves", "No supported save files were found."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChapterTray(
    chapter: Int,
    files: List<String>,
    expanded: Boolean,
    onToggle: () -> Unit,
    documentsByName: Map<String, DocumentFile>,
    context: Context,
    onSaveSelected: (String) -> Unit
) {
    val presentation = chapterPresentation(chapter)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, if (expanded) presentation.accent else MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (expanded) 0.48f else 0.25f)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssetImage(
                    path = "deltarune/chapters/${chapter.coerceIn(1, 5)}.png",
                    contentDescription = presentation.title,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tx(presentation.title), style = MaterialTheme.typography.titleMedium, color = presentation.accent)
                    Text(
                        "${tx(presentation.subtitle)} • ${files.size} ${tr("editor.savesCount", "saves")}",
                        style = MaterialTheme.typography.bodySmall,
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
                    HorizontalDivider(color = presentation.accent.copy(alpha = 0.35f))
                    files.forEach { fileName ->
                        SaveRow(fileName, documentsByName[fileName], context, onSaveSelected)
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
private fun SaveRow(
    fileName: String,
    file: DocumentFile?,
    context: Context,
    onSaveSelected: (String) -> Unit
) {
    var preview by remember(fileName) { mutableStateOf<String?>(null) }
    var failed by remember(fileName) { mutableStateOf(false) }
    val i18n = LocalAppI18n.current

    LaunchedEffect(fileName, file?.uri, i18n.language) {
        failed = false
        preview = null
        if (file == null) return@LaunchedEffect
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val quick = readPreviewLines(context, file) ?: error("Read failed")
                "${quick.playerName.ifBlank { i18n.text("editor.unnamed", "Unnamed") }} • ${i18n.text("common.lv", "LV")} ${quick.lv} • ${formatFrames(quick.time)}"
            }
        }
        preview = result.getOrNull()
        failed = result.isFailure
    }

    Row(
        modifier = Modifier.fillMaxWidth().clickable { onSaveSelected(fileName) }
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TennaIcon(R.drawable.tenna_savepoint, null, Modifier.size(22.dp))
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(slotLabel(fileName, i18n), style = MaterialTheme.typography.bodyMedium)
            when {
                preview != null -> Text(preview.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                failed -> Text(tr("editor.previewFailed", "Could not read preview."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("editor.readingSave", "Reading save…"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private data class QuickSavePreview(val playerName: String, val lv: String, val time: String)

private fun readPreviewLines(context: Context, file: DocumentFile): QuickSavePreview? = runCatching {
    val input = context.contentResolver.openInputStream(file.uri) ?: return@runCatching null
    input.use { stream ->
        BufferedReader(InputStreamReader(stream)).use { reader ->
            var index = 0
            var player = ""
            var lv = "0"
            var last = "0"
            while (true) {
                val line = reader.readLine() ?: break
                if (index == 0) player = line.trim()
                if (index == 12) lv = line.trim()
                last = line.trim()
                index += 1
            }
            if (index == 0) null else QuickSavePreview(player, lv, last)
        }
    }
}.getOrNull()

private fun chapterPresentation(chapter: Int): ChapterPresentation = when (chapter) {
    1 -> ChapterPresentation("The Beginning", "Chapter 1", Color(0xFFBFA7FF))
    2 -> ChapterPresentation("A Cyber's World", "Chapter 2", Color(0xFF58D5F8))
    3 -> ChapterPresentation("Late Night", "Chapter 3", Color(0xFFFF78B7))
    4 -> ChapterPresentation("Prophecy", "Chapter 4", Color(0xFFFFD45C))
    5 -> ChapterPresentation("Festival Day", "Chapter 5", Color(0xFF9EEB73))
    else -> ChapterPresentation("DELTARUNE", "Chapter $chapter", Color(0xFFCBA6F7))
}

private fun slotLabel(fileName: String, i18n: AppI18n): String {
    val slot = Regex("filech\\d+_(\\d+)", RegexOption.IGNORE_CASE).find(fileName)?.groupValues?.getOrNull(1)?.toIntOrNull()
    return when {
        slot == null -> fileName
        slot == 9 -> i18n.text("editor.autosave", "Autosave")
        slot >= 3 -> "${i18n.text("editor.completion", "Completion")} ${slot - 2}"
        else -> "${i18n.text("editor.slot", "Slot")} ${slot + 1}"
    }
}

private fun formatFrames(raw: String): String {
    val frames = raw.toDoubleOrNull() ?: return raw
    val seconds = (frames / 30.0).roundToLong().coerceAtLeast(0)
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
