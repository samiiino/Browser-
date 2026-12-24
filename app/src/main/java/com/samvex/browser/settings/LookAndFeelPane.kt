package com.samvex.browser.settings

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.preference.PreferenceManager
import com.samvex.browser.shortcuts.ShortcutSurfaces
import com.samvex.browser.R
import com.samvex.browser.appicon.AppIcon
import com.samvex.browser.settings.lookandfeel.LookAndFeelScreen
import com.samvex.browser.settings.lookandfeel.LookAndFeelUiState
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig
import com.samvex.browser.ui.listscreen.ConfirmDialogHost
import com.samvex.browser.util.LocaleHelper
import com.samvex.browser.ui.theme.AppearancePrefs
import com.samvex.browser.util.get
import com.samvex.browser.util.set
import com.samvex.browser.browser.menu.MenuPrefs
import com.samvex.browser.browser.delegates.PREF_BACK_RETURN_HOME
import com.samvex.browser.browser.webview.WebAppearance
import com.samvex.browser.customtheme.CustomThemesActivity
import com.samvex.browser.settings.menucustomization.MenuCustomizationActivity
import com.samvex.browser.settings.toolbarcustomization.ToolbarCustomizationActivity
import com.samvex.browser.tabs.TabBarPlacement
import com.samvex.browser.tabs.TabGroupPrefs
import com.samvex.browser.tabs.TabStripPrefs
import com.samvex.browser.util.PREF_STRIP_URL_SCHEME
import com.samvex.browser.browser.toolbar.ToolbarPrefs

