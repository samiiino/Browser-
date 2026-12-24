package com.samvex.browser.browser.menu

import android.content.Intent
import android.net.Uri
import com.samvex.browser.R
import com.samvex.browser.blocker.WebsiteBlocker
import com.samvex.browser.blocker.WebsiteBlockerActivity
import com.samvex.browser.bookmarks.BookmarkManager
import com.samvex.browser.bookmarks.BookmarksActivity
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.delegates.applyDataSaverSiteState
import com.samvex.browser.browser.delegates.exitSamvex
import com.samvex.browser.browser.delegates.navGoBack
import com.samvex.browser.browser.delegates.navGoForward
import com.samvex.browser.browser.delegates.navGoHome
import com.samvex.browser.browser.delegates.navRefreshOrStop
import com.samvex.browser.browser.delegates.navToggleBookmark
import com.samvex.browser.browser.delegates.openCookiesControl
import com.samvex.browser.browser.delegates.openCreateFavorite
import com.samvex.browser.browser.delegates.openGrabber
import com.samvex.browser.browser.delegates.openNewTab
import com.samvex.browser.browser.delegates.openSiteInfo
import com.samvex.browser.browser.delegates.openTranslatePage
import com.samvex.browser.browser.delegates.openTranslationSettings
import com.samvex.browser.browser.delegates.openWebThemeSettings
import com.samvex.browser.browser.delegates.reloadActiveTabWithHeaders
import com.samvex.browser.browser.delegates.resolveWebThemeFollow
import com.samvex.browser.browser.delegates.toggleDesktopMode
import com.samvex.browser.browser.toolbar.ToolbarPrefs
import com.samvex.browser.browser.delegates.toggleTabMute
import com.samvex.browser.browser.delegates.toggleWebTheme
import com.samvex.browser.browser.dialogs.CreateShortcutRequest
import com.samvex.browser.browser.find.openFind
import com.samvex.browser.browser.home.isSamvexHomeUrl
import com.samvex.browser.browser.sheets.ContentPreviewRequest
import com.samvex.browser.browser.webview.SamvexWebViewClient
import com.samvex.browser.browser.webview.loadJsAsset
import com.samvex.browser.downloads.SamvexDownloadManager
import com.samvex.browser.downloads.DownloadStatus
import com.samvex.browser.downloads.DownloadsActivity
import com.samvex.browser.history.HistoryActivity
import com.samvex.browser.profiles.ProfileRepository
import com.samvex.browser.profiles.ProfilesActivity
import com.samvex.browser.quiver.FilterListDatabase
import com.samvex.browser.quiver.QuiverGuardActivity
import com.samvex.browser.quiver.engine.BlockedRequestCounter
import com.samvex.browser.settings.SettingsActivity
import com.samvex.browser.settings.datasaver.DataSaverExceptionActivity
import com.samvex.browser.settings.datasaver.DataSaverMode
import com.samvex.browser.settings.datasaver.DataSaverSiteException
import com.samvex.browser.settings.desktopmode.DesktopModeActivity
import com.samvex.browser.settings.menucustomization.MenuCustomizationActivity
import com.samvex.browser.settings.quiverguardexception.QuiverGuardExceptionActivity
import com.samvex.browser.settings.shortcutmanager.ShortcutManagerActivity
import com.samvex.browser.settings.sitepermissions.SitePermissionDatabase
import com.samvex.browser.settings.sitepermissions.SitePermissionManager
import com.samvex.browser.ui.theme.AppearancePrefs
import com.samvex.browser.ui.theme.ThemeMode
import com.samvex.browser.userscripts.UserScriptState
import com.samvex.browser.userscripts.UserScriptsActivity
import com.samvex.browser.util.get
import com.samvex.browser.util.ignoreErrors
import com.samvex.browser.util.set
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import com.samvex.browser.mediacapture.MediaCapturePrefs

