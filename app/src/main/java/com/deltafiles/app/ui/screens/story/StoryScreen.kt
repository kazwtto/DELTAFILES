package com.deltafiles.app.ui.screens.story

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.mappings.CatalogEntry
import com.deltafiles.app.data.mappings.FlagCatalog
import com.deltafiles.app.data.mappings.FlagDescriptor
import com.deltafiles.app.data.mappings.FlagValueType
import com.deltafiles.app.data.mappings.GameCatalog
import com.deltafiles.app.data.mappings.StoryCatalog
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.*
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx

private data class StoryCluster(val title: String, val flags: List<Int>)
private data class StoryBlock(val key: String, val content: @Composable () -> Unit)

@Composable
fun StoryScreen(save: GameSave, onChange: (GameSave) -> Unit) {
    var query by remember { mutableStateOf("") }
    val normalized = query.trim().lowercase()
    val chapter = save.meta.chapter
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 900
    val clusters = remember(chapter) {
        StoryCatalog.clusters(chapter)
            .map { StoryCluster(it.title, it.flagIds()) }
            .filter { it.flags.isNotEmpty() }
    }
    val explicitIds = remember(chapter, clusters) {
        clusters.flatMap { it.flags }.toSet() + (220..226) + (900..909) + (1421..1425)
    }
    val chapterDescriptors = remember(chapter) { chapterStoryDescriptors(chapter) }
    val other = remember(chapterDescriptors, explicitIds, normalized) {
        chapterDescriptors
            .filter { it.id !in explicitIds }
            .filter { normalized.isBlank() || matches(normalized, it.name) }
    }

    val blocks = buildList {
        if (matches(normalized, "Progress LV Money Plot Room Play time")) {
            add(StoryBlock("story-progress") {
                PixelCard(Modifier.fillMaxWidth()) {
                    EditorSectionTitle("Progress")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NumberField("LV", save.lv, { onChange(save.copy(lv = it)) }, Modifier.weight(1f), allowDecimal = false)
                        NumberField("Money", save.money, { onChange(save.copy(money = it)) }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NumberField("Plot", save.plot, { onChange(save.copy(plot = it)) }, Modifier.weight(1f))
                        CatalogDropdown("Room", save.room, GameCatalog.rooms, { onChange(save.copy(room = it)) }, Modifier.weight(1f), allowUnknown = true)
                    }
                    Spacer(Modifier.height(6.dp))
                    NumberField("Play time (frames)", save.time, { onChange(save.copy(time = it)) })
                }
            })
        }

        if (chapter == 1 && save.flags.size > 909 && matches(normalized, "Vessel Head Body Legs Food Blood Color Gift Feeling Honest Pain Seizure")) {
            add(StoryBlock("story-vessel") { VesselSection(save, onChange) })
        }

        if (chapter == 1 && save.flags.size > 225 && matches(normalized, "Thrash Machine Head Body Shoe Color")) {
            add(StoryBlock("story-thrash") { ThrashSection(save, onChange) })
        }

        if (chapter == 5 && save.flags.size > 1425 && matches(normalized, "Thrash Fit Hair Shirt Pants Hat Shoes")) {
            add(StoryBlock("story-thrash-fit") { ThrashFitSection(save, onChange) })
        }

        clusters.forEachIndexed { clusterIndex, cluster ->
            val isHopschef = chapter == 5 && cluster.title == "Hopschef"
            val isIdealDiner = chapter == 5 && cluster.title == "Ideal Diner"
            val specialMatches = when {
                isHopschef -> matches(normalized, "Hopschef progress highest reward Default state Destroyed BREAD Completed challenge Flowery Dollars")
                isIdealDiner -> matches(normalized, "Ideal Diner Talked to Yellow Took money cash register")
                else -> false
            }
            val descriptors = cluster.flags.mapNotNull { FlagCatalog.mapped[it] }
                .filterNot { (isHopschef && it.id == 1399) || (isIdealDiner && it.id == 1414) }
                .filter { descriptor -> normalized.isBlank() || matches(normalized, "${cluster.title} ${descriptor.name}") }
            val visible = descriptors.isNotEmpty() || specialMatches || ((isHopschef || isIdealDiner) && normalized.isBlank())
            if (visible) {
                add(StoryBlock("story-cluster-$clusterIndex-${cluster.title}") {
                    PixelCard(Modifier.fillMaxWidth()) {
                        EditorSectionTitle(cluster.title)
                        if (isHopschef && (normalized.isBlank() || specialMatches)) {
                            HopschefControls(save, onChange)
                            if (descriptors.isNotEmpty()) Spacer(Modifier.height(6.dp))
                        }
                        if (isIdealDiner && (normalized.isBlank() || specialMatches)) {
                            IdealDinerControls(save, onChange)
                            if (descriptors.isNotEmpty()) Spacer(Modifier.height(6.dp))
                        }
                        if (descriptors.isNotEmpty()) StoryFlagGrid(save, descriptors, onChange)
                    }
                })
            }
        }

        if (other.isNotEmpty()) {
            add(StoryBlock("story-other") {
                PixelCard(Modifier.fillMaxWidth()) {
                    EditorSectionTitle(
                        "Other story fields",
                        "Mapped fields for this chapter that are not part of a named section above."
                    )
                    StoryFlagGrid(save, other, onChange)
                }
            })
        }
    }

    if (wideLandscape) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "story-search", span = { GridItemSpan(maxLineSpan) }) {
                StorySearchField(query, { query = it })
            }
            blocks.forEach { block ->
                item(key = block.key) { block.content() }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "story-search") { StorySearchField(query, { query = it }) }
            blocks.forEach { block -> item(key = block.key) { block.content() } }
        }
    }
}

