package com.jhaiian.clint.settings

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WebAsset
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
    BROWSER(R.string.browser_settings, R.string.browser_settings_summary, Icons.Rounded.Explore, SettingsListGroup.GENERAL),
    LOOK_AND_FEEL(R.string.look_and_feel, R.string.look_and_feel_summary, Icons.Rounded.Palette, SettingsListGroup.GENERAL),
    ACCESSIBILITY(R.string.accessibility_title, R.string.accessibility_summary, Icons.Rounded.Accessibility, SettingsListGroup.GENERAL),
    PRIVACY(R.string.privacy_settings, R.string.privacy_settings_summary, Icons.Rounded.Lock, SettingsListGroup.PRIVACY),
    SITE_SETTINGS(R.string.site_settings, R.string.site_settings_summary, Icons.Rounded.WebAsset, SettingsListGroup.PRIVACY),
    PARENTAL_CONTROLS(R.string.parental_controls_title, R.string.parental_controls_summary, Icons.Rounded.SupervisorAccount, SettingsListGroup.PRIVACY),
    DOWNLOADS(R.string.download_settings_title, R.string.download_settings_summary, Icons.Rounded.Download, SettingsListGroup.DATA),
    DATA_SAVER(R.string.data_saver_title, R.string.data_saver_settings_summary, Icons.Rounded.DataSaverOn, SettingsListGroup.DATA),
    BACKUP_RESTORE(R.string.backup_restore_title, R.string.backup_restore_summary, Icons.Rounded.SettingsBackupRestore, SettingsListGroup.DATA),
    UPDATES(
        if (BuildConfig.IS_FOSS) R.string.view_changelog_title else R.string.pref_updates_title,
        if (BuildConfig.IS_FOSS) R.string.view_changelog_summary else R.string.pref_updates_summary,
        if (BuildConfig.IS_FOSS) Icons.Rounded.History else Icons.Rounded.Update,
        SettingsListGroup.ADVANCED
    ),
    MISC(R.string.pref_misc_title, R.string.pref_misc_summary, Icons.Rounded.Tune, SettingsListGroup.ADVANCED),
    DEBUG(R.string.debug_title, R.string.debug_summary, Icons.Rounded.BugReport, SettingsListGroup.ADVANCED),
    SUPPORT_CLINT(R.string.support_clint_title, R.string.support_clint_summary, Icons.Rounded.VolunteerActivism),
    ABOUT(R.string.about, R.string.about_summary, Icons.Rounded.Info, SettingsListGroup.FOOTER, summaryShowsVersion = true),
    TRANSLATIONS(R.string.translation_settings_title, null, Icons.Rounded.Translate, parent = BROWSER),
    FIND_IN_PAGE(R.string.find_settings_title, null, Icons.Rounded.FindInPage, parent = BROWSER),
    HOMEPAGE(R.string.homepage_title, null, Icons.Rounded.Home, parent = BROWSER),
    SUGGESTIONS(R.string.pref_category_suggestions, null, Icons.Rounded.ViewAgenda, parent = BROWSER),
    VIDEO_PLAYER(R.string.video_player_title, null, Icons.Rounded.SmartDisplay, parent = BROWSER),
    DOWNLOAD_APPEARANCE(R.string.download_appearance_title, null, Icons.Rounded.Palette, parent = DOWNLOADS);

    val root: SettingsDestination get() = parent?.root ?: this
}