internal data class BrowserMenuPageState(
    val isBookmarked: Boolean,
    val isDataSaverExceptionForSite: Boolean,
    val isQuiverGuardExceptionForSite: Boolean,
    val openInAppEnabled: Boolean,
    val openInAppLabel: String?
)

internal data class BrowserMenuSnapshot(
    val url: String,
    val title: String,
    val isSecure: Boolean,
    val isWebPage: Boolean,
    val showNavRow: Boolean,
    val canGoBack: Boolean,
    val canGoForward: Boolean,
    val page: BrowserMenuPageState,
    val isLoading: Boolean,
    val isDesktopMode: Boolean,
    val isWebThemeFollowingApp: Boolean,
    val isDataSaverEnabled: Boolean,
    val pendingDownloadCount: Long,
    val isMediaCaptureEnabled: Boolean,
    val isUserScriptsEnabled: Boolean,
    val isQuiverGuardEnabled: Boolean,
    val quiverGuardBlockedCount: Long,
    val isWebsiteBlockerEnabled: Boolean,
    val canCreateShortcut: Boolean,
    val canToggleTabMute: Boolean,
    val isTabMuted: Boolean,
    val canUseCookiesControl: Boolean,
    val canTranslatePage: Boolean,
    val isPageTranslated: Boolean,
    val layout: BrowserMenuLayout,
    val isIncognito: Boolean = false
)

internal class BrowserMenuActions(
    val onGoBack: () -> Unit = {},
    val onGoForward: () -> Unit = {},
    val onHome: () -> Unit = {},
    val onRefreshOrStop: () -> Unit = {},
    val onToggleBookmark: () -> Unit = {},
    val onNewTab: () -> Unit = {},
    val onIncognito: () -> Unit = {},
    val onNewProfileTab: () -> Unit = {},
    val onOpenProfiles: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onOpenInApp: () -> Unit = {},
    val onCreateShortcut: () -> Unit = {},
    val onCreateFavorite: () -> Unit = {},
    val onOpenShortcutManager: () -> Unit = {},
    val onDownloads: () -> Unit = {},
    val onOpenDownloadSettings: () -> Unit = {},
    val onMediaCapture: () -> Unit = {},
    val onGrabber: () -> Unit = {},
    val onUserScripts: () -> Unit = {},
    val onOpenUserScriptsSettings: () -> Unit = {},
    val onQuiverGuard: () -> Unit = {},
    val onOpenQuiverGuardSettings: () -> Unit = {},
    val onDisableQuiverGuardForSite: () -> Unit = {},
    val onOpenQuiverGuardSiteSettings: () -> Unit = {},
    val onBookmarks: () -> Unit = {},
    val onHistory: () -> Unit = {},
    val onDesktopMode: () -> Unit = {},
    val onWebTheme: () -> Unit = {},
    val onSettings: () -> Unit = {},
    val onReaderMode: () -> Unit = {},
    val onFindInPage: () -> Unit = {},
    val onDataSaver: () -> Unit = {},
    val onOpenDataSaverSettings: () -> Unit = {},
    val onOpenDesktopModeSettings: () -> Unit = {},
    val onOpenWebThemeSettings: () -> Unit = {},
    val onOpenDataSaverSiteSettings: () -> Unit = {},
    val onDisableDataSaverForSite: () -> Unit = {},
    val onToggleTabMute: () -> Unit = {},
    val onWebsiteBlocker: () -> Unit = {},
    val onOpenWebsiteBlockerSettings: () -> Unit = {},
    val onCookiesControl: () -> Unit = {},
    val onTranslate: () -> Unit = {},
    val onOpenTranslationSettings: () -> Unit = {},
    val onSiteInfo: () -> Unit = {},
    val onCustomize: () -> Unit = {},
    val onExit: () -> Unit = {}
)

