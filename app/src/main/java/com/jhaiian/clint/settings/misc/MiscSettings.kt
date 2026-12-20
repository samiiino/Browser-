package com.jhaiian.clint.settings.misc

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object MiscSettings {
    val DEFAULT_BROWSER = SettingSpec(R.string.default_browser_title, Icons.Rounded.Language)
    val AUTO_RECOVERY = SettingSpec(R.string.network_auto_recovery_title, Icons.Rounded.Autorenew, R.string.network_auto_recovery_summary)
    val RESTART_ENGINE = SettingSpec(R.string.network_restart_engine_title, Icons.Rounded.RestartAlt, R.string.network_restart_engine_summary)
    val RERUN_SETUP = SettingSpec(R.string.pref_rerun_setup_title, Icons.Rounded.Refresh, R.string.pref_rerun_setup_summary)

    val APP = SettingsGroupSpec(R.string.misc_section_app, DEFAULT_BROWSER)
    val NETWORK = SettingsGroupSpec(R.string.misc_section_network, AUTO_RECOVERY, RESTART_ENGINE)
    val SETUP = SettingsGroupSpec(R.string.misc_section_setup, RERUN_SETUP)

    val groups = listOf(APP, NETWORK, SETUP)
}
