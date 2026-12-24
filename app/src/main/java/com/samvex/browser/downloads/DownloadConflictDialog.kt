package com.samvex.browser.downloads

import com.samvex.browser.ui.icons.SamvexIcons

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.browser.sheets.ActionSheetRow
import com.samvex.browser.settings.downloads.DownloadSettingsKeys
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogCancelFooter
import androidx.compose.material.icons.Icons
import com.samvex.browser.util.get

data class DownloadConflictDialogRequest(
    val onAddDuplicate: () -> Unit,
    val onOverride: () -> Unit,
    val onRename: () -> Unit,
    val onUpdateLink: (() -> Unit)? = null
)

internal fun hasUnfinishedDownloadNamed(filename: String): Boolean =
    SamvexDownloadManager.downloadsFlow.value.any { it.status in DownloadStatus.NOT_FINISHED && it.filename == filename }

internal fun resolveDownloadConflict(
    context: Context,
    existingFinished: Boolean,
    request: DownloadConflictDialogRequest
): DownloadConflictDialogRequest? {
    if (!existingFinished) return request
    val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    return when (prefs[DownloadSettingsKeys.DUPLICATE_HANDLING]) {
        DownloadSettingsKeys.DUPLICATE_ADD -> {
            request.onAddDuplicate()
            null
        }
        DownloadSettingsKeys.DUPLICATE_OVERWRITE -> {
            request.onOverride()
            null
        }
        else -> request
    }
}

@Composable
internal fun DownloadConflictDialog(request: DownloadConflictDialogRequest, onDismiss: () -> Unit) {
    SamvexDialog(
        title = stringResource(R.string.download_conflict_title),
        onDismiss = onDismiss,
        footer = { SamvexDialogCancelFooter(onDismiss) }
    ) {
        request.onUpdateLink?.let { onUpdateLink ->
            ActionSheetRow(SamvexIcons.Link, stringResource(R.string.download_conflict_update_link)) { onDismiss(); onUpdateLink() }
        }
        ActionSheetRow(SamvexIcons.Download, stringResource(R.string.download_conflict_add_duplicate)) { onDismiss(); request.onAddDuplicate() }
        ActionSheetRow(SamvexIcons.Save, stringResource(R.string.download_conflict_override)) { onDismiss(); request.onOverride() }
        ActionSheetRow(SamvexIcons.FormatSize, stringResource(R.string.download_conflict_rename)) { onDismiss(); request.onRename() }
    }
}
