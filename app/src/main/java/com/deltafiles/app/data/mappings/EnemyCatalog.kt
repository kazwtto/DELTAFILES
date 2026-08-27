package com.deltafiles.app.data.mappings

data class EnemyEntry(
    val id: Int,
    val name: String,
    val chapter: Int,
    val recruitable: Boolean,
    val recruitFlag: Int?,
    val recruitCount: Int = 1,
    val assetPath: String? = null
)

object EnemyCatalog {
    val entries: List<EnemyEntry> = listOf(
        EnemyEntry(1, "Debug Enemy", 1, false, 601),
        EnemyEntry(2, "Lancer 1", 1, false, 602),
        EnemyEntry(3, "Dummy", 1, false, 603),
        EnemyEntry(4, "Ralsei (tutorial)", 1, false, 604),
        EnemyEntry(5, "Rudinn", 1, true, 605, assetPath = "deltarune/recruits/rudinn.gif"),
        EnemyEntry(6, "Hathy", 1, true, 606, assetPath = "deltarune/recruits/hathy.gif"),
        EnemyEntry(7, "Clover 1", 1, false, 607),
        EnemyEntry(9, "C. Round", 1, false, 609),
        EnemyEntry(10, "K. Round 1", 1, false, 610),
        EnemyEntry(11, "Ponman", 1, true, 611, assetPath = "deltarune/recruits/ponman.gif"),
        EnemyEntry(12, "Lancer 2", 1, false, 612),
        EnemyEntry(13, "Rabbick", 1, true, 613, assetPath = "deltarune/recruits/rabbick.png"),
        EnemyEntry(14, "Bloxer", 1, true, 614, assetPath = "deltarune/recruits/bloxer.gif"),
        EnemyEntry(15, "Jigsawry", 1, true, 615, assetPath = "deltarune/recruits/jigsawry.gif"),
        EnemyEntry(16, "Clover 2", 1, false, 616),
        EnemyEntry(17, "DoomTank", 1, false, 617),
        EnemyEntry(18, "Lancer 3", 1, false, 618),
        EnemyEntry(19, "Susie & Lancer", 1, false, 619),
        EnemyEntry(20, "JEVIL", 1, false, 620),
        EnemyEntry(21, "K. Round 2", 1, false, 621),
        EnemyEntry(22, "Rudinn Ranger", 1, true, 622, assetPath = "deltarune/recruits/rudinn_ranger.gif"),
        EnemyEntry(23, "Head Hathy", 1, true, 623, assetPath = "deltarune/recruits/head_hathy.gif"),
        EnemyEntry(25, "King", 1, false, 625),

        EnemyEntry(30, "Ambyu-Lance", 2, true, 630, 4, "deltarune/recruits/ambyu_lance.gif"),
        EnemyEntry(31, "Poppup", 2, true, 631, 3, "deltarune/recruits/poppup.gif"),
        EnemyEntry(32, "Tasque", 2, true, 632, 5, "deltarune/recruits/tasque.gif"),
        EnemyEntry(33, "Werewire", 2, true, 633, 6, "deltarune/recruits/werewire.gif"),
        EnemyEntry(34, "Maus", 2, true, 634, 3, "deltarune/recruits/maus.gif"),
        EnemyEntry(35, "Virovirokun", 2, true, 635, 4, "deltarune/recruits/virovirokun.gif"),
        EnemyEntry(36, "Swatchling", 2, true, 636, 5, "deltarune/recruits/swatchling.gif"),
        EnemyEntry(37, "Cap'n", 2, false, 637),
        EnemyEntry(38, "K_K", 2, false, 638),
        EnemyEntry(39, "Sweet", 2, false, 639),
        EnemyEntry(40, "Werewerewire", 2, true, 640, assetPath = "deltarune/recruits/werewerewire.gif"),
        EnemyEntry(41, "GrazeTest", 2, false, 641),
        EnemyEntry(42, "Tasque Manager", 2, true, 642, assetPath = "deltarune/recruits/tasque_manager.png"),
        EnemyEntry(43, "Berdly 1", 2, false, 643),
        EnemyEntry(44, "Mauswheel", 2, true, 644, assetPath = "deltarune/recruits/mauswheel.gif"),
        EnemyEntry(45, "Rouxls 1", 2, false, 645),
        EnemyEntry(46, "Berdly 2", 2, false, 646),
        EnemyEntry(47, "Clover (dojo)", 2, false, 647),
        EnemyEntry(48, "Queen", 2, false, 648),
        EnemyEntry(49, "Spamton", 2, false, 649),
        EnemyEntry(50, "Spamton NEO", 2, false, 650),
        EnemyEntry(51, "GIGA Queen", 2, false, 651),
        EnemyEntry(52, "Jigsaw Joe (dojo)", 2, false, 652),
        EnemyEntry(53, "Pipis", 2, false, 653),

        EnemyEntry(54, "Shadowguy", 3, true, 654, 25, "deltarune/recruits/shadowguy.gif"),
        EnemyEntry(55, "Shuttah", 3, true, 655, 2, "deltarune/recruits/shuttah.gif"),
        EnemyEntry(56, "Zapper", 3, true, 656, 2, "deltarune/recruits/zapper.png"),
        EnemyEntry(57, "Ribbick", 3, true, 657, 3, "deltarune/recruits/ribbick.gif"),
        EnemyEntry(58, "Watercooler", 3, true, 658, assetPath = "deltarune/recruits/watercooler.png"),
        EnemyEntry(59, "Pippins", 3, true, 659, 5, "deltarune/recruits/pippins.gif"),
        EnemyEntry(60, "Elnina", 3, true, 660, assetPath = "deltarune/recruits/elnina.gif"),
        EnemyEntry(61, "Lanino", 3, true, 661, assetPath = "deltarune/recruits/lanino.gif"),

        EnemyEntry(62, "Guei", 4, true, 662, 3, "deltarune/recruits/guei.gif"),
        EnemyEntry(63, "Balthizard", 4, true, 663, 5, "deltarune/recruits/balthizard.gif"),
        EnemyEntry(64, "Bibliox", 4, true, 664, 3, "deltarune/recruits/bibliox.png"),
        EnemyEntry(65, "Mizzle", 4, true, 665, 2, "deltarune/recruits/mizzle.gif"),
        EnemyEntry(66, "Wicabel", 4, true, 666, 2, "deltarune/recruits/wicabel.gif"),
        EnemyEntry(67, "Winglade", 4, true, 667, 2, "deltarune/recruits/winglade.gif"),
        EnemyEntry(68, "Organikk", 4, true, 668, 3, "deltarune/recruits/organikk.gif"),
        EnemyEntry(69, "Miss Mizzle", 4, true, 669, assetPath = "deltarune/recruits/miss_mizzle.gif"),

        EnemyEntry(70, "Floradinn", 5, true, 670, 2, "deltarune/recruits/floradinn.gif"),
        EnemyEntry(71, "Leafling", 5, true, 671, 2, "deltarune/recruits/leafling.gif"),
        EnemyEntry(72, "Shi", 5, true, 672, 4, "deltarune/recruits/shi.png"),
        EnemyEntry(73, "Shinobeetle", 5, true, 673, 3, "deltarune/recruits/shinobeetle.gif"),
        EnemyEntry(74, "KawKaw", 5, true, 674, 2, "deltarune/recruits/kawkaw.gif"),
        EnemyEntry(75, "Sheary", 5, true, 675, 2, "deltarune/recruits/sheary.gif"),
        EnemyEntry(76, "Netskie", 5, true, 676, 2, "deltarune/recruits/netskie.gif"),
        EnemyEntry(77, "Terakota", 5, true, 677, 2, "deltarune/recruits/terakota.gif")
    )

    fun forChapter(chapter: Int, includeNonRecruitable: Boolean): List<EnemyEntry> = entries.filter {
        it.chapter <= chapter && it.recruitFlag != null && (includeNonRecruitable || it.recruitable)
    }

    fun cafeChoices(chapter: Int): List<CatalogEntry> = listOf(CatalogEntry(0, "Empty")) +
        entries.filter { it.chapter <= chapter }.map { CatalogEntry(it.id, it.name, it.assetPath) }
}
