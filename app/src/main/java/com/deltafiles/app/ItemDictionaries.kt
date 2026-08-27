package com.deltafiles.app

object ItemDictionaries {
    val consumables = mapOf(
        0 to "Empty", 1 to "Dark Candy", 2 to "ReviveMint", 3 to "Glowshard",
        4 to "Manual", 5 to "BrokenCake", 6 to "Top Cake", 7 to "SpinCake",
        8 to "Darkburger", 9 to "LancerCookie", 10 to "GigaSalad", 11 to "ClubsSandwich",
        12 to "HeartsDonut", 13 to "ChocoDiamond", 14 to "FavSandwich", 15 to "RouxlsRoux",
        16 to "CD Bagel", 17 to "Mannequin", 18 to "Kris Tea", 19 to "Noelle Tea",
        20 to "Ralsei Tea", 21 to "Susie Tea", 22 to "DD-Burger", 23 to "LightCandy",
        24 to "ButlerJuice", 25 to "SpaghettiCode", 26 to "JavaCookie", 27 to "TensionBit",
        28 to "TensionGem", 29 to "TensionMax", 30 to "ReviveDust", 31 to "ReviveBrite",
        32 to "S.POISON", 33 to "DogDollar", 34 to "TVDinner", 35 to "Pipis",
        36 to "FlatSoda", 37 to "TVSlop", 38 to "ExecBuffet", 39 to "DeluxeDinner",
        40 to "Punch Bowl", 41 to "Flavigne", 42 to "Green Tea", 43 to "Orange Juice",
        60 to "AncientSweet", 61 to "Rhapsotea", 62 to "Scarlixir", 63 to "BitterTear",
        64 to "Schadenbrot", 65 to "Tree Cake", 66 to "S.Potion", 67 to "Raw Moon",
        68 to "Phanta", 69 to "Flowery Soda", 70 to "Shika Cola"
    )

    fun getConsumableName(id: Int): String {
        return consumables[id] ?: "Unknown Item ($id)"
    }

    val weapons = mapOf(
        0 to "Empty", 1 to "Wood Blade", 2 to "Mane Ax", 3 to "Red Scarf",
        4 to "Everybody Weapon", 5 to "SpookySword", 6 to "Brave Ax", 7 to "Devilsknife",
        8 to "Trefoil", 9 to "Ragger", 10 to "Dainty Scarf", 11 to "Twisted Swd",
        12 to "Snow Ring", 13 to "Thorn Ring", 14 to "Bounce Blade", 15 to "Cheer Scarf",
        16 to "Mecha Saber", 17 to "Auto Axe", 18 to "Fiber Scarf", 19 to "Ragger2",
        20 to "Broken Swd", 21 to "Puppet Scarf", 22 to "Freeze Ring", 23 to "Saber10",
        24 to "Toxic Axe", 25 to "Flex Scarf", 26 to "Black Shard", 30 to "Wood Blade 2",
        31 to "Thatchet", 32 to "Blue Shoes", 33 to "Aqua Knife", 34 to "Flowery Scarf",
        35 to "Broken Scarf", 36 to "Gilded Rose", 37 to "Mistle Wp", 50 to "Jingle Blade",
        51 to "Scarf Mark", 52 to "Justice Axe", 53 to "Winglade", 54 to "Absorb Ax"
    )

    val armors = mapOf(
        0 to "Empty", 1 to "Amber Card", 2 to "Dice Brace", 3 to "Pink Ribbon",
        4 to "White Ribbon", 5 to "Iron Shackle", 6 to "Mouse Token", 7 to "Jevilstail",
        8 to "Silver Card", 9 to "Twin Ribbon", 10 to "Glow Wrist", 11 to "Chain Mail",
        12 to "B.Shot Bowtie", 13 to "Spike Band", 14 to "Silver Watch", 15 to "Tension Bow",
        16 to "Mannequin", 17 to "Dark Gold Band", 18 to "Sky Mantle", 19 to "Spike Shackle",
        20 to "Frayed Bowtie", 21 to "Dealmaker", 22 to "Royal Pin", 23 to "Shadow Mantle",
        24 to "Lode Stone", 25 to "Ginger Guard", 26 to "Blue Ribbon", 27 to "Tenna Tie",
        30 to "Monarch Rbn", 31 to "True Tie", 32 to "Dog Widow", 33 to "Red Ribbon",
        34 to "Netskie Hat", 35 to "Seth Specs", 36 to "Yellow Hat", 37 to "O Glove",
        38 to "Green Apron", 50 to "Waferguard", 51 to "Mystic Band", 52 to "Power Band",
        53 to "Princess Rbn", 54 to "Gold Widow"
    )

