package com.jhaiian.clint.settings.misc

import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object MiscSettings {
    val DEFAULT_BROWSER = SettingSpec(R.string.default_browser_title, Icons.Outlined.Language)
    val AUTO_RECOVERY = SettingSpec(R.string.network_auto_recovery_title, Icons.Outlined.Autorenew, R.string.network_auto_recovery_summary)
    val RESTART_ENGINE = SettingSpec(R.string.network_restart_engine_title, Icons.Outlined.RestartAlt, R.string.network_restart_engine_summary)
    val RERUN_SETUP = SettingSpec(R.string.pref_rerun_setup_title, Icons.Outlined.Refresh, R.string.pref_rerun_setup_summary)

    val APP = SettingsGroupSpec(R.string.misc_section_app, DEFAULT_BROWSER)
    val NETWORK = SettingsGroupSpec(R.string.misc_section_network, AUTO_RECOVERY, RESTART_ENGINE)
    val SETUP = SettingsGroupSpec(R.string.misc_section_setup, RERUN_SETUP)

    val groups = listOf(APP, NETWORK, SETUP)
}