@Composable
fun LookAndFeelPane(activity: SettingsActivity, onGroupBarStyleClick: () -> Unit = {}) {
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    fun LookAndFeelUiState.reload() {
        theme = prefs[AppearancePrefs.THEME]
        accent = prefs[AppearancePrefs.ACCENT]
        intensity = prefs[AppearancePrefs.INTENSITY]
        appIcon = AppIcon.current(activity)
        webFollowAppTheme = WebAppearance.followsAppTheme(prefs)
        language = prefs.getString(LocaleHelper.PREF_APP_LANGUAGE, LocaleHelper.LANGUAGE_SYSTEM) ?: LocaleHelper.LANGUAGE_SYSTEM
        scrollHideMode = prefs[ToolbarPrefs.SCROLL_HIDE_MODE]
        addressBarPosition = prefs[ToolbarPrefs.ADDRESS_BAR_POSITION]
        menuStyle = prefs.getString("menu_style", "popup") ?: "popup"
        menuRememberScroll = prefs[MenuPrefs.REMEMBER_SCROLL]
        hideStatusBar = activity.systemBars.hideStatusBar
        hideSystemNavigation = activity.systemBars.hideSystemNavigation
        leadingAction = com.samvex.browser.browser.toolbar.AddressBarLeadingAction.resolve(prefs).key
        homeButtonOnRight = prefs.getBoolean("home_button_right", false)
        urlDisplay = com.samvex.browser.util.UrlDisplayMode.resolve(prefs).key
        showTabStrip = TabStripPrefs.isEnabled(activity, prefs)
        tabStripPosition = TabBarPlacement.normalize(prefs.getString(TabBarPlacement.PREF_TAB_STRIP_POSITION, null))
        tabGroupsEnabled = TabGroupPrefs.isEnabled(prefs)
        tabGroupBarPosition = TabBarPlacement.normalize(prefs.getString(TabBarPlacement.PREF_TAB_GROUP_BAR_POSITION, null))
        exitConfirmation = prefs.getString("exit_confirmation", "toast") ?: "toast"
        backCloseTab = prefs.getString("back_close_tab", "opener") ?: "opener"
        backReturnHome = prefs.getBoolean(PREF_BACK_RETURN_HOME, false)
        popupAlertStyle = prefs.getString("popup_alert_style", "dialog") ?: "dialog"
        popupQuiverGuardFirst = prefs.getBoolean("popup_quiver_guard_first", false)
    }

    val uiState = remember { LookAndFeelUiState().apply { reload() } }
    var confirmDialog by remember { mutableStateOf<ConfirmDialogConfig?>(null) }

    OnResume { uiState.reload() }

    fun applyScrollHideMode(mode: String) {
        prefs.edit()
            .putString(ToolbarPrefs.SCROLL_HIDE_MODE.key, mode)
            .putString("scroll_hide_mode_${uiState.addressBarPosition}", mode)
            .apply()
        uiState.scrollHideMode = mode
    }

    fun selectScrollHideMode(slotKind: String) {
        val position = uiState.addressBarPosition
        val mode = if (slotKind == "navigation_bar" && position == "bottom") "search_bar" else slotKind
        applyScrollHideMode(mode)
        uiState.openDialog = null
    }

    fun selectAddressBarPosition(newPosition: String) {
        val current = uiState.addressBarPosition
        if (newPosition == current) {
            uiState.openDialog = null
            return
        }
        val currentMode = prefs[ToolbarPrefs.SCROLL_HIDE_MODE]
        val savedModeForNew = prefs.getString("scroll_hide_mode_$newPosition", "off") ?: "off"
        val validModeForNew = ToolbarPrefs.scrollHideModeFor(savedModeForNew, newPosition)
        prefs.edit()
            .putString("scroll_hide_mode_$current", currentMode)
            .putString(ToolbarPrefs.ADDRESS_BAR_POSITION.key, newPosition)
            .putString(ToolbarPrefs.SCROLL_HIDE_MODE.key, validModeForNew)
            .apply()
        uiState.addressBarPosition = newPosition
        uiState.scrollHideMode = validModeForNew
        uiState.openDialog = null

        confirmDialog = ConfirmDialogConfig(
            title = activity.getString(R.string.restart_required_title),
            message = activity.getString(R.string.restart_required_message),
            cancelable = false,
            positiveLabel = activity.getString(R.string.action_later),
            onPositive = { activity.scheduleRestartIfChanged() },
            negativeLabel = activity.getString(R.string.action_cancel),
            onNegative = {
                prefs.edit()
                    .putString(ToolbarPrefs.ADDRESS_BAR_POSITION.key, current)
                    .putString(ToolbarPrefs.SCROLL_HIDE_MODE.key, currentMode)
                    .apply()
                uiState.addressBarPosition = current
                uiState.scrollHideMode = currentMode
                activity.scheduleRestartIfChanged()
            },
            neutralLabel = activity.getString(R.string.restart_required_confirm),
            onNeutral = { activity.restartApp() }
        )
    }

    fun onWebFollowAppThemeRowClicked() {
        val newValue = !uiState.webFollowAppTheme
        prefs.edit().putBoolean(WebAppearance.PREF_FOLLOW_APP_THEME, newValue).apply()
        uiState.webFollowAppTheme = newValue
    }

    fun onLeadingActionSelected(value: String) {
        prefs.edit()
            .putString(com.samvex.browser.browser.toolbar.PREF_ADDRESS_BAR_LEADING_ACTION, value)
            .putBoolean("show_home_button", value != "none")
            .apply()
        uiState.leadingAction = value
        uiState.openDialog = null
    }

    fun onHomeButtonOnRightRowClicked() {
        if (uiState.addressBarPosition != "bottom" || uiState.leadingAction == "none") return
        val newValue = !uiState.homeButtonOnRight
        prefs.edit().putBoolean("home_button_right", newValue).apply()
        uiState.homeButtonOnRight = newValue
    }

    fun onUrlDisplaySelected(value: String) {
        prefs.edit()
            .putString(com.samvex.browser.util.PREF_URL_DISPLAY_MODE, value)
            .putBoolean(PREF_STRIP_URL_SCHEME, value != "full")
            .apply()
        uiState.urlDisplay = value
        uiState.openDialog = null
    }

    fun onShowTabStripRowClicked() {
        val newValue = !uiState.showTabStrip
        prefs.edit().putBoolean(TabStripPrefs.PREF_SHOW_TAB_STRIP, newValue).apply()
        uiState.showTabStrip = newValue
    }

    fun onTabGroupsRowClicked() {
        if (!uiState.tabGroupsEnabled) {
            prefs.edit().putBoolean(TabGroupPrefs.PREF_TAB_GROUPS_ENABLED, true).apply()
            uiState.tabGroupsEnabled = true
            return
        }
        confirmDialog = ConfirmDialogConfig(
            title = activity.getString(R.string.pref_tab_groups_disable_title),
            message = activity.getString(R.string.pref_tab_groups_disable_message),
            positiveLabel = activity.getString(R.string.pref_tab_groups_disable_confirm),
            onPositive = {
                prefs.edit().putBoolean(TabGroupPrefs.PREF_TAB_GROUPS_ENABLED, false).apply()
                uiState.tabGroupsEnabled = false
            },
            negativeLabel = activity.getString(R.string.action_cancel)
        )
    }

    fun confirmSystemBarChange(apply: () -> Unit) {
        confirmDialog = ConfirmDialogConfig(
            title = activity.getString(R.string.restart_required_title),
            message = activity.getString(R.string.restart_required_message),
            cancelable = false,
            positiveLabel = activity.getString(R.string.action_later),
            onPositive = {
                apply()
                activity.scheduleRestartIfChanged()
            },
            negativeLabel = activity.getString(R.string.action_cancel),
            onNegative = { activity.scheduleRestartIfChanged() },
            neutralLabel = activity.getString(R.string.restart_required_confirm),
            onNeutral = {
                apply()
                activity.restartApp()
            }
        )
    }

    fun onHideStatusBarRowClicked() {
        val newValue = !uiState.hideStatusBar
        confirmSystemBarChange {
            uiState.hideStatusBar = newValue
            activity.pendingHideStatusBar = newValue
        }
    }

    fun onHideSystemNavigationRowClicked() {
        val newValue = !uiState.hideSystemNavigation
        confirmSystemBarChange {
            uiState.hideSystemNavigation = newValue
            activity.pendingHideSystemNavigation = newValue
        }
    }

    LookAndFeelScreen(
        state = uiState,
        onTabGroupBarStyleClicked = onGroupBarStyleClick,
        onThemeSelected = { newTheme -> uiState.openDialog = null; activity.captureAndRecreate(newTheme) },
        onAccentSelected = { newAccent -> uiState.openDialog = null; activity.captureAndApplyAccentColor(newAccent) },
        onCustomThemesClicked = {
            activity.startActivity(Intent(activity, CustomThemesActivity::class.java))
        },
        onIntensitySelected = { newIntensity -> uiState.openDialog = null; activity.captureAndApplySurfaceIntensity(newIntensity) },
        onWebFollowAppThemeRowClicked = ::onWebFollowAppThemeRowClicked,
        onLanguageSelected = { newLanguage -> uiState.openDialog = null; activity.captureAndApplyLanguage(newLanguage) },
        onAppIconSelected = { icon ->
            uiState.openDialog = null
            AppIcon.apply(activity, icon)
            ShortcutSurfaces.refresh(activity)
            uiState.appIcon = icon
        },
        onAddressBarPositionSelected = ::selectAddressBarPosition,
        onMenuStyleSelected = { style ->
            prefs.edit().putString("menu_style", style).apply()
            uiState.menuStyle = style
            uiState.openDialog = null
        },
        onScrollHideModeSelected = ::selectScrollHideMode,
        onHideStatusBarRowClicked = ::onHideStatusBarRowClicked,
        onHideSystemNavigationRowClicked = ::onHideSystemNavigationRowClicked,
        onLeadingActionSelected = ::onLeadingActionSelected,
        onUrlDisplaySelected = ::onUrlDisplaySelected,
        onHomeButtonOnRightRowClicked = ::onHomeButtonOnRightRowClicked,
        onShowTabStripRowClicked = ::onShowTabStripRowClicked,
        onTabStripPositionSelected = { value ->
            prefs.edit().putString(TabBarPlacement.PREF_TAB_STRIP_POSITION, value).apply()
            uiState.tabStripPosition = value
            uiState.openDialog = null
        },
        onTabGroupsRowClicked = ::onTabGroupsRowClicked,
        onTabGroupBarPositionSelected = { value ->
            prefs.edit().putString(TabBarPlacement.PREF_TAB_GROUP_BAR_POSITION, value).apply()
            uiState.tabGroupBarPosition = value
            uiState.openDialog = null
        },
        onCustomizeMenuRowClicked = {
            activity.startActivity(Intent(activity, MenuCustomizationActivity::class.java))
        },
        onCustomizeToolbarRowClicked = {
            activity.startActivity(Intent(activity, ToolbarCustomizationActivity::class.java))
        },
        onExitConfirmationConfirmed = { value ->
            prefs.edit().putString("exit_confirmation", value).apply()
            uiState.exitConfirmation = value
            uiState.openDialog = null
        },
        onBackCloseTabSelected = { value ->
            prefs.edit().putString("back_close_tab", value).apply()
            uiState.backCloseTab = value
            uiState.openDialog = null
        },
        onMenuRememberScrollRowClicked = {
            val value = !uiState.menuRememberScroll
            prefs[MenuPrefs.REMEMBER_SCROLL] = value
            uiState.menuRememberScroll = value
        },
        onBackReturnHomeRowClicked = {
            val value = !uiState.backReturnHome
            prefs.edit().putBoolean(PREF_BACK_RETURN_HOME, value).apply()
            uiState.backReturnHome = value
        },
        onPopupAlertStyleSelected = { value ->
            prefs.edit().putString("popup_alert_style", value).apply()
            uiState.popupAlertStyle = value
            uiState.openDialog = null
        },
        onPopupQuiverGuardFirstRowClicked = {
            val value = !uiState.popupQuiverGuardFirst
            prefs.edit().putBoolean("popup_quiver_guard_first", value).apply()
            uiState.popupQuiverGuardFirst = value
        }
    )
    ConfirmDialogHost(confirmDialog) { confirmDialog = null }
}
