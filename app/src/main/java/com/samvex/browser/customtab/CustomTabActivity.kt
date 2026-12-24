package com.samvex.browser.customtab

import com.samvex.browser.ui.icons.SamvexIcons

import com.samvex.browser.ui.SamvexDropdownMenu
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.preference.PreferenceManager
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewFeature
import com.samvex.browser.profiles.WebProfiles
import com.samvex.browser.R
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.delegates.DownloadFolderPickerHost
import com.samvex.browser.browser.delegates.applyUserAgentMetadata
import com.samvex.browser.browser.delegates.desktopClientHints
import com.samvex.browser.browser.delegates.downloadFolderPickerIntent
import com.samvex.browser.browser.delegates.userAgentFor
import com.samvex.browser.browser.desktop.DesktopMode
import com.samvex.browser.browser.desktop.SitePermissionDesktopChoices
import com.samvex.browser.browser.webview.SamvexWebChromeClient
import com.samvex.browser.browser.webview.PageScriptGuard
import com.samvex.browser.browser.webview.loadJsAsset
import com.samvex.browser.ui.SamvexSnackbarHost
import com.samvex.browser.ui.OverlayHostActivity
import com.samvex.browser.ui.SnackbarHostActivity
import com.samvex.browser.browser.webview.SamvexWebView
import com.samvex.browser.browser.webview.SamvexWebViewClient
import com.samvex.browser.quiver.engine.QuiverGuardWebIntegration
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.SamvexComposeTheme
import com.samvex.browser.ui.theme.LocalSamvexColors
import com.samvex.browser.browser.webview.WebAccessibility
import com.samvex.browser.browser.webview.WebAppearance
import com.samvex.browser.util.copyToClipboard
import com.samvex.browser.util.ignoreErrors

class CustomTabActivity : SamvexActivity(), OverlayHostActivity, SnackbarHostActivity, DownloadFolderPickerHost {

    override var overlayContent by mutableStateOf<(@Composable () -> Unit)?>(null)

    override val snackbarHostState = SnackbarHostState()

    private val desktopMode = DesktopMode(SitePermissionDesktopChoices(this))
    private var desktopScript: ScriptHandler? = null
    private var webView: SamvexWebView? = null
    private var pageTitle by mutableStateOf("")
    private var pageUrl by mutableStateOf("")
    private var fullscreenView by mutableStateOf<View?>(null)
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var folderPickerCallback: ((Uri) -> Unit)? = null

