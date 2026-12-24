package com.samvex.browser.settings.misc

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object MiscSettings {
    val DEFAULT_BROWSER = SettingSpec(R.string.default_browser_title, SamvexIcons.Language)
    val AUTO_RECOVERY = SettingSpec(R.string.network_auto_recovery_title, SamvexIcons.Autorenew, R.string.network_auto_recovery_summary)
    val RESTART_ENGINE = SettingSpec(R.string.network_restart_engine_title, SamvexIcons.RestartAlt, R.string.network_restart_engine_summary)
    val RERUN_SETUP = SettingSpec(R.string.pref_rerun_setup_title, SamvexIcons.Refresh, R.string.pref_rerun_setup_summary)

    val APP = SettingsGroupSpec(R.string.misc_section_app, DEFAULT_BROWSER)
    val NETWORK = SettingsGroupSpec(R.string.misc_section_network, AUTO_RECOVERY, RESTART_ENGINE)
    val SETUP = SettingsGroupSpec(R.string.misc_section_setup, RERUN_SETUP)

    val groups = listOf(APP, NETWORK, SETUP)
}