internal fun MainActivity.buildMenuSnapshot(previous: BrowserMenuSnapshot?): BrowserMenuSnapshot {
    val position = prefs[ToolbarPrefs.ADDRESS_BAR_POSITION]
    val tab = tabManager.activeTab
    val wv = tab?.webView
    val currentUrl = wv?.url ?: ""
    val cachedPage = previous?.takeIf { it.url == currentUrl }?.page
    val page = BrowserMenuPageState(
        isBookmarked = currentUrl.isNotEmpty() && uiState.hasActiveUrl && uiState.isBookmarked,
        isDataSaverExceptionForSite = cachedPage?.isDataSaverExceptionForSite ?: false,
        isQuiverGuardExceptionForSite = cachedPage?.isQuiverGuardExceptionForSite ?: false,
        openInAppEnabled = cachedPage?.openInAppEnabled ?: false,
        openInAppLabel = cachedPage?.openInAppLabel
    )
    val isHttp = currentUrl.startsWith("http://") || currentUrl.startsWith("https://")

    return BrowserMenuSnapshot(
        url = currentUrl,
        isIncognito = tab?.isIncognito == true,
        title = tab?.title.orEmpty(),
        isSecure = currentUrl.startsWith("https://"),
        isWebPage = isHttp && !isSamvexHomeUrl(currentUrl),
        showNavRow = position != "split",
        canGoBack = wv?.canGoBack() == true,
        canGoForward = wv?.canGoForward() == true,
        page = page,
        isLoading = uiState.isPageLoading,
        isDesktopMode = desktopMode.enabled,
        isWebThemeFollowingApp = resolveWebThemeFollow(currentUrl, tab?.isIncognito == true),
        isDataSaverEnabled = prefs[DataSaverMode.ENABLED],
        pendingDownloadCount = SamvexDownloadManager.downloadsFlow.value
            .count { it.status in DownloadStatus.RUNNING_OR_QUEUED }.toLong(),
        isMediaCaptureEnabled = prefs[MediaCapturePrefs.ENABLED],
        isUserScriptsEnabled = UserScriptState.isEnabled(this),
        isQuiverGuardEnabled = prefs.getBoolean("quiver_guard_enabled", false),
        quiverGuardBlockedCount = tab?.id?.let { BlockedRequestCounter.getTabCount(it) } ?: 0L,
        isWebsiteBlockerEnabled = prefs[WebsiteBlocker.ENABLED],
        canCreateShortcut = currentUrl.isNotEmpty(),
        canToggleTabMute = wv?.audioState?.let { it.audible || it.muted } == true,
        isTabMuted = wv?.audioState?.muted == true,
        canUseCookiesControl = tab?.isIncognito == false && isHttp,
        canTranslatePage = isHttp,
        isPageTranslated = wv?.translator?.state?.value?.isRequested == true,
        layout = BrowserMenuCustomizationStore.readLayout(prefs)
    )
}

