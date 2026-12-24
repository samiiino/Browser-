package com.samvex.browser.passwords

import android.net.Uri

data class PasswordEntry(
    val id: Long = 0L,
    val title: String = "",
    val url: String = "",
    val username: String = "",
    val password: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
) {
    val host: String get() = PasswordHosts.hostOf(url)

    val displayTitle: String
        get() = title.ifBlank { host.ifBlank { url.ifBlank { username } } }
}

object PasswordHosts {
    fun hostOf(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        val withScheme = if (trimmed.contains("://")) trimmed else "https://$trimmed"
        val host = runCatching { Uri.parse(withScheme).host }.getOrNull().orEmpty()
        return host.removePrefix("www.")
    }

    fun normalizedUrl(rawUrl: String): String = rawUrl.trim().lowercase().removeSuffix("/")

    fun launchableUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return if (trimmed.contains("://")) trimmed else "https://$trimmed"
    }
}

data class ImportSummary(val imported: Int, val duplicates: Int)
