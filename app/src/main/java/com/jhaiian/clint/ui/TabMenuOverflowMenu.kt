package com.jhaiian.clint.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VisibilityOff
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
        ListMenuItem(Icons.Rounded.Add, stringResource(R.string.new_tab), checked = false) {
            onDismiss(); onNewTab()
        }
        ListMenuItem(Icons.Rounded.VisibilityOff, stringResource(R.string.new_incognito_tab), checked = false) {
            onDismiss(); onNewIncognitoTab()
        }
        if (showProfileTab) {
            ListMenuItem(Icons.Rounded.AccountCircle, stringResource(R.string.profiles_switch), checked = false) {
                onDismiss(); onNewProfileTab()
            }
        }
        if (onNewTabGroup != null) {
            ListMenuItem(Icons.Rounded.CreateNewFolder, stringResource(R.string.tab_group_new), checked = false) {
                onDismiss(); onNewTabGroup()
            }
        }
        ListMenuItem(Icons.Rounded.Close, stringResource(R.string.tab_menu_close_all_tabs), checked = false) {
            onDismiss(); onCloseAllTabs()
        }
        onCloseDuplicates?.let { action ->
            ListMenuItem(Icons.Rounded.FilterNone, stringResource(R.string.tab_menu_close_duplicates), checked = false) {
                onDismiss(); action()
            }
        }
        onSortTabs?.let { action ->
            ListMenuItem(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.tab_menu_sort_tabs), checked = false) {
                onDismiss(); action()
            }
        }
        onGroupBySite?.let { action ->
            ListMenuItem(Icons.Rounded.Language, stringResource(R.string.tab_menu_group_by_site), checked = false) {
                onDismiss(); action()
            }
        }
        onRecentlyClosed?.let { action ->
            ListMenuItem(Icons.Rounded.History, stringResource(R.string.tab_menu_recently_closed), checked = false) {
                onDismiss(); action()
            }
        }
        ListMenuItem(Icons.Rounded.SelectAll, stringResource(R.string.tab_menu_select_mode_desc), checked = false) {
            onDismiss(); onSelectTabs()
        }
        if (onCollapseAllGroups != null || onExpandAllGroups != null || onToggleGroupBar != null || onToggleListView != null || onToggleButtonsAtBottom != null || onToggleTabsAtBottom != null) {
            HorizontalDivider(color = colors.divider)
        }
        onCollapseAllGroups?.let { action ->
            ListMenuItem(Icons.Rounded.ExpandLess, stringResource(R.string.tab_group_collapse_all), checked = false) {
                onDismiss(); action()
            }
        }
        onExpandAllGroups?.let { action ->
            ListMenuItem(Icons.Rounded.ExpandMore, stringResource(R.string.tab_group_expand_all), checked = false) {
                onDismiss(); action()
            }
        }
        onToggleGroupBar?.let { action ->
            ListMenuItem(Icons.Rounded.Tab, stringResource(R.string.tab_group_bar_show), checked = showGroupBar) {
                onDismiss(); action()
            }
        }
        onToggleListView?.let { action ->
            ListMenuItem(Icons.AutoMirrored.Rounded.ViewList, stringResource(R.string.tab_menu_list_view), checked = listView) {
                onDismiss(); action()
            }
        }
        onToggleButtonsAtBottom?.let { action ->
            ListMenuItem(Icons.Rounded.VerticalAlignBottom, stringResource(R.string.tab_menu_buttons_at_bottom), checked = buttonsAtBottom) {
                onDismiss(); action()
            }
        }
        onToggleTabsAtBottom?.let { action ->
            ListMenuItem(Icons.Rounded.KeyboardDoubleArrowDown, stringResource(R.string.tab_menu_tabs_at_bottom), checked = tabsAtBottom) {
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
        ListMenuItem(Icons.Rounded.SelectAll, stringResource(R.string.tab_menu_select_all), checked = false) {
            onDismiss(); onSelectAll()
        }
        ListMenuItem(Icons.Rounded.SwapHoriz, stringResource(R.string.tab_menu_invert_selection), checked = false) {
            onDismiss(); onInvertSelection()
        }
        ListMenuItem(Icons.Rounded.Delete, stringResource(R.string.tab_menu_delete_selected), checked = false) {
            onDismiss(); onDeleteSelected()
        }
    }
}
