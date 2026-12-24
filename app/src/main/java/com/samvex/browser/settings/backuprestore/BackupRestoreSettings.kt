package com.samvex.browser.settings.backuprestore

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object BackupRestoreSettings {
    val BACKUP = SettingSpec(R.string.backup_row_title, SamvexIcons.Backup, R.string.backup_row_summary)
    val RESTORE = SettingSpec(R.string.restore_row_title, SamvexIcons.Restore, R.string.restore_row_summary)

    val ACTIONS = SettingsGroupSpec(null, BACKUP, RESTORE)

    val groups = listOf(ACTIONS)
}