    private val fileChooserLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        filePathCallback?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data))
        filePathCallback = null
    }

    private val folderPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.data?.takeIf { result.resultCode == RESULT_OK }?.let { folderPickerCallback?.invoke(it) }
        folderPickerCallback = null
    }

    override fun pickDownloadFolder(onPicked: (Uri) -> Unit) {
        folderPickerCallback = onPicked
        folderPickerLauncher.launch(downloadFolderPickerIntent())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startUrl = intent.data?.toString()
        if (startUrl == null) {
            finish()
            return
        }
        pageUrl = startUrl
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)

        val view = SamvexWebView(WebAppearance.contentContext(this, prefs))
        WebProfiles.bind(view, WebProfiles.resolve(this, intent.getStringExtra(EXTRA_PROFILE_ID)))
        view.settings.apply {
            javaScriptEnabled = prefs.getBoolean("javascript_enabled", true)
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        desktopMode.settleFor(startUrl, false)
        applyDesktopMode(view)
        bindDownloads(view)
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            PageScriptGuard.add(view, loadJsAsset("blob_url_keeper.js"), setOf("*"))
        }
        WebAccessibility.apply(this, view)
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(view, !prefs.getBoolean("block_third_party_cookies", true))
        }
        QuiverGuardWebIntegration.attach(this, view) { "custom_tab" }
        view.webViewClient = SamvexWebViewClient(
            prefs = prefs,
            onPageStartedCallback = { url -> onPageStarted(view, url) },
            onTabUrlUpdatedCallback = { _, url -> pageUrl = url },
            getDesktopHeaders = { if (desktopMode.enabled) desktopClientHints() else null },
            getTabId = { "custom_tab" }
        )
        view.webChromeClient = SamvexWebChromeClient(
            onTitleChanged = { pageTitle = it },
            onUrlChanged = { if (it.isNotEmpty()) pageUrl = it },
            onFullscreenShow = { fullscreen, callback -> enterFullscreen(fullscreen, callback) },
            onFullscreenHide = { leaveFullscreen() },
            isFullscreenActive = { fullscreenView != null },
            onFileChooser = { callback, params -> launchFileChooser(callback, params) }
        )
        webView = view
        loadPage(view, startUrl)

        setContent {
            SamvexComposeTheme {
                val colors = LocalSamvexColors.current
                BackHandler {
                    when {
                        fullscreenView != null -> fullscreenCallback?.onCustomViewHidden()
                        view.canGoBack() -> view.goBack()
                        else -> finish()
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(colors.surface)
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        CustomTabBar(
                            title = pageTitle,
                            url = pageUrl,
                            isDesktopMode = desktopMode.enabled,
                            onClose = { finish() },
                            onShare = { shareCurrent() },
                            onCopy = { copyCurrent() },
                            onDesktopMode = { toggleDesktopMode() },
                            onOpenInSamvex = { openInSamvex() }
                        )
                        val pageProgress = view.pageState.progress
                        if (view.pageState.isLoading && pageProgress in 1..99) {
                            LinearProgressIndicator(
                                progress = { pageProgress / 100f },
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.primary,
                                trackColor = colors.divider
                            )
                        }
                        AndroidView(
                            factory = { view },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                    overlayContent?.invoke()
                    fullscreenView?.let { fullscreen ->
                        AndroidView(
                            factory = { fullscreen },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        )
                    }
                    SamvexSnackbarHost(snackbarHostState)
                }
            }
        }
    }

    private fun applyDesktopMode(view: SamvexWebView) {
        view.settings.userAgentString = userAgentFor(desktopMode.enabled)
        applyUserAgentMetadata(view, desktopMode.enabled)
        desktopScript?.remove()
        desktopScript = null
        if (desktopMode.enabled && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            desktopScript = PageScriptGuard.add(view, loadJsAsset("desktop_mode.js"), setOf("*"))
        }
    }

    private fun loadPage(view: SamvexWebView, url: String) {
        if (desktopMode.enabled) view.loadUrl(url, desktopClientHints()) else view.loadUrl(url)
    }

    private fun reloadPage(view: SamvexWebView, url: String?) {
        if (desktopMode.enabled && url != null && url.startsWith("http")) view.loadUrl(url, desktopClientHints()) else view.reload()
    }

    private fun onPageStarted(view: SamvexWebView, url: String) {
        if (DesktopMode.webHostOf(url) == null || desktopMode.releaseReload(url)) return
        if (!desktopMode.settleFor(url, false)) return
        applyDesktopMode(view)
        if (desktopMode.enabled) desktopMode.holdReload(url)
        reloadPage(view, url)
    }

    private fun toggleDesktopMode() {
        val view = webView ?: return
        val url = view.url
        desktopMode.toggle(url, false)
        applyDesktopMode(view)
        reloadPage(view, url)
    }

    private fun enterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback) {
        if (fullscreenView != null) {
            callback.onCustomViewHidden()
            return
        }
        fullscreenCallback = callback
        fullscreenView = view
        WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun leaveFullscreen() {
        fullscreenCallback = null
        fullscreenView = null
        WindowCompat.getInsetsController(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
    }

    private fun launchFileChooser(callback: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams): Boolean {
        filePathCallback?.onReceiveValue(null)
        filePathCallback = callback
        val mimeTypes = params.acceptTypes.filter { it.contains('/') }
        val content = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeTypes.singleOrNull() ?: "*/*"
            if (mimeTypes.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes.toTypedArray())
            if (params.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        return try {
            fileChooserLauncher.launch(Intent.createChooser(content, null))
            true
        } catch (_: ActivityNotFoundException) {
            filePathCallback = null
            false
        }
    }

    private fun currentUrl(): String = pageUrl.ifEmpty { webView?.url ?: intent.data?.toString().orEmpty() }

    private fun shareCurrent() {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, currentUrl())
        ignoreErrors { startActivity(Intent.createChooser(send, null)) }
    }

    private fun copyCurrent() {
        copyToClipboard("", currentUrl(), getString(R.string.download_menu_link_copied))
    }

    private fun openInSamvex() {
        val open = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl()))
            .setClass(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ignoreErrors { startActivity(open) }
        finish()
    }

    override fun onResume() {
        super.onResume()
        webView?.onResume()
    }

    override fun onPause() {
        webView?.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        filePathCallback?.onReceiveValue(null)
        webView?.let {
            (it.parent as? ViewGroup)?.removeView(it)
            it.destroy()
        }
        webView = null
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PROFILE_ID = "com.samvex.browser.extra.CUSTOM_TAB_PROFILE_ID"

        fun intent(context: Context, url: String, profileId: String?): Intent =
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .setClass(context, CustomTabActivity::class.java)
                .putExtra(EXTRA_PROFILE_ID, profileId)
    }
}

@Composable
private fun CustomTabBar(
    title: String,
    url: String,
    isDesktopMode: Boolean,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onDesktopMode: () -> Unit,
    onOpenInSamvex: () -> Unit
) {
    val colors = LocalSamvexColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val host = remember(url) { runCatching { Uri.parse(url).host }.getOrNull().orEmpty() }
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onClose) {
            Icon(SamvexIcons.Close, contentDescription = stringResource(R.string.action_close), tint = colors.iconTint)
        }
        Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                text = title.ifEmpty { host },
                color = colors.onSurface,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = host,
                color = colors.secondaryText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(SamvexIcons.MoreVert, contentDescription = stringResource(R.string.shortcut_manager_more_options), tint = colors.iconTint)
            }
            SamvexDropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                ListMenuItem(SamvexIcons.Share, stringResource(R.string.download_menu_share), checked = false) {
                    menuOpen = false; onShare()
                }
                ListMenuItem(SamvexIcons.ContentCopy, stringResource(R.string.downloads_sheet_copy_link), checked = false) {
                    menuOpen = false; onCopy()
                }
                ListMenuItem(SamvexIcons.DesktopWindows, stringResource(R.string.desktop_mode), checked = isDesktopMode) {
                    menuOpen = false; onDesktopMode()
                }
                ListMenuItem(SamvexIcons.OpenInNew, stringResource(R.string.custom_tab_open_in_samvex), checked = false) {
                    menuOpen = false; onOpenInSamvex()
                }
            }
        }
    }
}
