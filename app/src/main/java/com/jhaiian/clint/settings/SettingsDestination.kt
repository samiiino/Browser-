package com.jhaiian.clint.settings

import com.jhaiian.clint.ui.icons.ClintIcons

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
    BROWSER(R.string.browser_settings, R.string.browser_settings_summary, ClintIcons.Explore, SettingsListGroup.GENERAL),
    LOOK_AND_FEEL(R.string.look_and_feel, R.string.look_and_feel_summary, ClintIcons.Palette, SettingsListGroup.GENERAL),
    ACCESSIBILITY(R.string.accessibility_title, R.string.accessibility_summary, ClintIcons.Accessibility, SettingsListGroup.GENERAL),
    PRIVACY(R.string.privacy_settings, R.string.privacy_settings_summary, ClintIcons.Lock, SettingsListGroup.PRIVACY),
    SITE_SETTINGS(R.string.site_settings, R.string.site_settings_summary, ClintIcons.WebAsset, SettingsListGroup.PRIVACY),
    PARENTAL_CONTROLS(R.string.parental_controls_title, R.string.parental_controls_summary, ClintIcons.SupervisorAccount, SettingsListGroup.PRIVACY),
    DOWNLOADS(R.string.download_settings_title, R.string.download_settings_summary, ClintIcons.Download, SettingsListGroup.DATA),
    DATA_SAVER(R.string.data_saver_title, R.string.data_saver_settings_summary, ClintIcons.DataSaverOn, SettingsListGroup.DATA),
    BACKUP_RESTORE(R.string.backup_restore_title, R.string.backup_restore_summary, ClintIcons.SettingsBackupRestore, SettingsListGroup.DATA),
    UPDATES(
        if (BuildConfig.IS_FOSS) R.string.view_changelog_title else R.string.pref_updates_title,
        if (BuildConfig.IS_FOSS) R.string.view_changelog_summary else R.string.pref_updates_summary,
        if (BuildConfig.IS_FOSS) ClintIcons.History else ClintIcons.Update,
        SettingsListGroup.ADVANCED
    ),
    MISC(R.string.pref_misc_title, R.string.pref_misc_summary, ClintIcons.Tune, SettingsListGroup.ADVANCED),
    DEBUG(R.string.debug_title, R.string.debug_summary, ClintIcons.BugReport, SettingsListGroup.ADVANCED),
    SUPPORT_CLINT(R.string.support_clint_title, R.string.support_clint_summary, ClintIcons.VolunteerActivism),
    ABOUT(R.string.about, R.string.about_summary, ClintIcons.Info, SettingsListGroup.FOOTER, summaryShowsVersion = true),
    TRANSLATIONS(R.string.translation_settings_title, null, ClintIcons.Translate, parent = BROWSER),
    FIND_IN_PAGE(R.string.find_settings_title, null, ClintIcons.FindInPage, parent = BROWSER),
    HOMEPAGE(R.string.homepage_title, null, ClintIcons.Home, parent = BROWSER),
    SUGGESTIONS(R.string.pref_category_suggestions, null, ClintIcons.ViewAgenda, parent = BROWSER),
    VIDEO_PLAYER(R.string.video_player_title, null, ClintIcons.SmartDisplay, parent = BROWSER),
    DOWNLOAD_APPEARANCE(R.string.download_appearance_title, null, ClintIcons.Palette, parent = DOWNLOADS),
    TAB_GROUP_BAR_STYLE(R.string.gbar_title, null, ClintIcons.Layers, parent = LOOK_AND_FEEL);

    val root: SettingsDestination get() = parent?.root ?: this
}
