package com.jhaiian.clint.settings.browser

import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.automirrored.outlined.CallMade
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object SuggestionRows {
    val STYLE = SettingSpec(
        R.string.suggestions_style_title, Icons.Outlined.ViewAgenda,
        keywords = listOf(R.string.suggestions_style_compact, R.string.suggestions_style_cards)
    )
    val ORDER = SettingSpec(
        R.string.suggestions_order_title, Icons.AutoMirrored.Outlined.Sort,
        keywords = listOf(R.string.suggestions_order_bookmarks, R.string.suggestions_order_history, R.string.suggestions_order_web, R.string.suggestions_order_mixed)
    )
    val TEXT_SIZE = SettingSpec(
        R.string.suggestions_text_size_title, Icons.Outlined.FormatSize,
        keywords = listOf(R.string.suggestions_text_size_small, R.string.suggestions_text_size_default, R.string.suggestions_text_size_large)
    )
    val URL_MODE = SettingSpec(
        R.string.suggestions_url_mode_title, Icons.Outlined.Link,
        keywords = listOf(R.string.suggestions_url_domain, R.string.suggestions_url_full, R.string.suggestions_url_off)
    )
    val SHOW_HEADERS = SettingSpec(R.string.suggestions_show_headers_title, Icons.Outlined.Title, R.string.suggestions_show_headers_summary)
    val SHOW_FILL = SettingSpec(R.string.suggestions_show_fill_title, Icons.AutoMirrored.Outlined.CallMade, R.string.suggestions_show_fill_summary)
    val SHOW_BOOKMARKS = SettingSpec(R.string.suggestions_show_bookmarks_title, Icons.Outlined.Bookmark, R.string.suggestions_show_bookmarks_summary)
    val BOOKMARK_LIMIT = SettingSpec(R.string.suggestions_bookmark_limit_title, Icons.Outlined.FormatListNumbered)
    val SHOW_HISTORY = SettingSpec(R.string.suggestions_show_history_title, Icons.Outlined.History, R.string.suggestions_show_history_summary)
    val HISTORY_LIMIT = SettingSpec(R.string.suggestions_history_limit_title, Icons.Outlined.FormatListNumbered)
    val SHOW_TABS = SettingSpec(R.string.suggestions_show_tabs_title, Icons.Outlined.Tab, R.string.suggestions_show_tabs_summary)
    val SHOW_FAVORITES = SettingSpec(R.string.suggestions_show_favorites_title, Icons.Outlined.Star, R.string.suggestions_show_favorites_summary)
    val SHOW_PASTE = SettingSpec(R.string.suggestions_show_paste_title, Icons.Outlined.ContentPaste, R.string.suggestions_show_paste_summary)
    val SHOW_FIND = SettingSpec(R.string.suggestions_show_find_title, Icons.Outlined.FindInPage, R.string.suggestions_show_find_summary)
    val SHOW_ENGINES = SettingSpec(R.string.suggestions_show_engines_title, Icons.Outlined.TravelExplore, R.string.suggestions_show_engines_summary)

    val DISPLAY = SettingsGroupSpec(R.string.pref_category_suggestions, STYLE, ORDER, TEXT_SIZE, URL_MODE, SHOW_HEADERS, SHOW_FILL)
    val SOURCES = SettingsGroupSpec(
        null,
        SHOW_BOOKMARKS, BOOKMARK_LIMIT, SHOW_HISTORY, HISTORY_LIMIT, SHOW_TABS, SHOW_FAVORITES, SHOW_PASTE, SHOW_FIND, SHOW_ENGINES
    )

    val groups = listOf(DISPLAY, SOURCES)
}
