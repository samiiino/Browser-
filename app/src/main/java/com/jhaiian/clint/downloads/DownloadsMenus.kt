package com.jhaiian.clint.downloads
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import com.jhaiian.clint.ui.ClintDropdownMenu

import com.jhaiian.clint.R

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.jhaiian.clint.ui.listscreen.ListMenuItem
import com.jhaiian.clint.ui.listscreen.ListSortOrder
import com.jhaiian.clint.ui.theme.LocalClintColors
import androidx.compose.material.icons.Icons

@Composable
fun DownloadsSortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sortKey: DownloadSortKey,
    sortOrder: ListSortOrder,
    onSortByName: () -> Unit,
    onSortByDate: () -> Unit,
    onSortBySize: () -> Unit,
    onSortByStatus: () -> Unit,
    onSortAscending: () -> Unit,
    onSortDescending: () -> Unit
) {
    val colors = LocalClintColors.current
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.Abc, stringResource(R.string.downloads_sort_by_name), sortKey == DownloadSortKey.NAME) {
            onDismiss(); onSortByName()
        }
        ListMenuItem(Icons.Outlined.DateRange, stringResource(R.string.downloads_sort_by_date), sortKey == DownloadSortKey.DATE) {
            onDismiss(); onSortByDate()
        }
        ListMenuItem(Icons.Outlined.FormatSize, stringResource(R.string.downloads_sort_by_size), sortKey == DownloadSortKey.SIZE) {
            onDismiss(); onSortBySize()
        }
        ListMenuItem(Icons.Outlined.SwapVert, stringResource(R.string.downloads_sort_by_status), sortKey == DownloadSortKey.STATUS) {
            onDismiss(); onSortByStatus()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(Icons.Outlined.ArrowUpward, stringResource(R.string.history_sort_ascending), sortOrder == ListSortOrder.ASCENDING) {
            onDismiss(); onSortAscending()
        }
        ListMenuItem(Icons.Outlined.ArrowDownward, stringResource(R.string.history_sort_descending), sortOrder == ListSortOrder.DESCENDING) {
            onDismiss(); onSortDescending()
        }
    }
}

@Composable
fun DownloadsOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onResumeAll: () -> Unit,
    onPauseAll: () -> Unit,
    onSettings: () -> Unit,
    onGrabber: () -> Unit,
    onDownloadLog: (() -> Unit)? = null
) {
    val colors = LocalClintColors.current
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.PlayArrow, stringResource(R.string.downloads_resume_all), false) { onDismiss(); onResumeAll() }
        ListMenuItem(Icons.Outlined.Pause, stringResource(R.string.downloads_pause_all), false) { onDismiss(); onPauseAll() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(Icons.Outlined.TravelExplore, stringResource(R.string.menu_grabber), false) { onDismiss(); onGrabber() }
        if (onDownloadLog != null) {
            ListMenuItem(Icons.Outlined.BugReport, stringResource(R.string.download_log_title), false) { onDismiss(); onDownloadLog() }
        }
        ListMenuItem(Icons.Outlined.Settings, stringResource(R.string.download_settings_title), false) { onDismiss(); onSettings() }
    }
}

data class DownloadItemActions(
    val onOpen: (DownloadItem) -> Unit,
    val onShare: (DownloadItem) -> Unit,
    val onOpenFolder: (DownloadItem) -> Unit,
    val onRename: (DownloadItem) -> Unit,
    val onRedownload: (DownloadItem) -> Unit,
    val onRedownloadOptions: (DownloadItem) -> Unit,
    val onChangeSettings: (DownloadItem) -> Unit,
    val onUpdateLink: (DownloadItem) -> Unit,
    val onUpdateLinkInBrowser: (DownloadItem) -> Unit,
    val onRemove: (DownloadItem) -> Unit,
    val onCopyLink: (DownloadItem) -> Unit,
    val onCopyFilename: (DownloadItem) -> Unit,
    val onCopyPath: (DownloadItem) -> Unit,
    val onProperties: (DownloadItem) -> Unit,
    val onPlayWithLucky: (DownloadItem) -> Unit = {}
)

@Composable
fun DownloadItemOptionsMenu(
    expanded: Boolean,
    item: DownloadItem,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onOpenFolder: () -> Unit,
    onRename: () -> Unit,
    onRedownload: () -> Unit,
    onRedownloadOptions: () -> Unit,
    onChangeSettings: () -> Unit,
    onUpdateLink: () -> Unit,
    onUpdateLinkInBrowser: () -> Unit,
    onRemove: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyFilename: () -> Unit,
    onCopyPath: () -> Unit,
    onProperties: () -> Unit
) {
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.AutoMirrored.Outlined.OpenInNew, stringResource(R.string.action_open), false) { onDismiss(); onOpen() }
        ListMenuItem(Icons.Outlined.Share, stringResource(R.string.download_menu_share), false) { onDismiss(); onShare() }
        ListMenuItem(Icons.Outlined.Folder, stringResource(R.string.download_menu_open_folder), false) { onDismiss(); onOpenFolder() }
        if (item.status == DownloadStatus.COMPLETE) {
            ListMenuItem(Icons.Outlined.Edit, stringResource(R.string.download_menu_rename), false) { onDismiss(); onRename() }
        }
        ListMenuItem(Icons.Outlined.Refresh, stringResource(R.string.download_menu_redownload), false) { onDismiss(); onRedownload() }
        ListMenuItem(Icons.Outlined.Download, stringResource(R.string.download_menu_redownload_options), false) { onDismiss(); onRedownloadOptions() }
        if (item.status in DownloadStatus.NOT_FINISHED) {
            ListMenuItem(Icons.Outlined.Tune, stringResource(R.string.download_menu_change_settings), false) { onDismiss(); onChangeSettings() }
        }
        if (item.status != DownloadStatus.COMPLETE && item.mega == null) {
            ListMenuItem(Icons.Outlined.Link, stringResource(R.string.download_menu_update_link), false) { onDismiss(); onUpdateLink() }
            ListMenuItem(Icons.Outlined.Language, stringResource(R.string.download_menu_update_link_in_browser), false) { onDismiss(); onUpdateLinkInBrowser() }
        }
        ListMenuItem(Icons.Outlined.Delete, stringResource(R.string.download_menu_remove), false) { onDismiss(); onRemove() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_link), false) { onDismiss(); onCopyLink() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_filename), false) { onDismiss(); onCopyFilename() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_path), false) { onDismiss(); onCopyPath() }
        ListMenuItem(Icons.Outlined.Info, stringResource(R.string.download_menu_properties), false) { onDismiss(); onProperties() }
    }
}

@Composable
fun DownloadsMultiItemOptionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onRedownload: () -> Unit,
    onRemove: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyFilename: () -> Unit,
    onCopyPath: () -> Unit
) {
    ClintDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(Icons.Outlined.Refresh, stringResource(R.string.download_menu_redownload), false) { onDismiss(); onRedownload() }
        ListMenuItem(Icons.Outlined.Delete, stringResource(R.string.download_menu_remove), false) { onDismiss(); onRemove() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_link), false) { onDismiss(); onCopyLink() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_filename), false) { onDismiss(); onCopyFilename() }
        ListMenuItem(Icons.Outlined.ContentCopy, stringResource(R.string.download_menu_copy_path), false) { onDismiss(); onCopyPath() }
    }
}
