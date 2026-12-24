package com.samvex.browser.util

const val PREF_STRIP_URL_SCHEME = "strip_url_scheme"

fun stripUrlForDisplay(url: String): String {
    if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) return url
    val withoutScheme = url.substringAfter("://")
    val withoutWww = if (withoutScheme.startsWith("www.", ignoreCase = true)) withoutScheme.substring(4) else withoutScheme
    return withoutWww.removeSuffix("/").ifEmpty { url }
}

const val PREF_URL_DISPLAY_MODE = "address_bar_url_display"

enum class UrlDisplayMode(val key: String) {
    DOMAIN("domain"),
    SIMPLE("simple"),
    FULL("full");

    companion object {
        fun fromKey(key: String?): UrlDisplayMode? = entries.firstOrNull { it.key == key }

        fun resolve(prefs: android.content.SharedPreferences): UrlDisplayMode =
            fromKey(prefs.getString(PREF_URL_DISPLAY_MODE, null))
                ?: if (prefs.getBoolean(PREF_STRIP_URL_SCHEME, true)) SIMPLE else FULL
    }
}

class UrlDisplayParts(val prefix: String, val host: String, val rest: String)

fun urlDisplayParts(url: String, mode: UrlDisplayMode): UrlDisplayParts {
    val isWeb = url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)
    if (!isWeb) return UrlDisplayParts("", url, "")
    val schemeEnd = url.indexOf("://") + 3
    val scheme = url.substring(0, schemeEnd)
    val afterScheme = url.substring(schemeEnd)
    val authorityEnd = afterScheme.indexOfFirst { it == '/' || it == '?' || it == '#' }.let { if (it < 0) afterScheme.length else it }
    var authority = afterScheme.substring(0, authorityEnd)
    var rest = afterScheme.substring(authorityEnd)
    if (authority.isEmpty()) return UrlDisplayParts("", url, "")
    if (mode == UrlDisplayMode.FULL) return UrlDisplayParts(scheme, authority, rest)
    if (authority.startsWith("www.", ignoreCase = true)) authority = authority.substring(4)
    if (mode == UrlDisplayMode.DOMAIN) {
        return UrlDisplayParts("", authority.substringAfterLast('@').ifEmpty { authority }, "")
    }
    if (rest == "/") rest = ""
    return UrlDisplayParts("", authority, rest)
}
