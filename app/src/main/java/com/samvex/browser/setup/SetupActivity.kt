package com.samvex.browser.setup

import com.samvex.browser.ui.theme.SurfaceIntensity
import android.Manifest
import android.app.ActivityOptions
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.customtheme.isCustomAccent
import com.samvex.browser.privacy.PrivacyPrefs
import com.samvex.browser.ui.DocumentViewer
import com.samvex.browser.ui.OverlayHostActivity
import com.samvex.browser.ui.listscreen.ConfirmDialogHost
import com.samvex.browser.ui.theme.SamvexComposeTheme
import com.samvex.browser.util.LocaleHelper
import com.samvex.browser.ui.theme.AppearancePrefs
import com.samvex.browser.util.get
import android.os.Process
import com.samvex.browser.browser.CustomSearchEngineNameKey
import com.samvex.browser.browser.CustomSearchEngineUrlKey
import com.samvex.browser.browser.SearchEngineKey
import com.samvex.browser.browser.customSearchEngineFor
import com.samvex.browser.browser.searchEngineFor
import com.samvex.browser.browser.toolbar.ToolbarPrefs
import com.samvex.browser.util.ignoreErrors

class SetupActivity : SamvexActivity(), OverlayHostActivity {

    private lateinit var uiState: SetupUiState

    override var overlayContent by mutableStateOf<(@Composable () -> Unit)?>(null)

