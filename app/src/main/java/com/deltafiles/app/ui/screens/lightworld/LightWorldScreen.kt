package com.deltafiles.app.ui.screens.lightworld

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.deltafiles.app.data.mappings.GameCatalog
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr

@Composable
fun LightWorldScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    val lw = save.lightWorld
    fun change(next: com.deltafiles.app.data.model.LightWorldState) = onChange(save.copy(lightWorld = next))

    ScrollableEditor {
        PixelCard(Modifier.fillMaxWidth()) {
            EditorSectionTitle("Stats & equipment", "Light World uses its own item and equipment IDs.")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogDropdown(
                    "Weapon",
                    lw.weapon.toIntOrNull() ?: 0,
                    GameCatalog.lightWorldWeapons,
                    { id -> change(lw.copy(weapon = id.toString())) },
                    Modifier.weight(1f)
                )
                CatalogDropdown(
                    "Armor",
                    lw.armor.toIntOrNull() ?: 0,
                    GameCatalog.lightWorldArmors,
                    { id -> change(lw.copy(armor = id.toString())) },
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("EXP", lw.experience, { change(lw.copy(experience = it)) }, Modifier.weight(1f))
                NumberField("LV", lw.level, { change(lw.copy(level = it)) }, Modifier.weight(1f), allowDecimal = false)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("HP", lw.health, { change(lw.copy(health = it)) }, Modifier.weight(1f))
                NumberField("Max HP", lw.maxHealth, { change(lw.copy(maxHealth = it)) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("AT", lw.attack, { change(lw.copy(attack = it)) }, Modifier.weight(1f))
                NumberField("DF", lw.defence, { change(lw.copy(defence = it)) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            NumberField("Money", lw.money, { change(lw.copy(money = it)) })
        }

        val configuration = LocalConfiguration.current
        val gridColumns = when {
            configuration.orientation != Configuration.ORIENTATION_LANDSCAPE -> 2
            configuration.screenWidthDp >= 1000 -> 4
            configuration.screenWidthDp >= 800 -> 3
            else -> 2
        }

        PixelCard(Modifier.fillMaxWidth()) {
            EditorSectionTitle("Inventory")
            val rows = (8 + gridColumns - 1) / gridColumns
            repeat(rows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(gridColumns) { column ->
                        val slot = row * gridColumns + column
                        if (slot < 8) {
                            CatalogDropdown("${tr("common.item", "Item")} ${slot + 1}", lw.items.getOrElse(slot) { 0 }, GameCatalog.lightWorldItems, { id ->
                                val items = lw.items.toMutableList()
                                while (items.size < 8) items += 0
                                items[slot] = id
                                change(lw.copy(items = items))
                            }, Modifier.weight(1f))
                        } else Spacer(Modifier.weight(1f))
                    }
                }
                if (row != rows - 1) Spacer(Modifier.height(6.dp))
            }
        }

        PixelCard(Modifier.fillMaxWidth()) {
            EditorSectionTitle("Phone")
            val rows = (8 + gridColumns - 1) / gridColumns
            repeat(rows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(gridColumns) { column ->
                        val slot = row * gridColumns + column
                        if (slot < 8) {
                            CatalogDropdown("${tr("common.contact", "Contact")} ${slot + 1}", lw.phone.getOrElse(slot) { 0 }, GameCatalog.phoneContacts, { id ->
                                val phone = lw.phone.toMutableList()
                                while (phone.size < 8) phone += 0
                                phone[slot] = id
                                change(lw.copy(phone = phone))
                            }, Modifier.weight(1f))
                        } else Spacer(Modifier.weight(1f))
                    }
                }
                if (row != rows - 1) Spacer(Modifier.height(6.dp))
            }
        }
    }
}
