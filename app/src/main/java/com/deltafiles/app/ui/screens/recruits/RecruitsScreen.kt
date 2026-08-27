package com.deltafiles.app.ui.screens.recruits

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.mappings.CatalogEntry
import com.deltafiles.app.data.mappings.EnemyCatalog
import com.deltafiles.app.data.mappings.EnemyEntry
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx
import kotlin.math.abs

private enum class RecruitStatus(val fallback: String, val color: Color) {
    RECRUITED("RECRUITED", Color(0xFF55D86A)),
    LOST("LOST", Color(0xFFFF5D67)),
    PARTIAL("PARTIAL", Color(0xFFFFD45C)),
    NONE("NOT RECRUITED", Color(0xFF777487))
}

@Composable
fun RecruitsScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    var showNonRecruitable by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val normalized = query.trim().lowercase()
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 900
    val available = remember(save.meta.chapter, showNonRecruitable, normalized, save.flags.size) {
        EnemyCatalog.forChapter(save.meta.chapter, showNonRecruitable).filter { enemy ->
            enemy.recruitFlag?.let { it in save.flags.indices } == true &&
                (normalized.isBlank() || enemy.name.lowercase().contains(normalized) || enemy.id.toString().contains(normalized))
        }
    }

    if (wideLandscape) {
        Row(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.widthIn(min = 280.dp, max = 360.dp).fillMaxHeight().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                RecruitFilters(query, { query = it }, showNonRecruitable, { showNonRecruitable = it })
                if (save.flags.size > 803) CafeSection(save, onChange, showNonRecruitable, Modifier.fillMaxWidth())
            }
            Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                RecruitChapterLabel(save.meta.chapter)
                RecruitGrid(available, save, onChange, Modifier.weight(1f))
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                RecruitFilters(query, { query = it }, showNonRecruitable, { showNonRecruitable = it })
            }
            if (save.flags.size > 803) CafeSection(save, onChange, showNonRecruitable)
            HorizontalDivider()
            RecruitChapterLabel(save.meta.chapter)
            RecruitGrid(available, save, onChange, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RecruitFilters(
    query: String,
    onQueryChange: (String) -> Unit,
    showNonRecruitable: Boolean,
    onShowNonRecruitableChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            singleLine = true,
            label = { Text(tr("recruits.search", "Search recruits")) },
            leadingIcon = { TennaIcon(R.drawable.tenna_search, null, Modifier.size(18.dp), MaterialTheme.colorScheme.onSurfaceVariant) },
            shape = MaterialTheme.shapes.extraSmall
        )
        ToggleRow(
            tr("recruits.showNonRecruitable", "Show non-recruitable enemies"),
            showNonRecruitable,
            onShowNonRecruitableChange,
            tr("recruits.showNonRecruitableHint", "Show enemies that cannot normally join Castle Town.")
        )
    }
}

@Composable
private fun RecruitChapterLabel(chapter: Int) {
    Text(
        tr("recruits.chapterLabel", "Chapter {chapter} recruits").replace("{chapter}", chapter.toString()),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
    )
}

@Composable
private fun RecruitGrid(
    available: List<EnemyEntry>,
    save: GameSave,
    onChange: (GameSave) -> Unit,
    modifier: Modifier = Modifier
) {
    if (available.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                TennaIcon(R.drawable.tenna_recruits, null, Modifier.size(42.dp), MaterialTheme.colorScheme.primary)
                Text(tr("recruits.empty", "No recruits match this filter."), style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(170.dp),
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            items(available, key = { "${it.chapter}-${it.id}" }) { enemy ->
                RecruitCard(save, enemy, onChange)
            }
        }
    }
}

