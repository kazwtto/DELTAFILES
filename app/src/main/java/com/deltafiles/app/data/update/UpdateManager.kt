package com.deltafiles.app.data.update

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val DELTAFILES_GITHUB_URL = "https://github.com/kazwtto"
private const val DELTAFILES_RELEASE_REPOSITORY = "kazwtto/DeltaFiles"
private const val DELTAFILES_LATEST_RELEASE_API = "https://api.github.com/repos/$DELTAFILES_RELEASE_REPOSITORY/releases/latest"

data class UpdateInfo(
    val currentVersion: String,
    val latestVersion: String,
    val releaseName: String,
    val releaseUrl: String,
    val notes: String
)

sealed class UpdateCheckResult {
    data class Available(val info: UpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object UpdateManager {
    fun currentVersion(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
    }.getOrDefault("0.0.0")

    fun check(context: Context): UpdateCheckResult = try {
        val connection = (URL(DELTAFILES_LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "DELTAFILES-Android")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }

        connection.useConnection { http ->
            val responseCode = http.responseCode
            if (responseCode !in 200..299) {
                val reason = when (responseCode) {
                    404 -> "No public DELTAFILES release repository was found yet."
                    403 -> "GitHub temporarily refused the update request. Try again later."
                    else -> "GitHub returned HTTP $responseCode."
                }
                UpdateCheckResult.Error(reason)
            } else {
                val raw = http.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(raw)
                val current = currentVersion(context)
                val latest = json.optString("tag_name", "")
                    .ifBlank { json.optString("name", "") }
                    .removePrefix("v")
                    .removePrefix("V")

                if (latest.isBlank()) {
                    UpdateCheckResult.Error("The latest GitHub release has no version tag.")
                } else {
                    val releaseUrl = json.optString("html_url", DELTAFILES_GITHUB_URL)
                    val releaseName = json.optString("name", latest).ifBlank { latest }
                    val notes = json.optString("body", "")

                    if (isVersionNewer(latest, current)) {
                        UpdateCheckResult.Available(
                            UpdateInfo(
                                currentVersion = current,
                                latestVersion = latest,
                                releaseName = releaseName,
                                releaseUrl = releaseUrl,
                                notes = notes
                            )
                        )
                    } else {
                        UpdateCheckResult.UpToDate(current)
                    }
                }
            }
        }
    } catch (error: Throwable) {
        UpdateCheckResult.Error(error.message ?: error.javaClass.simpleName)
    }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        val latestParts = numericVersion(latest)
        val currentParts = numericVersion(current)
        val count = maxOf(latestParts.size, currentParts.size)
        repeat(count) { index ->
            val left = latestParts.getOrElse(index) { 0 }
            val right = currentParts.getOrElse(index) { 0 }
            if (left != right) return left > right
        }
        return false
    }

    private fun numericVersion(value: String): List<Int> = value
        .substringBefore('-')
        .substringBefore('+')
        .split('.', '_')
        .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
}

private inline fun <T> HttpURLConnection.useConnection(block: (HttpURLConnection) -> T): T = try {
    block(this)
} finally {
    disconnect()
}
