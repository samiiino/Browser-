package com.samvex.browser.browser

import androidx.lifecycle.Lifecycle
import com.samvex.browser.browser.delegates.applyDataSaverSettings
import com.samvex.browser.browser.delegates.onBackgroundPlaybackCommand
import com.samvex.browser.browser.delegates.onNetworkChanged
import com.samvex.browser.browser.delegates.onTranslationOffered
import com.samvex.browser.browser.media.BackgroundPlayback
import com.samvex.browser.browser.network.NetworkSwitchMonitor
import com.samvex.browser.browser.webview.SamvexWebView
import com.samvex.browser.downloads.SamvexDownloadManager
import com.samvex.browser.settings.datasaver.DataSaverMode
import com.samvex.browser.translation.SamvexTranslations
import java.util.concurrent.CopyOnWriteArrayList

internal object BrowserHosts {

    private val hosts = CopyOnWriteArrayList<MainActivity>()

    fun register(host: MainActivity) {
        hosts.remove(host)
        hosts.add(host)
        if (hosts.size == 1) attachHooks()
    }

    fun bringToFront(host: MainActivity) {
        if (hosts.remove(host)) hosts.add(host)
    }

    fun unregister(host: MainActivity) {
        if (hosts.remove(host) && hosts.isEmpty()) detachHooks()
    }

    fun usesProfile(profileId: String): Boolean =
        hosts.any { host -> host.tabManager.tabs.any { !it.isIncognito && it.profileId == profileId } }

    fun hasWebApps(): Boolean = hosts.any { it.isWebApp }

    private fun hostOfTab(tabId: String): MainActivity? =
        hosts.firstOrNull { host -> host.tabManager.find(tabId) != null }

    private fun hostOf(view: SamvexWebView): MainActivity? =
        hosts.firstOrNull { host -> host.tabManager.tabs.any { it.webView === view } }

    private fun attachHooks() {
        DataSaverMode.onActiveChanged = { hosts.forEach { it.applyDataSaverSettings() } }
        SamvexDownloadManager.incognitoSource = {
            hosts.any { it.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && it.tabManager.activeTab?.isIncognito == true }
        }
        SamvexTranslations.offerHandler = { view ->
            hostOf(view)?.let { host -> host.runOnUiThread { host.onTranslationOffered(view) } }
        }
        NetworkSwitchMonitor.listener = { change -> hosts.forEach { it.onNetworkChanged(change) } }
        BackgroundPlayback.commandHandler = { command ->
            val host = BackgroundPlayback.session.value?.tabId?.let(::hostOfTab)
            if (host == null) BackgroundPlayback.clear() else host.runOnUiThread { host.onBackgroundPlaybackCommand(command) }
        }
        BackgroundPlayback.contentIntentResolver = { tabId -> hostOfTab(tabId)?.tabIntent(tabId) }
    }

    private fun detachHooks() {
        DataSaverMode.onActiveChanged = null
        SamvexDownloadManager.incognitoSource = null
        SamvexTranslations.offerHandler = null
        NetworkSwitchMonitor.listener = null
        BackgroundPlayback.commandHandler = null
        BackgroundPlayback.contentIntentResolver = null
    }
}