    val keyItems = mapOf(
        0 to "Empty", 1 to "Cell Phone", 2 to "Egg", 3 to "Broken Cake", 4 to "Broken Key A",
        5 to "Door Key", 6 to "Broken Key B", 7 to "Broken Key C", 8 to "Lancer",
        9 to "Rouxls Kaard", 10 to "Empty Disk", 11 to "Loaded Disk", 12 to "KeyGen",
        13 to "Shadow Crystal", 14 to "Starwalker", 15 to "Pure Crystal", 16 to "Odd Controller",
        17 to "Backstage Pass", 18 to "Trip Ticket", 19 to "Lancer Con", 20 to "Scissors",
        21 to "Yellow Shred", 22 to "Boot Oil", 23 to "Red Splatter", 24 to "Bromide R",
        25 to "Petal Feather", 26 to "Perp Book", 27 to "Blue String", 28 to "Train Plan",
        29 to "Yellow Key", 30 to "Sheet Music", 31 to "Claimb Claws", 32 to "Mystery Key",
        33 to "Bromide F"
    )

    fun getWeaponName(id: Int) = weapons[id] ?: "Unknown Weapon ($id)"
    fun getArmorName(id: Int) = armors[id] ?: "Unknown Armor ($id)"
    fun getKeyItemName(id: Int) = keyItems[id] ?: "Unknown Key Item ($id)"

    val spells = mapOf(
        0 to "Empty", 1 to "Rude Sword", 2 to "Heal Prayer", 3 to "Pacify",
        4 to "Rude Buster", 5 to "RedBuster", 6 to "DualHeal", 7 to "ACT",
        8 to "SleepMist", 9 to "IceShock", 10 to "SnowGrave", 11 to "Susie Heal",
        12 to "Revive Song", 13 to "Scythemare"
    )

    fun getSpellName(id: Int) = spells[id] ?: "Unknown Spell ($id)"

    val lightWorldItems = mapOf(
        0 to "Empty",
        1 to "Hot Chocolate",
        2 to "Pencil",
        3 to "Bandage",
        4 to "Bouquet",
        5 to "Ball of Junk",
        6 to "Halloween Pencil",
        7 to "Lucky Pencil",
        8 to "Egg",
        9 to "Cards",
        10 to "Box of Heart Candy",
        11 to "Glass",
        12 to "Eraser",
        13 to "Mech. Pencil",
        14 to "Wristwatch",
        15 to "Holiday Pencil",
        16 to "CactusNeedle",
        17 to "BlackShard",
        18 to "QuillPen",
        19 to "Honey Toast",
        20 to "Bread",
        21 to "Seeds",
        22 to "Pencil2",
        23 to "Petal"
    )

    fun getLightWorldItemName(id: Int) = lightWorldItems[id] ?: "Unknown LW Item ($id)"

    val phoneContacts = mapOf(
        0 to "Empty", 201 to "Call Home", 202 to "Sans's Number"
    )

    fun getPhoneContactName(id: Int) = phoneContacts[id] ?: "Unknown Contact ($id)"

    val characterNames = mapOf(
        0 to "Empty", 1 to "Kris", 2 to "Susie", 3 to "Ralsei", 4 to "Noelle"
    )

    fun getCharacterName(id: Int) = characterNames[id] ?: "Unknown ($id)"
}
