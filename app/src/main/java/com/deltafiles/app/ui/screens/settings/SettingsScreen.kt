package com.deltafiles.app.ui.screens.settings

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deltafiles.app.R
import com.deltafiles.app.data.update.DELTAFILES_GITHUB_URL
import com.deltafiles.app.data.update.UpdateManager
import com.deltafiles.app.ui.components.AssetImage
import com.deltafiles.app.ui.components.SquareSwitch
import com.deltafiles.app.ui.components.TennaIcon
import com.deltafiles.app.ui.i18n.languageOptions
import com.deltafiles.app.ui.i18n.tr
import com.deltafiles.app.ui.i18n.tx
import com.deltafiles.app.ui.settings.accentOptions
import com.deltafiles.app.ui.settings.themeOptions
import com.deltafiles.app.ui.theme.accentColor

@Composable
fun SettingsScreen(
    language: String,
    onLanguageChange: (String) -> Unit,
    accentName: String,
    onAccentChange: (String) -> Unit,
    themeName: String,
    onThemeChange: (String) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsChange: (Boolean) -> Unit,
    automaticUpdateChecks: Boolean,
    onAutomaticUpdateChecksChange: (Boolean) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val configuration = LocalConfiguration.current
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val wideLandscape = landscape && configuration.screenWidthDp >= 840

    if (wideLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                AppearanceSettingsCard(accentName, onAccentChange, themeName, onThemeChange, animationsEnabled, onAnimationsChange)
                LanguageSettingsCard(language, onLanguageChange)
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                AboutSettingsCard(automaticUpdateChecks, onAutomaticUpdateChecksChange, onOpenUrl)
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            AppearanceSettingsCard(accentName, onAccentChange, themeName, onThemeChange, animationsEnabled, onAnimationsChange)
            LanguageSettingsCard(language, onLanguageChange)
            AboutSettingsCard(automaticUpdateChecks, onAutomaticUpdateChecksChange, onOpenUrl)
        }
    }
}

@Composable
private fun AppearanceSettingsCard(
    accentName: String,
    onAccentChange: (String) -> Unit,
    themeName: String,
    onThemeChange: (String) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsChange: (Boolean) -> Unit
) {
    var accentExpanded by remember { mutableStateOf(false) }
    var themeExpanded by remember { mutableStateOf(false) }

    SettingsCard(icon = R.drawable.tenna_settings, title = tr("settings.appearance", "Appearance")) {
        Text(
            tr("settings.appearanceHint", "Choose the DELTAFILES theme, accent color and motion behavior."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { themeExpanded = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.extraSmall,
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    Text(tr("settings.theme", "Theme"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tx(themeOptions[themeName] ?: themeName), style = MaterialTheme.typography.bodyMedium)
                }
                TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(18.dp), LocalContentColor.current)
            }
            DropdownMenu(expanded = themeExpanded, onDismissRequest = { themeExpanded = false }) {
                themeOptions.forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(tx(label)) },
                        onClick = { onThemeChange(key); themeExpanded = false }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { accentExpanded = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.extraSmall,
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Box(Modifier.size(18.dp).background(accentColor(accentName), MaterialTheme.shapes.extraSmall))
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    Text(tr("settings.accent", "Accent color"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tx(accentOptions[accentName] ?: accentName), style = MaterialTheme.typography.bodyMedium)
                }
                TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(18.dp), LocalContentColor.current)
            }
            DropdownMenu(expanded = accentExpanded, onDismissRequest = { accentExpanded = false }) {
                accentOptions.forEach { (key, label) ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(16.dp).background(accentColor(key), MaterialTheme.shapes.extraSmall))
                                Spacer(Modifier.width(9.dp))
                                Text(tx(label))
                            }
                        },
                        onClick = { onAccentChange(key); accentExpanded = false }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("settings.animations", "Animations"), style = MaterialTheme.typography.bodyMedium)
                Text(
                    tr("settings.animationsHint", "Disable page fades and expansion transitions."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SquareSwitch(checked = animationsEnabled, onCheckedChange = onAnimationsChange)
        }
    }
}

@Composable
private fun LanguageSettingsCard(language: String, onLanguageChange: (String) -> Unit) {
    var languageExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val languages = remember(context) { languageOptions(context) }

    SettingsCard(icon = R.drawable.tenna_list, title = tr("settings.language", "Language")) {
        Text(
            tr("settings.languageHint", "Choose the language used by DELTAFILES."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { languageExpanded = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.extraSmall,
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    Text(tr("settings.language", "Language"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(languages[language] ?: language, style = MaterialTheme.typography.bodyMedium)
                }
                TennaIcon(R.drawable.tenna_chevron_down, null, Modifier.size(18.dp), LocalContentColor.current)
            }
            DropdownMenu(expanded = languageExpanded, onDismissRequest = { languageExpanded = false }) {
                languages.forEach { (code, name) ->
                    DropdownMenuItem(
                        text = { Text(tx(name)) },
                        onClick = { onLanguageChange(code); languageExpanded = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSettingsCard(
    automaticUpdateChecks: Boolean,
    onAutomaticUpdateChecksChange: (Boolean) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val version = remember(context) { UpdateManager.currentVersion(context) }

    SettingsCard(icon = R.drawable.tenna_about, title = tr("settings.about", "About")) {
        Text(tr("about.body", "DELTAFILES is an unofficial DELTARUNE save manager for Android."), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            tr("about.details", "Manage game files and backups, and open the save editor when you want to modify a save."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        Text("${tr("app.name", "DELTAFILES")} • Android", style = MaterialTheme.typography.labelLarge)
        Text("${tr("about.version", "Version")} $version", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(tr("about.reference", "Unofficial DELTARUNE™ save manager."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr("updates.automatic", "Automatic updates"), style = MaterialTheme.typography.bodyMedium)
                Text(
                    tr("updates.automaticHint", "Check for new releases when DELTAFILES starts."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SquareSwitch(checked = automaticUpdateChecks, onCheckedChange = onAutomaticUpdateChecksChange)
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = { onOpenUrl(DELTAFILES_GITHUB_URL) }, shape = MaterialTheme.shapes.extraSmall) {
            AssetImage(
                path = "deltarune/ui/spr_github.png",
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(tr("about.github", "GitHub"))
        }
    }
}

@Composable
private fun SettingsCard(
    icon: Int,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TennaIcon(icon, null, Modifier.size(23.dp), MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(9.dp))
            content()
        }
    }
}
