package com.deltafiles.app.ui.screens.inventory

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.deltafiles.app.data.mappings.CatalogEntry
import com.deltafiles.app.data.mappings.GameCatalog
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.data.model.InventoryState
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx

private enum class InvTab(val label: String) { CONSUMABLES("Items"), KEYS("Key Items"), WEAPONS("Weapons"), ARMORS("Armors"), STORAGE("Storage") }

@Composable
fun InventoryScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    var tab by remember { mutableStateOf(InvTab.CONSUMABLES) }
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(InvTab.values().toList().indexOf(tab), edgePadding = 8.dp) {
            InvTab.values().toList().forEach { value -> Tab(selected = tab == value, onClick = { tab = value }, text = { Text(tx(value.label)) }) }
        }
        val inventory = save.inventory
        when (tab) {
            InvTab.CONSUMABLES -> Slots("Consumables", inventory.consumables, GameCatalog.consumables, 12) { onChange(save.copy(inventory = inventory.copy(consumables = it))) }
            InvTab.KEYS -> Slots("Key Items", inventory.keyItems, GameCatalog.keyItems, inventory.keyItems.size) { onChange(save.copy(inventory = inventory.copy(keyItems = it))) }
            InvTab.WEAPONS -> Slots("Weapons", inventory.weapons, GameCatalog.weapons, inventory.weapons.size) { onChange(save.copy(inventory = inventory.copy(weapons = it))) }
            InvTab.ARMORS -> Slots("Armors", inventory.armors, GameCatalog.armors, inventory.armors.size) { onChange(save.copy(inventory = inventory.copy(armors = it))) }
            InvTab.STORAGE -> Slots("Storage", inventory.storage, GameCatalog.consumables, inventory.storage.size) { onChange(save.copy(inventory = inventory.copy(storage = it))) }
        }
    }
}

@Composable
private fun Slots(
    title: String,
    values: List<Int>,
    entries: List<CatalogEntry>,
    count: Int,
    onChange: (List<Int>) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(6.dp)) {
        PixelCard(Modifier.fillMaxSize()) {
            EditorSectionTitle(title, "$count slots")
            val configuration = LocalConfiguration.current
            val columns = if (
                configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
                configuration.screenWidthDp >= 900
            ) 3 else 2
            val rowCount = (count + columns - 1) / columns
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(rowCount, key = { it }) { row ->
                    val firstSlot = row * columns
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(columns) { column ->
                            val currentSlot = firstSlot + column
                            if (currentSlot < count) {
                                CatalogDropdown(
                                    "${tr("common.slot", "Slot")} ${currentSlot + 1}",
                                    values.getOrElse(currentSlot) { 0 },
                                    entries,
                                    { id ->
                                        val next = values.toMutableList()
                                        while (next.size <= currentSlot) next += 0
                                        next[currentSlot] = id
                                        onChange(next)
                                    },
                                    Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
