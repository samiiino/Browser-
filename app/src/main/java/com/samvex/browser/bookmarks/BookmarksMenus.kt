package com.samvex.browser.bookmarks

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownMenu

import com.samvex.browser.R

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.listscreen.ListSortOrder
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons

@Composable
fun BookmarksSortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sortKey: BookmarksSortKey,
    sortOrder: ListSortOrder,
    onSortByTitle: () -> Unit,
    onSortByLastVisit: () -> Unit,
    onSortByDateAdded: () -> Unit,
    onSortAscending: () -> Unit,
    onSortDescending: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Abc, stringResource(R.string.history_sort_by_title), sortKey == BookmarksSortKey.TITLE) {
            onDismiss(); onSortByTitle()
        }
        ListMenuItem(SamvexIcons.DateRange, stringResource(R.string.history_sort_by_last_visit), sortKey == BookmarksSortKey.LAST_VISIT) {
            onDismiss(); onSortByLastVisit()
        }
        ListMenuItem(SamvexIcons.BookmarkBorder, stringResource(R.string.bookmarks_sort_by_date_added), sortKey == BookmarksSortKey.DATE_ADDED) {
            onDismiss(); onSortByDateAdded()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.ArrowUpward, stringResource(R.string.history_sort_ascending), sortOrder == ListSortOrder.ASCENDING) {
            onDismiss(); onSortAscending()
        }
        ListMenuItem(SamvexIcons.ArrowDownward, stringResource(R.string.history_sort_descending), sortOrder == ListSortOrder.DESCENDING) {
            onDismiss(); onSortDescending()
        }
    }
}

@Composable
fun BookmarksMoreMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.FileUpload, stringResource(R.string.bookmarks_import), checked = false) {
            onDismiss(); onImportClick()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.FileDownload, stringResource(R.string.bookmarks_export), checked = false) {
            onDismiss(); onExportClick()
        }
    }
}

@Composable
fun BookmarksSelectionOptionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onDeselectAll: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Check, stringResource(R.string.history_select_all), checked = false) {
            onDismiss(); onSelectAll()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.SwapVert, stringResource(R.string.history_invert_selection), checked = false) {
            onDismiss(); onInvertSelection()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.Close, stringResource(R.string.history_deselect_all), checked = false) {
            onDismiss(); onDeselectAll()
        }
    }
}

@Composable
fun BookmarksSelectionItemOptionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onMoveTo: () -> Unit,
    showRename: Boolean,
    onRename: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.DriveFileMove, stringResource(R.string.bookmarks_move_to), checked = false) {
            onDismiss(); onMoveTo()
        }
        if (showRename) {
            HorizontalDivider(color = colors.divider)
            ListMenuItem(SamvexIcons.Edit, stringResource(R.string.bookmarks_rename_folder), checked = false) {
                onDismiss(); onRename()
            }
        }
    }
}
