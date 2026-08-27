package com.deltafiles.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.documentfile.provider.DocumentFile
import com.deltafiles.app.ui.MainScreen
import com.deltafiles.app.ui.settings.getAnimationsEnabled
import com.deltafiles.app.ui.settings.getSavedAccent
import com.deltafiles.app.ui.settings.getSavedGameFolderUri
import com.deltafiles.app.ui.settings.getSavedTheme
import com.deltafiles.app.ui.settings.saveAccent
import com.deltafiles.app.ui.settings.saveAnimationsEnabled
import com.deltafiles.app.ui.settings.saveGameFolderUri
import com.deltafiles.app.ui.settings.saveTheme
import com.deltafiles.app.ui.theme.TennaTheme

class MainActivity : ComponentActivity() {
    private var gameFolderUri by mutableStateOf<Uri?>(null)
    private var accentName by mutableStateOf("yellow")
    private var themeName by mutableStateOf("tenna")
    private var animationsEnabled by mutableStateOf(true)

    private val defaultGameFolderUri =
        Uri.parse("content://dog.annoying.deltarune.DataFilesProvider/tree/dog.annoying.deltarune")

    private val openDocumentTreeLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            saveGameFolderUri(this, uri.toString())
            gameFolderUri = uri
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        accentName = getSavedAccent(this)
        themeName = getSavedTheme(this)
        animationsEnabled = getAnimationsEnabled(this)
        gameFolderUri = restoreGameFolderUri().also { restored ->
            if (restored != null) saveGameFolderUri(this, restored.toString())
        }

        setContent {
            TennaTheme(accentName = accentName, themeName = themeName) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen(
                        gameFolderUri = gameFolderUri,
                        onRequestPermission = {
                            openDocumentTreeLauncher.launch(gameFolderUri ?: defaultGameFolderUri)
                        },
                        onFolderAccessLost = {
                            gameFolderUri = null
                        },
                        accentName = accentName,
                        themeName = themeName,
                        animationsEnabled = animationsEnabled,
                        onAccentChange = {
                            accentName = it
                            saveAccent(this, it)
                        },
                        onThemeChange = {
                            themeName = it
                            saveTheme(this, it)
                        },
                        onAnimationsChange = {
                            animationsEnabled = it
                            saveAnimationsEnabled(this, it)
                        }
                    )
                }
            }
        }
    }

    private fun restoreGameFolderUri(): Uri? {
        val persisted = contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri }

        val saved = getSavedGameFolderUri(this)?.let { runCatching { Uri.parse(it) }.getOrNull() }
        val deltaruneAuthority = defaultGameFolderUri.authority

        val candidates = buildList {
            if (saved != null && persisted.any { it == saved }) add(saved)
            persisted.firstOrNull { it == defaultGameFolderUri }?.let(::add)
            persisted.filter { it.authority == deltaruneAuthority }.forEach(::add)
            persisted.forEach(::add)
        }.distinctBy { it.toString() }

        val accessible = candidates.filter(::canAccessTree)
        return accessible.firstOrNull(::looksLikeDeltaruneFolder) ?: accessible.firstOrNull()
    }

    private fun canAccessTree(uri: Uri): Boolean = runCatching {
        val tree = DocumentFile.fromTreeUri(this, uri) ?: return@runCatching false
        tree.listFiles()
        true
    }.getOrDefault(false)

    private fun looksLikeDeltaruneFolder(uri: Uri): Boolean = runCatching {
        val tree = DocumentFile.fromTreeUri(this, uri) ?: return@runCatching false
        tree.listFiles().any { file ->
            val name = file.name.orEmpty()
            name.startsWith("filech", ignoreCase = true) ||
                name.equals("dr.ini", ignoreCase = true) ||
                name.equals("config.ini", ignoreCase = true)
        }
    }.getOrDefault(false)
}