internal suspend fun MainActivity.loadMenuPageState(url: String): BrowserMenuPageState {
    val webClient = tabManager.activeTab?.webView?.webViewClient as? SamvexWebViewClient
    val appContext = applicationContext
    return withContext(Dispatchers.IO) {
        val uri = url.takeIf { it.isNotEmpty() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        val isWebUrl = uri != null && (uri.scheme == "http" || uri.scheme == "https")
        val appMatches = if (uri != null && webClient != null && isWebUrl) {
            runCatching { webClient.resolveAppMatches(uri, appContext) }.getOrDefault(emptyList())
        } else emptyList()
        val openInAppLabel = if (appMatches.size == 1) {
            val appLabel = runCatching { appMatches[0].loadLabel(appContext.packageManager).toString() }.getOrNull()
            appLabel?.let { appContext.getString(R.string.menu_open_in_named_app, it) }
        } else null
        val quiverException = isWebUrl && runCatching {
            val host = uri.host
            host != null && SitePermissionManager.getState(appContext, host, SitePermissionDatabase.TYPE_QUIVER_GUARD_EXCEPTION) != null
        }.getOrDefault(false)
        BrowserMenuPageState(
            isBookmarked = url.isNotEmpty() && runCatching { BookmarkManager.isBookmarked(appContext, url) }.getOrDefault(false),
            isDataSaverExceptionForSite = runCatching { DataSaverSiteException.isExceptedUrl(appContext, url) }.getOrDefault(false),
            isQuiverGuardExceptionForSite = quiverException,
            openInAppEnabled = appMatches.isNotEmpty(),
            openInAppLabel = openInAppLabel
        )
    }
}

internal fun MainActivity.buildMenuActions(dismiss: () -> Unit): BrowserMenuActions = BrowserMenuActions(
    onGoBack = { dismiss(); navGoBack() },
    onGoForward = { dismiss(); navGoForward() },
    onHome = { dismiss(); navGoHome() },
    onRefreshOrStop = { dismiss(); navRefreshOrStop() },
    onToggleBookmark = { dismiss(); navToggleBookmark() },
    onNewTab = { dismiss(); openNewTab(false) },
    onIncognito = { dismiss(); openNewTab(true) },
    onNewProfileTab = { dismiss(); openNewProfileTab() },
    onOpenProfiles = { dismiss(); onMenuOpenProfiles() },
    onShare = { dismiss(); onMenuShare() },
    onOpenInApp = { dismiss(); openCurrentPageInApp() },
    onCreateShortcut = { dismiss(); requestShortcutForCurrentPage() },
    onCreateFavorite = { dismiss(); openCreateFavorite() },
    onOpenShortcutManager = { dismiss(); startActivity(Intent(this, ShortcutManagerActivity::class.java)) },
    onDownloads = { dismiss(); onMenuDownloads() },
    onOpenDownloadSettings = { dismiss(); openSettingsPage("download_settings") },
    onMediaCapture = { dismiss(); prefs[MediaCapturePrefs.ENABLED] = !prefs[MediaCapturePrefs.ENABLED] },
    onGrabber = { dismiss(); openGrabber() },
    onUserScripts = { dismiss(); UserScriptState.setEnabled(this, !UserScriptState.isEnabled(this)) },
    onOpenUserScriptsSettings = { dismiss(); startActivity(Intent(this, UserScriptsActivity::class.java)) },
    onQuiverGuard = { dismiss(); toggleQuiverGuard() },
    onOpenQuiverGuardSettings = { dismiss(); startActivity(Intent(this, QuiverGuardActivity::class.java)) },
    onDisableQuiverGuardForSite = { dismiss(); toggleQuiverGuardForCurrentSite() },
    onOpenQuiverGuardSiteSettings = { dismiss(); startActivity(Intent(this, QuiverGuardExceptionActivity::class.java)) },
    onBookmarks = { dismiss(); onMenuBookmarks() },
    onHistory = { dismiss(); onMenuHistory() },
    onDesktopMode = { dismiss(); toggleDesktopMode() },
    onWebTheme = { dismiss(); toggleWebTheme() },
    onSettings = { dismiss(); onMenuSettings() },
    onReaderMode = { dismiss(); openReaderMode() },
    onFindInPage = { dismiss(); openFind() },
    onDataSaver = { dismiss(); prefs[DataSaverMode.ENABLED] = !prefs[DataSaverMode.ENABLED] },
    onOpenDataSaverSettings = { dismiss(); openSettingsPage("data_saver") },
    onOpenDesktopModeSettings = { dismiss(); startActivity(Intent(this, DesktopModeActivity::class.java)) },
    onOpenWebThemeSettings = { dismiss(); openWebThemeSettings() },
    onOpenDataSaverSiteSettings = { dismiss(); startActivity(Intent(this, DataSaverExceptionActivity::class.java)) },
    onDisableDataSaverForSite = { dismiss(); toggleDataSaverForCurrentSite() },
    onToggleTabMute = { dismiss(); tabManager.activeTab?.let { toggleTabMute(it.id) } },
    onWebsiteBlocker = { dismiss(); toggleWebsiteBlocker() },
    onOpenWebsiteBlockerSettings = { dismiss(); startActivity(Intent(this, WebsiteBlockerActivity::class.java)) },
    onCookiesControl = { dismiss(); openCookiesControl() },
    onTranslate = { dismiss(); openTranslatePage() },
    onOpenTranslationSettings = { dismiss(); openTranslationSettings() },
    onSiteInfo = { dismiss(); openSiteInfo() },
    onCustomize = { dismiss(); startActivity(Intent(this, MenuCustomizationActivity::class.java)) },
    onExit = { dismiss(); exitSamvex() }
)

internal fun MainActivity.onMenuOpenProfiles() { startActivity(Intent(this, ProfilesActivity::class.java)) }
internal fun MainActivity.onMenuDownloads() { startActivity(Intent(this, DownloadsActivity::class.java)) }
internal fun MainActivity.onMenuBookmarks() { startActivity(Intent(this, BookmarksActivity::class.java)) }
internal fun MainActivity.onMenuHistory() { startActivity(Intent(this, HistoryActivity::class.java)) }
internal fun MainActivity.onMenuSettings() { startActivity(Intent(this, SettingsActivity::class.java)) }

internal fun MainActivity.onMenuShare() {
    val shareUrl = tabManager.activeTab?.webView?.url
    if (isSamvexHomeUrl(shareUrl)) return
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareUrl)
    }
    startActivity(Intent.createChooser(i, getString(R.string.share_url)))
}