@Composable
private fun StorySearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        singleLine = true,
        label = { Text(tr("story.search", "Search story fields")) },
        leadingIcon = {
            TennaIcon(
                R.drawable.tenna_search,
                null,
                Modifier.size(18.dp),
                MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = MaterialTheme.shapes.extraSmall
    )
}

@Composable
private fun VesselSection(save: GameSave, onChange: (GameSave) -> Unit) {
    fun value(id: Int) = save.flags.getOrNull(id)?.toDoubleOrNull()?.toInt() ?: 0
    fun set(id: Int, next: Int) = changeFlag(save, id, next.toString(), onChange)

    val food = listOf("Sweet", "Soft", "Sour", "Salty", "Pain", "Cold").mapIndexed { i, n -> CatalogEntry(i, n) }
    val blood = listOf("A", "AB", "B", "C", "D").mapIndexed { i, n -> CatalogEntry(i, n) }
    val colors = listOf("Red", "Blue", "Green", "Cyan").mapIndexed { i, n -> CatalogEntry(i, n) }
    val gifts = listOf("Kindness", "Mind", "Ambition", "Bravery", "Voice").mapIndexed { i, n -> CatalogEntry(i, n) }
    val feelings = listOf("Love", "Hope", "Disgust", "Fear").mapIndexed { i, n -> CatalogEntry(i, n) }

    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Vessel")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            VesselPreview(value(900), value(901), value(902), Modifier.width(92.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                StringField("Name", save.vesselName, { onChange(save.copy(vesselName = it)) })
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CatalogDropdown(
                        "Head",
                        value(900),
                        (0..7).map { CatalogEntry(it, "Head $it", "deltarune/vessel/vessel-head-$it.png") },
                        { set(900, it) },
                        Modifier.weight(1f)
                    )
                    CatalogDropdown(
                        "Body",
                        value(901),
                        (0..5).map { CatalogEntry(it, "Body $it", "deltarune/vessel/vessel-body-$it.png") },
                        { set(901, it) },
                        Modifier.weight(1f)
                    )
                    CatalogDropdown(
                        "Legs",
                        value(902),
                        (0..4).map {
                            CatalogEntry(
                                it,
                                "Legs $it",
                                "deltarune/vessel/vessel-legs-${if (it == 4) 0 else 1}.png"
                            )
                        },
                        { set(902, it) },
                        Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            CatalogDropdown("Favorite food", value(903), food, { set(903, it) }, Modifier.weight(1f))
            CatalogDropdown("Blood type", value(904), blood, { set(904, it) }, Modifier.weight(1f))
            CatalogDropdown("Favorite color", value(905), colors, { set(905, it) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            CatalogDropdown("Gift", value(909), gifts, { set(909, it) }, Modifier.weight(1f))
            CatalogDropdown("Feeling", value(906), feelings, { set(906, it) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                ToggleRow("Answered honestly", value(907) != 0, { set(907, if (it) 1 else 0) })
            }
            Box(Modifier.weight(1f)) {
                ToggleRow("Accepts pain and seizure", value(908) != 0, { set(908, if (it) 1 else 0) })
            }
        }
    }
}

@Composable
private fun ThrashSection(save: GameSave, onChange: (GameSave) -> Unit) {
    fun value(id: Int) = save.flags.getOrNull(id)?.toDoubleOrNull()?.toInt() ?: 0
    fun set(id: Int, next: Int) = changeFlag(save, id, next.toString(), onChange)
    val headOptions = FlagCatalog.story.first { it.id == 220 }.options.entries.map { CatalogEntry(it.key, it.value) }
    val bodyOptions = FlagCatalog.story.first { it.id == 221 }.options.entries.map { CatalogEntry(it.key, it.value) }
    val shoeOptions = FlagCatalog.story.first { it.id == 222 }.options.entries.map { CatalogEntry(it.key, it.value) }

    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Thrash Machine")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(170.dp), contentAlignment = Alignment.Center) {
                ThrashPreview(value(220), value(221), value(222), value(223), value(224), value(225), Modifier.width(165.dp).height(125.dp))
            }
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CatalogDropdown("Head", value(220), headOptions, { set(220, it) }, Modifier.weight(1f))
                    CatalogDropdown("Body", value(221), bodyOptions, { set(221, it) }, Modifier.weight(1f))
                    CatalogDropdown("Shoe", value(222), shoeOptions, { set(222, it) }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColorPaletteField("Head color", value(223), { set(223, it) }, Modifier.weight(1f))
                    ColorPaletteField("Body color", value(224), { set(224, it) }, Modifier.weight(1f))
                    ColorPaletteField("Shoe color", value(225), { set(225, it) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThrashFitSection(save: GameSave, onChange: (GameSave) -> Unit) {
    fun value(id: Int) = save.flags.getOrNull(id)?.toDoubleOrNull()?.toInt() ?: 0
    fun set(id: Int, next: Int) = changeFlag(save, id, next.toString(), onChange)

    PixelCard(Modifier.fillMaxWidth()) {
        EditorSectionTitle("Thrash Fit")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ThrashFitPreview(
                hair = value(1421),
                shirt = value(1422),
                pants = value(1423),
                hat = value(1424),
                shoes = value(1425),
                modifier = Modifier.width(105.dp).height(162.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CatalogDropdown("Hair", value(1421), (0..5).map { CatalogEntry(it, "Hair $it") }, { set(1421, it) }, Modifier.weight(1f))
                    CatalogDropdown("Shirt", value(1422), (0..7).map { CatalogEntry(it, "Shirt $it") }, { set(1422, it) }, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CatalogDropdown("Pants", value(1423), (0..6).map { CatalogEntry(it, "Pants $it") }, { set(1423, it) }, Modifier.weight(1f))
                    CatalogDropdown("Hat", value(1424), (0..4).map { CatalogEntry(it, "Hat $it") }, { set(1424, it) }, Modifier.weight(1f))
                }
                CatalogDropdown("Shoes", value(1425), (0..6).map { CatalogEntry(it, "Shoes $it") }, { set(1425, it) })
            }
        }
    }
}

@Composable
private fun ThrashFitPreview(
    hair: Int,
    shirt: Int,
    pants: Int,
    hat: Int,
    shoes: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier, contentAlignment = Alignment.BottomCenter) {
        val layer = Modifier.fillMaxSize().align(Alignment.BottomCenter)
        AssetImage("deltarune/thrash-fit/thrash-fit-shirt-${shirt.coerceIn(0, 7)}.png", "Thrash Fit shirt", layer)
        AssetImage("deltarune/thrash-fit/thrash-fit-feet-${shoes.coerceIn(0, 6)}.png", "Thrash Fit shoes", layer)
        AssetImage("deltarune/thrash-fit/thrash-fit-pants-${pants.coerceIn(0, 6)}.png", "Thrash Fit pants", layer)
        AssetImage("deltarune/thrash-fit/thrash-fit-hair-${hair.coerceIn(0, 5)}.png", "Thrash Fit hair", layer)
        val hatIndex = hat.coerceIn(0, 4)
        if (hatIndex != 0) {
            AssetImage(
                "deltarune/thrash-fit/thrash-fit-accessory-$hatIndex.png",
                "Thrash Fit hat",
                Modifier.fillMaxWidth().aspectRatio(330f / 560f).align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun HopschefControls(save: GameSave, onChange: (GameSave) -> Unit) {
    val parentId = 1399
    val packed = save.flags.getOrNull(parentId)?.toDoubleOrNull()?.toInt() ?: 0
    val progress = readPackedValue(packed, 0, 2)
    val reward = readPackedValue(packed, 1, 3)
    val progressOptions = listOf(
        CatalogEntry(0, "Default state"),
        CatalogEntry(1, "Destroyed BREAD"),
        CatalogEntry(2, "Completed challenge")
    )
    val rewardOptions = listOf(
        CatalogEntry(0, "Default state"),
        CatalogEntry(1, "10 F$ (15 seconds or less)"),
        CatalogEntry(2, "20 F$ (12 seconds or less)"),
        CatalogEntry(3, "40 F$ (8 seconds or less)"),
        CatalogEntry(4, "40 F$ in all big coins (5 seconds or less)")
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CatalogDropdown(
            "Hopschef progress",
            progress,
            progressOptions,
            { next -> changeFlag(save, parentId, writePackedValue(packed, 0, 2, next).toString(), onChange) },
            Modifier.weight(1f)
        )
        CatalogDropdown(
            "Hopschef highest reward",
            reward,
            rewardOptions,
            { next -> changeFlag(save, parentId, writePackedValue(packed, 1, 3, next).toString(), onChange) },
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun IdealDinerControls(save: GameSave, onChange: (GameSave) -> Unit) {
    val parentId = 1414
    val packed = save.flags.getOrNull(parentId)?.toDoubleOrNull()?.toInt() ?: 0
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f)) {
            ToggleRow(
                "Talked to Yellow",
                readPackedValue(packed, 0, 2) != 0,
                { checked -> changeFlag(save, parentId, writePackedValue(packed, 0, 2, if (checked) 1 else 0).toString(), onChange) }
            )
        }
        Box(Modifier.weight(1f)) {
            ToggleRow(
                "Took money from cash register",
                readPackedValue(packed, 1, 2) != 0,
                { checked -> changeFlag(save, parentId, writePackedValue(packed, 1, 2, if (checked) 1 else 0).toString(), onChange) }
            )
        }
    }
}

private fun readPackedValue(value: Int, index: Int, width: Int): Int {
    val mask = (1 shl width) - 1
    return (value ushr index) and mask
}

private fun writePackedValue(value: Int, index: Int, width: Int, next: Int): Int {
    val rawMask = (1 shl width) - 1
    val mask = rawMask shl index
    return (value and mask.inv()) or ((next and rawMask) shl index)
}

@Composable
private fun ColorPaletteField(label: String, selected: Int, onSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = remember { thrashColors() }
    Column(modifier) {
        Text(tx(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(3.dp))
        repeat(4) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(8) { col ->
                    val index = row * 8 + col
                    val color = colors[index]
                    val selectedColor = normalizeGameColor(selected) == index
                    Box(
                        Modifier.weight(1f).aspectRatio(1f)
                            .background(color, RectangleShape)
                            .border(
                                width = if (selectedColor) 2.dp else 1.dp,
                                color = if (selectedColor) Color.White else Color.Black.copy(alpha = 0.35f),
                                shape = RectangleShape
                            )
                            .clickable { onSelected(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryFlagGrid(save: GameSave, descriptors: List<FlagDescriptor>, onChange: (GameSave) -> Unit) {
    var index = 0
    while (index < descriptors.size) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(2) { column ->
                val descriptor = descriptors.getOrNull(index + column)
                if (descriptor == null) {
                    Spacer(Modifier.weight(1f))
                } else {
                    Box(Modifier.weight(1f)) {
                        StoryFlagControl(save, descriptor, onChange)
                    }
                }
            }
        }
        index += 2
        if (index < descriptors.size) Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun StoryFlagControl(save: GameSave, descriptor: FlagDescriptor, onChange: (GameSave) -> Unit) {
    val raw = save.flags.getOrElse(descriptor.id) { "0" }
    when {
        descriptor.type == FlagValueType.BOOLEAN -> {
            ToggleRow(descriptor.name, raw.toDoubleOrNull()?.let { it != 0.0 } == true, {
                changeFlag(save, descriptor.id, if (it) "1" else "0", onChange)
            })
        }
        descriptor.type == FlagValueType.MAP && descriptor.options.isNotEmpty() -> {
            CatalogDropdown(
                descriptor.name,
                raw.toDoubleOrNull()?.toInt() ?: 0,
                descriptor.options.map { CatalogEntry(it.key, it.value) },
                { changeFlag(save, descriptor.id, it.toString(), onChange) }
            )
        }
        else -> NumberField(descriptor.name, raw, { changeFlag(save, descriptor.id, it, onChange) })
    }
}

private fun changeFlag(save: GameSave, id: Int, value: String, onChange: (GameSave) -> Unit) {
    if (id !in save.flags.indices) return
    val flags = save.flags.toMutableList()
    flags[id] = value
    onChange(save.copy(flags = flags))
}

private fun chapterStoryDescriptors(chapter: Int): List<FlagDescriptor> {
    val ranges = when (chapter) {
        1 -> listOf(200..299)
        2 -> listOf(300..499)
        3 -> listOf(1000..1299)
        4 -> listOf(700..899, 1500..1799)
        5 -> listOf(1300..1499, 1800..1999)
        else -> emptyList()
    }
    return FlagCatalog.mapped.values.filter { descriptor -> ranges.any { descriptor.id in it } }
}

private fun matches(query: String, haystack: String): Boolean = query.isBlank() || haystack.lowercase().contains(query)

@Composable
private fun VesselPreview(head: Int, body: Int, legs: Int, modifier: Modifier = Modifier) {
    Box(modifier.height(145.dp), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.width(80.dp).height(145.dp)) {
            AssetImage("deltarune/vessel/vessel-head-${head.coerceIn(0, 7)}.png", "Vessel head", Modifier.width(80.dp).aspectRatio(672f / 704f).align(Alignment.BottomCenter).offset(y = (-65).dp))
            AssetImage("deltarune/vessel/vessel-body-${body.coerceIn(0, 5)}.png", "Vessel body", Modifier.width(80.dp).aspectRatio(672f / 480f).align(Alignment.BottomCenter).offset(y = (-25).dp))
            val legsAsset = if (legs.coerceIn(0, 4) == 4) 0 else 1
            AssetImage("deltarune/vessel/vessel-legs-$legsAsset.png", "Vessel legs", Modifier.width(80.dp).aspectRatio(672f / 288f).align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun ThrashPreview(head: Int, body: Int, feet: Int, headColor: Int, bodyColor: Int, shoeColor: Int, modifier: Modifier = Modifier) {
    Box(modifier) {
        val h = head.takeIf { it in 0..3 }
        val b = body.takeIf { it in 0..3 }
        val f = feet.takeIf { it in 0..3 }
        val hc = normalizeGameColor(headColor)
        val bc = normalizeGameColor(bodyColor)
        val sc = normalizeGameColor(shoeColor)

        when (f) {
            0 -> ThrashPart("thrash-machine-shoe-0", sc, 116.dp, 34f / 11f, 49.dp, (-14).dp)
            1 -> ThrashPart("thrash-machine-shoe-1", sc, 116.dp, 34f / 11f, 62.dp, (-3).dp)
            3 -> ThrashPart("thrash-machine-shoe-4", sc, 116.dp, 34f / 11f, 62.dp, (-11).dp)
            else -> Unit
        }
        if (b != null) ThrashPart("thrash-machine-body-$b", bc, 143.dp, 42f / 25f, if (b == 3) (-3).dp else 0.dp, if (b == 3) 11.dp else 14.dp)
        when (h) {
            0 -> ThrashPart("thrash-machine-head-0", hc, 86.dp, 25f / 13f, 0.dp, 51.dp)
            1 -> ThrashPart("thrash-machine-head-1", hc, 86.dp, 27f / 14f, 0.dp, 51.dp)
            2 -> ThrashPart("thrash-machine-head-2", hc, 86.dp, 26f / 13f, 8.dp, 51.dp)
            3 -> ThrashPart("thrash-machine-head-3", hc, 78.dp, 23f / 21f, 13.dp, 49.dp)
            else -> Unit
        }
        when (f) {
            0 -> ThrashPart("thrash-machine-shoe-0", sc, 116.dp, 34f / 11f, 89.dp, (-14).dp)
            1 -> ThrashPart("thrash-machine-shoe-1", sc, 116.dp, 34f / 11f, 100.dp, (-3).dp)
            2 -> ThrashPart("thrash-machine-shoe-2", sc, 116.dp, 34f / 11f, 40.dp, 0.dp)
            3 -> ThrashPart("thrash-machine-shoe-3", sc, 116.dp, 34f / 11f, 100.dp, (-11).dp)
            else -> Unit
        }
    }
}

@Composable
private fun BoxScope.ThrashPart(stem: String, color: Int, width: androidx.compose.ui.unit.Dp, aspect: Float, left: androidx.compose.ui.unit.Dp, bottom: androidx.compose.ui.unit.Dp) {
    AssetImage(
        "deltarune/thrash-machine-colored/$stem-c$color.png",
        null,
        Modifier.width(width).aspectRatio(aspect).align(Alignment.BottomStart).offset(x = left, y = -bottom)
    )
}

private fun normalizeGameColor(value: Int): Int = ((value % 32) + 32) % 32

private fun thrashColors(): List<Color> = listOf(
    Color(0xFFFF0000), Color(0xFFFF3A00), Color(0xFFFF7300), Color(0xFFFFAA00), Color(0xFFFFD500), Color(0xFFFFFF00), Color(0xFFC8FF00), Color(0xFF7CFF00),
    Color(0xFF27FF00), Color(0xFF00FF3C), Color(0xFF00FF7C), Color(0xFF00FFB5), Color(0xFF00FFE8), Color(0xFF00D9FF), Color(0xFF00A7FF), Color(0xFF006BFF),
    Color(0xFF0037FF), Color(0xFF0011FF), Color(0xFF3E00FF), Color(0xFF7300FF), Color(0xFFA600FF), Color(0xFFD600FF), Color(0xFFFF00E1), Color(0xFFFF00A8),
    Color(0xFFFF006A), Color(0xFFFF0037), Color(0xFFFF335E), Color(0xFFFF5B83), Color(0xFFFF7BA0), Color(0xFFFF9AB9), Color(0xFFFFB7D0), Color(0xFFFFD0E2)
)
