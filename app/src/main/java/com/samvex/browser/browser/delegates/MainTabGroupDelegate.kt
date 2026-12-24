package com.samvex.browser.browser.delegates

import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.home.isSamvexHomeUrl
import com.samvex.browser.profiles.ProfileRepository
import com.samvex.browser.profiles.WebProfiles
import com.samvex.browser.tabs.BrowserTab
import com.samvex.browser.tabs.ClosedTab
import com.samvex.browser.tabs.TabGroup
import com.samvex.browser.tabs.TabGroupBarState
import com.samvex.browser.tabs.TabGroupPrefs
import com.samvex.browser.tabs.TabSessionManager
import com.samvex.browser.tabs.suggestGroupName
import com.samvex.browser.ui.UNDO_SNACKBAR_TIMEOUT_MS
import com.samvex.browser.ui.showSamvexSnackbar
import java.util.UUID

private data class ClosedTabSnapshot(
    val url: String,
    val title: String,
    val profileId: String,
    val groupId: String?,
    val index: Int,
    val isPinned: Boolean = false
)

internal fun MainActivity.refreshTabGroupBar() {
    val active = tabManager.activeTab
    val group = tabManager.groupOf(active)
    if (active == null || group == null || tabManager.isGhostTab(active) || !prefs.getBoolean(TabGroupPrefs.PREF_SHOW_GROUP_BAR, true)) {
        uiState.tabGroupBar = null
        return
    }
    val members = tabManager.previews().filter { it.groupId == group.id }
    uiState.tabGroupBar = TabGroupBarState(group, members, active.id)
}

internal fun MainActivity.focusTabById(tabId: String) {
    val index = tabManager.indexOf(tabId)
    if (index < 0 || index == tabManager.activeIndex) return
    onTabSelected(index)
}

internal fun MainActivity.applyTabGroupsSetting() {
    if (TabGroupPrefs.isEnabled(prefs) || tabManager.groups.isEmpty()) {
        updateTabCount()
        return
    }
    tabManager.removeFromGroup(tabManager.tabs.filter { it.groupId != null }.map { it.id })
    tabManager.groups.clear()
    uiState.tabMenuFocusGroupId = null
    onTabGroupsChanged()
}

internal fun MainActivity.onTabGroupsChanged() {
    updateTabCount()
    saveTabs()
    uiState.tabsRevision++
}

internal fun MainActivity.openNewTabInGroup(groupId: String) {
    val group = tabManager.group(groupId) ?: return
    val profileId = tabManager.tabsInGroup(groupId).lastOrNull()?.takeIf { !it.isIncognito }?.profileId
    openNewTab(isIncognito = group.isIncognito, profileId = profileId, groupId = groupId)
    onTabGroupsChanged()
}

internal fun MainActivity.createTabGroupWithNewTab(name: String, color: Int, isIncognito: Boolean = false) {
    openNewTab(isIncognito = isIncognito)
    val tabId = tabManager.activeTab?.id ?: return
    tabManager.createGroup(name, color, listOf(tabId))
    onTabGroupsChanged()
}

internal fun MainActivity.closeTabsWithUndo(ids: List<String>, message: String) {
    val targets = ids.distinct().mapNotNull { tabManager.find(it) }
    if (targets.isEmpty()) return
    val previousActiveId = tabManager.activeTab?.id
    val closingAll = targets.map { it.id }.toSet().containsAll(tabManager.previews().map { it.id })
    val snapshots = targets
        .filter { !it.isIncognito && tabManager.isRegularTab(it) }
        .mapNotNull { tab ->
            val url = tab.restorableUrl ?: return@mapNotNull null
            ClosedTabSnapshot(url, tab.title, tab.profileId, tab.groupId, tabManager.tabs.indexOf(tab), tab.isPinned)
        }
        .sortedBy { it.index }
    val closedGroups = snapshots.mapNotNull { it.groupId }.distinct().mapNotNull { tabManager.group(it) }
    val activeWasClosed = targets.any { it.id == previousActiveId }
    val closedAt = System.currentTimeMillis()
    recordClosedTabs(targets, closedAt)
    targets.forEach { onTabClosed(it.id) }
    val placeholderTabId = if (closingAll) tabManager.activeTab?.id else null
    onTabGroupsChanged()
    if (snapshots.isEmpty()) return
    showSamvexSnackbar(message, getString(R.string.action_undo), timeoutMs = UNDO_SNACKBAR_TIMEOUT_MS) {
        TabSessionManager.removeClosedBatchAsync(this, closedAt)
        reopenClosedTabs(snapshots, closedGroups, placeholderTabId, if (activeWasClosed) null else previousActiveId)
    }
}

