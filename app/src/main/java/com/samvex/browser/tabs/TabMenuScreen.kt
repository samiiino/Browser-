package com.samvex.browser.tabs

import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.delegates.closeTabsWithUndo
import com.samvex.browser.browser.delegates.createTabGroupWithNewTab
import com.samvex.browser.browser.delegates.onTabGroupsChanged
import com.samvex.browser.browser.delegates.openNewTabInGroup
import com.samvex.browser.browser.delegates.saveTabs
import com.samvex.browser.browser.delegates.toggleTabMute
import com.samvex.browser.ui.showSamvexTwoActionSnackbar
import com.samvex.browser.ui.showSamvexSnackbar
import com.samvex.browser.ui.UNDO_SNACKBAR_TIMEOUT_MS
import com.samvex.browser.ui.SamvexDialog
import androidx.compose.foundation.clickable
import com.samvex.browser.ui.theme.LocalSamvexColors
import android.content.Intent
import androidx.preference.PreferenceManager
import com.samvex.browser.profiles.ProfilePickerDialog
import com.samvex.browser.profiles.ProfileRepository
import com.samvex.browser.profiles.ProfilesActivity

private val GridEdgePadding = 3.dp
private val CellPadding = 3.dp
private val CellMinWidth = 230.dp
private val ListCellMinWidth = 340.dp
private const val PREF_TAB_MENU_LIST_VIEW = "tab_menu_list_view"
private const val PREF_TAB_MENU_BUTTONS_AT_BOTTOM = "tab_menu_buttons_at_bottom"
private const val PREF_TAB_MENU_TABS_AT_BOTTOM = "tab_menu_tabs_at_bottom"
private val GroupCorner = 22.dp

private sealed class TabGroupEditorRequest {
    data class CreateWithNewTab(val isIncognito: Boolean) : TabGroupEditorRequest()
    data class CreateFromTabs(val tabIds: List<String>) : TabGroupEditorRequest()
    data class Edit(val group: TabGroup) : TabGroupEditorRequest()
}

