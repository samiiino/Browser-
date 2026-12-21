package com.jhaiian.clint.settings.site

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object SiteSettings {
    val CAMERA = SettingSpec(R.string.site_settings_camera, ClintIcons.Videocam)
    val MIC = SettingSpec(R.string.site_settings_mic, ClintIcons.Mic)
    val LOCATION = SettingSpec(R.string.site_settings_location, ClintIcons.LocationOn)
    val NOTIFICATIONS = SettingSpec(R.string.site_settings_notifications, ClintIcons.Notifications)
    val CLIPBOARD = SettingSpec(R.string.site_settings_clipboard, ClintIcons.ContentPaste)
    val OPEN_IN_APP = SettingSpec(R.string.site_settings_open_in_app, ClintIcons.OpenInNew)
    val DESKTOP_MODE = SettingSpec(R.string.site_settings_desktop_mode, ClintIcons.DesktopWindows)
    val WEB_THEME = SettingSpec(R.string.web_theme, ClintIcons.Contrast)
    val DATA_SAVER = SettingSpec(R.string.data_saver_title, ClintIcons.DataSaverOff, R.string.site_settings_data_saver_summary)
    val QUIVER_GUARD = SettingSpec(R.string.site_settings_quiver_guard, ClintIcons.Shield, R.string.site_settings_quiver_guard_summary)

    val PERMISSIONS = SettingsGroupSpec(R.string.site_section_permissions, CAMERA, MIC, LOCATION, NOTIFICATIONS, CLIPBOARD)
    val OPEN_IN_APP_SECTION = SettingsGroupSpec(R.string.site_section_open_in_app, OPEN_IN_APP)
    val DESKTOP_MODE_SECTION = SettingsGroupSpec(R.string.site_section_desktop_mode, DESKTOP_MODE)
    val WEB_THEME_SECTION = SettingsGroupSpec(R.string.site_section_web_theme, WEB_THEME)
    val DATA_SAVER_SECTION = SettingsGroupSpec(R.string.site_section_data_saver, DATA_SAVER)
    val QUIVER_GUARD_SECTION = SettingsGroupSpec(R.string.site_section_quiver_guard, QUIVER_GUARD)

    val groups = listOf(PERMISSIONS, OPEN_IN_APP_SECTION, DESKTOP_MODE_SECTION, WEB_THEME_SECTION, DATA_SAVER_SECTION, QUIVER_GUARD_SECTION)
}
