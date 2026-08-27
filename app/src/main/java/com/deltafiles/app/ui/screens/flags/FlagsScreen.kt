package com.deltafiles.app.ui.screens.flags

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.mappings.FlagBitField
import com.deltafiles.app.data.mappings.FlagCatalog
import com.deltafiles.app.data.mappings.FlagDescriptor
import com.deltafiles.app.data.mappings.FlagValueType
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.SquareSwitch
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx

private enum class FlagScope { KNOWN, ACTIVE, ALL }
private enum class FlagTypeFilter { ALL, STRUCTURED, BOOLEAN, MAP, NUMBER, RAW }

@Composable
fun FlagsScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    var query by remember(save.meta.fileName) { mutableStateOf("") }
    var scope by remember(save.meta.fileName) { mutableStateOf(FlagScope.KNOWN) }
    var typeFilter by remember(save.meta.fileName) { mutableStateOf(FlagTypeFilter.ALL) }
    var sectionFilter by remember(save.meta.fileName) { mutableStateOf<String?>(null) }

    val normalized = query.trim().lowercase()
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 900
    val sections = remember(save.flags.size) {
        save.flags.indices.map { FlagCatalog.sectionFor(it) }.distinct()
    }
    val activeCount = remember(save.flags) { save.flags.count(::isActiveValue) }

    val ids = remember(save.flags, normalized, scope, typeFilter, sectionFilter) {
        val exactId = normalized.toIntOrNull()
        save.flags.indices.asSequence()
            .filter { id ->
                when (scope) {
                    FlagScope.KNOWN -> FlagCatalog.mapped[id] != null
                    FlagScope.ACTIVE -> isActiveValue(save.flags[id])
                    FlagScope.ALL -> true
                }
            }
            .filter { id -> sectionFilter == null || FlagCatalog.sectionFor(id) == sectionFilter }
            .filter { id ->
                when (typeFilter) {
                    FlagTypeFilter.ALL -> true
                    FlagTypeFilter.STRUCTURED -> FlagCatalog.bitFields[id].orEmpty().isNotEmpty()
                    FlagTypeFilter.BOOLEAN -> FlagCatalog.bitFields[id].orEmpty().isEmpty() && FlagCatalog.mapped[id]?.type == FlagValueType.BOOLEAN
                    FlagTypeFilter.MAP -> FlagCatalog.bitFields[id].orEmpty().isEmpty() && FlagCatalog.mapped[id]?.type == FlagValueType.MAP
                    FlagTypeFilter.NUMBER -> FlagCatalog.bitFields[id].orEmpty().isEmpty() && FlagCatalog.mapped[id]?.type == FlagValueType.NUMBER
                    FlagTypeFilter.RAW -> FlagCatalog.bitFields[id].orEmpty().isEmpty() && (FlagCatalog.mapped[id]?.type == FlagValueType.RAW || FlagCatalog.mapped[id] == null)
                }
            }
            .filter { id ->
                if (normalized.isBlank()) {
                    true
                } else {
                    val descriptor = FlagCatalog.mapped[id]
                    val value = save.flags[id]
                    val section = FlagCatalog.sectionFor(id)
                    val structured = FlagCatalog.bitFields[id].orEmpty()
                    id.toString().contains(normalized) ||
                        descriptor?.name?.lowercase()?.contains(normalized) == true ||
                        descriptor?.description?.lowercase()?.contains(normalized) == true ||
                        structured.any { field ->
                            val nameMatches = field.name.lowercase().contains(normalized)
                            val descriptionMatches = field.description?.lowercase()?.contains(normalized) ?: false
                            var optionMatches = false
                            for (option in field.options.values) {
                                if (option.lowercase().contains(normalized)) {
                                    optionMatches = true
                                    break
                                }
                            }
                            nameMatches || descriptionMatches || optionMatches
                        } ||
                        section.lowercase().contains(normalized) ||
                        value.lowercase().contains(normalized)
                }
            }
            .toList()
            .let { result ->
                if (exactId == null) result
                else result.sortedWith(compareBy<Int> { if (it == exactId) 0 else 1 }.thenBy { it })
            }
    }

    if (wideLandscape) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.widthIn(min = 286.dp, max = 370.dp).fillMaxHeight()) {
                FlagToolbar(
                    save = save,
                    query = query,
                    onQueryChange = { query = it },
                    scope = scope,
                    onScopeChange = { scope = it },
                    typeFilter = typeFilter,
                    onTypeChange = { typeFilter = it },
                    sections = sections,
                    sectionFilter = sectionFilter,
                    onSectionChange = { sectionFilter = it },
                    shownCount = ids.size,
                    activeCount = activeCount
                )
            }
            Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            FlagList(ids, save, onChange, Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            FlagToolbar(
                save = save,
                query = query,
                onQueryChange = { query = it },
                scope = scope,
                onScopeChange = { scope = it },
                typeFilter = typeFilter,
                onTypeChange = { typeFilter = it },
                sections = sections,
                sectionFilter = sectionFilter,
                onSectionChange = { sectionFilter = it },
                shownCount = ids.size,
                activeCount = activeCount
            )
            FlagList(ids, save, onChange, Modifier.weight(1f))
        }
    }
}

