package com.samvex.browser.grabber

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.samvex.browser.downloads.LibraryViewMode
import com.samvex.browser.downloads.LibraryViewModeDialog
import com.samvex.browser.ui.SamvexRadioButton
import com.samvex.browser.util.formatFileSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.samvex.browser.R
import com.samvex.browser.ui.AdaptiveWidthContainer
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.SamvexDropdownMenu
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexPrimaryButton
import com.samvex.browser.ui.listscreen.SamvexSearchField
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.listscreen.ListSortOrder
import com.samvex.browser.ui.theme.LocalSamvexColors
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private val WideLayoutMinWidth = 640.dp
private val SidePanelWidth = 320.dp
private val ResultsBottomPadding = 112.dp
private val MinSizeOptions = listOf(0L, 100L * 1024, 500L * 1024, 1024L * 1024, 5L * 1024 * 1024, 10L * 1024 * 1024)

internal class GrabberItemActions(
    val onPreviewMedia: (GrabberLink) -> Unit,
    val onCopyLinks: (List<GrabberLink>) -> Unit,
    val onShareLinks: (List<GrabberLink>) -> Unit,
    val onOpenInBrowser: (GrabberLink) -> Unit,
    val onDownloadLinks: (List<GrabberLink>) -> Unit
)

@Composable
internal fun GrabberScreen(
    state: GrabberUiState,
    session: GrabberSession,
    maxContentWidth: Dp?,
    onExit: () -> Unit,
    onRescan: () -> Unit,
    onCancelScan: () -> Unit,
    onDepthChange: (Int) -> Unit,
    onTypeToggle: (GrabberFileType) -> Unit,
    onFullNamesChange: (Boolean) -> Unit,
    onGroupByTypeChange: (Boolean) -> Unit,
    onHideDownloadedChange: (Boolean) -> Unit,
    onViewModeChange: (LibraryViewMode) -> Unit,
    onSubmitUrl: (String) -> Unit,
    onSaveCustom: (String) -> Unit,
    onDownload: () -> Unit,
    onAddPaused: () -> Unit,
    actions: GrabberItemActions
) {
    val colors = LocalSamvexColors.current
    BackHandler(enabled = state.isSearchMode) { state.closeSearch() }

    val onTypeClick: (GrabberFileType) -> Unit = { type ->
        if (type == GrabberFileType.CUSTOM) state.customDialogOpen = true else onTypeToggle(type)
    }

    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            GrabberToolbar(state, actions, onExit, onRescan, onFullNamesChange, onGroupByTypeChange, onHideDownloadedChange)
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val wide = maxWidth >= WideLayoutMinWidth
                AdaptiveWidthContainer(maxContentWidth) {
                    if (wide) {
                        Row(Modifier.fillMaxSize()) {
                            Column(
                                Modifier
                                    .width(SidePanelWidth)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                GrabberSourceCard(
                                    url = state.url,
                                    title = state.title,
                                    isIncognito = session.isIncognito,
                                    depth = state.depth,
                                    stacked = true,
                                    onEditUrl = { state.urlDialogOpen = true },
                                    onDepthChange = onDepthChange
                                )
                                GrabberTypeChips(state.enabledTypes, state.counts, wrap = true, onTypeClick = onTypeClick)
                            }
                            GrabberResults(
                                state, session, onViewModeChange, onRescan, onCancelScan, onDownload, onAddPaused,
                                Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            GrabberSourceCard(
                                url = state.url,
                                title = state.title,
                                isIncognito = session.isIncognito,
                                depth = state.depth,
                                stacked = false,
                                onEditUrl = { state.urlDialogOpen = true },
                                onDepthChange = onDepthChange,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                            GrabberTypeChips(
                                state.enabledTypes, state.counts, wrap = false, onTypeClick = onTypeClick,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            GrabberResults(
                                state, session, onViewModeChange, onRescan, onCancelScan, onDownload, onAddPaused,
                                Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.urlDialogOpen) {
        GrabberUrlDialog(
            initial = state.url,
            onDismiss = { state.urlDialogOpen = false },
            onSubmit = { url ->
                state.urlDialogOpen = false
                onSubmitUrl(url)
            }
        )
    }
    if (state.customDialogOpen) {
        GrabberCustomDialog(
            initial = state.customExtensions,
            onDismiss = { state.customDialogOpen = false },
            onSave = { extensions ->
                state.customDialogOpen = false
                onSaveCustom(extensions)
            }
        )
    }
    if (state.viewModeDialogOpen) {
        LibraryViewModeDialog(
            current = state.viewMode,
            onDismiss = { state.viewModeDialogOpen = false },
            onSelect = { mode ->
                state.viewModeDialogOpen = false
                if (state.groups.isNotEmpty()) state.pendingViewMode = mode else onViewModeChange(mode)
            }
        )
    }
    if (state.sizeDialogOpen) {
        GrabberMinSizeDialog(
            current = state.minSizeBytes,
            onDismiss = { state.sizeDialogOpen = false },
            onSelect = { bytes ->
                state.sizeDialogOpen = false
                state.minSizeBytes = bytes
            }
        )
    }
    state.itemSheetLink?.let { link ->
        val kind = state.previewKindOf(link)
        GrabberItemSheet(
            link = link,
            type = state.typeOf(link),
            canPreview = kind != null,
            selected = link.url in state.selected,
            onPreview = { state.openPreview(link, actions) },
            onToggleSelect = { state.toggleSelected(link.url) },
            onCopyLink = { actions.onCopyLinks(listOf(link)) },
            onShareLink = { actions.onShareLinks(listOf(link)) },
            onOpenInBrowser = { actions.onOpenInBrowser(link) },
            onDismiss = { state.itemSheetLink = null }
        )
    }
    state.textPreviewLink?.let { link ->
        GrabberTextPreviewDialog(link, session, state.url) { state.textPreviewLink = null }
    }
    state.viewerLink?.let { link ->
        GrabberImageViewer(
            state = state,
            session = session,
            initial = link,
            onDownload = { actions.onDownloadLinks(listOf(it)) },
            onDismiss = { state.viewerLink = null }
        )
    }
}

private fun GrabberUiState.openPreview(link: GrabberLink, actions: GrabberItemActions) {
    when (previewKindOf(link)) {
        GrabberPreviewKind.IMAGE -> viewerLink = link
        GrabberPreviewKind.VIDEO, GrabberPreviewKind.AUDIO -> actions.onPreviewMedia(link)
        GrabberPreviewKind.SUBTITLE -> textPreviewLink = link
        null -> Unit
    }
}

@Composable
private fun GrabberToolbar(
    state: GrabberUiState,
    actions: GrabberItemActions,
    onExit: () -> Unit,
    onRescan: () -> Unit,
    onFullNamesChange: (Boolean) -> Unit,
    onGroupByTypeChange: (Boolean) -> Unit,
    onHideDownloadedChange: (Boolean) -> Unit
) {
    val colors = LocalSamvexColors.current
    Surface(color = colors.background, modifier = Modifier.statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (state.isSearchMode) state.closeSearch() else onExit() }) {
                Icon(SamvexIcons.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
            }
            if (state.isSearchMode) {
                SamvexSearchField(
                    query = state.searchQuery,
                    onQueryChange = { state.searchQuery = it },
                    hint = stringResource(R.string.grabber_search_hint),
                    onClose = { state.closeSearch() }
                )
            } else {
                Text(
                    text = stringResource(R.string.grabber_title),
                    color = colors.onSurface,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
                IconButton(onClick = { state.isSearchMode = true }) {
                    Icon(SamvexIcons.Search, contentDescription = stringResource(R.string.downloads_search), tint = colors.iconTint)
                }
                Box {
                    IconButton(onClick = { state.sortMenuOpen = true }) {
                        Icon(SamvexIcons.Sort, contentDescription = stringResource(R.string.downloads_sort), tint = colors.iconTint)
                    }
                    GrabberSortMenu(state)
                }
                Box {
                    IconButton(onClick = { state.overflowMenuOpen = true }) {
                        Icon(SamvexIcons.MoreVert, contentDescription = stringResource(R.string.downloads_overflow_menu_desc), tint = colors.iconTint)
                    }
                    GrabberOverflowMenu(state, actions, onRescan, onFullNamesChange, onGroupByTypeChange, onHideDownloadedChange)
                }
            }
        }
    }
}

@Composable
private fun GrabberSortMenu(state: GrabberUiState) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(expanded = state.sortMenuOpen, onDismissRequest = { state.sortMenuOpen = false }) {
        ListMenuItem(SamvexIcons.FormatListNumbered, stringResource(R.string.grabber_sort_found), state.sortKey == GrabberSortKey.FOUND) {
            state.sortMenuOpen = false
            state.sortKey = GrabberSortKey.FOUND
            state.sortOrder = ListSortOrder.ASCENDING
        }
        ListMenuItem(SamvexIcons.Abc, stringResource(R.string.downloads_sort_by_name), state.sortKey == GrabberSortKey.NAME) {
            state.sortMenuOpen = false
            state.sortKey = GrabberSortKey.NAME
            state.sortOrder = ListSortOrder.ASCENDING
        }
        ListMenuItem(SamvexIcons.FormatSize, stringResource(R.string.downloads_sort_by_size), state.sortKey == GrabberSortKey.SIZE) {
            state.sortMenuOpen = false
            state.sortKey = GrabberSortKey.SIZE
            state.sortOrder = ListSortOrder.DESCENDING
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.ArrowUpward, stringResource(R.string.history_sort_ascending), state.sortOrder == ListSortOrder.ASCENDING) {
            state.sortMenuOpen = false
            state.sortOrder = ListSortOrder.ASCENDING
        }
        ListMenuItem(SamvexIcons.ArrowDownward, stringResource(R.string.history_sort_descending), state.sortOrder == ListSortOrder.DESCENDING) {
            state.sortMenuOpen = false
            state.sortOrder = ListSortOrder.DESCENDING
        }
    }
}

@Composable
private fun GrabberOverflowMenu(
    state: GrabberUiState,
    actions: GrabberItemActions,
    onRescan: () -> Unit,
    onFullNamesChange: (Boolean) -> Unit,
    onGroupByTypeChange: (Boolean) -> Unit,
    onHideDownloadedChange: (Boolean) -> Unit
) {
    val colors = LocalSamvexColors.current
    fun close() {
        state.overflowMenuOpen = false
    }
    SamvexDropdownMenu(expanded = state.overflowMenuOpen, onDismissRequest = ::close) {
        ListMenuItem(SamvexIcons.GridView, stringResource(R.string.downloads_view_mode), false) {
            close()
            state.viewModeDialogOpen = true
        }
        ListMenuItem(SamvexIcons.Layers, stringResource(R.string.grabber_menu_group_by_type), state.groupByType) {
            close()
            onGroupByTypeChange(!state.groupByType)
        }
        ListMenuItem(SamvexIcons.Title, stringResource(R.string.grabber_menu_full_names), state.showFullNames) {
            close()
            onFullNamesChange(!state.showFullNames)
        }
        ListMenuItem(SamvexIcons.FilterAlt, stringResource(R.string.grabber_menu_min_size), state.minSizeBytes > 0L) {
            close()
            state.sizeDialogOpen = true
        }
        ListMenuItem(SamvexIcons.DownloadDone, stringResource(R.string.grabber_menu_hide_downloaded), state.hideDownloaded) {
            close()
            onHideDownloadedChange(!state.hideDownloaded)
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.SelectAll, stringResource(R.string.history_select_all), false) {
            close()
            state.selectAllVisible()
        }
        ListMenuItem(SamvexIcons.Deselect, stringResource(R.string.history_deselect_all), false) {
            close()
            state.clearSelection()
        }
        ListMenuItem(SamvexIcons.Cached, stringResource(R.string.grabber_menu_invert_selection), false) {
            close()
            state.invertSelection()
        }
        if (state.selected.isNotEmpty()) {
            ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.grabber_menu_copy_links), false) {
                close()
                actions.onCopyLinks(state.selectedLinks)
            }
            ListMenuItem(SamvexIcons.Share, stringResource(R.string.grabber_menu_share_links), false) {
                close()
                actions.onShareLinks(state.selectedLinks)
            }
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.Refresh, stringResource(R.string.grabber_menu_rescan), false) {
            close()
            onRescan()
        }
    }
}

@Composable
private fun GrabberMinSizeDialog(current: Long, onDismiss: () -> Unit, onSelect: (Long) -> Unit) {
    val colors = LocalSamvexColors.current
    SamvexDialog(title = stringResource(R.string.grabber_menu_min_size), onDismiss = onDismiss) {
        MinSizeOptions.forEach { bytes ->
            val selected = bytes == current
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) colors.primary.copy(alpha = 0.10f) else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(bytes) }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SamvexRadioButton(selected = selected)
                Text(
                    text = if (bytes == 0L) stringResource(R.string.grabber_min_size_any) else formatFileSize(bytes),
                    color = colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
        Text(
            stringResource(R.string.grabber_min_size_hint),
            color = colors.secondaryText,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)
        )
    }
}

@Composable
private fun GrabberResults(
    state: GrabberUiState,
    session: GrabberSession,
    onViewModeChange: (LibraryViewMode) -> Unit,
    onRescan: () -> Unit,
    onCancelScan: () -> Unit,
    onDownload: () -> Unit,
    onAddPaused: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSamvexColors.current
    val navigationBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(modifier) {
        Column(Modifier.fillMaxSize()) {
            if (state.scanning) GrabberScanStatus(state, onCancelScan)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.url.isBlank() -> GrabberMessage(
                        icon = SamvexIcons.TravelExplore,
                        title = stringResource(R.string.grabber_start_title),
                        hint = stringResource(R.string.grabber_start_hint),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        SamvexPrimaryButton(
                            text = stringResource(R.string.grabber_start_action),
                            onClick = { state.urlDialogOpen = true },
                            backgroundColor = colors.primary,
                            textColor = colors.onPrimary,
                            modifier = Modifier.widthIn(max = 280.dp)
                        )
                    }
                    state.groups.isNotEmpty() -> GrabberLibrary(
                        state = state,
                        session = session,
                        bottomPadding = navigationBottom + ResultsBottomPadding,
                        onViewModeChange = onViewModeChange,
                        onItemMenu = { state.itemSheetLink = it }
                    )
                    state.scanning -> Unit
                    state.failed -> GrabberMessage(
                        icon = SamvexIcons.CloudOff,
                        title = stringResource(R.string.grabber_error_title),
                        hint = stringResource(R.string.grabber_error_hint),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        SamvexPrimaryButton(
                            text = stringResource(R.string.grabber_menu_rescan),
                            onClick = onRescan,
                            backgroundColor = colors.primary,
                            textColor = colors.onPrimary,
                            modifier = Modifier.widthIn(max = 280.dp)
                        )
                    }
                    state.links.isNotEmpty() -> GrabberMessage(
                        icon = SamvexIcons.FilterListOff,
                        title = stringResource(R.string.grabber_no_match_title),
                        hint = stringResource(if (state.hasActiveFilters) R.string.grabber_no_match_filters_hint else R.string.grabber_no_match_hint),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> GrabberMessage(
                        icon = SamvexIcons.SearchOff,
                        title = stringResource(R.string.grabber_empty_title),
                        hint = stringResource(R.string.grabber_empty_hint),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
        GrabberSelectionBar(
            visible = state.selectedLinks.isNotEmpty(),
            count = state.selectedLinks.size,
            bytes = state.selectedBytes,
            onDownload = onDownload,
            onAddPaused = onAddPaused,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun GrabberScanStatus(state: GrabberUiState, onCancel: () -> Unit) {
    val colors = LocalSamvexColors.current
    val total = state.pagesTotal.coerceAtLeast(1)
    val current = (state.pagesScanned + 1).coerceAtMost(total)
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.grabber_scan_status, current, total, state.links.size),
                color = colors.secondaryText,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.action_cancel), color = colors.primary, fontWeight = FontWeight.Medium)
            }
        }
        if (state.pagesTotal > 1) {
            LinearProgressIndicator(
                progress = { state.pagesScanned.toFloat() / state.pagesTotal },
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                color = colors.primary,
                trackColor = colors.divider
            )
        } else {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                color = colors.primary,
                trackColor = colors.divider
            )
        }
    }
}