@Composable
private fun CafeSection(save: GameSave, onChange: (GameSave) -> Unit, includeNonRecruitable: Boolean, modifier: Modifier = Modifier) {
    val choices = remember(save.meta.chapter, includeNonRecruitable) {
        val all = EnemyCatalog.forChapter(save.meta.chapter, includeNonRecruitable)
        listOf(CatalogEntry(0, "Empty")) + all.map { CatalogEntry(it.id, it.name, it.assetPath) }
    }
    PixelCard(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)) {
        EditorSectionTitle("Cafe", "Choose who sits at each table in Castle Town.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CafeSeat("Top-left", 800, save, choices, onChange, Modifier.weight(1f))
            CafeSeat("Top-right", 801, save, choices, onChange, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CafeSeat("Bottom-left", 802, save, choices, onChange, Modifier.weight(1f))
            CafeSeat("Bottom-right", 803, save, choices, onChange, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CafeSeat(
    label: String,
    flagId: Int,
    save: GameSave,
    choices: List<CatalogEntry>,
    onChange: (GameSave) -> Unit,
    modifier: Modifier
) {
    val current = save.flags.getOrNull(flagId)?.toDoubleOrNull()?.toInt() ?: 0
    CatalogDropdown(label, current, choices, { id -> setFlag(save, flagId, id.toString(), onChange) }, modifier)
}

@Composable
private fun RecruitCard(save: GameSave, enemy: EnemyEntry, onChange: (GameSave) -> Unit) {
    val flagId = enemy.recruitFlag ?: return
    if (flagId !in save.flags.indices) return
    val raw = save.flags[flagId].trim().toDoubleOrNull() ?: 0.0
    val currentCount = when {
        raw == -1.0 -> -1.0
        enemy.recruitCount > 1 && raw != 0.0 -> raw * enemy.recruitCount
        else -> raw
    }
    val fullyRecruited = abs(currentCount - enemy.recruitCount) < 0.001
    val status = when {
        currentCount == -1.0 -> RecruitStatus.LOST
        fullyRecruited -> RecruitStatus.RECRUITED
        currentCount > 0.0 -> RecruitStatus.PARTIAL
        else -> RecruitStatus.NONE
    }
    val statusLabel = if (status == RecruitStatus.PARTIAL) {
        "${prettyNumber(currentCount)} / ${enemy.recruitCount}"
    } else tx(status.fallback)

    Card(
        modifier = Modifier.fillMaxWidth().height(236.dp),
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, if (status == RecruitStatus.NONE) MaterialTheme.colorScheme.outlineVariant else status.color.copy(alpha = 0.75f))
    ) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp)) {
                Text(
                    tx(enemy.name.uppercase()),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (enemy.recruitable) status.color else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    if (enemy.recruitable) statusLabel else tr("recruits.nonRecruitable", "NON-RECRUITABLE"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enemy.recruitable) status.color else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    when {
                        enemy.assetPath == null -> TennaIcon(R.drawable.tenna_recruits, null, Modifier.size(48.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                        else -> AnimatedAssetImage(enemy.assetPath, enemy.name, Modifier.sizeIn(maxWidth = 112.dp, maxHeight = 92.dp).fillMaxSize())
                    }
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("recruits.recruited", "Recruited"), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    SquareSwitch(
                        checked = fullyRecruited,
                        onCheckedChange = { checked -> setFlag(save, flagId, if (checked) "1" else "0", onChange) }
                    )
                }

                if (enemy.recruitCount > 1) {
                    Spacer(Modifier.height(5.dp))
                    NumberField(
                        "Recruit count",
                        prettyNumber(currentCount),
                        { value ->
                            val count = value.toDoubleOrNull()
                            if (count != null) {
                                val clamped = count.coerceIn(-1.0, enemy.recruitCount.toDouble())
                                val stored = if (clamped > 0.0) clamped / enemy.recruitCount else clamped
                                setFlag(save, flagId, prettyNumber(stored), onChange)
                            }
                        }
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(if (status == RecruitStatus.NONE) Color.Transparent else status.color))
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

private fun setFlag(save: GameSave, flagId: Int, value: String, onChange: (GameSave) -> Unit) {
    if (flagId !in save.flags.indices) return
    val flags = save.flags.toMutableList()
    flags[flagId] = value
    onChange(save.copy(flags = flags))
}

private fun prettyNumber(value: Double): String {
    val rounded = value.toLong()
    return if (abs(value - rounded.toDouble()) < 0.000001) rounded.toString()
    else "%.6f".format(java.util.Locale.US, value).trimEnd('0').trimEnd('.')
}
