package com.deltafiles.app.data.model

enum class SaveFormat(val id: Int) { V1(1), V2(2) }

data class SaveMeta(
    val fileName: String,
    val chapter: Int,
    val format: SaveFormat,
    val slot: Int?,
    val isAutosave: Boolean,
    val isCompletionSave: Boolean
)

data class EquipmentStats(
    val attack: String = "0",
    val defence: String = "0",
    val magic: String = "0",
    val bolts: String = "0",
    val grazeAmount: String = "0",
    val grazeSize: String = "0",
    val boltSpeed: String = "0",
    val special: String = "0",
    val element: String = "0",
    val elementAmount: String = "0"
)

data class CharacterState(
    val health: String,
    val maxHealth: String,
    val attack: String,
    val defence: String,
    val magic: String,
    val guts: String,
    val weapon: Int,
    val primaryArmor: Int,
    val secondaryArmor: Int,
    val weaponStyle: String,
    val equipmentStats: List<EquipmentStats>,
    val spells: List<Int>
)

data class BattleState(
    val boltSpeed: String,
    val grazeAmount: String,
    val grazeSize: String,
    val tension: String,
    val maxTension: String
)

data class InventoryState(
    val consumables: List<Int>,
    val keyItems: List<Int>,
    val weapons: List<Int>,
    val armors: List<Int>,
    val storage: List<Int>
)

data class LightWorldState(
    val weapon: String,
    val armor: String,
    val experience: String,
    val level: String,
    val money: String,
    val health: String,
    val maxHealth: String,
    val attack: String,
    val defence: String,
    val weaponStrength: String,
    val armorDefence: String,
    val items: List<Int>,
    val phone: List<Int>
)

data class GameSave(
    val meta: SaveMeta,
    val playerName: String,
    val vesselName: String,
    val party: List<Int>,
    val money: String,
    val xp: String,
    val lv: String,
    val inv: String,
    val invc: String,
    val inDarkWorld: Boolean,
    val characters: List<CharacterState>,
    val battle: BattleState,
    val inventory: InventoryState,
    val lightWorld: LightWorldState,
    val flags: List<String>,
    val plot: String,
    val room: Int,
    val time: String
)

data class ParsedSaveDocument(
    val originalLines: List<String>,
    val save: GameSave,
    val flagsStart: Int
)