private fun MainActivity.closedTabEntries(tabs: List<BrowserTab>, closedAt: Long): List<ClosedTab> =
    tabs
        .filter { !it.isIncognito && tabManager.isRegularTab(it) }
        .mapNotNull { tab ->
            val url = tab.restorableUrl ?: return@mapNotNull null
            if (isSamvexHomeUrl(url)) return@mapNotNull null
            val group = tabManager.group(tab.groupId)
            tabManager.tabs.indexOf(tab) to ClosedTab(
                url = url,
                title = tab.title,
                profileId = tab.profileId,
                groupName = group?.name,
                groupColor = group?.color,
                closedAt = closedAt
            )
        }
        .sortedBy { it.first }
        .map { it.second }

internal fun MainActivity.recordClosedTabs(tabs: List<BrowserTab>, closedAt: Long) {
    TabSessionManager.addClosedAsync(this, closedTabEntries(tabs, closedAt))
}

internal fun MainActivity.reopenClosedTab(entry: ClosedTab) {
    val profileId = if (entry.profileId == WebProfiles.DEFAULT_ID || ProfileRepository.get(this, entry.profileId) != null) {
        entry.profileId
    } else {
        WebProfiles.DEFAULT_ID
    }
    val groupName = entry.groupName
    val groupColor = entry.groupColor
    val grouped = TabGroupPrefs.isEnabled(prefs) && groupName != null && groupColor != null
    val match = if (grouped) {
        tabManager.groups.firstOrNull { !it.isIncognito && it.name == groupName && it.color == groupColor }
    } else {
        null
    }
    openNewTab(isIncognito = false, url = entry.url, profileId = profileId, groupId = match?.id)
    if (grouped && match == null) {
        tabManager.activeTab?.id?.let { tabManager.createGroup(groupName, groupColor, listOf(it)) }
    }
    TabSessionManager.removeClosedAsync(this, entry.id)
    onTabGroupsChanged()
}

private fun MainActivity.reopenClosedTabs(
    snapshots: List<ClosedTabSnapshot>,
    groups: List<TabGroup>,
    placeholderTabId: String?,
    keepActiveId: String?
) {
    val groupsEnabled = TabGroupPrefs.isEnabled(prefs)
    if (groupsEnabled) groups.forEach { tabManager.restoreGroup(it) }
    val currentActiveId = tabManager.activeTab?.id
    val reopenedIds = snapshots.map { snapshot ->
        val id = UUID.randomUUID().toString()
        openNewTabSilent(
            snapshot.url,
            id = id,
            deferLoad = true,
            title = snapshot.title,
            profileId = snapshot.profileId,
            groupId = snapshot.groupId.takeIf { groupsEnabled },
            isPinned = snapshot.isPinned
        )
        id
    }
    val order = tabManager.tabs.map { it.id }.filterNot { it in reopenedIds }.toMutableList()
    snapshots.zip(reopenedIds).forEach { (snapshot, id) -> order.add(snapshot.index.coerceIn(0, order.size), id) }
    tabManager.reorderTo(order)
    tabManager.normalizeGroups()
    val placeholder = tabManager.find(placeholderTabId)
        ?.takeIf { isSamvexHomeUrl(it.webView.url ?: it.url) && !it.webView.canGoBack() }
    val placeholderUntouched = placeholder != null
    if (placeholder != null) discardTab(placeholder)
    val targetId = when {
        keepActiveId != null && tabManager.tabs.any { it.id == keepActiveId } -> keepActiveId
        placeholderUntouched || keepActiveId == null -> reopenedIds.first()
        else -> currentActiveId
    }
    if (targetId == null || !activateTab(targetId)) attachActiveWebView()
    onTabGroupsChanged()
}

internal fun MainActivity.openNewTabInActiveGroup() {
    val current = tabManager.activeTab
    val group = if (current != null && TabGroupPrefs.isEnabled(prefs)) {
        tabManager.groupOf(current) ?: tabManager.createGroup(
            suggestGroupName(listOf(current.url)),
            com.samvex.browser.tabs.TabGroupColor.next(tabManager.groups.map { it.color }),
            listOf(current.id)
        )
    } else null
    if (group == null) {
        if (uiState.isIncognito) onNewIncognitoTab() else onNewTab()
        return
    }
    openNewTabInGroup(group.id)
}

internal fun MainActivity.performLeadingAction(action: com.samvex.browser.browser.toolbar.AddressBarLeadingAction) {
    when (action) {
        com.samvex.browser.browser.toolbar.AddressBarLeadingAction.NONE -> Unit
        com.samvex.browser.browser.toolbar.AddressBarLeadingAction.HOME -> navGoHome()
        com.samvex.browser.browser.toolbar.AddressBarLeadingAction.NEW_TAB ->
            if (uiState.isIncognito) onNewIncognitoTab() else onNewTab()
        com.samvex.browser.browser.toolbar.AddressBarLeadingAction.NEW_TAB_GROUPED -> openNewTabInActiveGroup()
        com.samvex.browser.browser.toolbar.AddressBarLeadingAction.RELOAD -> navRefreshOrStop()
    }
}
