package com.deltafiles.app.ui.screens.party

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deltafiles.app.data.mappings.CatalogEntry
import com.deltafiles.app.data.mappings.GameCatalog
import com.deltafiles.app.data.model.CharacterState
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx
import com.deltafiles.app.ui.theme.*

@Composable
fun PartyScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    val visible = GameCatalog.characters.filter { meta ->
        meta.id <= save.characters.size &&
            (meta.baseStats[save.meta.chapter]?.maxHealth ?: 0) > 0
    }
    val pages = visible.size + 1
    var selectedPage by remember(pages) { mutableStateOf(0) }
    var dragDistance by remember { mutableStateOf(0f) }
    val swipeThreshold = with(LocalDensity.current) { 56.dp.toPx() }
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 900

    val swipeModifier = Modifier.pointerInput(pages, selectedPage) {
        detectHorizontalDragGestures(
            onDragStart = { dragDistance = 0f },
            onHorizontalDrag = { _, amount -> dragDistance += amount },
            onDragEnd = {
                selectedPage = when {
                    dragDistance <= -swipeThreshold -> (selectedPage + 1).coerceAtMost(pages - 1)
                    dragDistance >= swipeThreshold -> (selectedPage - 1).coerceAtLeast(0)
                    else -> selectedPage
                }
                dragDistance = 0f
            },
            onDragCancel = { dragDistance = 0f }
        )
    }

    if (wideLandscape) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(
                modifier = Modifier.widthIn(min = 108.dp, max = 148.dp).fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationRailItem(
                    selected = selectedPage == 0,
                    onClick = { selectedPage = 0 },
                    icon = { TennaIcon(com.deltafiles.app.R.drawable.tenna_party, null, Modifier.size(20.dp), if (selectedPage == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                    label = { Text(tx("Overview"), style = MaterialTheme.typography.labelSmall) }
                )
                visible.forEachIndexed { index, character ->
                    val page = index + 1
                    val accent = characterAccent(character.id)
                    NavigationRailItem(
                        selected = selectedPage == page,
                        onClick = { selectedPage = page },
                        icon = { AssetImage(character.assetPath, character.name, Modifier.size(28.dp)) },
                        label = { Text(tx(character.name), style = MaterialTheme.typography.labelSmall, color = if (selectedPage == page) accent else MaterialTheme.colorScheme.onSurfaceVariant) }
                    )
                }
            }
            Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Box(Modifier.weight(1f).fillMaxHeight().then(swipeModifier)) {
                PartyPageContent(save, visible, selectedPage, onChange)
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedPage.coerceIn(0, pages - 1),
                edgePadding = 4.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
            ) {
                Tab(
                    selected = selectedPage == 0,
                    onClick = { selectedPage = 0 },
                    text = { Text(tx("Overview")) }
                )
                visible.forEachIndexed { index, character ->
                    val accent = characterAccent(character.id)
                    Tab(
                        selected = selectedPage == index + 1,
                        onClick = { selectedPage = index + 1 },
                        selectedContentColor = accent,
                        text = { Text(tx(character.name)) }
                    )
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth().then(swipeModifier)) {
                PartyPageContent(save, visible, selectedPage, onChange)
            }
        }
    }
}

@Composable
private fun PartyPageContent(
    save: GameSave,
    visible: List<com.deltafiles.app.data.mappings.CharacterMeta>,
    selectedPage: Int,
    onChange: (GameSave) -> Unit
) {
    if (selectedPage == 0) {
        PartyOverview(save, onChange)
    } else {
        val meta = visible.getOrNull(selectedPage - 1)
        val index = meta?.id?.minus(1)
        val state = index?.let { save.characters.getOrNull(it) }
        if (meta != null && index != null && state != null) {
            CharacterEditor(save, index, state, onChange)
        }
    }
}

@Composable
private fun PartyOverview(save: GameSave, onChange: (GameSave) -> Unit) {
    var allowNonStandard by remember { mutableStateOf(false) }
    val chapterCharacters = GameCatalog.characters.filter { meta ->
        meta.baseStats[save.meta.chapter]?.maxHealth?.let { it > 0 } == true
    }
    val choices = listOf(CatalogEntry(0, "Empty")) + chapterCharacters.map { CatalogEntry(it.id, it.name, it.assetPath) }

    ScrollableEditor {
        PixelCard(Modifier.fillMaxWidth()) {
            EditorSectionTitle("Active members", "Three active member slots")
            ToggleRow(
                "Allow non-standard party combinations",
                allowNonStandard,
                { allowNonStandard = it },
                "When disabled, duplicate members are removed automatically."
            )
        }

        repeat(3) { slot ->
            val memberId = save.party.getOrElse(slot) { 0 }
            val meta = GameCatalog.character(memberId)
            val state = memberId.takeIf { it > 0 }?.let { save.characters.getOrNull(it - 1) }
            val accent = characterAccent(memberId)
            PixelCard(Modifier.fillMaxWidth(), borderColor = if (memberId > 0) accent.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (meta != null) {
                        AssetImage(meta.assetPath, meta.name, Modifier.size(56.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${slot + 1} ${tr("party.memberLabel", "MEMBER")}", style = MaterialTheme.typography.labelLarge, color = accent)
                        Text(tx(meta?.name ?: "Empty"), style = MaterialTheme.typography.titleMedium)
                        if (meta?.id == 1 && save.meta.chapter == 1) {
                            val info = krisChapterOneInfo(save)
                            Text(
                                "${tr("common.lv", "LV")} 1 ${tx(info.title)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Text(
                                tx(info.description),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state != null) {
                            Text(
                                "HP ${state.health}/${state.maxHealth}   AT ${state.attack}   DF ${state.defence}   MAG ${state.magic}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                CatalogDropdown("Member", memberId, choices, { id ->
                    val party = save.party.toMutableList()
                    while (party.size < 3) party += 0
                    if (!allowNonStandard && id != 0) {
                        party.indices.filter { it != slot && party[it] == id }.forEach { party[it] = 0 }
                    }
                    party[slot] = id
                    onChange(save.copy(party = party))
                })
            }
        }
    }
}

@Composable
private fun CharacterEditor(save: GameSave, index: Int, character: CharacterState, onChange: (GameSave) -> Unit) {
    val meta = GameCatalog.characters.first { it.id == index + 1 }
    val accent = characterAccent(meta.id)
    var preserveCustom by remember(index) { mutableStateOf(true) }
    var allowAll by remember(index) { mutableStateOf(false) }

    fun update(newCharacter: CharacterState) {
        val chars = save.characters.toMutableList()
        chars[index] = newCharacter
        onChange(save.copy(characters = chars))
    }

    fun applyLoadoutChange(transform: (CharacterState) -> CharacterState) {
        val changed = transform(character)
        if (preserveCustom) {
            update(changed)
            return
        }
        val base = meta.baseStats[save.meta.chapter]
        update(
            if (base == null) changed else changed.copy(
                maxHealth = base.maxHealth.toString(),
                attack = base.attack.toString(),
                defence = base.defence.toString(),
                magic = base.magic.toString()
            )
        )
    }

    val weaponChoices = if (allowAll || meta.allowedWeaponIds == null) GameCatalog.weapons
    else GameCatalog.weapons.filter { it.id in meta.allowedWeaponIds }
    val armorChoices = if (allowAll || meta.allowedArmorIds == null) GameCatalog.armors
    else GameCatalog.armors.filter { it.id in meta.allowedArmorIds }
    val spellChoices = if (allowAll || meta.allowedSpellIds == null) GameCatalog.spells
    else GameCatalog.spells.filter { it.id in meta.allowedSpellIds }

    ScrollableEditor {
        PixelCard(Modifier.fillMaxWidth(), borderColor = accent.copy(alpha = 0.8f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssetImage(meta.assetPath, meta.name, Modifier.size(64.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tx(meta.name).uppercase(), style = MaterialTheme.typography.titleLarge, color = accent)
                    if (meta.id == 1 && save.meta.chapter == 1) {
                        val info = krisChapterOneInfo(save)
                        Text(
                            "${tr("common.lv", "LV")} 1 • ${tx(info.title)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            tx(info.description),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            "${tr("common.chapter", "Chapter")} ${save.meta.chapter}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text("${tx("HP")} ${character.health}/${character.maxHealth}", style = MaterialTheme.typography.labelLarge)
            }
        }

        PixelCard(Modifier.fillMaxWidth(), borderColor = accent.copy(alpha = 0.35f)) {
            EditorSectionTitle("Core stats")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("HP", character.health, { update(character.copy(health = it)) }, Modifier.weight(1f), allowDecimal = false)
                NumberField("Max HP", character.maxHealth, { update(character.copy(maxHealth = it)) }, Modifier.weight(1f), allowDecimal = false)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("AT", character.attack, { update(character.copy(attack = it)) }, Modifier.weight(1f))
                NumberField("DF", character.defence, { update(character.copy(defence = it)) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("MAG", character.magic, { update(character.copy(magic = it)) }, Modifier.weight(1f))
                NumberField("Guts", character.guts, { update(character.copy(guts = it)) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = {
                        val base = meta.baseStats[save.meta.chapter] ?: return@OutlinedButton
                        update(character.copy(
                            maxHealth = base.maxHealth.toString(),
                            attack = base.attack.toString(),
                            defence = base.defence.toString(),
                            magic = base.magic.toString()
                        ))
                    },
                    shape = MaterialTheme.shapes.extraSmall
                ) { Text(tx("Reset Stats")) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    ToggleRow("Preserve custom stats", preserveCustom, { preserveCustom = it })
                }
            }
        }

        PixelCard(Modifier.fillMaxWidth(), borderColor = accent.copy(alpha = 0.35f)) {
            EditorSectionTitle("Loadout")
            ToggleRow("Allow all elements / equipment", allowAll, { allowAll = it })
            CatalogDropdown("Weapon", character.weapon, weaponChoices, { id -> applyLoadoutChange { it.copy(weapon = id) } })
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogDropdown("Armor 1", character.primaryArmor, armorChoices, { id -> applyLoadoutChange { it.copy(primaryArmor = id) } }, Modifier.weight(1f))
                CatalogDropdown("Armor 2", character.secondaryArmor, armorChoices, { id -> applyLoadoutChange { it.copy(secondaryArmor = id) } }, Modifier.weight(1f))
            }
        }

        PixelCard(Modifier.fillMaxWidth(), borderColor = accent.copy(alpha = 0.35f)) {
            EditorSectionTitle("Spells", "Six editor slots")
            repeat(3) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(2) { column ->
                        val slot = row * 2 + column
                        val value = character.spells.getOrElse(slot) { 0 }
                        CatalogDropdown("${tr("common.spell", "Spell")} ${slot + 1}", value, spellChoices, { id ->
                            val spells = character.spells.toMutableList()
                            while (spells.size < 12) spells += 0
                            spells[slot] = id
                            update(character.copy(spells = spells))
                        }, Modifier.weight(1f))
                    }
                }
                if (row != 2) Spacer(Modifier.height(6.dp))
            }
        }
    }
}

private data class CharacterDisplayInfo(val title: String, val description: String)

private fun krisChapterOneInfo(save: GameSave): CharacterDisplayInfo {
    val inspectedBeds = save.flags.getOrNull(252)?.toDoubleOrNull()?.let { it != 0.0 } == true
    val plot = save.plot.toDoubleOrNull() ?: 0.0
    return when {
        inspectedBeds -> CharacterDisplayInfo(
            title = "Bed Inspector",
            description = "Commands the party with various ACTs"
        )
        plot > 30.0 -> CharacterDisplayInfo(
            title = "Leader",
            description = "Commands the party with various ACTs"
        )
        else -> CharacterDisplayInfo(
            title = "Hero",
            description = "Body contains a human SOUL"
        )
    }
}

private fun characterAccent(id: Int): Color = when (id) {
    1 -> KrisColor
    2 -> SusieColor
    3 -> RalseiColor
    4 -> NoelleColor
    else -> Color(0xFFAAA7B8)
}