private fun MainActivity.openSettingsPage(page: String) {
    startActivity(Intent(this, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_OPEN_FRAGMENT, page))
}

private fun MainActivity.openNewProfileTab() {
    if (ProfileRepository.all(this).isEmpty()) {
        startActivity(Intent(this, ProfilesActivity::class.java))
    } else {
        uiState.profilePickerOpen = true
    }
}

private fun MainActivity.openCurrentPageInApp() {
    val currentUrl = tabManager.activeTab?.webView?.url?.takeUnless { isSamvexHomeUrl(it) } ?: return
    val currentUri = runCatching { Uri.parse(currentUrl) }.getOrNull() ?: return
    val webClient = tabManager.activeTab?.webView?.webViewClient as? SamvexWebViewClient ?: return
    val appMatches = webClient.resolveAppMatches(currentUri, this)
    if (appMatches.size == 1) {
        val intent = Intent(Intent.ACTION_VIEW, currentUri)
            .setPackage(appMatches[0].activityInfo.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ignoreErrors { startActivity(intent) }
    } else {
        webClient.tryOpenInApp(tabManager.activeTab?.webView ?: return, currentUri, force = true)
    }
}

internal fun MainActivity.requestShortcutForCurrentPage() {
    val tab = tabManager.activeTab ?: return
    val url = tab.webView.url
    if (url.isNullOrEmpty() || isSamvexHomeUrl(url)) return
    val manifest = tab.webView.pageState.manifest
    uiState.createShortcutRequest = CreateShortcutRequest(
        pageUrl = url,
        initialName = manifest?.label ?: tab.title.ifBlank { url },
        manifest = manifest
    )
}

private fun MainActivity.toggleQuiverGuard() {
    val enabled = !prefs.getBoolean("quiver_guard_enabled", false)
    if (enabled) {
        val filterListDb = FilterListDatabase(this)
        val hasActive = try {
            filterListDb.hasActiveFilterLists()
        } finally {
            filterListDb.close()
        }
        if (!hasActive) {
            startActivity(
                Intent(this, QuiverGuardActivity::class.java)
                    .putExtra(QuiverGuardActivity.EXTRA_SHOW_SETUP_GUIDE, true)
            )
            return
        }
    }
    prefs.edit().putBoolean("quiver_guard_enabled", enabled).apply()
}

private fun MainActivity.toggleQuiverGuardForCurrentSite() {
    val tab = tabManager.activeTab ?: return
    val wv = tab.webView
    val currentUrl = wv.url ?: return
    if (!currentUrl.startsWith("http://") && !currentUrl.startsWith("https://")) return
    val host = runCatching { Uri.parse(currentUrl).host }.getOrNull() ?: return
    if (tab.isIncognito) return
    val isExcepted = SitePermissionManager.getState(this, host, SitePermissionDatabase.TYPE_QUIVER_GUARD_EXCEPTION) != null
    if (isExcepted) {
        SitePermissionManager.deleteEntry(this, host, SitePermissionDatabase.TYPE_QUIVER_GUARD_EXCEPTION)
    } else {
        SitePermissionManager.setState(
            this, host,
            SitePermissionDatabase.TYPE_QUIVER_GUARD_EXCEPTION,
            SitePermissionDatabase.STATE_ALLOW
        )
        BlockedRequestCounter.resetTab(tab.id)
    }
    wv.reload()
}

private fun MainActivity.toggleDataSaverForCurrentSite() {
    val tab = tabManager.activeTab ?: return
    val currentUrl = tab.webView.url ?: return
    if (!currentUrl.startsWith("http://") && !currentUrl.startsWith("https://")) return
    val host = runCatching { Uri.parse(currentUrl).host }.getOrNull() ?: return
    if (tab.isIncognito) return
    if (DataSaverSiteException.isExcepted(this, host)) {
        DataSaverSiteException.remove(this, host)
    } else {
        DataSaverSiteException.add(this, host)
    }
    applyDataSaverSiteState(tab, currentUrl)
    reloadActiveTabWithHeaders()
}

private fun MainActivity.toggleWebsiteBlocker() {
    if (prefs[WebsiteBlocker.ENABLED]) {
        startActivity(
            Intent(this, WebsiteBlockerActivity::class.java)
                .putExtra(WebsiteBlockerActivity.EXTRA_REQUEST_DISABLE, true)
        )
    } else {
        prefs[WebsiteBlocker.ENABLED] = true
    }
}

private fun MainActivity.openReaderMode() {
    val wv = tabManager.activeTab?.webView ?: return
    val pageUrl = wv.url ?: return
    wv.evaluateJavascript(loadJsAsset("reader_mode.js")) { raw ->
        if (isFinishing) return@evaluateJavascript
        val json = runCatching {
            val unescaped = raw?.removeSurrounding("\"")
                ?.replace("\\\"", "\"")
                ?.replace("\\\\", "\\")
                ?.replace("\\n", "\n")
                ?.replace("\\t", "\t")
                ?: ""
            JSONObject(unescaped)
        }.getOrNull() ?: return@evaluateJavascript
        val title = json.optString("title", "")
        val content = json.optString("content", "")
        val isDark = !ThemeMode.isLight(prefs[AppearancePrefs.THEME])
        val html = readerModeHtml(content, isDark)
        runOnUiThread {
            uiState.contentPreviewRequest = ContentPreviewRequest.forReaderMode(pageUrl, title, html)
        }
    }
}

private fun readerModeHtml(content: String, isDark: Boolean): String {
    val bgColor = if (isDark) "#121212" else "#ffffff"
    val textColor = if (isDark) "#e0e0e0" else "#1a1a1a"
    val secondaryColor = if (isDark) "#aaaaaa" else "#555555"
    val linkColor = if (isDark) "#90caf9" else "#1a73e8"
    return """<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
body{font-family:Georgia,'Times New Roman',serif;font-size:18px;line-height:1.75;max-width:700px;margin:0 auto;padding:16px 20px 32px;background-color:$bgColor;color:$textColor;}
h1,h2,h3,h4,h5,h6{font-family:-apple-system,sans-serif;line-height:1.3;color:$textColor;}
a{color:$linkColor;}
img{max-width:100%;height:auto;display:block;margin:12px auto;}
pre,code{overflow-x:auto;font-size:14px;}
blockquote{border-left:3px solid $secondaryColor;margin:0;padding:4px 16px;color:$secondaryColor;}
figure{margin:12px 0;}
figcaption{font-size:13px;color:$secondaryColor;text-align:center;margin-top:4px;}
table{border-collapse:collapse;width:100%;}
td,th{border:1px solid $secondaryColor;padding:6px 8px;}
</style>
</head>
<body>$content</body>
</html>"""
}
