package com.deltafiles.app.ui.settings

import android.content.Context

private const val PREFS = "deltafiles_settings"
private const val KEY_ACCENT = "accent_color"
private const val KEY_ANIMATIONS = "animations_enabled"
private const val KEY_THEME = "theme"
private const val KEY_GAME_FOLDER_URI = "game_folder_uri"
private const val KEY_AUTO_UPDATE_CHECKS = "auto_update_checks"
private const val KEY_LAST_UPDATE_CHECK = "last_update_check"

const val DEFAULT_ACCENT = "yellow"
const val DEFAULT_THEME = "tenna"

val accentOptions = linkedMapOf(
    "yellow" to "Yellow",
    "pink" to "Pink",
    "cyan" to "Cyan",
    "green" to "Green",
    "purple" to "Purple",
    "orange" to "Orange"
)

val themeOptions = linkedMapOf(
    "system" to "System Mode",
    "light" to "Light Mode",
    "dark" to "Dark Mode",
    "tenna" to "Tenna",
    "dracula" to "Dracula",
    "cappuccino" to "Cappucchino",
    "espresso" to "Expresso",
    "amoled" to "AMOLED"
)

fun getSavedAccent(context: Context): String =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(KEY_ACCENT, DEFAULT_ACCENT)
        ?.takeIf { it in accentOptions } ?: DEFAULT_ACCENT

fun saveAccent(context: Context, accent: String) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_ACCENT, accent.takeIf { it in accentOptions } ?: DEFAULT_ACCENT).apply()
}

fun getAnimationsEnabled(context: Context): Boolean =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_ANIMATIONS, true)

fun saveAnimationsEnabled(context: Context, enabled: Boolean) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putBoolean(KEY_ANIMATIONS, enabled).apply()
}

fun getSavedTheme(context: Context): String =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(KEY_THEME, DEFAULT_THEME)
        ?.takeIf { it in themeOptions } ?: DEFAULT_THEME

fun saveTheme(context: Context, theme: String) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_THEME, theme.takeIf { it in themeOptions } ?: DEFAULT_THEME).apply()
}

fun getSavedGameFolderUri(context: Context): String? =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(KEY_GAME_FOLDER_URI, null)
        ?.takeIf { it.isNotBlank() }

fun saveGameFolderUri(context: Context, uri: String) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_GAME_FOLDER_URI, uri).apply()
}

fun getAutomaticUpdateChecks(context: Context): Boolean =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_AUTO_UPDATE_CHECKS, true)

fun saveAutomaticUpdateChecks(context: Context, enabled: Boolean) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putBoolean(KEY_AUTO_UPDATE_CHECKS, enabled).apply()
}

fun shouldRunAutomaticUpdateCheck(context: Context, now: Long = System.currentTimeMillis()): Boolean {
    val last = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getLong(KEY_LAST_UPDATE_CHECK, 0L)
    return now - last >= 12L * 60L * 60L * 1000L
}

fun markAutomaticUpdateCheck(context: Context, now: Long = System.currentTimeMillis()) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putLong(KEY_LAST_UPDATE_CHECK, now).apply()
}
