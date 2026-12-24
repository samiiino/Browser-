package com.samvex.browser.settings.update

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object UpdateSettings {
    val CHECK_ON_LAUNCH = SettingSpec(R.string.check_update_on_launch_title, SamvexIcons.Refresh, R.string.check_update_on_launch_summary)
    val SKIP_ON_METERED = SettingSpec(R.string.skip_update_on_metered_title, SamvexIcons.Wifi, R.string.skip_update_on_metered_summary)
    val CHECK_FOR_UPDATES = SettingSpec(R.string.check_for_updates_title, SamvexIcons.Update, R.string.check_for_updates_summary)
    val VIEW_CHANGELOG = SettingSpec(R.string.view_changelog_title, SamvexIcons.History, R.string.view_changelog_summary)
    val BETA_CHANNEL = SettingSpec(R.string.beta_channel_title, SamvexIcons.Warning, R.string.beta_channel_summary)

    val UPDATES = SettingsGroupSpec(
        R.string.update_section_updates,
        CHECK_ON_LAUNCH, SKIP_ON_METERED, CHECK_FOR_UPDATES, VIEW_CHANGELOG
    )
    val CHANNEL = SettingsGroupSpec(R.string.update_section_channel, BETA_CHANNEL)

    val groups = listOf(UPDATES, CHANNEL)
}
