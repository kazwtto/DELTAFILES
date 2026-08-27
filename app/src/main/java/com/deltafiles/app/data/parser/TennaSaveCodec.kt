package com.deltafiles.app.data.parser

import com.deltafiles.app.data.model.*

class SaveParseException(message: String) : IllegalArgumentException(message)

object TennaSaveCodec {
    private const val V1_MIN_LINES = 10_311
    private const val V1_MAX_LINES = 10_328
    private const val V2_MIN_LINES = 3_046
    private const val V2_MAX_LINES = 3_065

    private class Cursor(private val lines: List<String>) {
        var index: Int = 0
            private set

        fun nextRaw(): String {
            if (index >= lines.size) throw SaveParseException("Unexpected end of save at line ${index + 1}")
            return lines[index++].trim()
        }

        fun nextInt(default: Int = 0): Int = nextRaw().toIntOrNull() ?: default
        fun skip(count: Int) { repeat(count) { nextRaw() } }
    }

    fun detectFormat(lineCount: Int): SaveFormat = when (lineCount) {
        in V1_MIN_LINES..V1_MAX_LINES -> SaveFormat.V1
        in V2_MIN_LINES..V2_MAX_LINES -> SaveFormat.V2
        else -> throw SaveParseException(
            "Unrecognized save format ($lineCount lines). Expected $V1_MIN_LINES-$V1_MAX_LINES for format 1 or $V2_MIN_LINES-$V2_MAX_LINES for format 2."
        )
    }

    fun chapterFromFileName(fileName: String, format: SaveFormat): Int {
        val match = Regex("filech(\\d+)_", RegexOption.IGNORE_CASE).find(fileName)
        val chapter = match?.groupValues?.getOrNull(1)?.toIntOrNull()
        return chapter?.coerceIn(1, 5) ?: if (format == SaveFormat.V1) 1 else 2
    }

    fun parse(lines: List<String>, fileName: String): ParsedSaveDocument {
        val format = detectFormat(lines.size)
        val chapter = chapterFromFileName(fileName, format)
        val slot = Regex("filech\\d+_(\\d+)", RegexOption.IGNORE_CASE)
            .find(fileName)?.groupValues?.getOrNull(1)?.toIntOrNull()

        val cursor = Cursor(lines)
        val playerName = cursor.nextRaw()
        val vesselName = cursor.nextRaw()
        cursor.skip(5)
        val party = List(3) { cursor.nextInt() }
        val money = cursor.nextRaw()
        val xp = cursor.nextRaw()
        val lv = cursor.nextRaw()
        val inv = cursor.nextRaw()
        val invc = cursor.nextRaw()
        val inDarkWorld = cursor.nextInt() != 0

        val characterCount = if (format == SaveFormat.V1) 4 else 5
        val statSlots = if (format == SaveFormat.V1) 8 else 10
        val characters = buildList {
            repeat(characterCount) {
                val health = cursor.nextRaw()
                val maxHealth = cursor.nextRaw()
                val attack = cursor.nextRaw()
                val defence = cursor.nextRaw()
                val magic = cursor.nextRaw()
                val guts = cursor.nextRaw()
                val weapon = cursor.nextInt()
                val primaryArmor = cursor.nextInt()
                val secondaryArmor = cursor.nextInt()
                val weaponStyle = cursor.nextRaw().let { if (it.equals("nan", true)) "Normal" else it }
                val equipmentStats = buildList {
                    repeat(4) {
                        val values = List(statSlots) { cursor.nextRaw() }
                        add(
                            EquipmentStats(
                                attack = values[0], defence = values[1], magic = values[2],
                                bolts = values[3], grazeAmount = values[4], grazeSize = values[5],
                                boltSpeed = values[6], special = values[7],
                                element = values.getOrElse(8) { "0" },
                                elementAmount = values.getOrElse(9) { "0" }
                            )
                        )
                    }
                }
                val spells = List(12) { cursor.nextInt() }
                add(
                    CharacterState(
                        health, maxHealth, attack, defence, magic, guts,
                        weapon, primaryArmor, secondaryArmor, weaponStyle,
                        equipmentStats, spells
                    )
                )
            }
        }

        val battleBoltSpeed = cursor.nextRaw()
        val battleGrazeAmount = cursor.nextRaw()
        val battleGrazeSize = cursor.nextRaw()

        val consumables = mutableListOf<Int>()
        val keyItems = mutableListOf<Int>()
        val weapons = mutableListOf<Int>()
        val armors = mutableListOf<Int>()
        val storage = mutableListOf<Int>()

        if (format == SaveFormat.V1) {
            repeat(13) {
                consumables += cursor.nextInt()
                keyItems += cursor.nextInt()
                weapons += cursor.nextInt()
                armors += cursor.nextInt()
            }
        } else {
            repeat(13) {
                consumables += cursor.nextInt()
                keyItems += cursor.nextInt()
            }
            repeat(48) {
                weapons += cursor.nextInt()
                armors += cursor.nextInt()
            }
            repeat(72) { storage += cursor.nextInt() }
        }

        val tension = cursor.nextRaw()
        val maxTension = cursor.nextRaw()
        val lightWorld = LightWorldState(
            weapon = cursor.nextRaw(),
            armor = cursor.nextRaw(),
            experience = cursor.nextRaw(),
            level = cursor.nextRaw(),
            money = cursor.nextRaw(),
            health = cursor.nextRaw(),
            maxHealth = cursor.nextRaw(),
            attack = cursor.nextRaw(),
            defence = cursor.nextRaw(),
            weaponStrength = cursor.nextRaw(),
            armorDefence = cursor.nextRaw(),
            items = emptyList(),
            phone = emptyList()
        )
        val lwItems = mutableListOf<Int>()
        val lwPhone = mutableListOf<Int>()
        repeat(8) {
            lwItems += cursor.nextInt()
            lwPhone += cursor.nextInt()
        }
        val hydratedLightWorld = lightWorld.copy(items = lwItems, phone = lwPhone)

        val flagsStart = cursor.index
        val remaining = lines.size - cursor.index
        if (remaining < 3) throw SaveParseException("Save is missing plot/room/time footer")
        val flagCount = remaining - 3
        val flags = List(flagCount) { cursor.nextRaw() }
        val plot = cursor.nextRaw()
        val room = cursor.nextInt()
        val time = cursor.nextRaw()

        val save = GameSave(
            meta = SaveMeta(
                fileName = fileName,
                chapter = chapter,
                format = format,
                slot = slot,
                isAutosave = slot == 9,
                isCompletionSave = slot != null && slot >= 3 && slot != 9
            ),
            playerName = playerName,
            vesselName = vesselName,
            party = party,
            money = money,
            xp = xp,
            lv = lv,
            inv = inv,
            invc = invc,
            inDarkWorld = inDarkWorld,
            characters = characters,
            battle = BattleState(
                boltSpeed = battleBoltSpeed,
                grazeAmount = battleGrazeAmount,
                grazeSize = battleGrazeSize,
                tension = tension,
                maxTension = maxTension
            ),
            inventory = InventoryState(consumables, keyItems, weapons, armors, storage),
            lightWorld = hydratedLightWorld,
            flags = flags,
            plot = plot,
            room = room,
            time = time
        )
        return ParsedSaveDocument(lines.toList(), save, flagsStart)
    }

