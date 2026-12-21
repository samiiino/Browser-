package com.jhaiian.clint.settings.parental

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.parental.ParentalControls
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

internal class ProtectedArea(val key: String, val spec: SettingSpec)

internal object ParentalSettings {
    val PASSWORD = SettingSpec(R.string.parental_password_title, ClintIcons.Lock, R.string.parental_password_summary_off)

    val AREAS = listOf(
        ProtectedArea(ParentalControls.AREA_BLOCKER, SettingSpec(R.string.website_blocker_title, ClintIcons.Shield, R.string.parental_controls_protects_blocker)),
        ProtectedArea(ParentalControls.AREA_HISTORY, SettingSpec(R.string.history_title, ClintIcons.History, R.string.parental_controls_protects_history)),
        ProtectedArea(ParentalControls.AREA_RESTORE, SettingSpec(R.string.backup_restore_title, ClintIcons.SettingsBackupRestore, R.string.parental_controls_protects_restore))
    )

    val PASSWORD_SECTION = SettingsGroupSpec(R.string.parental_controls_section_password, PASSWORD)
    val PROTECTS = SettingsGroupSpec(R.string.parental_controls_section_protects, *AREAS.map { it.spec }.toTypedArray())

    val groups = listOf(PASSWORD_SECTION, PROTECTS)
}
