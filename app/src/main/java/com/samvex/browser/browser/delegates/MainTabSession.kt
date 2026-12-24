package com.samvex.browser.browser.delegates

import com.samvex.browser.browser.BrowserHosts
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.mediacapture.MediaCaptureStore
import com.samvex.browser.profiles.ProfileRepository
import com.samvex.browser.profiles.ProfileWiper
import com.samvex.browser.profiles.WebProfiles
import com.samvex.browser.tabs.BrowserTab
import com.samvex.browser.tabs.TabThumbnailCache
import com.samvex.browser.ui.FaviconCache

internal fun MainActivity.activateTab(index: Int): Boolean {
    if (index !in tabManager.tabs.indices) return false
    tabManager.switchTo(index)
    attachActiveWebView()
    return true
}

internal fun MainActivity.activateTab(tabId: String): Boolean = activateTab(tabManager.indexOf(tabId))

internal fun MainActivity.discardTab(tab: BrowserTab) = discardTabs(listOf(tab))

internal fun MainActivity.discardTabs(tabs: List<BrowserTab>) {
    val releasedProfiles = LinkedHashSet<String>()
    tabs.forEach { tab ->
        val index = tabManager.indexOf(tab.id)
        if (index == -1) return@forEach
        removeDesktopScript(tab)
        onQuiverGuardTabClosed(tab)
        uiState.megaOffers.remove(tab.id)
        MediaCaptureStore.removeTab(tab.id)
        TabThumbnailCache.evict(this, tab.id)
        if (!tab.isIncognito) {
            FaviconCache.evict(this, tab.url)
            releasedProfiles.add(tab.profileId)
        }
        tabManager.closeTab(index)
    }
    releasedProfiles.forEach { wipeTemporaryIfUnused(it) }
}

private fun MainActivity.wipeTemporaryIfUnused(profileId: String) {
    if (profileId == WebProfiles.DEFAULT_ID) return
    if (BrowserHosts.usesProfile(profileId)) return
    if (ProfileRepository.get(this, profileId)?.temporary != true) return
    ProfileWiper.eraseData(this, profileId, keepDownloads = false)
}
