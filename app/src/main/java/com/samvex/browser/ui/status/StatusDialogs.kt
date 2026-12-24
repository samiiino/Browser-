package com.samvex.browser.ui.status

import com.samvex.browser.ui.icons.SamvexIcons

import com.samvex.browser.ui.SamvexDropdownMenu
import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.LocalSamvexColors

data class UpdateProgressUi(
    val title: String,
    val totalCount: Int,
    val processedCount: Int = 0,
    val statusText: String = "",
    val currentListName: String = ""
)

data class UpdateResultUi(
    val title: String,
    val message: String,
    val onCompile: (() -> Unit)? = null
)

fun formatElapsedSeconds(totalSeconds: Long): String {
    val m = totalSeconds / 60L
    val s = totalSeconds % 60L
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> "${count / 1_000_000L}M"
    count >= 1_000L -> "${count / 1_000L}k"
    else -> count.toString()
}

@Composable
fun UpdateProgressDialog(progress: UpdateProgressUi?, onCancel: () -> Unit) {
    if (progress == null) return
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = progress.title,
        onDismiss = {},
        cancelable = false,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onCancel)
            }
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            LinearProgressIndicator(
                progress = { progress.processedCount.toFloat() / progress.totalCount.toFloat().coerceAtLeast(1f) },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.surfaceVariant
            )
            Text(
                stringResource(R.string.filter_list_update_progress_counter, progress.processedCount, progress.totalCount),
                color = colors.onSurface, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp)
            )
            Text(progress.statusText, color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            if (progress.currentListName.isNotEmpty()) {
                Text(progress.currentListName, color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
fun UpdateResultDialog(result: UpdateResultUi?, onDismiss: () -> Unit) {
    if (result == null) return
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = result.title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                if (result.onCompile != null) {
                    SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onDismiss)
                    SamvexDialogButton(stringResource(R.string.shared_back_dialog_compile)) { onDismiss(); result.onCompile.invoke() }
                } else {
                    SamvexDialogButton(stringResource(R.string.action_ok), onClick = onDismiss)
                }
            }
        }
    ) {
        Text(result.message, color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}

@Composable
fun FilterListItemOptionsMenu(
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
            ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.filter_list_menu_copy_link), false) { onDismiss(); onCopyLink() }
            ListMenuItem(SamvexIcons.Share, stringResource(R.string.filter_list_menu_share_link), false) { onDismiss(); onShareLink() }
        }
    }
}
