package com.samvex.browser.settings.downloads

import com.samvex.browser.ui.icons.SamvexIcons

import android.os.Build
import androidx.compose.material.icons.Icons
import com.samvex.browser.BuildConfig
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object DownloadSettings {
    val APPEARANCE = SettingSpec(R.string.download_appearance_title, SamvexIcons.Palette, R.string.download_appearance_summary)
    val SAVED_LOCATIONS = SettingSpec(R.string.download_saved_locations_title, SamvexIcons.Folder, R.string.download_saved_locations_summary)
    val CATEGORIZE = SettingSpec(R.string.download_categorize_title, SamvexIcons.Category, R.string.download_categorize_summary)
    val DUPLICATE_HANDLING = SettingSpec(R.string.download_duplicate_handling_title, SamvexIcons.FileCopy)
    val QUICK_DOWNLOAD = SettingSpec(R.string.download_quick_download_title, SamvexIcons.FlashOn, R.string.download_quick_download_summary)
    val QUICK_DOWNLOAD_IMAGES = SettingSpec(R.string.download_quick_download_images_title, SamvexIcons.Image, R.string.download_quick_download_images_summary)
    val DETECT_MEGA = SettingSpec(R.string.download_detect_mega_title, SamvexIcons.CloudDownload, R.string.download_detect_mega_summary)
    val KEEP_SCREEN_ON = SettingSpec(R.string.download_keep_screen_on_title, SamvexIcons.Visibility, R.string.download_keep_screen_on_summary)
    val LOG = SettingSpec(R.string.download_log_title, SamvexIcons.BugReport, R.string.download_log_summary)
    val DIALOG_UI = SettingSpec(R.string.download_dialog_ui_title, SamvexIcons.ViewCompact)
    val HISTORY_NORMAL = SettingSpec(R.string.download_history_normal_title, SamvexIcons.History, R.string.download_history_normal_summary)
    val HISTORY_INCOGNITO = SettingSpec(R.string.download_history_incognito_title, SamvexIcons.VisibilityOff, R.string.download_history_incognito_summary)
    val UNMETERED_ONLY = SettingSpec(R.string.download_unmetered_only_title, SamvexIcons.Wifi, R.string.download_unmetered_only_summary)
    val SCHEDULE_ENABLED = SettingSpec(R.string.download_schedule_enabled_title, SamvexIcons.DateRange)
    val SCHEDULE_START = SettingSpec(R.string.download_schedule_start_title, SamvexIcons.HourglassEmpty)
    val SCHEDULE_END = SettingSpec(R.string.download_schedule_end_title, SamvexIcons.HourglassEmpty)
    val CONCURRENT = SettingSpec(R.string.download_concurrent_title, SamvexIcons.HourglassBottom, R.string.download_concurrent_desc)
    val SPLIT_PARTS = SettingSpec(R.string.download_split_parts_title, SamvexIcons.Splitscreen, R.string.download_split_parts_desc)
    val MULTITHREADING = SettingSpec(R.string.download_multithreading_title, SamvexIcons.KeyboardDoubleArrowDown, R.string.download_multithreading_desc)
    val CONCURRENT_SEGMENTS = SettingSpec(R.string.download_concurrent_segments_title, SamvexIcons.VideoSettings, R.string.download_concurrent_segments_desc)
    val SPEED_LIMIT = SettingSpec(R.string.download_speed_limit_title, SamvexIcons.Speed)
    val TOTAL_SPEED_LIMIT = SettingSpec(R.string.download_total_speed_limit_title, SamvexIcons.Speed)
    val RETRY_ENABLED = SettingSpec(R.string.download_retry_enabled_title, SamvexIcons.RestartAlt, R.string.download_retry_enabled_summary)
    val RETRY_UNRECOVERABLE = SettingSpec(R.string.download_retry_unrecoverable_title, SamvexIcons.Storage, R.string.download_retry_unrecoverable_summary)
    val RETRY_COUNT = SettingSpec(R.string.download_retry_count_title, SamvexIcons.Numbers)
    val RETRY_INTERVAL = SettingSpec(R.string.download_retry_interval_title, SamvexIcons.HourglassEmpty)
    val MEASUREMENT_SYSTEM = SettingSpec(R.string.measurement_system_title, SamvexIcons.FormatSize)
    val IGNORE_BATTERY_OPT = SettingSpec(R.string.download_ignore_battery_opt_title, SamvexIcons.BatterySaver, R.string.download_ignore_battery_opt_summary)
    val GRANT_ALL_FILES_ACCESS = SettingSpec(
        R.string.download_grant_all_files_access_title, SamvexIcons.Folder, R.string.download_grant_all_files_access_summary,
        isAvailable = { !BuildConfig.IS_FOSS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R }
    )
    val MANAGER = SettingSpec(R.string.download_manager_title, SamvexIcons.Apps)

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