    private val browserRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshDefaultBrowserState()
    }

    companion object {
        const val PRIVACY_POLICY_URL = "https://github.com/samiiino/Browser-/blob/main/PRIVACY_POLICY.md"
        const val TERMS_URL = "https://github.com/samiiino/Browser-/blob/main/TERMS_OF_SERVICE.md"
        const val PREF_NOTIFICATIONS_ASKED = "setup_notifications_asked"
        private const val PREF_BLOCK_THIRD_PARTY_COOKIES = "block_third_party_cookies"
        private const val PREF_AD_BLOCK = "quiver_guard_enabled"

        fun notificationsAllowed(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        if (prefs.getBoolean("setup_complete", false)) { startMainActivity(animated = false); return }

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val steps = SetupStep.entries.toList()
        uiState = SetupUiState(steps, SetupUiState.initialScrollFrom(savedInstanceState, steps)).apply {
            theme = prefs[AppearancePrefs.THEME]
            accent = prefs[AppearancePrefs.ACCENT]
            intensity = prefs[AppearancePrefs.INTENSITY]
            language = prefs.getString(LocaleHelper.PREF_APP_LANGUAGE, LocaleHelper.LANGUAGE_SYSTEM) ?: LocaleHelper.LANGUAGE_SYSTEM
            addressBarPosition = prefs[ToolbarPrefs.ADDRESS_BAR_POSITION]
            menuStyle = prefs.getString("menu_style", "popup") ?: "popup"
            scrollHideMode = ToolbarPrefs.scrollHideModeFor(prefs[ToolbarPrefs.SCROLL_HIDE_MODE], addressBarPosition)
            val storedEngine = searchEngineFor(prefs)
            val storedCustomEngine = customSearchEngineFor(prefs, storedEngine)
            engine = if (storedCustomEngine != null) "custom" else storedEngine
            customEngineName = storedCustomEngine?.name.orEmpty()
            customEngineUrl = storedCustomEngine?.searchUrl.orEmpty()
            httpsOnly = prefs.getBoolean("https_only", true)
            doNotTrack = prefs.getBoolean("do_not_track", true)
            blockThirdPartyCookies = prefs.getBoolean(PREF_BLOCK_THIRD_PARTY_COOKIES, true)
            stripTrackingParams = prefs.getBoolean(PrivacyPrefs.STRIP_TRACKING_PARAMS, PrivacyPrefs.DEFAULT_STRIP_TRACKING_PARAMS)
            globalPrivacyControl = prefs.getBoolean(PrivacyPrefs.GLOBAL_PRIVACY_CONTROL, PrivacyPrefs.DEFAULT_GLOBAL_PRIVACY_CONTROL)
            webRtcProtection = prefs.getBoolean(PrivacyPrefs.WEBRTC_PROTECTION, PrivacyPrefs.DEFAULT_WEBRTC_PROTECTION)
            clearOnExit = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT)
            screenshotBlocking = prefs.getBoolean(PrivacyPrefs.SCREENSHOT_BLOCKING, PrivacyPrefs.DEFAULT_SCREENSHOT_BLOCKING)
            adBlock = prefs.getBoolean(PREF_AD_BLOCK, true)
            incognitoKeyboard = prefs.getBoolean(PrivacyPrefs.INCOGNITO_KEYBOARD, PrivacyPrefs.DEFAULT_INCOGNITO_KEYBOARD)
            showAllAccents = accent !in SetupCuratedAccents && !isCustomAccent(accent)
            notificationsGranted = notificationsAllowed(this@SetupActivity)
            notificationsAsked = prefs.getBoolean(PREF_NOTIFICATIONS_ASKED, false)
            isDefaultBrowser = isSamvexDefaultBrowser()
            animateEntrance = savedInstanceState == null
            if (savedInstanceState != null) restoreFrom(savedInstanceState)
        }

        setContent {
            SamvexComposeTheme(theme = uiState.theme) {
                SetupScreen(activity = this, state = uiState)
                ConfirmDialogHost(uiState.confirmDialogConfig) { uiState.confirmDialogConfig = null }
                overlayContent?.invoke()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::uiState.isInitialized) uiState.saveTo(outState)
    }

    override fun onResume() {
        super.onResume()
        if (!::uiState.isInitialized) return
        refreshDefaultBrowserState()
        uiState.notificationsGranted = notificationsAllowed(this)
    }

    fun openPrivacyPolicy() {
        DocumentViewer.show(this, getString(R.string.document_viewer_privacy_policy_title), DocumentViewer.PRIVACY_POLICY_URL)
    }

    fun openTerms() {
        DocumentViewer.show(this, getString(R.string.document_viewer_terms_title), DocumentViewer.TERMS_URL)
    }

    fun selectTheme(theme: String) {
        if (theme == uiState.theme) return
        captureAndRecreate(theme)
    }

    fun selectAccent(accent: String) {
        if (accent == uiState.accent) return
        captureAndApplyAccentColor(accent)
    }

    fun selectIntensity(intensity: SurfaceIntensity) {
        if (intensity == uiState.intensity) return
        captureAndApplySurfaceIntensity(intensity)
    }

    fun selectLanguage(language: String) {
        if (language == uiState.language) return
        captureAndApplyLanguage(language)
    }

    fun markNotificationsAsked() {
        uiState.notificationsAsked = true
        PreferenceManager.getDefaultSharedPreferences(this).edit().putBoolean(PREF_NOTIFICATIONS_ASKED, true).apply()
    }

    fun restartAppAfterRestore() {
        val restartIntent = packageManager.getLaunchIntentForPackage(packageName)
        restartIntent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        if (restartIntent != null) startActivity(restartIntent)
        Process.killProcess(Process.myPid())
    }

    private fun refreshDefaultBrowserState() {
        uiState.isDefaultBrowser = isSamvexDefaultBrowser()
    }

    private fun isSamvexDefaultBrowser(): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://"))
        val info = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName == packageName
    }

    fun requestDefaultBrowser() {
        uiState.defaultBrowserRequested = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val roleManager = getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER) && !roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    browserRoleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER))
                    return
                }
            } catch (_: Exception) {
            }
        }
        ignoreErrors { startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
    }

    fun finishSetup() {
        if (isFinishing) return
        writeChoices(complete = true)
        startMainActivity(animated = true)
    }

    private fun writeChoices(complete: Boolean) {
        val state = uiState
        val scrollHideMode = ToolbarPrefs.scrollHideModeFor(state.scrollHideMode, state.addressBarPosition)
        PreferenceManager.getDefaultSharedPreferences(this).edit()
            .putString(SearchEngineKey, state.engine)
            .putString(CustomSearchEngineNameKey, state.customEngineName)
            .putString(CustomSearchEngineUrlKey, state.customEngineUrl)
            .putString(ToolbarPrefs.ADDRESS_BAR_POSITION.key, state.addressBarPosition)
            .putString("menu_style", state.menuStyle)
            .putString(ToolbarPrefs.SCROLL_HIDE_MODE.key, scrollHideMode)
            .putString("scroll_hide_mode_${state.addressBarPosition}", scrollHideMode)
            .putBoolean("https_only", state.httpsOnly)
            .putBoolean("do_not_track", state.doNotTrack)
            .putBoolean(PREF_BLOCK_THIRD_PARTY_COOKIES, state.blockThirdPartyCookies)
            .putBoolean(PrivacyPrefs.STRIP_TRACKING_PARAMS, state.stripTrackingParams)
            .putBoolean(PrivacyPrefs.GLOBAL_PRIVACY_CONTROL, state.globalPrivacyControl)
            .putBoolean(PrivacyPrefs.WEBRTC_PROTECTION, state.webRtcProtection)
            .putBoolean(PrivacyPrefs.CLEAR_ON_EXIT, state.clearOnExit)
            .putBoolean(PrivacyPrefs.SCREENSHOT_BLOCKING, state.screenshotBlocking)
            .putBoolean(PREF_AD_BLOCK, state.adBlock)
            .putBoolean(PrivacyPrefs.INCOGNITO_KEYBOARD, state.incognitoKeyboard)
            .putBoolean(PREF_NOTIFICATIONS_ASKED, state.notificationsAsked || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            .putBoolean("setup_complete", complete)
            .commit()
    }

    private fun startMainActivity(animated: Boolean) {
        val intent = Intent(this, MainActivity::class.java)
        if (animated) {
            val options = ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out)
            startActivity(intent, options.toBundle())
        } else {
            startActivity(intent)
        }
        finish()
    }
}
