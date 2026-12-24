package com.samvex.browser.settings

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.samvex.browser.BuildConfig
import com.samvex.browser.R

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
    BROWSER(R.string.browser_settings, R.string.browser_settings_summary, SamvexIcons.Explore, SettingsListGroup.GENERAL),
    LOOK_AND_FEEL(R.string.look_and_feel, R.string.look_and_feel_summary, SamvexIcons.Palette, SettingsListGroup.GENERAL),
    ACCESSIBILITY(R.string.accessibility_title, R.string.accessibility_summary, SamvexIcons.Accessibility, SettingsListGroup.GENERAL),
    PRIVACY(R.string.privacy_settings, R.string.privacy_settings_summary, SamvexIcons.Lock, SettingsListGroup.PRIVACY),
    SITE_SETTINGS(R.string.site_settings, R.string.site_settings_summary, SamvexIcons.WebAsset, SettingsListGroup.PRIVACY),
    PARENTAL_CONTROLS(R.string.parental_controls_title, R.string.parental_controls_summary, SamvexIcons.SupervisorAccount, SettingsListGroup.PRIVACY),
    DOWNLOADS(R.string.download_settings_title, R.string.download_settings_summary, SamvexIcons.Download, SettingsListGroup.DATA),
    DATA_SAVER(R.string.data_saver_title, R.string.data_saver_settings_summary, SamvexIcons.DataSaverOn, SettingsListGroup.DATA),
    BACKUP_RESTORE(R.string.backup_restore_title, R.string.backup_restore_summary, SamvexIcons.SettingsBackupRestore, SettingsListGroup.DATA),
    UPDATES(
        if (BuildConfig.IS_FOSS) R.string.view_changelog_title else R.string.pref_updates_title,
        if (BuildConfig.IS_FOSS) R.string.view_changelog_summary else R.string.pref_updates_summary,
        if (BuildConfig.IS_FOSS) SamvexIcons.History else SamvexIcons.Update,
        SettingsListGroup.ADVANCED
    ),
    MISC(R.string.pref_misc_title, R.string.pref_misc_summary, SamvexIcons.Tune, SettingsListGroup.ADVANCED),
    DEBUG(R.string.debug_title, R.string.debug_summary, SamvexIcons.BugReport, SettingsListGroup.ADVANCED),
    SUPPORT_SAMVEX(R.string.support_samvex_title, R.string.support_samvex_summary, SamvexIcons.VolunteerActivism),
    ABOUT(R.string.about, R.string.about_summary, SamvexIcons.Info, SettingsListGroup.FOOTER, summaryShowsVersion = true),
    TRANSLATIONS(R.string.translation_settings_title, null, SamvexIcons.Translate, parent = BROWSER),
    FIND_IN_PAGE(R.string.find_settings_title, null, SamvexIcons.FindInPage, parent = BROWSER),
    HOMEPAGE(R.string.homepage_title, null, SamvexIcons.Home, parent = BROWSER),
    SUGGESTIONS(R.string.pref_category_suggestions, null, SamvexIcons.ViewAgenda, parent = BROWSER),
    VIDEO_PLAYER(R.string.video_player_title, null, SamvexIcons.SmartDisplay, parent = BROWSER),
    DOWNLOAD_APPEARANCE(R.string.download_appearance_title, null, SamvexIcons.Palette, parent = DOWNLOADS),
    TAB_GROUP_BAR_STYLE(R.string.gbar_title, null, SamvexIcons.Layers, parent = LOOK_AND_FEEL);

    val root: SettingsDestination get() = parent?.root ?: this
}
