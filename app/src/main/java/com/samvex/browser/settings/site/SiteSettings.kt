package com.samvex.browser.settings.site

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object SiteSettings {
    val CAMERA = SettingSpec(R.string.site_settings_camera, SamvexIcons.Videocam)
    val MIC = SettingSpec(R.string.site_settings_mic, SamvexIcons.Mic)
    val LOCATION = SettingSpec(R.string.site_settings_location, SamvexIcons.LocationOn)
    val NOTIFICATIONS = SettingSpec(R.string.site_settings_notifications, SamvexIcons.Notifications)
    val CLIPBOARD = SettingSpec(R.string.site_settings_clipboard, SamvexIcons.ContentPaste)
    val OPEN_IN_APP = SettingSpec(R.string.site_settings_open_in_app, SamvexIcons.OpenInNew)
    val DESKTOP_MODE = SettingSpec(R.string.site_settings_desktop_mode, SamvexIcons.DesktopWindows)
    val WEB_THEME = SettingSpec(R.string.web_theme, SamvexIcons.Contrast)
    val DATA_SAVER = SettingSpec(R.string.data_saver_title, SamvexIcons.DataSaverOff, R.string.site_settings_data_saver_summary)
    val QUIVER_GUARD = SettingSpec(R.string.site_settings_quiver_guard, SamvexIcons.Shield, R.string.site_settings_quiver_guard_summary)

    val PERMISSIONS = SettingsGroupSpec(R.string.site_section_permissions, CAMERA, MIC, LOCATION, NOTIFICATIONS, CLIPBOARD)
    val OPEN_IN_APP_SECTION = SettingsGroupSpec(R.string.site_section_open_in_app, OPEN_IN_APP)
    val DESKTOP_MODE_SECTION = SettingsGroupSpec(R.string.site_section_desktop_mode, DESKTOP_MODE)
    val WEB_THEME_SECTION = SettingsGroupSpec(R.string.site_section_web_theme, WEB_THEME)
    val DATA_SAVER_SECTION = SettingsGroupSpec(R.string.site_section_data_saver, DATA_SAVER)
    val QUIVER_GUARD_SECTION = SettingsGroupSpec(R.string.site_section_quiver_guard, QUIVER_GUARD)

    val groups = listOf(PERMISSIONS, OPEN_IN_APP_SECTION, DESKTOP_MODE_SECTION, WEB_THEME_SECTION, DATA_SAVER_SECTION, QUIVER_GUARD_SECTION)
}
