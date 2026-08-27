package com.deltafiles.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.mappings.CatalogEntry
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(8.dp), content = content)
    }
}

@Composable
fun EditorSectionTitle(title: String, subtitle: String? = null) {
    Text(tx(title), style = MaterialTheme.typography.titleMedium)
    if (subtitle != null) {
        Spacer(Modifier.height(1.dp))
        Text(tx(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(5.dp))
}

@Composable
fun StringField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(tx(label)) },
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.extraSmall,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowDecimal: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val valid = raw.isBlank() || raw == "-" || raw.all { ch ->
                ch.isDigit() || (allowDecimal && ch == '.') || ch == '-' || ch == '+' || ch == 'e' || ch == 'E'
            }
            if (valid) onValueChange(raw)
        },
        label = { Text(tx(label)) },
        keyboardOptions = KeyboardOptions(keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number),
        singleLine = true,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.extraSmall,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun CatalogDropdown(
    label: String,
    selectedId: Int,
    entries: List<CatalogEntry>,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    allowUnknown: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = entries.firstOrNull { it.id == selectedId }
    val displayName = selected?.name ?: if (allowUnknown) "Unknown ($selectedId)" else "Empty"

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            if (selected?.assetPath != null) {
                AssetImage(selected.assetPath, null, Modifier.size(26.dp))
                Spacer(Modifier.width(7.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(tx(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(tx(displayName), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
            TennaIcon(
                R.drawable.tenna_chevron_down,
                null,
                Modifier.size(18.dp),
                LocalContentColor.current
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .heightIn(max = 340.dp)
                .widthIn(min = 220.dp, max = 420.dp)
        ) {
            // DropdownMenu already owns its vertical scroll. Nesting a LazyColumn
            // here crashes for larger catalogs (consumables, equipment, rooms, etc.).
            entries.forEach { entry ->
                CatalogDropdownItem(entry) {
                    onSelected(entry.id)
                    expanded = false
                }
            }
        }
    }
}


@Composable
private fun CatalogDropdownItem(entry: CatalogEntry, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.assetPath != null) {
                    AssetImage(entry.assetPath, null, Modifier.size(24.dp))
                    Spacer(Modifier.width(7.dp))
                }
                Column {
                    Text(tx(entry.name))
                    Text(
                        "${tr("common.id", "ID")} ${entry.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        onClick = onClick
    )
}

@Composable
fun RawIntDropdown(
    label: String,
    selected: Int,
    min: Int,
    max: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = remember(min, max) { (min..max).map { CatalogEntry(it, it.toString()) } }
    CatalogDropdown(label, selected, entries, onSelected, modifier, allowUnknown = true)
}

@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    supporting: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(tx(label), style = MaterialTheme.typography.bodyMedium)
            if (supporting != null) {
                Text(tx(supporting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ScrollableEditor(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}