@Composable
private fun FlagToolbar(
    save: GameSave,
    query: String,
    onQueryChange: (String) -> Unit,
    scope: FlagScope,
    onScopeChange: (FlagScope) -> Unit,
    typeFilter: FlagTypeFilter,
    onTypeChange: (FlagTypeFilter) -> Unit,
    sections: List<String>,
    sectionFilter: String?,
    onSectionChange: (String?) -> Unit,
    shownCount: Int,
    activeCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        tr("flags.showing", "Showing {shown} of {total}")
                            .replace("{shown}", shownCount.toString())
                            .replace("{total}", save.flags.size.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    tr("flags.activeSummary", "{count} active")
                        .replace("{count}", activeCount.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(tr("flags.search", "Search flags...")) },
                leadingIcon = {
                    TennaIcon(
                        R.drawable.tenna_search,
                        null,
                        Modifier.size(20.dp),
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { onQueryChange("") }) {
                            TennaIcon(
                                R.drawable.tenna_close,
                                tr("flags.clearSearch", "Clear search"),
                                Modifier.size(17.dp),
                                MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = MaterialTheme.shapes.extraSmall
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                FlagScope.values().forEach { option ->
                    val selected = scope == option
                    if (selected) {
                        Button(
                            onClick = { onScopeChange(option) },
                            modifier = Modifier.weight(1f).height(35.dp),
                            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp),
                            shape = MaterialTheme.shapes.extraSmall
                        ) { Text(scopeLabel(option), maxLines = 1) }
                    } else {
                        OutlinedButton(
                            onClick = { onScopeChange(option) },
                            modifier = Modifier.weight(1f).height(35.dp),
                            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp),
                            shape = MaterialTheme.shapes.extraSmall
                        ) { Text(scopeLabel(option), maxLines = 1) }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CompactFilterMenu(
                    label = tr("flags.section", "Section"),
                    current = sectionFilter?.let { tx(it) } ?: tr("flags.sectionAll", "All sections"),
                    modifier = Modifier.weight(1f)
                ) { dismiss ->
                    DropdownMenuItem(
                        text = { Text(tr("flags.sectionAll", "All sections")) },
                        onClick = { onSectionChange(null); dismiss() }
                    )
                    sections.forEach { section ->
                        DropdownMenuItem(
                            text = { Text(tx(section)) },
                            onClick = { onSectionChange(section); dismiss() }
                        )
                    }
                }

                CompactFilterMenu(
                    label = tr("flags.type", "Type"),
                    current = typeLabel(typeFilter),
                    modifier = Modifier.weight(1f)
                ) { dismiss ->
                    FlagTypeFilter.values().forEach { option ->
                        DropdownMenuItem(
                            text = { Text(typeLabel(option)) },
                            onClick = { onTypeChange(option); dismiss() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFilterMenu(
    label: String,
    current: String,
    modifier: Modifier = Modifier,
    content: @Composable (dismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(current, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            content { expanded = false }
        }
    }
}

@Composable
private fun scopeLabel(scope: FlagScope): String = when (scope) {
    FlagScope.KNOWN -> tr("flags.filterKnown", "Known")
    FlagScope.ACTIVE -> tr("flags.filterActive", "Active")
    FlagScope.ALL -> tr("flags.filterAll", "All")
}

@Composable
private fun typeLabel(type: FlagTypeFilter): String = when (type) {
    FlagTypeFilter.ALL -> tr("flags.typeAll", "All types")
    FlagTypeFilter.STRUCTURED -> tr("flags.typeStructured", "Game states")
    FlagTypeFilter.BOOLEAN -> tr("flags.typeBoolean", "Toggle")
    FlagTypeFilter.MAP -> tr("flags.typeChoice", "Choice")
    FlagTypeFilter.NUMBER -> tr("flags.typeNumber", "Number")
    FlagTypeFilter.RAW -> tr("flags.typeRaw", "Raw")
}

@Composable
private fun descriptorTypeLabel(id: Int, descriptor: FlagDescriptor?): String {
    if (FlagCatalog.bitFields[id].orEmpty().isNotEmpty()) {
        return tr("flags.typeStructured", "Game states")
    }
    return when (descriptor?.type) {
        FlagValueType.BOOLEAN -> tr("flags.typeBoolean", "Toggle")
        FlagValueType.MAP -> tr("flags.typeChoice", "Choice")
        FlagValueType.NUMBER -> tr("flags.typeNumber", "Number")
        FlagValueType.RAW, null -> tr("flags.typeRaw", "Raw")
    }
}

@Composable
private fun FlagList(
    ids: List<Int>,
    save: GameSave,
    onChange: (GameSave) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        itemsIndexed(ids, key = { _, id -> id }) { index, id ->
            val section = FlagCatalog.sectionFor(id)
            val previousSection = ids.getOrNull(index - 1)?.let { FlagCatalog.sectionFor(it) }
            if (index == 0 || previousSection != section) {
                FlagSectionHeader(section)
            }
            FlagRow(
                id = id,
                value = save.flags[id],
                onValueChange = { updateFlag(save, id, it, onChange) }
            )
        }
        if (ids.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TennaIcon(
                        R.drawable.tenna_search,
                        null,
                        Modifier.size(28.dp),
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        tr("flags.empty", "No flags found."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        tr("flags.emptyHint", "Try changing the search or filters."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FlagSectionHeader(section: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
    ) {
        Text(
            tx(section),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun FlagRow(id: Int, value: String, onValueChange: (String) -> Unit) {
    val descriptor = FlagCatalog.mapped[id]
    val bitValue = parseBitInt(value)
    val structuredFields = FlagCatalog.bitFields[id].orEmpty()
    val active = isActiveValue(value)
    var showAdvanced by remember(id) { mutableStateOf(false) }
    var showDetails by remember(id) { mutableStateOf(false) }
    var showStructured by remember(id) { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 4.dp),
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.035f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        "#$id",
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (descriptor != null) tx(descriptor.name) else tr("flags.unknown", "Unknown flag"),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2
                    )
                    Text(
                        "${tx(FlagCatalog.sectionFor(id))} • ${descriptorTypeLabel(id, descriptor)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (active) {
                    Text(
                        tr("flags.activeBadge", "ACTIVE"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(3.dp))
                }
                IconButton(onClick = { showDetails = !showDetails }, modifier = Modifier.size(34.dp)) {
                    TennaIcon(
                        R.drawable.tenna_info,
                        tr("flags.details", "Details"),
                        Modifier.size(17.dp),
                        if (showDetails) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {
                structuredFields.isNotEmpty() && bitValue != null -> {
                    StructuredFlagSummary(
                        value = bitValue,
                        fields = structuredFields,
                        onEdit = { showStructured = true }
                    )
                }

                descriptor?.type == FlagValueType.BOOLEAN -> {
                    val checked = value.trim().toDoubleOrNull()?.let { it != 0.0 } == true
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(tr("flags.value", "Value"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (checked) tr("flags.enabled", "Enabled") else tr("flags.disabled", "Disabled"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        SquareSwitch(checked = checked, onCheckedChange = { onValueChange(if (it) "1" else "0") })
                    }
                }

                descriptor?.type == FlagValueType.MAP && descriptor.options.isNotEmpty() -> {
                    MappedValueEditor(descriptor, value, onValueChange)
                }

                else -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("flags.value", "Value"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            DenseRawValueField(value, onValueChange, Modifier.fillMaxWidth())
                        }
                        if (bitValue != null) {
                            Spacer(Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = { showAdvanced = true },
                                modifier = Modifier.height(40.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                TennaIcon(R.drawable.tenna_grid, null, Modifier.size(17.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(5.dp))
                                Text(tr("flags.advanced", "Advanced"))
                            }
                        }
                    }
                }
            }

            if (showDetails) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (structuredFields.isNotEmpty()) {
                        DetailLine(tr("flags.fields", "Fields"), structuredFields.size.toString())
                    }
                    DetailLine(tr("flags.rawValue", "Stored value"), value)
                    DetailLine(tr("flags.type", "Type"), descriptorTypeLabel(id, descriptor))
                    DetailLine(tr("flags.section", "Section"), tx(FlagCatalog.sectionFor(id)))
                    descriptor?.description?.takeIf { it.isNotBlank() }?.let { description ->
                        Text(
                            tx(description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (bitValue != null) {
                        TextButton(
                            onClick = { showAdvanced = true },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                        ) {
                            TennaIcon(R.drawable.tenna_grid, null, Modifier.size(16.dp), MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(5.dp))
                            Text(tr("flags.advancedRaw", "Advanced storage"))
                        }
                    }
                }
            }
        }
    }

    if (showStructured && bitValue != null) {
        StructuredFlagDialog(
            id = id,
            parentName = descriptor?.name ?: "Flag $id",
            value = bitValue,
            fields = structuredFields,
            onDismiss = { showStructured = false },
            onChange = { onValueChange(it.toString()) },
            onOpenAdvanced = { showStructured = false; showAdvanced = true }
        )
    }

    if (showAdvanced && bitValue != null) {
        RawFlagDialog(
            id = id,
            value = bitValue,
            fields = structuredFields,
            onDismiss = { showAdvanced = false },
            onChange = { onValueChange(it.toString()) }
        )
    }
}

@Composable
private fun StructuredFlagSummary(value: Int, fields: List<FlagBitField>, onEdit: () -> Unit) {
    val activeFields = fields.count { readStructuredField(value, it) != 0 }
    val readableStates = fields.mapNotNull { field ->
        val current = readStructuredField(value, field)
        when (field.type) {
            FlagValueType.BOOLEAN -> if (current != 0) tx(field.name) else null
            FlagValueType.MAP -> {
                val label = field.options[current] ?: current.toString()
                "${tx(field.name)}: ${tx(label)}"
            }
            FlagValueType.NUMBER -> "${tx(field.name)}: $current"
            FlagValueType.RAW -> null
        }
    }.take(2)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr("flags.groupedFields", "Game states"), style = MaterialTheme.typography.bodyMedium)
                Text(
                    tr("flags.groupedSummary", "{active} active • {count} states")
                        .replace("{active}", activeFields.toString())
                        .replace("{count}", fields.size.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (readableStates.isNotEmpty()) {
                    readableStates.forEach { state ->
                        Text(
                            state,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        tr("flags.noNamedStatesActive", "No named states are active"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onEdit,
                modifier = Modifier.height(38.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text(tr("flags.editFields", "Edit states"))
            }
        }
    }
}

@Composable
private fun StructuredFlagDialog(
    id: Int,
    parentName: String,
    value: Int,
    fields: List<FlagBitField>,
    onDismiss: () -> Unit,
    onChange: (Int) -> Unit,
    onOpenAdvanced: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tx(parentName)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    tr(
                        "flags.groupedHint",
                        "This flag contains several independent game states. Edit them by name below; DELTAFILES preserves the rest of the stored value automatically."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                fields.forEach { field ->
                    StructuredFieldRow(value = value, field = field, onChange = onChange)
                }
                TextButton(
                    onClick = onOpenAdvanced,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    TennaIcon(R.drawable.tenna_grid, null, Modifier.size(16.dp), MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(5.dp))
                    Text(tr("flags.advancedRaw", "Advanced storage"))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("common.close", "Close")) } }
    )
}

@Composable
private fun StructuredFieldRow(value: Int, field: FlagBitField, onChange: (Int) -> Unit) {
    val current = readStructuredField(value, field)
    val maxValue = field.max?.coerceAtMost(field.maxValue) ?: field.maxValue

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tx(field.name), style = MaterialTheme.typography.bodyMedium)
                    field.description?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            tx(it),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                when (field.type) {
                    FlagValueType.BOOLEAN -> {
                        SquareSwitch(
                            checked = current != 0,
                            onCheckedChange = { checked ->
                                onChange(writeStructuredField(value, field, if (checked) 1 else 0))
                            }
                        )
                    }
                    FlagValueType.MAP -> StructuredChoiceControl(value, field, current, onChange)
                    FlagValueType.NUMBER, FlagValueType.RAW -> {
                        DenseRawValueField(
                            value = current.toString(),
                            onValueChange = { raw ->
                                raw.toIntOrNull()?.let { parsed ->
                                    val bounded = parsed.coerceIn(field.min, maxValue)
                                    onChange(writeStructuredField(value, field, bounded))
                                }
                            },
                            modifier = Modifier.width(86.dp)
                        )
                    }
                }
            }
            if (field.type == FlagValueType.NUMBER) {
                Text(
                    tr("flags.allowedRange", "Allowed: {min}–{max}")
                        .replace("{min}", field.min.toString())
                        .replace("{max}", maxValue.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StructuredChoiceControl(
    parentValue: Int,
    field: FlagBitField,
    current: Int,
    onChange: (Int) -> Unit
) {
    var expanded by remember(field.name) { mutableStateOf(false) }
    val selected = field.options[current] ?: current.toString()
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.widthIn(min = 132.dp, max = 220.dp).heightIn(min = 40.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Text(tx(selected), modifier = Modifier.weight(1f), maxLines = 2, textAlign = TextAlign.Start)
            TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(15.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            field.options.forEach { (raw, label) ->
                DropdownMenuItem(
                    text = { Text(tx(label)) },
                    onClick = {
                        onChange(writeStructuredField(parentValue, field, raw))
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MappedValueEditor(descriptor: FlagDescriptor, value: String, onValueChange: (String) -> Unit) {
    var expanded by remember(descriptor.id) { mutableStateOf(false) }
    val raw = value.toIntOrNull()
    val selected = descriptor.options[raw]

    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(tr("flags.value", "Value"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(tx(selected ?: value), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                Text(
                    tr("flags.rawValueInline", "Stored: {value}").replace("{value}", value),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(17.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            descriptor.options.forEach { (optionRaw, label) ->
                DropdownMenuItem(
                    text = {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tx(label), modifier = Modifier.weight(1f))
                            Text(
                                optionRaw.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onValueChange(optionRaw.toString())
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label,
            modifier = Modifier.width(88.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RawFlagDialog(
    id: Int,
    value: Int,
    fields: List<FlagBitField>,
    onDismiss: () -> Unit,
    onChange: (Int) -> Unit
) {
    var showAllBits by remember(id) { mutableStateOf(false) }
    val unsigned = value.toLong() and 0xffffffffL
    val hex = java.lang.Long.toHexString(unsigned).uppercase().padStart(8, '0')

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("flags.advancedRawTitle", "Advanced storage • Flag #{id}").replace("{id}", id.toString())) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    tr(
                        "flags.advancedRawWarning",
                        "These are the values stored by the game. Normally you should edit the named fields instead; changing raw bits can create invalid combinations."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ValueSummary(tr("flags.decimal", "Decimal"), value.toString(), Modifier.weight(1f))
                    ValueSummary(tr("flags.hexadecimal", "Hexadecimal"), "0x$hex", Modifier.weight(1f))
                }

                if (fields.isNotEmpty()) {
                    Text(
                        tr("flags.knownStorage", "Known stored ranges"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    fields.forEach { field ->
                        val offset = field.bitOffset
                        val end = offset + field.width - 1
                        val range = if (field.width == 1) "b$offset" else "b$offset..b$end"
                        DetailLine(tx(field.name), range)
                    }
                }

                OutlinedButton(
                    onClick = { showAllBits = !showAllBits },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        if (showAllBits) tr("flags.hideAllBits", "Hide raw 32-bit view")
                        else tr("flags.showAllBits", "Show raw 32-bit view")
                    )
                }

                if (showAllBits) {
                    Text(tr("flags.allBits", "Raw 32-bit storage"), style = MaterialTheme.typography.labelLarge)
                    repeat(8) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(4) { column ->
                                val bit = row * 4 + column
                                val mask = 1 shl bit
                                val checked = (value and mask) != 0
                                BitCell(
                                    bit = bit,
                                    checked = checked,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onChange(value xor mask) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("common.close", "Close")) } }
    )
}

@Composable
private fun ValueSummary(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BitCell(bit: Int, checked: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(46.dp)
            .border(
                1.dp,
                if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.extraSmall
            )
            .background(
                if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                MaterialTheme.shapes.extraSmall
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("b$bit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (checked) "1" else "0", style = MaterialTheme.typography.bodyMedium, color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DenseRawValueField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun isActiveValue(value: String): Boolean {
    val trimmed = value.trim()
    if (trimmed.isBlank()) return false
    return trimmed.toDoubleOrNull()?.let { it != 0.0 } ?: true
}

private fun readStructuredField(value: Int, field: FlagBitField): Int = field.readFrom(value)

private fun writeStructuredField(value: Int, field: FlagBitField, fieldValue: Int): Int =
    field.writeTo(value, fieldValue)

private fun parseBitInt(raw: String): Int? {
    val trimmed = raw.trim()
    trimmed.toIntOrNull()?.let { return it }
    val value = trimmed.toDoubleOrNull() ?: return null
    if (value.isNaN() || value.isInfinite() || value % 1.0 != 0.0) return null
    if (value < Int.MIN_VALUE.toDouble() || value > Int.MAX_VALUE.toDouble()) return null
    return value.toInt()
}

private fun updateFlag(save: GameSave, id: Int, value: String, onChange: (GameSave) -> Unit) {
    if (id !in save.flags.indices) return
    val flags = save.flags.toMutableList()
    flags[id] = value
    onChange(save.copy(flags = flags))
}