    fun patch(document: ParsedSaveDocument, save: GameSave): List<String> {
        val lines = document.originalLines.toMutableList()
        var index = 0

        fun write(value: Any?) {
            if (index >= lines.size) throw SaveParseException("Cannot write line ${index + 1}")
            lines[index] = preserveWhitespace(lines[index], value?.toString() ?: "")
            index += 1
        }
        fun skip(count: Int) { index += count }

        write(save.playerName)
        write(save.vesselName)
        skip(5)
        repeat(3) { write(save.party.getOrElse(it) { 0 }) }
        write(save.money); write(save.xp); write(save.lv); write(save.inv); write(save.invc)
        write(if (save.inDarkWorld) 1 else 0)

        val charCount = if (save.meta.format == SaveFormat.V1) 4 else 5
        repeat(charCount) { c ->
            val ch = save.characters.getOrNull(c) ?: return@repeat
            write(ch.health); write(ch.maxHealth); write(ch.attack); write(ch.defence); write(ch.magic); write(ch.guts)
            write(ch.weapon); write(ch.primaryArmor); write(ch.secondaryArmor); write(ch.weaponStyle)
            repeat(4) { s ->
                val stat = ch.equipmentStats.getOrElse(s) { EquipmentStats() }
                write(stat.attack); write(stat.defence); write(stat.magic); write(stat.bolts)
                write(stat.grazeAmount); write(stat.grazeSize); write(stat.boltSpeed); write(stat.special)
                if (save.meta.format == SaveFormat.V2) { write(stat.element); write(stat.elementAmount) }
            }
            repeat(12) { write(ch.spells.getOrElse(it) { 0 }) }
        }

        write(save.battle.boltSpeed); write(save.battle.grazeAmount); write(save.battle.grazeSize)
        if (save.meta.format == SaveFormat.V1) {
            repeat(13) { slot ->
                write(save.inventory.consumables.getOrElse(slot) { 0 })
                write(save.inventory.keyItems.getOrElse(slot) { 0 })
                write(save.inventory.weapons.getOrElse(slot) { 0 })
                write(save.inventory.armors.getOrElse(slot) { 0 })
            }
        } else {
            repeat(13) { slot ->
                write(save.inventory.consumables.getOrElse(slot) { 0 })
                write(save.inventory.keyItems.getOrElse(slot) { 0 })
            }
            repeat(48) { slot ->
                write(save.inventory.weapons.getOrElse(slot) { 0 })
                write(save.inventory.armors.getOrElse(slot) { 0 })
            }
            repeat(72) { write(save.inventory.storage.getOrElse(it) { 0 }) }
        }
        write(save.battle.tension); write(save.battle.maxTension)

        val lw = save.lightWorld
        write(lw.weapon); write(lw.armor); write(lw.experience); write(lw.level); write(lw.money)
        write(lw.health); write(lw.maxHealth); write(lw.attack); write(lw.defence)
        write(lw.weaponStrength); write(lw.armorDefence)
        repeat(8) { slot ->
            write(lw.items.getOrElse(slot) { 0 })
            write(lw.phone.getOrElse(slot) { 0 })
        }

        repeat(save.flags.size) { write(save.flags[it]) }
        write(save.plot); write(save.room); write(save.time)
        return lines
    }

    private fun preserveWhitespace(existing: String, value: String): String {
        val leading = existing.takeWhile { it == ' ' || it == '\t' }
        val trailing = existing.takeLastWhile { it == ' ' || it == '\t' }
        return leading + value + trailing
    }
}
