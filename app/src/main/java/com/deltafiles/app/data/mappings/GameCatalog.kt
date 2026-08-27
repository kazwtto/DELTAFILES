package com.deltafiles.app.data.mappings

import com.deltafiles.app.ItemDictionaries

data class CatalogEntry(
    val id: Int,
    val name: String,
    val assetPath: String? = null
)

data class BaseCharacterStats(
    val maxHealth: Int,
    val attack: Int,
    val defence: Int,
    val magic: Int
)

data class CharacterMeta(
    val id: Int,
    val name: String,
    val assetPath: String,
    val baseStats: Map<Int, BaseCharacterStats>,
    val allowedWeaponIds: Set<Int>? = null,
    val allowedArmorIds: Set<Int>? = null,
    val allowedSpellIds: Set<Int>? = null
)

object GameCatalog {
    val characters = listOf(
        CharacterMeta(
            id = 1,
            name = "Kris",
            assetPath = "deltarune/characters/kris-colored.png",
            baseStats = mapOf(
                1 to BaseCharacterStats(90, 10, 2, 0),
                2 to BaseCharacterStats(120, 12, 2, 0),
                3 to BaseCharacterStats(160, 14, 2, 0),
                4 to BaseCharacterStats(200, 17, 2, 0),
                5 to BaseCharacterStats(240, 17, 2, 0)
            ),
            allowedWeaponIds = setOf(0, 1, 4, 5, 8, 11, 14, 16, 23, 26, 30, 33, 50, 53),
            allowedArmorIds = setOf(
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
                17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 30, 31, 32, 33, 34,
                35, 36, 38, 50, 51, 52, 53, 54
            ),
            allowedSpellIds = setOf(0, 7)
        ),
        CharacterMeta(
            id = 2,
            name = "Susie",
            assetPath = "deltarune/characters/susie-colored.png",
            baseStats = mapOf(
                1 to BaseCharacterStats(110, 14, 2, 1),
                2 to BaseCharacterStats(140, 16, 2, 1),
                3 to BaseCharacterStats(190, 18, 2, 2),
                4 to BaseCharacterStats(230, 22, 2, 3),
                5 to BaseCharacterStats(290, 22, 2, 3)
            ),
            allowedWeaponIds = setOf(2, 4, 6, 7, 17, 24, 31, 52, 54),
            allowedArmorIds = setOf(
                0, 1, 2, 5, 6, 7, 8, 10, 11, 12, 13, 14, 15, 18, 19, 21, 22,
                23, 24, 25, 27, 31, 32, 34, 35, 36, 37, 38, 50, 51, 52, 54
            ),
            allowedSpellIds = setOf(0, 4, 5, 11, 13)
        ),
        CharacterMeta(
            id = 3,
            name = "Ralsei",
            assetPath = "deltarune/characters/ralsei-colored.png",
            baseStats = mapOf(
                1 to BaseCharacterStats(70, 8, 2, 7),
                2 to BaseCharacterStats(100, 10, 2, 9),
                3 to BaseCharacterStats(140, 12, 2, 11),
                4 to BaseCharacterStats(180, 15, 2, 14),
                5 to BaseCharacterStats(210, 15, 2, 14)
            ),
            allowedWeaponIds = setOf(0, 3, 4, 9, 10, 15, 18, 19, 21, 25, 32, 34, 35, 37, 51),
            allowedArmorIds = setOf(
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 18,
                19, 20, 21, 22, 23, 24, 25, 26, 27, 30, 31, 32, 33, 34, 35, 36,
                38, 50, 51, 52, 53, 54
            ),
            allowedSpellIds = setOf(0, 2, 3, 6, 12)
        ),
        CharacterMeta(
            id = 4,
            name = "Noelle",
            assetPath = "deltarune/characters/noelle-colored.png",
            baseStats = mapOf(
                1 to BaseCharacterStats(0, 0, 0, 0),
                2 to BaseCharacterStats(90, 3, 1, 11),
                3 to BaseCharacterStats(90, 3, 1, 11),
                4 to BaseCharacterStats(90, 3, 1, 11),
                5 to BaseCharacterStats(90, 3, 1, 11)
            ),
            allowedWeaponIds = setOf(4, 12, 13, 22, 26, 36, 50),
            allowedArmorIds = setOf(
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 18,
                19, 20, 21, 22, 24, 25, 26, 27, 30, 31, 32, 33, 34, 36, 37, 38,
                50, 51, 52, 53
            ),
            allowedSpellIds = setOf(0, 2, 8, 9, 10)
        )
    )

    // Tenna displays equipment art for weapons/armors. Other item categories use text.
    private val weaponIconIds = mapOf(
        0 to 0, 1 to 1, 2 to 2, 3 to 3, 4 to 0, 5 to 1, 6 to 2, 7 to 2,
        8 to 1, 9 to 3, 10 to 3, 11 to 1, 12 to 14, 13 to 14, 14 to 1, 15 to 3,
        16 to 1, 17 to 2, 18 to 3, 19 to 3, 20 to 1, 21 to 3, 22 to 14, 23 to 1,
        24 to 2, 25 to 3, 26 to 18, 30 to 1, 31 to 2, 32 to 24, 33 to 27, 34 to 3,
        35 to 3, 36 to 14, 37 to 3, 50 to 1, 51 to 3, 52 to 2, 53 to 1, 54 to 2
    )

    private val armorIconIds = buildMap<Int, Int> {
        ItemDictionaries.armors.keys.forEach { put(it, if (it == 0 || it == 16) 0 else 4) }
        put(25, 19) // Ginger
        put(35, 22) // Seth
        put(36, 25) // Yellow
        put(37, 23) // Orange
        put(38, 26) // Green
    }

    val consumables: List<CatalogEntry> = ItemDictionaries.consumables
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name) }

    val keyItems: List<CatalogEntry> = ItemDictionaries.keyItems
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name) }

    val weapons: List<CatalogEntry> = ItemDictionaries.weapons
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name, equipmentIcon(weaponIconIds[id])) }

    val armors: List<CatalogEntry> = ItemDictionaries.armors
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name, equipmentIcon(armorIconIds[id])) }

    val spells: List<CatalogEntry> = ItemDictionaries.spells
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name) }

    val lightWorldItems: List<CatalogEntry> = ItemDictionaries.lightWorldItems
        .toSortedMap()
        .map { (id, name) -> CatalogEntry(id, name) }

    // Mirrors LIGHTWORLDITEMS_META.weapon / armor from Tenna.
    private val lightWorldWeaponIds = setOf(0, 2, 6, 7, 12, 13, 15, 16, 17, 18, 22, 23)
    private val lightWorldArmorIds = setOf(0, 14)

    val lightWorldWeapons: List<CatalogEntry> = lightWorldItems.filter { it.id in lightWorldWeaponIds }
    val lightWorldArmors: List<CatalogEntry> = lightWorldItems.filter { it.id in lightWorldArmorIds }

    val phoneContacts: List<CatalogEntry> = listOf(
        CatalogEntry(0, "Empty"),
        CatalogEntry(201, "Call Home"),
        CatalogEntry(202, "Sans's Number")
    )

    val rooms: List<CatalogEntry> = RoomCatalog.entries

    fun character(id: Int): CharacterMeta? = characters.firstOrNull { it.id == id }

    fun equipmentIcon(id: Int?): String? = id?.takeIf { it in 0..38 }
        ?.let { "deltarune/equipment/equipment-icon-$it.png" }
}
