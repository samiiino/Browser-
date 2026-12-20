package com.jhaiian.clint.blocker
import androidx.compose.material.icons.outlined.Cached
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Update
import com.jhaiian.clint.ui.ClintDropdownMenu

import com.jhaiian.clint.R

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.jhaiian.clint.ui.listscreen.ListMenuItem
import com.jhaiian.clint.ui.theme.LocalClintColors
import androidx.compose.material.icons.Icons

@Composable
fun WebsiteBlockerActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit,
    onRecompile: () -> Unit
) {
    val colors = LocalClintColors.current
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.Update, stringResource(R.string.filter_list_check_update_active), false) { onDismiss(); onCheckUpdateActive() }
        ListMenuItem(Icons.Outlined.Update, stringResource(R.string.filter_list_check_update_all), false) { onDismiss(); onCheckUpdateAll() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(Icons.Outlined.RestartAlt, stringResource(R.string.filter_list_force_update_active), false) { onDismiss(); onForceUpdateActive() }
        ListMenuItem(Icons.Outlined.RestartAlt, stringResource(R.string.filter_list_force_update_all), false) { onDismiss(); onForceUpdateAll() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(Icons.Outlined.Cached, stringResource(R.string.website_blocker_menu_recompile), false) { onDismiss(); onRecompile() }
    }
}
