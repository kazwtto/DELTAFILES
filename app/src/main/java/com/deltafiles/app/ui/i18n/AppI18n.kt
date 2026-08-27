package com.deltafiles.app.ui.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val PREFS = "deltafiles_settings"
private const val KEY_LANGUAGE = "language"
const val DEFAULT_LANGUAGE = "en-US"

private val builtInLanguageNames = linkedMapOf(
    "en-US" to "English",
    "pt-BR" to "Português (Brasil)"
)

fun languageOptions(context: Context): LinkedHashMap<String, String> {
    val names = loadLanguageNames(context)
    val files = runCatching { context.assets.list("i18n").orEmpty().toList() }.getOrElse { emptyList() }
    val codes = files
        .filter { it.endsWith(".json", ignoreCase = true) }
        .map { it.removeSuffix(".json") }
        .filterNot { it == "translation-template" || it == "languages" }
        .distinct()
        .sortedWith(compareBy<String> { it != DEFAULT_LANGUAGE }.thenBy { it })

    return linkedMapOf<String, String>().apply {
        codes.forEach { code -> put(code, names[code] ?: builtInLanguageNames[code] ?: code) }
        if (isEmpty()) putAll(builtInLanguageNames)
    }
}

data class AppI18n(
    val language: String,
    private val values: Map<String, String>,
    private val fallback: Map<String, String>
) {
    fun text(key: String, default: String = key): String {
        val selected = values[key]?.takeIf { it.isNotBlank() }
        val backup = fallback[key]?.takeIf { it.isNotBlank() }
        return selected ?: backup ?: default
    }

    fun literal(value: String): String = text(literalKey(value), value)
}

val LocalAppI18n = staticCompositionLocalOf { AppI18n("en-US", emptyMap(), emptyMap()) }

@Composable
fun tr(key: String, default: String = key): String = LocalAppI18n.current.text(key, default)

@Composable
fun tx(value: String): String = LocalAppI18n.current.literal(value)

private val literalKeyCache = ConcurrentHashMap<String, String>()
private val literalSanitizer = Regex("[^a-z0-9]+")

fun literalKey(value: String): String = literalKeyCache.getOrPut(value) {
    val normalized = value.lowercase(Locale.ROOT)
        .replace("&", " and ")
        .replace(literalSanitizer, ".")
        .trim('.')
    "text.$normalized"
}

fun getSavedLanguage(context: Context): String {
    val available = languageOptions(context).keys.toList()
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    if (prefs.contains(KEY_LANGUAGE)) {
        return prefs.getString(KEY_LANGUAGE, null)
            ?.takeIf { it in available }
            ?: available.firstOrNull()
            ?: DEFAULT_LANGUAGE
    }

    val system = Locale.getDefault()
    val exact = system.toLanguageTag()
    available.firstOrNull { it.equals(exact, ignoreCase = true) }?.let { return it }
    available.firstOrNull { code ->
        Locale.forLanguageTag(code).language.equals(system.language, ignoreCase = true)
    }?.let { return it }
    return available.firstOrNull() ?: DEFAULT_LANGUAGE
}

fun saveLanguage(context: Context, language: String) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANGUAGE, language).apply()
}

fun loadI18n(context: Context, language: String): AppI18n {
    val fallback = loadJson(context, "en-US")
    val selected = if (language == "en-US") fallback else loadJson(context, language)
    return AppI18n(language, selected, fallback)
}

private fun loadLanguageNames(context: Context): Map<String, String> = runCatching {
    val raw = context.assets.open("i18n/languages.json").bufferedReader().use { it.readText() }
    val json = JSONObject(raw)
    buildMap {
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            put(key, json.optString(key, key))
        }
    }
}.getOrElse { emptyMap() }

private fun loadJson(context: Context, language: String): Map<String, String> = runCatching {
    val raw = context.assets.open("i18n/$language.json").bufferedReader().use { it.readText() }
    val json = JSONObject(raw)
    buildMap {
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            put(key, json.optString(key, ""))
        }
    }
}.getOrElse { emptyMap() }
