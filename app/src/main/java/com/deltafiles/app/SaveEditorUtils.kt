package com.deltafiles.app

import android.content.Context
import androidx.documentfile.provider.DocumentFile
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * File-system bridge only. Save structure belongs to TennaSaveCodec so there is
 * a single source of truth for parsing and serialization.
 */
object SaveEditorUtils {
    fun readSaveFileLines(context: Context, file: DocumentFile): MutableList<String>? {
        return try {
            val inputStream = context.contentResolver.openInputStream(file.uri) ?: return null
            val lines = mutableListOf<String>()
            inputStream.use { input ->
                BufferedReader(InputStreamReader(input)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        lines += line.orEmpty()
                    }
                }
            }
            lines
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun writeSaveFileLines(context: Context, file: DocumentFile, lines: List<String>): Boolean {
        return try {
            val stream = context.contentResolver.openOutputStream(file.uri, "wt") ?: return false
            stream.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    lines.forEachIndexed { index, line ->
                        writer.write(line)
                        if (index != lines.lastIndex) writer.write("\n")
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
