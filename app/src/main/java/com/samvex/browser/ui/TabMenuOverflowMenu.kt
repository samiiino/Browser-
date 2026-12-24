package com.samvex.browser.ui

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.samvex.browser.R
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.LocalSamvexColors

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
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Add, stringResource(R.string.new_tab), checked = false) {
            onDismiss(); onNewTab()
        }
        ListMenuItem(SamvexIcons.VisibilityOff, stringResource(R.string.new_incognito_tab), checked = false) {
            onDismiss(); onNewIncognitoTab()
        }
        if (showProfileTab) {
            ListMenuItem(SamvexIcons.AccountCircle, stringResource(R.string.profiles_switch), checked = false) {
                onDismiss(); onNewProfileTab()
            }
        }
        if (onNewTabGroup != null) {
            ListMenuItem(SamvexIcons.CreateNewFolder, stringResource(R.string.tab_group_new), checked = false) {
                onDismiss(); onNewTabGroup()
            }
        }
        ListMenuItem(SamvexIcons.Close, stringResource(R.string.tab_menu_close_all_tabs), checked = false) {
            onDismiss(); onCloseAllTabs()
        }
        onCloseDuplicates?.let { action ->
            ListMenuItem(SamvexIcons.FilterNone, stringResource(R.string.tab_menu_close_duplicates), checked = false) {
                onDismiss(); action()
            }
        }
        onSortTabs?.let { action ->
            ListMenuItem(SamvexIcons.Sort, stringResource(R.string.tab_menu_sort_tabs), checked = false) {
                onDismiss(); action()
            }
        }
        onGroupBySite?.let { action ->
            ListMenuItem(SamvexIcons.Language, stringResource(R.string.tab_menu_group_by_site), checked = false) {
                onDismiss(); action()
            }
        }
        onRecentlyClosed?.let { action ->
            ListMenuItem(SamvexIcons.History, stringResource(R.string.tab_menu_recently_closed), checked = false) {
                onDismiss(); action()
            }
        }
        ListMenuItem(SamvexIcons.SelectAll, stringResource(R.string.tab_menu_select_mode_desc), checked = false) {
            onDismiss(); onSelectTabs()
        }
        if (onCollapseAllGroups != null || onExpandAllGroups != null || onToggleGroupBar != null || onToggleListView != null || onToggleButtonsAtBottom != null || onToggleTabsAtBottom != null) {
            HorizontalDivider(color = colors.divider)
        }
        onCollapseAllGroups?.let { action ->
            ListMenuItem(SamvexIcons.ExpandLess, stringResource(R.string.tab_group_collapse_all), checked = false) {
                onDismiss(); action()
            }
        }
        onExpandAllGroups?.let { action ->
            ListMenuItem(SamvexIcons.ExpandMore, stringResource(R.string.tab_group_expand_all), checked = false) {
                onDismiss(); action()
            }
        }
        onToggleGroupBar?.let { action ->
            ListMenuItem(SamvexIcons.Tab, stringResource(R.string.tab_group_bar_show), checked = showGroupBar) {
                onDismiss(); action()
            }
        }
        onToggleListView?.let { action ->
            ListMenuItem(SamvexIcons.ViewList, stringResource(R.string.tab_menu_list_view), checked = listView) {
                onDismiss(); action()
            }
        }
        onToggleButtonsAtBottom?.let { action ->
            ListMenuItem(SamvexIcons.VerticalAlignBottom, stringResource(R.string.tab_menu_buttons_at_bottom), checked = buttonsAtBottom) {
                onDismiss(); action()
            }
        }
        onToggleTabsAtBottom?.let { action ->
            ListMenuItem(SamvexIcons.KeyboardDoubleArrowDown, stringResource(R.string.tab_menu_tabs_at_bottom), checked = tabsAtBottom) {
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
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.SelectAll, stringResource(R.string.tab_menu_select_all), checked = false) {
            onDismiss(); onSelectAll()
        }
        ListMenuItem(SamvexIcons.SwapHoriz, stringResource(R.string.tab_menu_invert_selection), checked = false) {
            onDismiss(); onInvertSelection()
        }
        ListMenuItem(SamvexIcons.Delete, stringResource(R.string.tab_menu_delete_selected), checked = false) {
            onDismiss(); onDeleteSelected()
        }
    }
}
