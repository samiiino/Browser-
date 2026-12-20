package com.jhaiian.clint.settings

import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.DataSaverOn
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WebAsset
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.jhaiian.clint.BuildConfig
import com.jhaiian.clint.R

enum class SettingsListGroup(@StringRes val label: Int?) {
    GENERAL(R.string.settings_group_general),
    PRIVACY(R.string.settings_group_privacy),
    DATA(R.string.settings_group_data),
    ADVANCED(R.string.settings_group_advanced),
    FOOTER(null)
}

enum class SettingsDestination(
    @StringRes val title: Int,
    @StringRes val summary: Int?,
    val icon: ImageVector,
    val group: SettingsListGroup? = null,
    val parent: SettingsDestination? = null,
    val summaryShowsVersion: Boolean = false
) {
    BROWSER(R.string.browser_settings, R.string.browser_settings_summary, Icons.Outlined.Explore, SettingsListGroup.GENERAL),
    LOOK_AND_FEEL(R.string.look_and_feel, R.string.look_and_feel_summary, Icons.Outlined.Palette, SettingsListGroup.GENERAL),
    ACCESSIBILITY(R.string.accessibility_title, R.string.accessibility_summary, Icons.Outlined.Accessibility, SettingsListGroup.GENERAL),
    PRIVACY(R.string.privacy_settings, R.string.privacy_settings_summary, Icons.Outlined.Lock, SettingsListGroup.PRIVACY),
    SITE_SETTINGS(R.string.site_settings, R.string.site_settings_summary, Icons.Outlined.WebAsset, SettingsListGroup.PRIVACY),
    PARENTAL_CONTROLS(R.string.parental_controls_title, R.string.parental_controls_summary, Icons.Outlined.SupervisorAccount, SettingsListGroup.PRIVACY),
    DOWNLOADS(R.string.download_settings_title, R.string.download_settings_summary, Icons.Outlined.Download, SettingsListGroup.DATA),
    DATA_SAVER(R.string.data_saver_title, R.string.data_saver_settings_summary, Icons.Outlined.DataSaverOn, SettingsListGroup.DATA),
    BACKUP_RESTORE(R.string.backup_restore_title, R.string.backup_restore_summary, Icons.Outlined.SettingsBackupRestore, SettingsListGroup.DATA),
    UPDATES(
        if (BuildConfig.IS_FOSS) R.string.view_changelog_title else R.string.pref_updates_title,
        if (BuildConfig.IS_FOSS) R.string.view_changelog_summary else R.string.pref_updates_summary,
        if (BuildConfig.IS_FOSS) Icons.Outlined.History else Icons.Outlined.Update,
        SettingsListGroup.ADVANCED
    ),
    MISC(R.string.pref_misc_title, R.string.pref_misc_summary, Icons.Outlined.Tune, SettingsListGroup.ADVANCED),
    DEBUG(R.string.debug_title, R.string.debug_summary, Icons.Outlined.BugReport, SettingsListGroup.ADVANCED),
    SUPPORT_CLINT(R.string.support_clint_title, R.string.support_clint_summary, Icons.Outlined.VolunteerActivism),
    ABOUT(R.string.about, R.string.about_summary, Icons.Outlined.Info, SettingsListGroup.FOOTER, summaryShowsVersion = true),
    TRANSLATIONS(R.string.translation_settings_title, null, Icons.Outlined.Translate, parent = BROWSER),
    FIND_IN_PAGE(R.string.find_settings_title, null, Icons.Outlined.FindInPage, parent = BROWSER),
    HOMEPAGE(R.string.homepage_title, null, Icons.Outlined.Home, parent = BROWSER),
    SUGGESTIONS(R.string.pref_category_suggestions, null, Icons.Outlined.ViewAgenda, parent = BROWSER),
    VIDEO_PLAYER(R.string.video_player_title, null, Icons.Outlined.SmartDisplay, parent = BROWSER),
    DOWNLOAD_APPEARANCE(R.string.download_appearance_title, null, Icons.Outlined.Palette, parent = DOWNLOADS);

    val root: SettingsDestination get() = parent?.root ?: this
}
