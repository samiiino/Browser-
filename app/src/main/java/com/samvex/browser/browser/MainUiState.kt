package com.samvex.browser.browser

import com.samvex.browser.browser.toolbar.AddressBarLeadingAction
import com.samvex.browser.util.UrlDisplayMode
import com.samvex.browser.shortcuts.ShortcutLinkScope
import com.samvex.browser.shortcuts.ShortcutOverrides
import com.samvex.browser.shortcuts.WebAppShortcut
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import com.samvex.browser.blocker.blockedpage.WebsiteBlockedRequest
import com.samvex.browser.bookmarks.FolderTreeEntry
import com.samvex.browser.browser.dialogs.ColorPickerRequest
import com.samvex.browser.browser.dialogs.CookiesControlExportRequest
import com.samvex.browser.browser.dialogs.CookiesControlImportRequest
import com.samvex.browser.browser.dialogs.CookiesControlRequest
import com.samvex.browser.browser.dialogs.CreateShortcutRequest
import com.samvex.browser.browser.dialogs.DateTimePickerRequest
import com.samvex.browser.browser.dialogs.HttpAuthRequest
import com.samvex.browser.browser.dialogs.HttpsOnlyRequest
import com.samvex.browser.browser.dialogs.JsDialogRequest
import com.samvex.browser.browser.dialogs.PopupAlertRequest
import com.samvex.browser.browser.dialogs.RefreshLinkDialogRequest
import com.samvex.browser.browser.dialogs.SelectPickerRequest
import com.samvex.browser.browser.dialogs.SslWarningRequest
import com.samvex.browser.browser.find.FindUiState
import com.samvex.browser.browser.home.HomeEditRequest
import com.samvex.browser.browser.sheets.ContentPreviewRequest
import com.samvex.browser.browser.sheets.ImageLongPressRequest
import com.samvex.browser.browser.sheets.LinkLongPressRequest
import com.samvex.browser.browser.siteinfo.SiteInfoRequest
import com.samvex.browser.browser.toolbar.ToolbarLayout
import com.samvex.browser.browser.video.VideoUiState
import com.samvex.browser.browser.webview.OpenInAppRequest
import com.samvex.browser.browser.webview.PageState
import com.samvex.browser.browser.desktop.DesktopMode
import com.samvex.browser.downloads.DownloadConflictDialogRequest
import com.samvex.browser.downloads.mega.MegaLink
import com.samvex.browser.parental.ParentalGateRequest
import com.samvex.browser.quiver.QuiverGuardBlockedRequest
import com.samvex.browser.tabs.TabBarPlacement
import com.samvex.browser.tabs.TabGroupBarState
import com.samvex.browser.tabs.TabStripState
import com.samvex.browser.translation.TranslateBarRequest
import com.samvex.browser.ui.WebPermissionDialogRequest
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig
import com.samvex.browser.userscripts.UserScriptInstallPromptRequest

internal data class MegaOffer(val link: MegaLink, val userAgent: String)

internal enum class AddressBarPosition { TOP, BOTTOM, SPLIT }

internal enum class SuggestionType { FIND_IN_PAGE, TAB, BOOKMARK, HISTORY, SUGGESTION }

internal data class SuggestionItem(
    val query: String,
    val displayText: String,
    val type: SuggestionType,
    val tabId: String? = null
)

internal class MainUiState(private val desktopMode: DesktopMode) {

    var addressBarPosition by mutableStateOf(AddressBarPosition.TOP)

    var addressBarTextTop by mutableStateOf("")
    var addressBarTextBottom by mutableStateOf("")
    var addressBarSecureTop by mutableStateOf(true)
    var addressBarSecureBottom by mutableStateOf(true)

    var searchOverlayOpen by mutableStateOf(false)
    var searchOverlayIsBottom by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var suggestions by mutableStateOf<List<SuggestionItem>>(emptyList())


    var activePage by mutableStateOf(PageState.NONE)
    val pageLoadProgress: Int get() = activePage.progress
    val isPageLoading: Boolean get() = activePage.isLoading

    val canGoBack: Boolean get() = activePage.canGoBack
    val canGoForward: Boolean get() = activePage.canGoForward
    var isBookmarked by mutableStateOf(false)
    var hasActiveUrl by mutableStateOf(false)
    var isHomePage by mutableStateOf(false)
    val isDesktopMode: Boolean get() = desktopMode.enabled
    var homepageRefresh by mutableIntStateOf(0)

    var bookmarkFolderDialogOpen by mutableStateOf(false)
    var bookmarkFolderTree by mutableStateOf<List<FolderTreeEntry>>(emptyList())
    var pendingBookmarkUrl by mutableStateOf("")
    var pendingBookmarkTitle by mutableStateOf("")