private fun normalizeGrabberUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
    val candidate = if (trimmed.contains("://")) trimmed else "https://$trimmed"
    return candidate.toHttpUrlOrNull()?.toString()
}

@Composable
private fun GrabberUrlDialog(initial: String, onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    var invalid by remember { mutableStateOf(false) }
    val errorText: (@Composable () -> Unit)? = if (invalid) {
        { Text(stringResource(R.string.grabber_url_invalid)) }
    } else null
    SamvexDialog(
        title = stringResource(R.string.grabber_url_dialog_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.grabber_action_scan),
                onPositive = {
                    val normalized = normalizeGrabberUrl(text)
                    if (normalized == null) invalid = true else onSubmit(normalized)
                }
            )
        }
    ) {
        SamvexOutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                invalid = false
            },
            singleLine = true,
            isError = invalid,
            placeholder = { Text(stringResource(R.string.grabber_url_example)) },
            supportingText = errorText,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun GrabberCustomDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    SamvexDialog(
        title = stringResource(R.string.grabber_custom_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.action_save),
                onPositive = { onSave(text) }
            )
        }
    ) {
        SamvexOutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            placeholder = { Text(stringResource(R.string.grabber_custom_example)) },
            supportingText = { Text(stringResource(R.string.grabber_custom_support)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
