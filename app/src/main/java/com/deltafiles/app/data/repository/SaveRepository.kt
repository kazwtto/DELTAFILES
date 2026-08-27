package com.deltafiles.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.deltafiles.app.SaveEditorUtils
import com.deltafiles.app.data.model.ParsedSaveDocument
import com.deltafiles.app.data.parser.TennaSaveCodec

class SaveRepository(
    private val context: Context,
    private val gameFolderUri: Uri
) {
    private fun root(): DocumentFile? = DocumentFile.fromTreeUri(context, gameFolderUri)

    fun listSaveFileNames(): Result<List<String>> = runCatching {
        val folder = root() ?: error("Game folder is unavailable")
        folder.listFiles()
            .asSequence()
            .filter { it.isFile }
            .mapNotNull { it.name?.trim() }
            .filter { it.startsWith("filech", ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
            .toList()
    }

    fun load(fileName: String): Result<ParsedSaveDocument> = runCatching {
        val file = root()?.findFile(fileName) ?: error("Save '$fileName' not found")
        val lines = SaveEditorUtils.readSaveFileLines(context, file)
            ?: error("Could not read '$fileName'")
        TennaSaveCodec.parse(lines, fileName)
    }

    fun save(document: ParsedSaveDocument): Result<Unit> = runCatching {
        val file = root()?.findFile(document.save.meta.fileName)
            ?: error("Save '${document.save.meta.fileName}' not found")
        val patched = TennaSaveCodec.patch(document, document.save)
        check(SaveEditorUtils.writeSaveFileLines(context, file, patched)) { "Could not write save" }
    }
}
