package com.samvex.browser.userscripts

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownMenu

import com.samvex.browser.R

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons

@Composable
fun UserScriptActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Update, stringResource(R.string.user_scripts_check_update_active), false) { onDismiss(); onCheckUpdateActive() }
        ListMenuItem(SamvexIcons.Update, stringResource(R.string.user_scripts_check_update_all), false) { onDismiss(); onCheckUpdateAll() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.RestartAlt, stringResource(R.string.user_scripts_force_update_active), false) { onDismiss(); onForceUpdateActive() }
        ListMenuItem(SamvexIcons.RestartAlt, stringResource(R.string.user_scripts_force_update_all), false) { onDismiss(); onForceUpdateAll() }
    }
}

@Composable
fun UserScriptItemOptionsMenu(
    expanded: Boolean,
    isLocal: Boolean,
    onDismiss: () -> Unit,
    onCheckUpdate: () -> Unit,
    onForceUpdate: () -> Unit,
    onRemove: () -> Unit,
    onCopyName: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        if (!isLocal) {
            ListMenuItem(SamvexIcons.Update, stringResource(R.string.filter_list_menu_check_update), false) { onDismiss(); onCheckUpdate() }
            ListMenuItem(SamvexIcons.RestartAlt, stringResource(R.string.filter_list_menu_force_update), false) { onDismiss(); onForceUpdate() }
            HorizontalDivider(color = colors.divider)
        }
        ListMenuItem(SamvexIcons.Delete, stringResource(R.string.filter_list_menu_remove), false) { onDismiss(); onRemove() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.filter_list_menu_copy_name), false) { onDismiss(); onCopyName() }
        if (!isLocal) {
            ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.user_scripts_menu_copy_link), false) { onDismiss(); onCopyLink() }
            ListMenuItem(SamvexIcons.Share, stringResource(R.string.user_scripts_menu_share_link), false) { onDismiss(); onShareLink() }
        }
    }
}
