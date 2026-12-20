package com.jhaiian.clint.settings.parental

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Shield
import com.jhaiian.clint.R
import com.jhaiian.clint.parental.ParentalControls
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

internal class ProtectedArea(val key: String, val spec: SettingSpec)

internal object ParentalSettings {
    val PASSWORD = SettingSpec(R.string.parental_password_title, Icons.Rounded.Lock, R.string.parental_password_summary_off)

    val AREAS = listOf(
        ProtectedArea(ParentalControls.AREA_BLOCKER, SettingSpec(R.string.website_blocker_title, Icons.Rounded.Shield, R.string.parental_controls_protects_blocker)),
        ProtectedArea(ParentalControls.AREA_HISTORY, SettingSpec(R.string.history_title, Icons.Rounded.History, R.string.parental_controls_protects_history)),
        ProtectedArea(ParentalControls.AREA_RESTORE, SettingSpec(R.string.backup_restore_title, Icons.Rounded.SettingsBackupRestore, R.string.parental_controls_protects_restore))
    )

    val PASSWORD_SECTION = SettingsGroupSpec(R.string.parental_controls_section_password, PASSWORD)
    val PROTECTS = SettingsGroupSpec(R.string.parental_controls_section_protects, *AREAS.map { it.spec }.toTypedArray())

    val groups = listOf(PASSWORD_SECTION, PROTECTS)
}