    var tabCountText by mutableStateOf("1")
    var isIncognito by mutableStateOf(false)
    var isMediaCaptureEnabled by mutableStateOf(true)
    var leadingAction by mutableStateOf(AddressBarLeadingAction.HOME)
    var homeButtonOnRight by mutableStateOf(false)
    var urlDisplayMode by mutableStateOf(UrlDisplayMode.SIMPLE)
    var toolbarLayout by mutableStateOf(ToolbarLayout.DEFAULT)
    var activeTabId by mutableStateOf<String?>(null)
    val megaOffers = mutableStateMapOf<String, MegaOffer>()

    var topBarFraction by mutableFloatStateOf(0f)
    var bottomBarFraction by mutableFloatStateOf(0f)

    var topBarAnimating: Boolean = false
    var bottomBarAnimating: Boolean = false
    var barsTargetHidden: Boolean = false

    var topBarFullHeightPx by mutableIntStateOf(0)
    var bottomBarFullHeightPx by mutableIntStateOf(0)
    var statusBarInsetPx by mutableIntStateOf(0)
    var cachedStatusBarInsetPx by mutableIntStateOf(0)
    var navBarInsetPx by mutableIntStateOf(0)
    var systemNavInsetPx by mutableIntStateOf(0)
    var hideStatusBar by mutableStateOf(false)
    var hideSystemNavigation by mutableStateOf(false)

    var contentPaddingTopPx by mutableIntStateOf(0)
    var contentPaddingBottomPx by mutableIntStateOf(0)
    var imeInsetPx by mutableIntStateOf(0)

    var isFullscreen by mutableStateOf(false)
    val video = VideoUiState()
    val find = FindUiState()
    var isShortcutFrameless by mutableStateOf(false)
    var framelessThemeColor by mutableStateOf<Int?>(null)
    var framelessLinkScope: ShortcutLinkScope? = null
    var activeShortcut: WebAppShortcut? = null
    val shortcutOverrides: ShortcutOverrides? get() = activeShortcut?.overrides
    var shortcutSplash by mutableStateOf<ShortcutSplash?>(null)

    var imageLongPressRequest by mutableStateOf<ImageLongPressRequest?>(null)
    var linkLongPressRequest by mutableStateOf<LinkLongPressRequest?>(null)
    var contentPreviewRequest by mutableStateOf<ContentPreviewRequest?>(null)
    var selectPickerRequest by mutableStateOf<SelectPickerRequest?>(null)
    var jsDialogRequest by mutableStateOf<JsDialogRequest?>(null)
    var dateTimePickerRequest by mutableStateOf<DateTimePickerRequest?>(null)
    var colorPickerRequest by mutableStateOf<ColorPickerRequest?>(null)
    var httpAuthRequest by mutableStateOf<HttpAuthRequest?>(null)
    var sslWarningRequest by mutableStateOf<SslWarningRequest?>(null)
    var httpsOnlyRequest by mutableStateOf<HttpsOnlyRequest?>(null)

    var confirmDialogConfig by mutableStateOf<ConfirmDialogConfig?>(null)
    var conflictDialogRequest by mutableStateOf<DownloadConflictDialogRequest?>(null)
    var webPermissionDialogRequest by mutableStateOf<WebPermissionDialogRequest?>(null)
    var popupAlertRequest by mutableStateOf<PopupAlertRequest?>(null)
    var refreshLinkDialogRequest by mutableStateOf<RefreshLinkDialogRequest?>(null)
    var profilePickerOpen by mutableStateOf(false)
    var profileRevision by mutableIntStateOf(0)
    var tabGroupBar by mutableStateOf<TabGroupBarState?>(null)
    var tabMenuFocusGroupId by mutableStateOf<String?>(null)
    var tabsRevision by mutableIntStateOf(0)
    var tabStrip by mutableStateOf<TabStripState?>(null)
    var tabStripNewGroupTabId by mutableStateOf<String?>(null)
    var tabStripPosition by mutableStateOf(TabBarPlacement.FOLLOW)
    var tabGroupBarPosition by mutableStateOf(TabBarPlacement.FOLLOW)
    var cookiesControlRequest by mutableStateOf<CookiesControlRequest?>(null)
    var siteInfoRequest by mutableStateOf<SiteInfoRequest?>(null)
    var cookiesControlExportRequest by mutableStateOf<CookiesControlExportRequest?>(null)
    var cookiesControlImportRequest by mutableStateOf<CookiesControlImportRequest?>(null)
    var createShortcutRequest by mutableStateOf<CreateShortcutRequest?>(null)
    var favoriteRequest by mutableStateOf<HomeEditRequest?>(null)
    var openInAppRequest by mutableStateOf<OpenInAppRequest?>(null)
    var userScriptInstallPromptRequest by mutableStateOf<UserScriptInstallPromptRequest?>(null)
    var websiteBlockedRequest by mutableStateOf<WebsiteBlockedRequest?>(null)
    var parentalGate by mutableStateOf<ParentalGateRequest?>(null)
    var quiverGuardBlockedRequest by mutableStateOf<QuiverGuardBlockedRequest?>(null)
    var translateBarRequest by mutableStateOf<TranslateBarRequest?>(null)
    var showTranslateButton by mutableStateOf(true)
}
