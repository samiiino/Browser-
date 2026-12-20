package com.jhaiian.clint.ui

import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterNone
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.listscreen.ListMenuItem
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
fun TabMenuOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onCloseAllTabs: () -> Unit,
    onSelectTabs: () -> Unit,
    showProfileTab: Boolean = false,
    onNewProfileTab: () -> Unit = {},
    onNewTabGroup: (() -> Unit)? = null,
    showGroupBar: Boolean = true,
    onToggleGroupBar: (() -> Unit)? = null,
    onCollapseAllGroups: (() -> Unit)? = null,
    onExpandAllGroups: (() -> Unit)? = null,
    onCloseDuplicates: (() -> Unit)? = null,
    onSortTabs: (() -> Unit)? = null,
    onGroupBySite: (() -> Unit)? = null,
    onRecentlyClosed: (() -> Unit)? = null,
    listView: Boolean = false,
    onToggleListView: (() -> Unit)? = null,
    buttonsAtBottom: Boolean = false,
    onToggleButtonsAtBottom: (() -> Unit)? = null,
    tabsAtBottom: Boolean = false,
    onToggleTabsAtBottom: (() -> Unit)? = null
) {
    val colors = LocalClintColors.current
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.Add, stringResource(R.string.new_tab), checked = false) {
            onDismiss(); onNewTab()
        }
        ListMenuItem(Icons.Outlined.VisibilityOff, stringResource(R.string.new_incognito_tab), checked = false) {
            onDismiss(); onNewIncognitoTab()
        }
        if (showProfileTab) {
            ListMenuItem(Icons.Outlined.AccountCircle, stringResource(R.string.profiles_switch), checked = false) {
                onDismiss(); onNewProfileTab()
            }
        }
        if (onNewTabGroup != null) {
            ListMenuItem(Icons.Outlined.CreateNewFolder, stringResource(R.string.tab_group_new), checked = false) {
                onDismiss(); onNewTabGroup()
            }
        }
        ListMenuItem(Icons.Outlined.Close, stringResource(R.string.tab_menu_close_all_tabs), checked = false) {
            onDismiss(); onCloseAllTabs()
        }
        onCloseDuplicates?.let { action ->
            ListMenuItem(Icons.Outlined.FilterNone, stringResource(R.string.tab_menu_close_duplicates), checked = false) {
                onDismiss(); action()
            }
        }
        onSortTabs?.let { action ->
            ListMenuItem(Icons.AutoMirrored.Outlined.Sort, stringResource(R.string.tab_menu_sort_tabs), checked = false) {
                onDismiss(); action()
            }
        }
        onGroupBySite?.let { action ->
            ListMenuItem(Icons.Outlined.Language, stringResource(R.string.tab_menu_group_by_site), checked = false) {
                onDismiss(); action()
            }
        }
        onRecentlyClosed?.let { action ->
            ListMenuItem(Icons.Outlined.History, stringResource(R.string.tab_menu_recently_closed), checked = false) {
                onDismiss(); action()
            }
        }
        ListMenuItem(Icons.Outlined.SelectAll, stringResource(R.string.tab_menu_select_mode_desc), checked = false) {
            onDismiss(); onSelectTabs()
        }
        if (onCollapseAllGroups != null || onExpandAllGroups != null || onToggleGroupBar != null || onToggleListView != null || onToggleButtonsAtBottom != null || onToggleTabsAtBottom != null) {
            HorizontalDivider(color = colors.divider)
        }
        onCollapseAllGroups?.let { action ->
            ListMenuItem(Icons.Outlined.ExpandLess, stringResource(R.string.tab_group_collapse_all), checked = false) {
                onDismiss(); action()
            }
        }
        onExpandAllGroups?.let { action ->
            ListMenuItem(Icons.Outlined.ExpandMore, stringResource(R.string.tab_group_expand_all), checked = false) {
                onDismiss(); action()
            }
        }
        onToggleGroupBar?.let { action ->
            ListMenuItem(Icons.Outlined.Tab, stringResource(R.string.tab_group_bar_show), checked = showGroupBar) {
                onDismiss(); action()
            }
        }
        onToggleListView?.let { action ->
            ListMenuItem(Icons.AutoMirrored.Outlined.ViewList, stringResource(R.string.tab_menu_list_view), checked = listView) {
                onDismiss(); action()
            }
        }
        onToggleButtonsAtBottom?.let { action ->
            ListMenuItem(Icons.Outlined.VerticalAlignBottom, stringResource(R.string.tab_menu_buttons_at_bottom), checked = buttonsAtBottom) {
                onDismiss(); action()
            }
        }
        onToggleTabsAtBottom?.let { action ->
            ListMenuItem(Icons.Outlined.KeyboardDoubleArrowDown, stringResource(R.string.tab_menu_tabs_at_bottom), checked = tabsAtBottom) {
                onDismiss(); action()
            }
        }
    }
}

@Composable
fun TabSelectionOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onDeleteSelected: () -> Unit
) {
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.SelectAll, stringResource(R.string.tab_menu_select_all), checked = false) {
            onDismiss(); onSelectAll()
        }
        ListMenuItem(Icons.Outlined.SwapHoriz, stringResource(R.string.tab_menu_invert_selection), checked = false) {
            onDismiss(); onInvertSelection()
        }
        ListMenuItem(Icons.Outlined.Delete, stringResource(R.string.tab_menu_delete_selected), checked = false) {
            onDismiss(); onDeleteSelected()
        }
    }
}
