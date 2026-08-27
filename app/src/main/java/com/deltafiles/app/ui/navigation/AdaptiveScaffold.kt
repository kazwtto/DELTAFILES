package com.deltafiles.app.ui.navigation

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.model.GameSave
import com.deltafiles.app.ui.components.AssetImage
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.screens.flags.FlagsScreen
import com.deltafiles.app.ui.screens.home.HomeScreen
import com.deltafiles.app.ui.screens.inventory.InventoryScreen
import com.deltafiles.app.ui.screens.lightworld.LightWorldScreen
import com.deltafiles.app.ui.screens.party.PartyScreen
import com.deltafiles.app.ui.screens.recruits.RecruitsScreen
import com.deltafiles.app.ui.screens.story.StoryScreen

enum class ScreenRoute(
    val titleKey: String,
    val fallbackTitle: String,
    @DrawableRes val icon: Int,
    val minChapter: Int = 1
) {
    HOME("nav.home", "Home", R.drawable.tenna_home),
    INVENTORY("nav.inventory", "Inventory", R.drawable.tenna_inventory),
    PARTY("nav.party", "Party", R.drawable.tenna_party),
    LIGHTWORLD("nav.lightWorld", "Light World", R.drawable.tenna_light_world),
    STORY("nav.story", "Story", R.drawable.tenna_story),
    RECRUITS("nav.recruits", "Recruits", R.drawable.tenna_recruits, 2),
    FLAGS("nav.flags", "Flags", R.drawable.tenna_flags)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveScaffold(
    fileName: String,
    save: GameSave,
    onSaveChange: (GameSave) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
    hasUnsavedChanges: Boolean,
    updateChecking: Boolean,
    onCheckUpdates: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val headerIconSize = (configuration.screenWidthDp * 0.075f).coerceIn(30f, 44f).dp
    val useRail = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val routes = remember(save.meta.chapter) {
        ScreenRoute.values().filter { save.meta.chapter >= it.minChapter }
    }
    var currentScreen by remember(save.meta.chapter) { mutableStateOf(ScreenRoute.HOME) }
    LaunchedEffect(routes) {
        if (currentScreen !in routes) currentScreen = ScreenRoute.HOME
    }
    val effectiveScreen = if (currentScreen in routes) currentScreen else ScreenRoute.HOME
    val currentTitle = tr(effectiveScreen.titleKey, effectiveScreen.fallbackTitle)

    val topBar: @Composable () -> Unit = {
        Column {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        TennaIcon(
                            R.drawable.tenna_chevron_left,
                            tr("common.back", "Back"),
                            Modifier.size(22.dp),
                            MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssetImage(
                            path = "deltarune/ui/save.png",
                            contentDescription = null,
                            modifier = Modifier.size(headerIconSize)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(currentTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                fileName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onCheckUpdates, enabled = !updateChecking) {
                        if (updateChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            TennaIcon(
                                R.drawable.tenna_reload,
                                tr("updates.check", "Check for updates"),
                                Modifier.size(21.dp),
                                MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onSave, enabled = hasUnsavedChanges) {
                        TennaIcon(
                            R.drawable.tenna_save,
                            tr("editor.save", "Save"),
                            Modifier.size(23.dp),
                            if (hasUnsavedChanges) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }

    if (useRail) {
        Scaffold(topBar = topBar) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.widthIn(min = 76.dp)
                ) {
                    routes.forEach { screen ->
                        val title = tr(screen.titleKey, screen.fallbackTitle)
                        val selected = effectiveScreen == screen
                        NavigationRailItem(
                            icon = {
                                TennaIcon(
                                    screen.icon,
                                    title,
                                    Modifier.size(23.dp),
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = { Text(title) },
                            selected = selected,
                            onClick = { currentScreen = screen }
                        )
                    }
                }
                Box(
                    Modifier.fillMaxHeight().width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                EditorScreenContent(effectiveScreen, save, onSaveChange, Modifier.weight(1f))
            }
        }
    } else {
        Scaffold(
            topBar = topBar,
            bottomBar = {
                Surface(
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.height(66.dp)
                    ) {
                        routes.forEach { screen ->
                            val title = tr(screen.titleKey, screen.fallbackTitle)
                            val selected = effectiveScreen == screen
                            NavigationBarItem(
                                icon = {
                                    TennaIcon(
                                        screen.icon,
                                        title,
                                        Modifier.size(21.dp),
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = {
                                    Text(
                                        title,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                selected = selected,
                                alwaysShowLabel = false,
                                onClick = { currentScreen = screen }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            EditorScreenContent(
                effectiveScreen,
                save,
                onSaveChange,
                Modifier.fillMaxSize().padding(innerPadding)
            )
        }
    }
}

@Composable
private fun EditorScreenContent(
    screen: ScreenRoute,
    save: GameSave,
    onChange: (GameSave) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier) {
        when (screen) {
            ScreenRoute.HOME -> HomeScreen(save, onChange)
            ScreenRoute.INVENTORY -> InventoryScreen(save, onChange)
            ScreenRoute.PARTY -> PartyScreen(save, onChange)
            ScreenRoute.LIGHTWORLD -> LightWorldScreen(save, onChange)
            ScreenRoute.STORY -> StoryScreen(save, onChange)
            ScreenRoute.RECRUITS -> RecruitsScreen(save, onChange)
            ScreenRoute.FLAGS -> FlagsScreen(save, onChange)
        }
    }
}
