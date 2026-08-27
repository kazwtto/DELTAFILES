package com.deltafiles.app.ui.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx

@Composable
fun HomeScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 840
    if (wideLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SaveOverviewCard(save, onChange)
                SaveTypeCard(save)
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CoreProgressionCard(save, onChange)
            }
        }
    } else {
        ScrollableEditor {
            SaveOverviewCard(save, onChange)
            CoreProgressionCard(save, onChange)
            SaveTypeCard(save)
        }
    }
}

@Composable
private fun SaveOverviewCard(save: GameSave, onChange: (GameSave) -> Unit) {
    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Save Overview")
        Text(
            "${save.meta.fileName} • ${tx(chapterName(save.meta.chapter))} • ${tr("common.format", "Format")} ${save.meta.format.id}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StringField("Player", save.playerName, { onChange(save.copy(playerName = it)) }, Modifier.weight(1f))
            StringField("Vessel", save.vesselName, { onChange(save.copy(vesselName = it)) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(4.dp))
        ToggleRow("Currently in Dark World", save.inDarkWorld, { onChange(save.copy(inDarkWorld = it)) })
    }
}

@Composable
private fun CoreProgressionCard(save: GameSave, onChange: (GameSave) -> Unit) {
    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Core progression")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NumberField("LV", save.lv, { onChange(save.copy(lv = it)) }, Modifier.weight(1f), allowDecimal = false)
            NumberField("XP", save.xp, { onChange(save.copy(xp = it)) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NumberField("Dark Dollars", save.money, { onChange(save.copy(money = it)) }, Modifier.weight(1f))
            NumberField("Time (frames)", save.time, { onChange(save.copy(time = it)) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SaveTypeCard(save: GameSave) {
    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Save type")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(tx(if (save.meta.isAutosave) "Autosave" else if (save.meta.isCompletionSave) "Completion save" else "Regular slot"))
            Text("${tr("common.slot", "Slot")} ${save.meta.slot ?: "—"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun chapterName(chapter: Int): String = when (chapter) {
    1 -> "The Beginning"
    2 -> "A Cyber's World"
    3 -> "Late Night"
    4 -> "Prophecy"
    5 -> "Festival Day"
    else -> "Chapter $chapter"
}
