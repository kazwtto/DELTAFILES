package com.deltafiles.app

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object StorageUtils {
    val hiddenGameFiles = setOf("mobile_splash.dat", "touch.ini")

    fun shouldShowGameFile(name: String?): Boolean {
        val normalized = name?.trim()?.lowercase() ?: return false
        return normalized.isNotBlank() && normalized !in hiddenGameFiles
    }

    fun getBackupsDir(context: Context): File {
        val dir = File(context.filesDir, "backups")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listBackups(context: Context): List<File> =
        getBackupsDir(context).listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

    fun backupFiles(context: Context, sourceFolder: DocumentFile, backupName: String): Boolean = runCatching {
        val safeName = sanitizeBackupName(backupName)
        val destDir = File(getBackupsDir(context), safeName)
        if (destDir.exists()) destDir.deleteRecursively()
        check(destDir.mkdirs()) { "Could not create backup directory" }

        sourceFolder.listFiles().forEach { file ->
            if (!file.isFile) return@forEach
            val name = file.name ?: return@forEach
            if (!shouldShowGameFile(name)) return@forEach
            val destFile = File(destDir, name)
            context.contentResolver.openInputStream(file.uri)?.use { input ->
                FileOutputStream(destFile).use { output -> input.copyTo(output) }
            } ?: error("Could not read $name")
        }
    }.isSuccess

    fun restoreBackup(context: Context, backup: File, destFolder: DocumentFile): Boolean = runCatching {
        check(backup.isDirectory) { "Backup not found" }
        backup.listFiles()?.filter { it.isFile && shouldShowGameFile(it.name) }?.forEach { source ->
            destFolder.findFile(source.name)?.delete()
            val target = destFolder.createFile("application/octet-stream", source.name)
                ?: error("Could not create ${source.name}")
            source.inputStream().use { input ->
                context.contentResolver.openOutputStream(target.uri)?.use { output -> input.copyTo(output) }
                    ?: error("Could not write ${source.name}")
            }
        }
    }.isSuccess

    fun deleteBackup(backup: File): Boolean = runCatching { backup.deleteRecursively() }.getOrDefault(false)

    fun exportGameFolderToZip(context: Context, sourceFolder: DocumentFile, destZipUri: Uri): Boolean = runCatching {
        context.contentResolver.openOutputStream(destZipUri)?.use { output ->
            ZipOutputStream(output).use { zos ->
                sourceFolder.listFiles().forEach { file ->
                    if (!file.isFile) return@forEach
                    val name = file.name ?: return@forEach
                    if (!shouldShowGameFile(name)) return@forEach
                    context.contentResolver.openInputStream(file.uri)?.use { input ->
                        zos.putNextEntry(ZipEntry(name))
                        input.copyTo(zos)
                        zos.closeEntry()
                    }
                }
            }
        } ?: error("Could not open destination")
    }.isSuccess

    fun exportBackupToZip(backup: File, output: java.io.OutputStream): Boolean = runCatching {
        ZipOutputStream(output).use { zos ->
            backup.listFiles()?.filter { it.isFile && shouldShowGameFile(it.name) }?.forEach { file ->
                zos.putNextEntry(ZipEntry(file.name))
                file.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
    }.isSuccess

    fun sanitizeBackupName(value: String): String {
        val cleaned = value
            .trim()
            .replace(Regex("[^A-Za-z0-9._ -]"), "_")
            .trim('.', ' ')
            .take(64)
        return cleaned.takeIf { it.isNotBlank() && it != "." && it != ".." } ?: "backup"
    }

    fun importZipToGameFolder(context: Context, zipUri: Uri, destFolder: DocumentFile): Boolean = runCatching {
        context.contentResolver.openInputStream(zipUri)?.use { input ->
            ZipInputStream(input).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val name = entry.name.substringAfterLast("/")
                        if (name.isNotBlank() && shouldShowGameFile(name)) {
                            destFolder.findFile(name)?.delete()
                            val newFile = destFolder.createFile("application/octet-stream", name)
                                ?: error("Could not create $name")
                            context.contentResolver.openOutputStream(newFile.uri)?.use { output -> zis.copyTo(output) }
                                ?: error("Could not write $name")
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: error("Could not open ZIP")
    }.isSuccess
}
