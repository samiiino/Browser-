package com.samvex.browser.quiver

import com.samvex.browser.ui.listscreen.ListSortKey
import com.samvex.browser.ui.listscreen.ListSortOrder

fun filterAndSortFilterLists(
    items: List<FilterList>,
    query: String,
    sortKey: ListSortKey,
    sortOrder: ListSortOrder
): List<FilterList> {
    val filtered = if (query.isBlank()) {
        items
    } else {
        val lower = query.trim().lowercase()
        items.filter { it.name.lowercase().contains(lower) }
    }
    return when (sortKey) {
        ListSortKey.TITLE -> if (sortOrder == ListSortOrder.ASCENDING)
            filtered.sortedBy { it.name.lowercase() }
        else
            filtered.sortedByDescending { it.name.lowercase() }

        ListSortKey.DATE_ADDED -> if (sortOrder == ListSortOrder.ASCENDING)
            filtered.sortedBy { it.downloadedAt }
        else
            filtered.sortedByDescending { it.downloadedAt }
    }
}

fun sectionLetterForFilterList(entry: FilterList, sortKey: ListSortKey): String = when (sortKey) {
    ListSortKey.TITLE -> entry.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
    ListSortKey.DATE_ADDED -> "#"
}
