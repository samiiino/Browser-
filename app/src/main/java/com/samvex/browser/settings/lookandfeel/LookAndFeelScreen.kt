package com.samvex.browser.settings.lookandfeel

import com.samvex.browser.ui.theme.SurfaceIntensity
import com.samvex.browser.ui.SamvexSwitch
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samvex.browser.R
import com.samvex.browser.appicon.AppIcon
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingsGroup
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.ui.theme.LocalSamvexColors
import com.samvex.browser.ui.theme.isBuiltInAccent
import com.samvex.browser.ui.theme.accentTitleRes
import androidx.compose.ui.platform.LocalContext
import com.samvex.browser.customtheme.customAccentLabel
import com.samvex.browser.customtheme.isCustomAccent
import com.samvex.browser.tabs.TabBarPlacement

@Composable
fun LookAndFeelScreen(
    state: LookAndFeelUiState,
    onThemeSelected: (String) -> Unit,
    onAccentSelected: (String) -> Unit,
    onCustomThemesClicked: () -> Unit,
    onIntensitySelected: (SurfaceIntensity) -> Unit,
    onWebFollowAppThemeRowClicked: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onAppIconSelected: (AppIcon) -> Unit,
    onAddressBarPositionSelected: (String) -> Unit,
    onMenuStyleSelected: (String) -> Unit,
    onScrollHideModeSelected: (String) -> Unit,
    onHideStatusBarRowClicked: () -> Unit,
    onHideSystemNavigationRowClicked: () -> Unit,
    onLeadingActionSelected: (String) -> Unit,
    onUrlDisplaySelected: (String) -> Unit,
    onHomeButtonOnRightRowClicked: () -> Unit,
    onShowTabStripRowClicked: () -> Unit,
    onTabStripPositionSelected: (String) -> Unit,
    onTabGroupsRowClicked: () -> Unit,
    onTabGroupBarPositionSelected: (String) -> Unit,
    onTabGroupBarStyleClicked: () -> Unit = {},
    onMenuRememberScrollRowClicked: () -> Unit,
    onCustomizeMenuRowClicked: () -> Unit,
    onCustomizeToolbarRowClicked: () -> Unit,
    onExitConfirmationConfirmed: (String) -> Unit,
    onBackCloseTabSelected: (String) -> Unit,
    onBackReturnHomeRowClicked: () -> Unit,
    onPopupAlertStyleSelected: (String) -> Unit,
    onPopupQuiverGuardFirstRowClicked: () -> Unit
) {
    val colors = LocalSamvexColors.current
    val intensityEnabled = isBuiltInAccent(state.accent)

    SettingsScreenScaffold(
        overlay = {
            when (state.openDialog) {
                LookAndFeelDialog.THEME -> ThemeSelectorDialog(
                    current = state.theme, onSelect = onThemeSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.ACCENT -> AccentColorDialog(
                    current = state.accent, theme = state.theme, onSelect = onAccentSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.SURFACE_INTENSITY -> SurfaceIntensityDialog(
                    current = state.intensity, theme = state.theme, accent = state.accent, onSelect = onIntensitySelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.APP_ICON -> AppIconDialog(
                    current = state.appIcon, onSelect = onAppIconSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.ADDRESS_BAR_POSITION -> AddressBarPositionDialog(
                    current = state.addressBarPosition, theme = state.theme, accent = state.accent, onSelect = onAddressBarPositionSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.MENU_STYLE -> MenuStyleDialog(
                    current = state.menuStyle, addressBarPosition = state.addressBarPosition, theme = state.theme, accent = state.accent,
                    onSelect = onMenuStyleSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.SCROLL_HIDE_MODE -> ScrollHideModeDialog(
                    current = state.scrollHideMode, addressBarPosition = state.addressBarPosition, theme = state.theme, accent = state.accent,
                    onSelect = onScrollHideModeSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.EXIT_CONFIRMATION -> ExitConfirmationDialog(
                    current = state.exitConfirmation, onConfirm = onExitConfirmationConfirmed, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.LEADING_ACTION -> LeadingActionDialog(
                    current = state.leadingAction, onSelect = onLeadingActionSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.URL_DISPLAY -> UrlDisplayDialog(
                    current = state.urlDisplay, onSelect = onUrlDisplaySelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.BACK_CLOSE_TAB -> BackCloseTabDialog(
                    current = state.backCloseTab, onSelect = onBackCloseTabSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.TAB_STRIP_POSITION -> TabBarPositionDialog(
                    title = stringResource(LookAndFeelSettings.TAB_STRIP_POSITION.title),
                    current = state.tabStripPosition, onSelect = onTabStripPositionSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.TAB_GROUP_BAR_POSITION -> TabBarPositionDialog(
                    title = stringResource(LookAndFeelSettings.TAB_GROUP_BAR_POSITION.title),
                    current = state.tabGroupBarPosition, onSelect = onTabGroupBarPositionSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.POPUP_ALERT_STYLE -> PopupAlertStyleDialog(
                    current = state.popupAlertStyle, onSelect = onPopupAlertStyleSelected, onDismiss = { state.openDialog = null }
                )
                LookAndFeelDialog.LANGUAGE -> LanguageSelectorDialog(
                    current = state.language, onSelect = onLanguageSelected, onDismiss = { state.openDialog = null }
                )
                null -> {}
            }
        }
    ) {
        SettingsGroup(LookAndFeelSettings.LANGUAGE) {
            SettingsRow(
                LookAndFeelSettings.APP_LANGUAGE,
                onClick = { state.openDialog = LookAndFeelDialog.LANGUAGE },
                summary = languageSummaryText(state.language)
            )
        }

        SettingsGroup(LookAndFeelSettings.APPEARANCE) {
            SettingsRow(LookAndFeelSettings.THEME, onClick = { state.openDialog = LookAndFeelDialog.THEME })
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.WEB_FOLLOW_APP_THEME,
                onClick = onWebFollowAppThemeRowClicked,
                trailing = { SamvexSwitch(checked = state.webFollowAppTheme) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.APP_ICON,
                onClick = { state.openDialog = LookAndFeelDialog.APP_ICON },
                summary = stringResource(state.appIcon.titleRes),
                trailing = { AppIconPreview(state.appIcon, 28.dp) }
            )
        }

        SettingsGroup(LookAndFeelSettings.ADDRESS_BAR) {
            SettingsRow(
                LookAndFeelSettings.ADDRESS_BAR_POSITION,
                onClick = { state.openDialog = LookAndFeelDialog.ADDRESS_BAR_POSITION },
                summary = stringResource(addressBarPositionSummaryRes(state.addressBarPosition))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.SCROLL_HIDE_MODE,
                onClick = { state.openDialog = LookAndFeelDialog.SCROLL_HIDE_MODE },
                summary = stringResource(nestedScrollSummaryRes(state.scrollHideMode))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.SHOW_HOME_BUTTON,
                onClick = { state.openDialog = LookAndFeelDialog.LEADING_ACTION },
                summary = stringResource(
                    com.samvex.browser.browser.toolbar.AddressBarLeadingAction.fromKey(state.leadingAction)?.titleRes ?: R.string.home
                )
            )
            RowDivider(colors.divider)
            val homeButtonOnRightEnabled = state.addressBarPosition == "bottom" && state.leadingAction != "none"
            SettingsRow(
                LookAndFeelSettings.HOME_BUTTON_RIGHT,
                onClick = onHomeButtonOnRightRowClicked,
                summary = stringResource(if (homeButtonOnRightEnabled) R.string.pref_home_button_right_summary else R.string.pref_home_button_right_unavailable),
                enabled = homeButtonOnRightEnabled,
                trailing = { SamvexSwitch(checked = state.homeButtonOnRight && homeButtonOnRightEnabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.STRIP_URL_SCHEME,
                onClick = { state.openDialog = LookAndFeelDialog.URL_DISPLAY },
                summary = stringResource(
                    com.samvex.browser.util.UrlDisplayMode.fromKey(state.urlDisplay).let {
                        when (it) {
                            com.samvex.browser.util.UrlDisplayMode.DOMAIN -> R.string.url_display_domain
                            com.samvex.browser.util.UrlDisplayMode.FULL -> R.string.url_display_full
                            else -> R.string.url_display_simple
                        }
                    }
                )
            )
            RowDivider(colors.divider)
            SettingsRow(LookAndFeelSettings.TOOLBAR_CUSTOMIZATION, onClick = onCustomizeToolbarRowClicked)
        }

        SettingsGroup(LookAndFeelSettings.TABS) {
            SettingsRow(
                LookAndFeelSettings.TAB_STRIP,
                onClick = onShowTabStripRowClicked,
                trailing = { SamvexSwitch(checked = state.showTabStrip) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.TAB_STRIP_POSITION,
                onClick = { state.openDialog = LookAndFeelDialog.TAB_STRIP_POSITION },
                summary = stringResource(tabBarPositionSummaryRes(state.tabStripPosition))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.TAB_GROUPS,
                onClick = onTabGroupsRowClicked,
                trailing = { SamvexSwitch(checked = state.tabGroupsEnabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.TAB_GROUP_BAR_POSITION,
                onClick = { if (state.tabGroupsEnabled) state.openDialog = LookAndFeelDialog.TAB_GROUP_BAR_POSITION },
                summary = stringResource(tabBarPositionSummaryRes(state.tabGroupBarPosition)),
                enabled = state.tabGroupsEnabled
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.TAB_GROUP_BAR_STYLE,
                onClick = { if (state.tabGroupsEnabled) onTabGroupBarStyleClicked() },
                enabled = state.tabGroupsEnabled
            )
        }

        SettingsGroup(LookAndFeelSettings.MENU) {
            SettingsRow(
                LookAndFeelSettings.MENU_STYLE,
                onClick = { state.openDialog = LookAndFeelDialog.MENU_STYLE },
                summary = stringResource(menuStyleSummaryRes(state.menuStyle))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.MENU_REMEMBER_SCROLL,
                onClick = onMenuRememberScrollRowClicked,
                trailing = { SamvexSwitch(checked = state.menuRememberScroll) }
            )
            RowDivider(colors.divider)
            SettingsRow(LookAndFeelSettings.MENU_CUSTOMIZATION, onClick = onCustomizeMenuRowClicked)
        }

        SettingsGroup(LookAndFeelSettings.FULLSCREEN) {
            SettingsRow(
                LookAndFeelSettings.HIDE_STATUS_BAR,
                onClick = onHideStatusBarRowClicked,
                trailing = { SamvexSwitch(checked = state.hideStatusBar) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.HIDE_SYSTEM_NAVIGATION,
                onClick = onHideSystemNavigationRowClicked,
                trailing = { SamvexSwitch(checked = state.hideSystemNavigation) }
            )
        }

        SettingsGroup(LookAndFeelSettings.NAVIGATION) {
            SettingsRow(
                LookAndFeelSettings.EXIT_CONFIRMATION,
                onClick = { state.openDialog = LookAndFeelDialog.EXIT_CONFIRMATION },
                summary = stringResource(exitConfirmationSummaryRes(state.exitConfirmation))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.BACK_CLOSE_TAB,
                onClick = { state.openDialog = LookAndFeelDialog.BACK_CLOSE_TAB },
                summary = stringResource(backCloseTabSummaryRes(state.backCloseTab))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.BACK_RETURN_HOME,
                onClick = onBackReturnHomeRowClicked,
                trailing = { SamvexSwitch(checked = state.backReturnHome) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.POPUP_ALERT_STYLE,
                onClick = { state.openDialog = LookAndFeelDialog.POPUP_ALERT_STYLE },
                summary = stringResource(popupAlertStyleSummaryRes(state.popupAlertStyle))
            )
            RowDivider(colors.divider)
            SettingsRow(
                LookAndFeelSettings.POPUP_QUIVER_GUARD_FIRST,
                onClick = onPopupQuiverGuardFirstRowClicked,
                trailing = { SamvexSwitch(checked = state.popupQuiverGuardFirst) }
            )
        }
    }
}

private fun nestedScrollSummaryRes(mode: String): Int = when (mode) {
    "off" -> R.string.nested_scroll_off
    "navigation_bar" -> R.string.nested_scroll_nav_bar
    "both" -> R.string.nested_scroll_both
    else -> R.string.nested_scroll_search_bar
}

private fun tabBarPositionSummaryRes(position: String): Int = when (position) {
    TabBarPlacement.TOP -> R.string.address_bar_position_top
    TabBarPlacement.BOTTOM -> R.string.address_bar_position_bottom
    else -> R.string.tab_bar_position_follow
}

private fun addressBarPositionSummaryRes(position: String): Int = when (position) {
    "top" -> R.string.address_bar_position_top
    "bottom" -> R.string.address_bar_position_bottom
    else -> R.string.address_bar_position_split
}

private fun menuStyleSummaryRes(style: String): Int =
    if (style == "bottom_sheet") R.string.menu_style_bottom_sheet else R.string.menu_style_popup

private fun exitConfirmationSummaryRes(value: String): Int = when (value) {
    "off" -> R.string.exit_confirmation_off
    "dialog" -> R.string.exit_confirmation_dialog
    else -> R.string.exit_confirmation_toast
}

private fun backCloseTabSummaryRes(value: String): Int = when (value) {
    "any" -> R.string.back_close_tab_any
    "never" -> R.string.back_close_tab_never
    else -> R.string.back_close_tab_opener
}

private fun popupAlertStyleSummaryRes(value: String): Int =
    if (value == "snackbar") R.string.popup_alert_style_snackbar else R.string.popup_alert_style_dialog

@Composable
fun languageSummaryText(language: String): String {
    val option = languageOptions.firstOrNull { it.tag == language }
    return stringResource(option?.nameRes ?: R.string.language_system)
}
