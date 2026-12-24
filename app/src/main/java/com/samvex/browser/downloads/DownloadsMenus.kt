package com.samvex.browser.downloads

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
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Abc, stringResource(R.string.downloads_sort_by_name), sortKey == DownloadSortKey.NAME) {
            onDismiss(); onSortByName()
        }
        ListMenuItem(SamvexIcons.DateRange, stringResource(R.string.downloads_sort_by_date), sortKey == DownloadSortKey.DATE) {
            onDismiss(); onSortByDate()
        }
        ListMenuItem(SamvexIcons.FormatSize, stringResource(R.string.downloads_sort_by_size), sortKey == DownloadSortKey.SIZE) {
            onDismiss(); onSortBySize()
        }
        ListMenuItem(SamvexIcons.SwapVert, stringResource(R.string.downloads_sort_by_status), sortKey == DownloadSortKey.STATUS) {
            onDismiss(); onSortByStatus()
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
fun DownloadsOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onResumeAll: () -> Unit,
    onPauseAll: () -> Unit,
    onSettings: () -> Unit,
    onGrabber: () -> Unit,
    onDownloadLog: (() -> Unit)? = null
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.PlayArrow, stringResource(R.string.downloads_resume_all), false) { onDismiss(); onResumeAll() }
        ListMenuItem(SamvexIcons.Pause, stringResource(R.string.downloads_pause_all), false) { onDismiss(); onPauseAll() }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.TravelExplore, stringResource(R.string.menu_grabber), false) { onDismiss(); onGrabber() }
        if (onDownloadLog != null) {
            ListMenuItem(SamvexIcons.BugReport, stringResource(R.string.download_log_title), false) { onDismiss(); onDownloadLog() }
        }
        ListMenuItem(SamvexIcons.Settings, stringResource(R.string.download_settings_title), false) { onDismiss(); onSettings() }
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
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.OpenInNew, stringResource(R.string.action_open), false) { onDismiss(); onOpen() }
        ListMenuItem(SamvexIcons.Share, stringResource(R.string.download_menu_share), false) { onDismiss(); onShare() }
        ListMenuItem(SamvexIcons.Folder, stringResource(R.string.download_menu_open_folder), false) { onDismiss(); onOpenFolder() }
        if (item.status == DownloadStatus.COMPLETE) {
            ListMenuItem(SamvexIcons.Edit, stringResource(R.string.download_menu_rename), false) { onDismiss(); onRename() }
        }
        ListMenuItem(SamvexIcons.Refresh, stringResource(R.string.download_menu_redownload), false) { onDismiss(); onRedownload() }
        ListMenuItem(SamvexIcons.Download, stringResource(R.string.download_menu_redownload_options), false) { onDismiss(); onRedownloadOptions() }
        if (item.status in DownloadStatus.NOT_FINISHED) {
            ListMenuItem(SamvexIcons.Tune, stringResource(R.string.download_menu_change_settings), false) { onDismiss(); onChangeSettings() }
        }
        if (item.status != DownloadStatus.COMPLETE && item.mega == null) {
            ListMenuItem(SamvexIcons.Link, stringResource(R.string.download_menu_update_link), false) { onDismiss(); onUpdateLink() }
            ListMenuItem(SamvexIcons.Language, stringResource(R.string.download_menu_update_link_in_browser), false) { onDismiss(); onUpdateLinkInBrowser() }
        }
        ListMenuItem(SamvexIcons.Delete, stringResource(R.string.download_menu_remove), false) { onDismiss(); onRemove() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_link), false) { onDismiss(); onCopyLink() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_filename), false) { onDismiss(); onCopyFilename() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_path), false) { onDismiss(); onCopyPath() }
        ListMenuItem(SamvexIcons.Info, stringResource(R.string.download_menu_properties), false) { onDismiss(); onProperties() }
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
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Refresh, stringResource(R.string.download_menu_redownload), false) { onDismiss(); onRedownload() }
        ListMenuItem(SamvexIcons.Delete, stringResource(R.string.download_menu_remove), false) { onDismiss(); onRemove() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_link), false) { onDismiss(); onCopyLink() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_filename), false) { onDismiss(); onCopyFilename() }
        ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.download_menu_copy_path), false) { onDismiss(); onCopyPath() }
    }
}
