package com.jhaiian.clint.settings.update

import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object UpdateSettings {
    val CHECK_ON_LAUNCH = SettingSpec(R.string.check_update_on_launch_title, Icons.Outlined.Refresh, R.string.check_update_on_launch_summary)
    val SKIP_ON_METERED = SettingSpec(R.string.skip_update_on_metered_title, Icons.Outlined.Wifi, R.string.skip_update_on_metered_summary)
    val CHECK_FOR_UPDATES = SettingSpec(R.string.check_for_updates_title, Icons.Outlined.Update, R.string.check_for_updates_summary)
    val VIEW_CHANGELOG = SettingSpec(R.string.view_changelog_title, Icons.Outlined.History, R.string.view_changelog_summary)
    val BETA_CHANNEL = SettingSpec(R.string.beta_channel_title, Icons.Outlined.Warning, R.string.beta_channel_summary)

    val UPDATES = SettingsGroupSpec(
        R.string.update_section_updates,
        CHECK_ON_LAUNCH, SKIP_ON_METERED, CHECK_FOR_UPDATES, VIEW_CHANGELOG
    )
    val CHANNEL = SettingsGroupSpec(R.string.update_section_channel, BETA_CHANNEL)

    val groups = listOf(UPDATES, CHANNEL)
}
