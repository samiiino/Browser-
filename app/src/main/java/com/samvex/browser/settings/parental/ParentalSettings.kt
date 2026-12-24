package com.samvex.browser.settings.parental

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.parental.ParentalControls
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

internal class ProtectedArea(val key: String, val spec: SettingSpec)

internal object ParentalSettings {
    val PASSWORD = SettingSpec(R.string.parental_password_title, SamvexIcons.Lock, R.string.parental_password_summary_off)

    val AREAS = listOf(
        ProtectedArea(ParentalControls.AREA_BLOCKER, SettingSpec(R.string.website_blocker_title, SamvexIcons.Shield, R.string.parental_controls_protects_blocker)),
        ProtectedArea(ParentalControls.AREA_HISTORY, SettingSpec(R.string.history_title, SamvexIcons.History, R.string.parental_controls_protects_history)),
        ProtectedArea(ParentalControls.AREA_RESTORE, SettingSpec(R.string.backup_restore_title, SamvexIcons.SettingsBackupRestore, R.string.parental_controls_protects_restore))
    )

    val PASSWORD_SECTION = SettingsGroupSpec(R.string.parental_controls_section_password, PASSWORD)
    val PROTECTS = SettingsGroupSpec(R.string.parental_controls_section_protects, *AREAS.map { it.spec }.toTypedArray())

    val groups = listOf(PASSWORD_SECTION, PROTECTS)
}
