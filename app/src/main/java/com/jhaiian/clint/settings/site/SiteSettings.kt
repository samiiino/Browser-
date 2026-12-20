package com.jhaiian.clint.settings.site

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DataSaverOff
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object SiteSettings {
    val CAMERA = SettingSpec(R.string.site_settings_camera, Icons.Rounded.Videocam)
    val MIC = SettingSpec(R.string.site_settings_mic, Icons.Rounded.Mic)
    val LOCATION = SettingSpec(R.string.site_settings_location, Icons.Rounded.LocationOn)
    val NOTIFICATIONS = SettingSpec(R.string.site_settings_notifications, Icons.Rounded.Notifications)
    val CLIPBOARD = SettingSpec(R.string.site_settings_clipboard, Icons.Rounded.ContentPaste)
    val OPEN_IN_APP = SettingSpec(R.string.site_settings_open_in_app, Icons.AutoMirrored.Rounded.OpenInNew)
    val DESKTOP_MODE = SettingSpec(R.string.site_settings_desktop_mode, Icons.Rounded.DesktopWindows)
    val WEB_THEME = SettingSpec(R.string.web_theme, Icons.Rounded.Contrast)
    val DATA_SAVER = SettingSpec(R.string.data_saver_title, Icons.Rounded.DataSaverOff, R.string.site_settings_data_saver_summary)
    val QUIVER_GUARD = SettingSpec(R.string.site_settings_quiver_guard, Icons.Rounded.Shield, R.string.site_settings_quiver_guard_summary)

    val PERMISSIONS = SettingsGroupSpec(R.string.site_section_permissions, CAMERA, MIC, LOCATION, NOTIFICATIONS, CLIPBOARD)
    val OPEN_IN_APP_SECTION = SettingsGroupSpec(R.string.site_section_open_in_app, OPEN_IN_APP)
    val DESKTOP_MODE_SECTION = SettingsGroupSpec(R.string.site_section_desktop_mode, DESKTOP_MODE)
    val WEB_THEME_SECTION = SettingsGroupSpec(R.string.site_section_web_theme, WEB_THEME)
    val DATA_SAVER_SECTION = SettingsGroupSpec(R.string.site_section_data_saver, DATA_SAVER)
    val QUIVER_GUARD_SECTION = SettingsGroupSpec(R.string.site_section_quiver_guard, QUIVER_GUARD)

    val groups = listOf(PERMISSIONS, OPEN_IN_APP_SECTION, DESKTOP_MODE_SECTION, WEB_THEME_SECTION, DATA_SAVER_SECTION, QUIVER_GUARD_SECTION)
}
