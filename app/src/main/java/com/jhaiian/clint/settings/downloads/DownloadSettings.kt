package com.jhaiian.clint.settings.downloads

import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Splitscreen
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material.icons.outlined.ViewCompact
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wifi
import android.os.Build
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.BuildConfig
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object DownloadSettings {
    val APPEARANCE = SettingSpec(R.string.download_appearance_title, Icons.Outlined.Palette, R.string.download_appearance_summary)
    val SAVED_LOCATIONS = SettingSpec(R.string.download_saved_locations_title, Icons.Outlined.Folder, R.string.download_saved_locations_summary)
    val CATEGORIZE = SettingSpec(R.string.download_categorize_title, Icons.Outlined.Category, R.string.download_categorize_summary)
    val DUPLICATE_HANDLING = SettingSpec(R.string.download_duplicate_handling_title, Icons.Outlined.FileCopy)
    val QUICK_DOWNLOAD = SettingSpec(R.string.download_quick_download_title, Icons.Outlined.FlashOn, R.string.download_quick_download_summary)
    val QUICK_DOWNLOAD_IMAGES = SettingSpec(R.string.download_quick_download_images_title, Icons.Outlined.Image, R.string.download_quick_download_images_summary)
    val DETECT_MEGA = SettingSpec(R.string.download_detect_mega_title, Icons.Outlined.CloudDownload, R.string.download_detect_mega_summary)
    val KEEP_SCREEN_ON = SettingSpec(R.string.download_keep_screen_on_title, Icons.Outlined.Visibility, R.string.download_keep_screen_on_summary)
    val LOG = SettingSpec(R.string.download_log_title, Icons.Outlined.BugReport, R.string.download_log_summary)
    val DIALOG_UI = SettingSpec(R.string.download_dialog_ui_title, Icons.Outlined.ViewCompact)
    val HISTORY_NORMAL = SettingSpec(R.string.download_history_normal_title, Icons.Outlined.History, R.string.download_history_normal_summary)
    val HISTORY_INCOGNITO = SettingSpec(R.string.download_history_incognito_title, Icons.Outlined.VisibilityOff, R.string.download_history_incognito_summary)
    val UNMETERED_ONLY = SettingSpec(R.string.download_unmetered_only_title, Icons.Outlined.Wifi, R.string.download_unmetered_only_summary)
    val SCHEDULE_ENABLED = SettingSpec(R.string.download_schedule_enabled_title, Icons.Outlined.DateRange)
    val SCHEDULE_START = SettingSpec(R.string.download_schedule_start_title, Icons.Outlined.HourglassEmpty)
    val SCHEDULE_END = SettingSpec(R.string.download_schedule_end_title, Icons.Outlined.HourglassEmpty)
    val CONCURRENT = SettingSpec(R.string.download_concurrent_title, Icons.Outlined.HourglassBottom, R.string.download_concurrent_desc)
    val SPLIT_PARTS = SettingSpec(R.string.download_split_parts_title, Icons.Outlined.Splitscreen, R.string.download_split_parts_desc)
    val MULTITHREADING = SettingSpec(R.string.download_multithreading_title, Icons.Outlined.KeyboardDoubleArrowDown, R.string.download_multithreading_desc)
    val CONCURRENT_SEGMENTS = SettingSpec(R.string.download_concurrent_segments_title, Icons.Outlined.VideoSettings, R.string.download_concurrent_segments_desc)
    val SPEED_LIMIT = SettingSpec(R.string.download_speed_limit_title, Icons.Outlined.Speed)
    val TOTAL_SPEED_LIMIT = SettingSpec(R.string.download_total_speed_limit_title, Icons.Outlined.Speed)
    val RETRY_ENABLED = SettingSpec(R.string.download_retry_enabled_title, Icons.Outlined.RestartAlt, R.string.download_retry_enabled_summary)
    val RETRY_UNRECOVERABLE = SettingSpec(R.string.download_retry_unrecoverable_title, Icons.Outlined.Storage, R.string.download_retry_unrecoverable_summary)
    val RETRY_COUNT = SettingSpec(R.string.download_retry_count_title, Icons.Outlined.Numbers)
    val RETRY_INTERVAL = SettingSpec(R.string.download_retry_interval_title, Icons.Outlined.HourglassEmpty)
    val MEASUREMENT_SYSTEM = SettingSpec(R.string.measurement_system_title, Icons.Outlined.FormatSize)
    val IGNORE_BATTERY_OPT = SettingSpec(R.string.download_ignore_battery_opt_title, Icons.Outlined.BatterySaver, R.string.download_ignore_battery_opt_summary)
    val GRANT_ALL_FILES_ACCESS = SettingSpec(
        R.string.download_grant_all_files_access_title, Icons.Outlined.Folder, R.string.download_grant_all_files_access_summary,
        isAvailable = { !BuildConfig.IS_FOSS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R }
    )
    val MANAGER = SettingSpec(R.string.download_manager_title, Icons.Outlined.Apps)

    val APPEARANCE_SECTION = SettingsGroupSpec(R.string.download_appearance_section, APPEARANCE)
    val LOCATION = SettingsGroupSpec(R.string.download_section_location, SAVED_LOCATIONS, CATEGORIZE)
    val GENERAL = SettingsGroupSpec(R.string.download_section_general, DUPLICATE_HANDLING, QUICK_DOWNLOAD, QUICK_DOWNLOAD_IMAGES, DETECT_MEGA, KEEP_SCREEN_ON, LOG)
    val DIALOG_UI_SECTION = SettingsGroupSpec(R.string.download_section_dialog_ui, DIALOG_UI)
    val HISTORY = SettingsGroupSpec(R.string.download_section_history, HISTORY_NORMAL, HISTORY_INCOGNITO)
    val NETWORK = SettingsGroupSpec(R.string.download_section_network, UNMETERED_ONLY)
    val SCHEDULING = SettingsGroupSpec(R.string.download_section_scheduling, SCHEDULE_ENABLED, SCHEDULE_START, SCHEDULE_END)
    val CONCURRENT_SECTION = SettingsGroupSpec(R.string.download_section_concurrent, CONCURRENT)
    val SPLIT_PARTS_SECTION = SettingsGroupSpec(R.string.download_section_split_parts, SPLIT_PARTS)
    val MULTITHREADING_SECTION = SettingsGroupSpec(R.string.download_section_multithreading, MULTITHREADING)
    val STREAM_SEGMENTS = SettingsGroupSpec(R.string.download_section_stream_segments, CONCURRENT_SEGMENTS)
    val SPEED_LIMIT_SECTION = SettingsGroupSpec(R.string.download_section_speed_limit, SPEED_LIMIT, TOTAL_SPEED_LIMIT)
    val RETRY = SettingsGroupSpec(R.string.download_section_retry, RETRY_ENABLED, RETRY_UNRECOVERABLE, RETRY_COUNT, RETRY_INTERVAL)
    val MEASUREMENT = SettingsGroupSpec(R.string.download_section_measurement, MEASUREMENT_SYSTEM)
    val PERMISSIONS = SettingsGroupSpec(R.string.download_section_permissions, IGNORE_BATTERY_OPT, GRANT_ALL_FILES_ACCESS)
    val MANAGER_SECTION = SettingsGroupSpec(R.string.download_section_manager, MANAGER)

    val groups = listOf(
        APPEARANCE_SECTION, LOCATION, GENERAL, DIALOG_UI_SECTION, HISTORY, NETWORK, SCHEDULING, CONCURRENT_SECTION, SPLIT_PARTS_SECTION,
        MULTITHREADING_SECTION, STREAM_SEGMENTS, SPEED_LIMIT_SECTION, RETRY, MEASUREMENT, PERMISSIONS, MANAGER_SECTION
    )
}
