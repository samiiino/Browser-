package com.jhaiian.clint.settings.backuprestore

import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object BackupRestoreSettings {
    val BACKUP = SettingSpec(R.string.backup_row_title, Icons.Outlined.Backup, R.string.backup_row_summary)
    val RESTORE = SettingSpec(R.string.restore_row_title, Icons.Outlined.Restore, R.string.restore_row_summary)

    val ACTIONS = SettingsGroupSpec(null, BACKUP, RESTORE)

    val groups = listOf(ACTIONS)
}