@Composable
fun TabMenuScreen(activity: MainActivity, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    val density = LocalDensity.current
    val tabManager = activity.tabManager
    val uiState = remember { TabMenuUiState() }
    val tabs = remember { mutableStateListOf<TabPreview>().apply { addAll(tabManager.previews()) } }
    val groups = remember { mutableStateListOf<TabGroup>().apply { addAll(tabManager.groups) } }
    var activeTabId by remember { mutableStateOf(tabManager.activeTab?.id) }
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    var showGroupBar by remember { mutableStateOf(prefs.getBoolean(TabGroupPrefs.PREF_SHOW_GROUP_BAR, true)) }
    val groupsEnabled = remember { TabGroupPrefs.isEnabled(prefs) }
    var editorRequest by remember { mutableStateOf<TabGroupEditorRequest?>(null) }
    var showMovePicker by remember { mutableStateOf(false) }
    var showRecentlyClosed by remember { mutableStateOf(false) }
    var scrollToGroupId by remember { mutableStateOf<String?>(null) }
    var openGroupId by remember { mutableStateOf<String?>(null) }
    var trayFilter by remember {
        mutableStateOf(if (tabManager.activeTab?.isIncognito == true) TrayFilter.INCOGNITO else TrayFilter.NORMAL)
    }
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var listView by remember { mutableStateOf(prefs.getBoolean(PREF_TAB_MENU_LIST_VIEW, false)) }
    var buttonsAtBottom by remember { mutableStateOf(prefs.getBoolean(PREF_TAB_MENU_BUTTONS_AT_BOTTOM, false)) }
    var tabsAtBottom by remember { mutableStateOf(prefs.getBoolean(PREF_TAB_MENU_TABS_AT_BOTTOM, false)) }
    val hasDuplicates by remember { derivedStateOf { duplicateTabIds(tabs, activeTabId).isNotEmpty() } }

    fun closeSearch() {
        searchActive = false
        searchQuery = ""
    }

    fun syncFromManager() {
        tabs.clear(); tabs.addAll(tabManager.previews())
        groups.clear(); groups.addAll(tabManager.groups)
        activeTabId = tabManager.activeTab?.id
        uiState.retainExisting(tabs.map { it.id })
        if (uiState.selectionMode && uiState.selectedIds.isEmpty() && tabs.isEmpty()) uiState.exitSelectionMode()
    }

    fun commitGroups(change: TabManager.() -> Unit) {
        tabManager.change()
        activity.onTabGroupsChanged()
        syncFromManager()
    }

    val focusGroupId = remember {
        val requested = activity.uiState.tabMenuFocusGroupId
        activity.uiState.tabMenuFocusGroupId = null
        if (requested != null && tabManager.group(requested)?.collapsed == true) {
            tabManager.updateGroup(requested) { it.copy(collapsed = false) }
            groups.clear(); groups.addAll(tabManager.groups)
            activity.saveTabs()
        }
        requested
    }

    LaunchedEffect(activity.uiState.tabsRevision) { syncFromManager() }

    fun openTab(tabId: String) {
        val idx = tabManager.indexOf(tabId)
        if (idx < 0) return
        activity.onTabSelected(idx)
        onDismiss()
    }

    fun closeTabs(ids: List<String>, message: String? = null) {
        if (ids.isEmpty()) return
        val closingAll = ids.toSet().containsAll(tabs.map { it.id })
        activity.closeTabsWithUndo(
            ids,
            message ?: activity.resources.getQuantityString(R.plurals.tab_menu_closed_tabs, ids.size, ids.size)
        )
        if (closingAll) { onDismiss(); return }
        syncFromManager()
    }

    fun toggleCollapsed(group: TabGroup) {
        commitGroups { updateGroup(group.id) { it.copy(collapsed = !it.collapsed) } }
    }

    fun revealGroup(groupId: String) {
        if (tabManager.group(groupId)?.collapsed == true) {
            commitGroups { updateGroup(groupId) { it.copy(collapsed = false) } }
        }
        scrollToGroupId = groupId
    }

    fun setAllCollapsed(collapsed: Boolean) {
        val groupIds = groups.map { it.id }
        commitGroups { groupIds.forEach { id -> updateGroup(id) { it.copy(collapsed = collapsed) } } }
    }

    BackHandler {
        when {
            uiState.selectionMode -> uiState.exitSelectionMode()
            searchActive -> closeSearch()
            openGroupId != null -> openGroupId = null
            else -> onDismiss()
        }
    }

    var showSortDialog by remember { mutableStateOf(false) }

    fun undoArrangement(
        previousOrder: List<String>,
        previousAssignments: Map<String, String?>,
        previousGroups: List<TabGroup>
    ) {
        commitGroups {
            previousGroups.forEach { restoreGroup(it) }
            val currentIds = this.tabs.map { it.id }
            val currentSet = currentIds.toSet()
            val previousSet = previousOrder.toSet()
            applyArrangement(previousOrder.filter { it in currentSet } + currentIds.filter { it !in previousSet }, previousAssignments)
        }
    }

    fun sortTabsWithUndo(mode: TabSortMode) {
        val previousOrder = tabManager.tabs.map { it.id }
        val previousAssignments = tabManager.tabs.associate { it.id to it.groupId }
        val previousGroups = tabManager.groups.toList()
        commitGroups { sortTabs(mode) }
        activity.showSamvexSnackbar(
            message = activity.getString(R.string.tab_menu_tabs_sorted),
            actionLabel = activity.getString(R.string.action_undo),
            timeoutMs = UNDO_SNACKBAR_TIMEOUT_MS
        ) { undoArrangement(previousOrder, previousAssignments, previousGroups) }
    }

    fun groupBySiteWithUndo() {
        val previousOrder = tabManager.tabs.map { it.id }
        val previousAssignments = tabManager.tabs.associate { it.id to it.groupId }
        val previousGroups = tabManager.groups.toList()
        var created = 0
        commitGroups { created = groupBySite() }
        if (created > 0) {
            activity.showSamvexSnackbar(
                message = activity.resources.getQuantityString(R.plurals.tab_menu_grouped_by_site, created, created),
                actionLabel = activity.getString(R.string.action_undo),
                timeoutMs = UNDO_SNACKBAR_TIMEOUT_MS
            ) { undoArrangement(previousOrder, previousAssignments, previousGroups) }
        } else {
            activity.showSamvexSnackbar(message = activity.getString(R.string.tab_menu_nothing_to_group))
        }
    }

    if (showSortDialog) {
        SamvexDialog(
            title = stringResource(R.string.tab_menu_sort_tabs),
            onDismiss = { showSortDialog = false }
        ) {
            listOf(
                TabSortMode.LAST_USED to R.string.tab_sort_last_used,
                TabSortMode.SITE to R.string.tab_sort_site,
                TabSortMode.TITLE to R.string.tab_sort_title
            ).forEach { (mode, label) ->
                Text(
                    stringResource(label),
                    color = colors.onSurface,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSortDialog = false; sortTabsWithUndo(mode) }
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }
        }
    }

    var showProfilePicker by remember { mutableStateOf(false) }
    if (showProfilePicker) {
        ProfilePickerDialog(
            profiles = remember { ProfileRepository.all(activity) },
            onPick = { id -> showProfilePicker = false; activity.onSwitchProfile(id); onDismiss() },
            selectedId = activity.tabManager.activeProfileId,
            onManage = {
                showProfilePicker = false
                activity.startActivity(Intent(activity, ProfilesActivity::class.java))
                onDismiss()
            },
            onDismiss = { showProfilePicker = false }
        )
    }

    if (showRecentlyClosed) {
        RecentlyClosedSheet(activity, onDismiss = { showRecentlyClosed = false }, onReopened = onDismiss)
    }

    editorRequest?.let { request ->
        val usedColors = groups.map { it.color }
        val initialName = when (request) {
            is TabGroupEditorRequest.Edit -> request.group.name
            is TabGroupEditorRequest.CreateFromTabs -> remember(request) {
                suggestGroupName(request.tabIds.mapNotNull { id -> tabs.firstOrNull { it.id == id }?.url?.takeIf { url -> url.isNotEmpty() } })
            }
            is TabGroupEditorRequest.CreateWithNewTab -> ""
        }
        val initialColor = when (request) {
            is TabGroupEditorRequest.Edit -> request.group.color
            else -> TabGroupColor.next(usedColors)
        }
        TabGroupEditorDialog(
            title = stringResource(if (request is TabGroupEditorRequest.Edit) R.string.tab_group_edit_title else R.string.tab_group_new),
            positiveLabel = stringResource(if (request is TabGroupEditorRequest.Edit) R.string.action_save else R.string.tab_group_create),
            initialName = initialName,
            initialColor = initialColor,
            onDismiss = { editorRequest = null },
            onConfirm = { name, color ->
                editorRequest = null
                when (request) {
                    is TabGroupEditorRequest.Edit -> commitGroups { updateGroup(request.group.id) { it.copy(name = name, color = color) } }
                    is TabGroupEditorRequest.CreateFromTabs -> {
                        var createdId: String? = null
                        commitGroups { createdId = createGroup(name, color, request.tabIds)?.id }
                        uiState.exitSelectionMode()
                        createdId?.let { scrollToGroupId = it }
                    }
                    is TabGroupEditorRequest.CreateWithNewTab -> {
                        activity.createTabGroupWithNewTab(name, color, request.isIncognito)
                        onDismiss()
                    }
                }
            }
        )
    }

    if (showMovePicker) {
        val selected = uiState.selectedIds.toList()
        val selectedModes = tabs.filter { it.id in selected }.map { it.isIncognito }.toSet()
        val candidates = visibleGroups(tabs, groups).filter { it.isIncognito in selectedModes }
        TabGroupPickerDialog(
            groups = candidates,
            counts = tabs.groupingBy { it.groupId ?: "" }.eachCount(),
            onPick = { groupId ->
                showMovePicker = false
                commitGroups { addToGroup(selected, groupId) }
                uiState.exitSelectionMode()
                scrollToGroupId = groupId
            },
            onNewGroup = {
                showMovePicker = false
                editorRequest = TabGroupEditorRequest.CreateFromTabs(selected)
            },
            onDismiss = { showMovePicker = false }
        )
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
            .background(colors.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val columns = ((maxWidth - GridEdgePadding * 2) / if (listView) ListCellMinWidth else CellMinWidth).toInt().coerceAtLeast(if (listView) 1 else 2)
        val initialIndex = remember {
            val renderList = buildRenderList(tabs.filter { it.matchesTrayFilter(trayFilter) }, groups, columns, reversed = tabsAtBottom, cardGroups = groupsEnabled)
            val activeGroupId = tabs.firstOrNull { it.id == activeTabId }?.groupId
            val focusIndex = focusGroupId?.let { id -> renderList.indexOfFirst { it.key == groupHeaderKey(id) } } ?: -1
            val activeIndex = renderList.indexOfFirst { it is TabMenuItem.Tab && it.preview.id == activeTabId }
            val activeGroupIndex = activeGroupId?.let { id -> renderList.indexOfFirst { it.key == groupHeaderKey(id) } } ?: -1
            when {
                focusIndex >= 0 -> focusIndex
                activeIndex >= 0 -> activeIndex
                else -> activeGroupIndex.coerceAtLeast(0)
            }
        }
        val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initialIndex)
        val dragState = remember(gridState) { TabDragState(gridState) }
        val renderList by remember(columns, tabsAtBottom) {
            derivedStateOf {
                val query = searchQuery.trim()
                val inFilter = tabs.filter { it.matchesTrayFilter(trayFilter) }
                buildRenderList(
                    if (query.isEmpty()) inFilter else inFilter.filter { it.matchesQuery(query) },
                    groups,
                    columns,
                    forceCollapsed = dragState.draggingGroupId != null,
                    forceExpanded = query.isNotEmpty(),
                    cardGroups = groupsEnabled && query.isEmpty(),
                    reversed = tabsAtBottom
                )
            }
        }
        val searching = searchQuery.isNotBlank()
        val dragAllowed = !uiState.selectionMode && !searching
        val draggingPreview = dragState.draggingId?.let { id -> tabs.find { it.id == id } }
        val collapsedGroupIds = groups.filter { it.collapsed }.map { it.id }.toSet()
        SideEffect {
            dragState.collapsedGroupIds = collapsedGroupIds
            dragState.columns = columns
            dragState.mergeEnabled = groupsEnabled
        }
        val shownGroups = visibleGroups(tabs, groups)
        val groupCounts = tabs.groupingBy { it.groupId ?: "" }.eachCount()
        val activeGroupId = tabs.firstOrNull { it.id == activeTabId }?.groupId

        LaunchedEffect(scrollToGroupId, renderList.size) {
            val target = scrollToGroupId ?: return@LaunchedEffect
            val index = renderList.indexOfFirst { it.key == groupHeaderKey(target) }
            if (index >= 0) gridState.animateScrollToItem(index)
            scrollToGroupId = null
        }

        val haptic = LocalHapticFeedback.current

        fun orderedTarget(): DropTarget? = dragState.hoverTarget?.let { if (tabsAtBottom) it.flipped() else it }

        fun onDragMoved() {
            val draggedId = dragState.draggingId ?: return
            val target = orderedTarget() ?: return
            if (target is DropTarget.IntoGroup && !target.viaChip) return
            val arranged = arrangeTabDrag(tabs, groups, draggedId, target, tabsAtBottom) ?: return
            if (arranged.map { it.id to it.groupId } != tabs.map { it.id to it.groupId }) {
                tabs.clear()
                tabs.addAll(arranged)
            }
        }

        fun commitDrag() {
            val draggedId = dragState.draggingId
            val drop = dragState.hoverTarget
            dragState.end()
            if (draggedId == null) return
            val dragged = tabs.find { it.id == draggedId }
            val mergeTarget = (drop as? DropTarget.MergeWith)?.let { merge -> tabs.find { it.id == merge.tabId } }
                ?.takeIf { groupsEnabled && dragged != null && canMergeTabs(dragged, it) }
            val dropGroupId = (drop as? DropTarget.IntoGroup)?.groupId ?: mergeTarget?.groupId
            val previousOrder = tabManager.tabs.map { it.id }
            val previousAssignments = tabManager.tabs.associate { it.id to it.groupId }
            val previousGroups = tabManager.groups.toList()
            val orderedIds = tabs.map { it.id }
            val assignments = tabs.associate { it.id to it.groupId }
            var createdGroupId: String? = null
            commitGroups {
                applyArrangement(orderedIds, assignments)
                if (dropGroupId != null) {
                    addToGroup(listOf(draggedId), dropGroupId)
                } else if (mergeTarget != null && dragged != null) {
                    createdGroupId = createGroup(
                        suggestGroupName(listOf(mergeTarget.url, dragged.url).filter { it.isNotEmpty() }),
                        TabGroupColor.next(groups.map { it.color }),
                        listOf(mergeTarget.id, draggedId)
                    )?.id
                }
            }
            val newGroupId = createdGroupId
            if (newGroupId != null) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scrollToGroupId = newGroupId
                activity.showSamvexTwoActionSnackbar(
                    message = activity.getString(R.string.tab_group_created_message),
                    actionLabel = activity.getString(R.string.action_undo),
                    onAction = {
                        commitGroups {
                            previousGroups.forEach { restoreGroup(it) }
                            val currentIds = this.tabs.map { it.id }
                            val currentSet = currentIds.toSet()
                            val previousSet = previousOrder.toSet()
                            applyArrangement(previousOrder.filter { it in currentSet } + currentIds.filter { it !in previousSet }, previousAssignments)
                        }
                    },
                    secondaryActionLabel = activity.getString(R.string.action_edit),
                    onSecondaryAction = { tabManager.group(newGroupId)?.let { editorRequest = TabGroupEditorRequest.Edit(it) } }
                )
            } else if (dropGroupId != null && tabManager.group(dropGroupId)?.collapsed == true) {
                scrollToGroupId = dropGroupId
            }
        }

        fun onGroupDragMoved() {
            val groupId = dragState.draggingGroupId ?: return
            val arranged = arrangeGroupDrag(tabs, groups, groupId, orderedTarget() ?: return, tabsAtBottom) ?: return
            if (arranged.map { it.id } != tabs.map { it.id }) {
                tabs.clear()
                tabs.addAll(arranged)
            }
        }

        fun commitGroupDrag() {
            val groupId = dragState.draggingGroupId
            dragState.end()
            if (groupId == null) return
            val orderedIds = tabs.map { it.id }
            val assignments = tabs.associate { it.id to it.groupId }
            commitGroups { applyArrangement(orderedIds, assignments) }
            scrollToGroupId = groupId
        }

        LaunchedEffect(dragState.draggingGroupId) {
            val groupId = dragState.draggingGroupId ?: return@LaunchedEffect
            val index = renderList.indexOfFirst { it.key == groupHeaderKey(groupId) }
            if (index < 0) return@LaunchedEffect
            gridState.scrollToItem(index)
            val info = gridState.layoutInfo.visibleItemsInfo.find { it.key == groupHeaderKey(groupId) } ?: return@LaunchedEffect
            gridState.scrollBy(info.offset.y - dragState.originOffset.y)
            dragState.drag(Offset.Zero)
        }

        val autoScrollEdgePx = with(density) { 72.dp.toPx() }
        val autoScrollMaxStepPx = with(density) { 20.dp.toPx() }
        LaunchedEffect(dragState.active) {
            if (!dragState.active) return@LaunchedEffect
            while (dragState.active) {
                withFrameNanos { }
                val step = dragState.autoScrollStep(autoScrollEdgePx, autoScrollMaxStepPx)
                if (step != 0f && gridState.scrollBy(step) != 0f) {
                    dragState.drag(Offset.Zero)
                    if (dragState.draggingGroupId != null) onGroupDragMoved() else onDragMoved()
                }
            }
        }

        LaunchedEffect(dragState.hoverTarget) {
            val target = dragState.hoverTarget ?: return@LaunchedEffect
            if (dragState.active && target !is DropTarget.BesideTab) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }

        fun cancelDrag() {
            dragState.end()
            syncFromManager()
        }

        val topBar: @Composable () -> Unit = {
            TabMenuTopBar(
                tabCount = tabs.size,
                selectionMode = uiState.selectionMode,
                selectedCount = uiState.selectedIds.size,
                groupsEnabled = groupsEnabled,
                hasGroups = shownGroups.isNotEmpty(),
                allGroupsCollapsed = shownGroups.isNotEmpty() && shownGroups.all { it.collapsed },
                showGroupBar = showGroupBar,
                searchActive = searchActive,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onOpenSearch = { searchActive = true },
                onCloseSearch = { closeSearch() },
                listView = listView,
                onToggleListView = {
                    listView = !listView
                    prefs.edit().putBoolean(PREF_TAB_MENU_LIST_VIEW, listView).apply()
                },
                onCloseDuplicates = if (hasDuplicates) ({
                    val ids = duplicateTabIds(tabs, activeTabId)
                    closeTabs(ids, activity.resources.getQuantityString(R.plurals.tab_menu_closed_duplicates, ids.size, ids.size))
                }) else null,
                onSortTabs = if (tabs.size >= 2) ({ showSortDialog = true }) else null,
                onGroupBySite = if (groupsEnabled) ({ groupBySiteWithUndo() }) else null,
                onRecentlyClosed = { showRecentlyClosed = true },
                onToggleSelectionMode = { uiState.selectionMode = true },
                onSelectAll = { uiState.selectAll(tabs.map { it.id }) },
                onInvertSelection = { uiState.invertSelection(tabs.map { it.id }) },
                onDeleteSelected = { closeTabs(uiState.selectedIds.toList()); uiState.exitSelectionMode() },
                onNewTab = { activity.onNewTab(); onDismiss() },
                onNewIncognitoTab = { activity.onNewIncognitoTab(); onDismiss() },
                onNewTabGroup = { editorRequest = TabGroupEditorRequest.CreateWithNewTab(false) },
                onToggleGroupBar = {
                    showGroupBar = !showGroupBar
                    prefs.edit().putBoolean(TabGroupPrefs.PREF_SHOW_GROUP_BAR, showGroupBar).apply()
                },
                onCollapseAllGroups = { setAllCollapsed(true) },
                onExpandAllGroups = { setAllCollapsed(false) },
                onNewProfileTab = {
                    if (ProfileRepository.all(activity).isEmpty()) {
                        activity.startActivity(Intent(activity, ProfilesActivity::class.java))
                        onDismiss()
                    } else {
                        showProfilePicker = true
                    }
                },
                onCloseAllTabs = { closeTabs(tabs.filter { !it.isPinned }.map { it.id }) },
                buttonsAtBottom = buttonsAtBottom,
                onToggleButtonsAtBottom = {
                    buttonsAtBottom = !buttonsAtBottom
                    prefs.edit().putBoolean(PREF_TAB_MENU_BUTTONS_AT_BOTTOM, buttonsAtBottom).apply()
                },
                tabsAtBottom = tabsAtBottom,
                onToggleTabsAtBottom = {
                    tabsAtBottom = !tabsAtBottom
                    prefs.edit().putBoolean(PREF_TAB_MENU_TABS_AT_BOTTOM, tabsAtBottom).apply()
                },
                pill = {
                    TabTrayPill(
                        selected = trayFilter,
                        normalCount = tabs.count { it.matchesTrayFilter(TrayFilter.NORMAL) },
                        showGroups = groupsEnabled,
                        onSelect = { trayFilter = it }
                    )
                }
            )
        }

        Column(Modifier.fillMaxSize()) {
            topBar()

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { dragState.gridOriginInRoot = it.positionInRoot() }
            ) {
                if (tabs.isEmpty()) {
                    Text(stringResource(R.string.no_tabs), color = colors.secondaryText, modifier = Modifier.align(Alignment.Center))
                } else if (renderList.isEmpty()) {
                    Text(
                        stringResource(R.string.tab_menu_search_no_results),
                        color = colors.secondaryText,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(GridEdgePadding),
                        verticalArrangement = if (tabsAtBottom) Arrangement.Bottom else Arrangement.Top
                    ) {
                        items(
                            items = renderList,
                            key = { it.key },
                            span = { item -> if (item.fullSpan || (listView && item is TabMenuItem.GroupCard)) GridItemSpan(maxLineSpan) else GridItemSpan(1) },
                            contentType = { it::class }
                        ) { item ->
                            AnimatedGridItem {
                                when (item) {
                                    is TabMenuItem.SectionHeader -> TabMenuSectionHeader(
                                        isIncognitoSection = item.isIncognitoSection,
                                        modifier = Modifier.padding(horizontal = CellPadding)
                                    )
                                    is TabMenuItem.GroupHeader -> {
                                        val group = item.group
                                        val groupTabIds = item.tabs.map { it.id }
                                        val isDraggingGroup = dragState.draggingGroupId == group.id
                                        val pinnableContainer = LocalPinnableContainer.current
                                        DisposableEffect(isDraggingGroup) {
                                            val pinHandle = if (isDraggingGroup) pinnableContainer?.pin() else null
                                            onDispose { pinHandle?.release() }
                                        }
                                        val headerAlpha by animateFloatAsState(if (isDraggingGroup) 0.25f else 1f, label = "groupGhostAlpha")
                                        TabGroupHeader(
                                            group = group,
                                            tabs = item.tabs,
                                            containsActive = groupTabIds.contains(activeTabId),
                                            highlighted = dragState.draggingId != null && (dragState.hoverTarget as? DropTarget.IntoGroup)?.groupId == group.id,
                                            selectionMode = uiState.selectionMode,
                                            allSelected = groupTabIds.isNotEmpty() && groupTabIds.all { uiState.selectedIds.contains(it) },
                                            onToggleCollapsed = { toggleCollapsed(group) },
                                            onLongPress = { uiState.setSelected(groupTabIds, true) },
                                            onToggleSelection = {
                                                uiState.setSelected(groupTabIds, !groupTabIds.all { uiState.selectedIds.contains(it) })
                                            },
                                            onNewTab = { activity.openNewTabInGroup(group.id); onDismiss() },
                                            onEdit = { editorRequest = TabGroupEditorRequest.Edit(group) },
                                            onSelectTabs = { uiState.setSelected(groupTabIds, true) },
                                            onUngroup = { commitGroups { ungroup(group.id) } },
                                            onCloseGroup = {
                                                closeTabs(
                                                    groupTabIds,
                                                    activity.getString(R.string.tab_group_closed_message, group.name.ifBlank { activity.getString(R.string.tab_group_untitled) })
                                                )
                                            },
                                            modifier = Modifier
                                                .padding(top = 6.dp, bottom = if (group.collapsed) 6.dp else 0.dp)
                                                .alpha(headerAlpha),
                                            dragHandleModifier = if (searching) null else Modifier
                                                .onGloballyPositioned { dragState.handleOrigins[groupHeaderKey(group.id)] = it.positionInRoot() }
                                                .pointerInput(group.id) {
                                                    detectDragGestures(
                                                        onDragStart = { offset -> dragState.startGroup(group.id, offset) },
                                                        onDrag = { change, amount -> change.consume(); dragState.drag(amount); onGroupDragMoved() },
                                                        onDragEnd = { commitGroupDrag() },
                                                        onDragCancel = { cancelDrag() }
                                                    )
                                                },
                                            longPressDragModifier = if (dragAllowed) {
                                                val groupId = group.id
                                                Modifier.longPressDrag(
                                                    dragState = dragState,
                                                    haptic = haptic,
                                                    originKey = groupCardOriginKey(groupId),
                                                    isLifted = { dragState.draggingGroupId == groupId },
                                                    onLift = { offset -> dragState.startGroup(groupId, offset, groupCardOriginKey(groupId)) },
                                                    onMove = { onGroupDragMoved() },
                                                    onDrop = { commitGroupDrag() },
                                                    onLongPress = { uiState.setSelected(tabs.filter { it.groupId == groupId }.map { it.id }, true) },
                                                    onCancel = { cancelDrag() }
                                                )
                                            } else {
                                                null
                                            }
                                        )
                                    }
                                    is TabMenuItem.GroupCard -> {
                                        val group = item.group
                                        val groupTabIds = item.tabs.map { it.id }
                                        TabGroupCard(
                                            group = group,
                                            tabs = item.tabs,
                                            onOpen = { openGroupId = group.id },
                                            onNewTab = { activity.openNewTabInGroup(group.id); onDismiss() },
                                            onEdit = { editorRequest = TabGroupEditorRequest.Edit(group) },
                                            onSelectTabs = { uiState.setSelected(groupTabIds, true) },
                                            onUngroup = { commitGroups { ungroup(group.id) } },
                                            onCloseGroup = {
                                                closeTabs(
                                                    groupTabIds,
                                                    activity.getString(R.string.tab_group_closed_message, group.name.ifBlank { activity.getString(R.string.tab_group_untitled) })
                                                )
                                            },
                                            compact = listView,
                                            highlighted = dragState.draggingId != null &&
                                                (dragState.hoverTarget as? DropTarget.IntoGroup)?.groupId == group.id,
                                            active = activeTabId != null && groupTabIds.contains(activeTabId),
                                            modifier = Modifier.padding(CellPadding)
                                        )
                                    }
                                    is TabMenuItem.GroupFiller -> Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .background(tabGroupTint(item.group.color, colors.isLight))
                                            .padding(CellPadding)
                                    ) {
                                        Spacer(if (listView) Modifier.fillMaxWidth().height(TabListRowHeight) else Modifier.fillMaxWidth().aspectRatio(0.82f))
                                    }
                                    is TabMenuItem.RowGap -> Spacer(Modifier.fillMaxWidth())
                                    is TabMenuItem.GroupFooter -> Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 6.dp)
                                            .height(14.dp)
                                            .background(
                                                tabGroupTint(item.group.color, colors.isLight),
                                                RoundedCornerShape(bottomStart = GroupCorner, bottomEnd = GroupCorner)
                                            )
                                    )
                                    is TabMenuItem.Tab -> {
                                        val preview = item.preview
                                        val isDragging = dragState.draggingId == preview.id
                                        val pinnableContainer = LocalPinnableContainer.current
                                        DisposableEffect(isDragging) {
                                            val pinHandle = if (isDragging) pinnableContainer?.pin() else null
                                            onDispose { pinHandle?.release() }
                                        }
                                        val ghostAlpha by animateFloatAsState(if (isDragging) 0.25f else 1f, label = "ghostAlpha")
                                        val mergeHighlighted = draggingPreview != null &&
                                            (dragState.hoverTarget as? DropTarget.MergeWith)?.tabId == preview.id &&
                                            canMergeTabs(draggingPreview, preview)
                                        val handleModifier = Modifier
                                            .onGloballyPositioned { dragState.handleOrigins[preview.id] = it.positionInRoot() }
                                            .pointerInput(preview.id) {
                                                detectDragGestures(
                                                    onDragStart = { offset -> dragState.start(preview.id, offset) },
                                                    onDrag = { change, amount -> change.consume(); dragState.drag(amount); onDragMoved() },
                                                    onDragEnd = { commitDrag() },
                                                    onDragCancel = { cancelDrag() }
                                                )
                                            }
                                        val cardDragModifier = if (dragAllowed) {
                                            val tabId = preview.id
                                            Modifier.longPressDrag(
                                                dragState = dragState,
                                                haptic = haptic,
                                                originKey = tabCardOriginKey(tabId),
                                                isLifted = { dragState.draggingId == tabId },
                                                onLift = { offset -> dragState.start(tabId, offset, tabCardOriginKey(tabId)) },
                                                onMove = { onDragMoved() },
                                                onDrop = { commitDrag() },
                                                onLongPress = { uiState.enterSelectionMode(tabId) },
                                                onCancel = { cancelDrag() }
                                            )
                                        } else {
                                            null
                                        }
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .then(item.group?.let { Modifier.background(tabGroupTint(it.color, colors.isLight)) } ?: Modifier)
                                                .padding(CellPadding)
                                        ) {
                                            SwipeToCloseContainer(
                                                enabled = !uiState.selectionMode && !dragState.active,
                                                onClose = { closeTabs(listOf(preview.id)) }
                                            ) {
                                                if (listView) {
                                                    TabMenuListRow(
                                                        preview = preview,
                                                        isActive = preview.id == activeTabId,
                                                        selectionMode = uiState.selectionMode,
                                                        selected = uiState.selectedIds.contains(preview.id),
                                                        dragHandleModifier = handleModifier,
                                                        onOpen = { openTab(preview.id) },
                                                        onEnterSelection = { uiState.enterSelectionMode(preview.id) },
                                                        onToggleSelect = { uiState.toggleSelected(preview.id) },
                                                        onClose = { closeTabs(listOf(preview.id)) },
                                                        onToggleMute = { activity.toggleTabMute(preview.id) },
                                                        onTogglePin = { commitGroups { setPinned(listOf(preview.id), !preview.isPinned) } },
                                                        mergeHighlighted = mergeHighlighted,
                                                        showDragHandle = !searching,
                                                        longPressDragModifier = cardDragModifier,
                                                        modifier = Modifier.alpha(ghostAlpha)
                                                    )
                                                } else {
                                                    val thumbnail by produceState(TabThumbnailCache.peek(preview.id), preview.id) {
                                                        if (value == null) value = withContext(Dispatchers.IO) { TabThumbnailCache.get(activity, preview.id) }
                                                    }
                                                    TabMenuCard(
                                                        preview = preview,
                                                        isActive = preview.id == activeTabId,
                                                        thumbnail = thumbnail,
                                                        selectionMode = uiState.selectionMode,
                                                        selected = uiState.selectedIds.contains(preview.id),
                                                        dragHandleModifier = handleModifier,
                                                        onOpen = { openTab(preview.id) },
                                                        onEnterSelection = { uiState.enterSelectionMode(preview.id) },
                                                        onToggleSelect = { uiState.toggleSelected(preview.id) },
                                                        onClose = { closeTabs(listOf(preview.id)) },
                                                        onToggleMute = { activity.toggleTabMute(preview.id) },
                                                        onTogglePin = { commitGroups { setPinned(listOf(preview.id), !preview.isPinned) } },
                                                        mergeHighlighted = mergeHighlighted,
                                                        showDragHandle = !searching,
                                                        longPressDragModifier = cardDragModifier,
                                                        modifier = Modifier.alpha(ghostAlpha)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val draggedPreview = draggingPreview
                    if (draggedPreview != null) {
                        val offsetX = with(density) { (dragState.originOffset.x + dragState.dragOffset.x).toDp() }
                        val offsetY = with(density) { (dragState.originOffset.y + dragState.dragOffset.y).toDp() }
                        val cardWidth = with(density) { dragState.originSize.width.toDp() }
                        val cardHeight = with(density) { dragState.originSize.height.toDp() }
                        val liftScale by animateFloatAsState(1.06f, animationSpec = spring(dampingRatio = 0.5f), label = "dragLiftScale")
                        Box(
                            Modifier
                                .offset(x = offsetX, y = offsetY)
                                .size(cardWidth, cardHeight)
                                .padding(CellPadding)
                                .graphicsLayer { scaleX = liftScale; scaleY = liftScale }
                                .zIndex(10f)
                                .shadow(12.dp, RoundedCornerShape(if (listView) 18.dp else 20.dp))
                        ) {
                            if (listView) {
                                TabMenuListRow(
                                    preview = draggedPreview,
                                    isActive = draggedPreview.id == activeTabId,
                                    selectionMode = false,
                                    selected = false,
                                    dragHandleModifier = Modifier,
                                    onOpen = {},
                                    onEnterSelection = {},
                                    onToggleSelect = {},
                                    onClose = {}
                                )
                            } else {
                                val thumbnail by produceState(TabThumbnailCache.peek(draggedPreview.id), draggedPreview.id) {
                                    if (value == null) value = withContext(Dispatchers.IO) { TabThumbnailCache.get(activity, draggedPreview.id) }
                                }
                                TabMenuCard(
                                    preview = draggedPreview,
                                    isActive = draggedPreview.id == activeTabId,
                                    thumbnail = thumbnail,
                                    selectionMode = false,
                                    selected = false,
                                    dragHandleModifier = Modifier,
                                    onOpen = {},
                                    onEnterSelection = {},
                                    onToggleSelect = {},
                                    onClose = {}
                                )
                            }
                        }
                    }

                    val draggedGroup = dragState.draggingGroupId?.let { id -> groups.find { it.id == id } }
                    if (draggedGroup != null) {
                        val members = tabs.filter { it.groupId == draggedGroup.id }
                        val offsetX = with(density) { (dragState.originOffset.x + dragState.dragOffset.x).toDp() }
                        val offsetY = with(density) { (dragState.originOffset.y + dragState.dragOffset.y).toDp() }
                        val headerWidth = with(density) { dragState.originSize.width.toDp() }
                        val liftScale by animateFloatAsState(1.03f, animationSpec = spring(dampingRatio = 0.5f), label = "groupDragLiftScale")
                        Box(
                            Modifier
                                .offset(x = offsetX, y = offsetY)
                                .width(headerWidth)
                                .padding(vertical = 6.dp)
                                .graphicsLayer { scaleX = liftScale; scaleY = liftScale }
                                .zIndex(10f)
                                .shadow(12.dp, RoundedCornerShape(22.dp))
                        ) {
                            TabGroupHeader(
                                group = draggedGroup.copy(collapsed = true),
                                tabs = members,
                                containsActive = members.any { it.id == activeTabId },
                                highlighted = false,
                                selectionMode = false,
                                allSelected = false,
                                onToggleCollapsed = {},
                                onLongPress = {},
                                onToggleSelection = {},
                                onNewTab = {},
                                onEdit = {},
                                onSelectTabs = {},
                                onUngroup = {},
                                onCloseGroup = {},
                                dragHandleModifier = Modifier
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.selectionMode,
                enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.85f)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                val selectedIds = uiState.selectedIds.toList()
                TabSelectionActionBar(
                    hasSelection = selectedIds.isNotEmpty(),
                    canUngroup = tabs.any { it.id in selectedIds && it.groupId != null },
                    groupsEnabled = groupsEnabled,
                    onGroup = { editorRequest = TabGroupEditorRequest.CreateFromTabs(selectedIds) },
                    onMove = { showMovePicker = true },
                    onUngroup = {
                        commitGroups { removeFromGroup(selectedIds) }
                        uiState.exitSelectionMode()
                    },
                    onClose = {
                        closeTabs(selectedIds)
                        uiState.exitSelectionMode()
                    }
                )
            }

            if (!uiState.selectionMode && !searchActive) {
                TabTrayBottomBar(
                    tabCount = tabs.size,
                    listView = listView,
                    onToggleLayout = {
                        listView = !listView
                        prefs.edit().putBoolean(PREF_TAB_MENU_LIST_VIEW, listView).apply()
                    },
                    onClean = if (hasDuplicates) ({
                        val ids = duplicateTabIds(tabs, activeTabId)
                        closeTabs(ids, activity.resources.getQuantityString(R.plurals.tab_menu_closed_duplicates, ids.size, ids.size))
                    }) else null,
                    onNewTab = {
                        if (trayFilter == TrayFilter.INCOGNITO) activity.onNewIncognitoTab() else activity.onNewTab()
                        onDismiss()
                    },
                    onBackToTab = onDismiss,
                    onCloseAll = { closeTabs(tabs.filter { !it.isPinned }.map { it.id }) }
                )
            }
        }

        val sheetGroup = openGroupId?.let { gid -> groups.firstOrNull { it.id == gid } }
        if (openGroupId != null && sheetGroup == null) openGroupId = null
        if (sheetGroup != null) {
            val members = tabs.filter { it.groupId == sheetGroup.id }
            val memberIds = members.map { it.id }
            TabGroupSheet(
                group = sheetGroup,
                tabs = members,
                activeTabId = activeTabId,
                onDismiss = { openGroupId = null },
                onOpenTab = { id -> openGroupId = null; openTab(id) },
                onCloseTab = { id -> closeTabs(listOf(id)) },
                onNewTab = { activity.openNewTabInGroup(sheetGroup.id); onDismiss() },
                onEdit = { editorRequest = TabGroupEditorRequest.Edit(sheetGroup) },
                onSelectTabs = { openGroupId = null; uiState.setSelected(memberIds, true) },
                onUngroup = { openGroupId = null; commitGroups { ungroup(sheetGroup.id) } },
                onRemoveFromGroup = { id -> commitGroups { removeFromGroup(listOf(id)) } },
                onCloseGroup = {
                    openGroupId = null
                    closeTabs(
                        memberIds,
                        activity.getString(R.string.tab_group_closed_message, sheetGroup.name.ifBlank { activity.getString(R.string.tab_group_untitled) })
                    )
                }
            )
        }
    }
}

@Composable
private fun LazyGridItemScope.AnimatedGridItem(content: @Composable () -> Unit) {
    Box(
        Modifier.animateItem(
            fadeInSpec = tween(220),
            placementSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
            fadeOutSpec = tween(150)
        )
    ) {
        content()
    }
}
