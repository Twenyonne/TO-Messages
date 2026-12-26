package com.example.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseNotes: String,
        val releaseUrl: String,
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object UpdateChecker {
    private const val REPO_API_URL = "https://api.github.com/repos/Twenyonne/TO-Messages/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/Twenyonne/TO-Messages/releases/latest"

    suspend fun checkLatest(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(REPO_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "TO-Messages-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val rawTag = json.optString("tag_name", "").trim()
            val cleanLatest = rawTag.removePrefix("v").removePrefix("V").trim()
            val htmlUrl = json.optString("html_url", RELEASES_PAGE_URL).ifBlank { RELEASES_PAGE_URL }
            val notes = json.optString("body", "").trim().take(500)

            if (cleanLatest.isNotEmpty() && isNewerVersion(cleanLatest, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(
                    latestVersion = cleanLatest,
                    releaseNotes = notes,
                    releaseUrl = htmlUrl,
                )
            } else {
                UpdateCheckResult.UpToDate(currentVersion)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.message ?: "Network error")
        } finally {
            conn?.disconnect()
        }
    }

    internal fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split('.').map { it.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 }
        val cParts = current.split('.').map { it.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }
}
