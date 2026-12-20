package com.jhaiian.clint.settings.downloads

import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LinearScale
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Splitscreen
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.downloads.DownloadNotificationHelper
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object DownloadAppearanceSettings {
    val PROGRESS = SettingSpec(
        R.string.download_appearance_progress_title, Icons.Outlined.DonutLarge,
        keywords = listOf(R.string.download_appearance_progress_ring, R.string.download_appearance_progress_bar)
    )
    val DENSITY = SettingSpec(
        R.string.download_appearance_density_title, Icons.Outlined.LinearScale,
        keywords = listOf(R.string.download_appearance_density_compact, R.string.download_appearance_density_comfortable, R.string.download_appearance_density_spacious)
    )
    val THUMBNAIL = SettingSpec(R.string.download_appearance_thumbnail_title, Icons.Outlined.Image, R.string.download_appearance_thumbnail_summary)
    val SPEED = SettingSpec(R.string.download_appearance_speed_title, Icons.Outlined.Bolt, R.string.download_appearance_speed_summary)
    val ETA = SettingSpec(R.string.download_appearance_eta_title, Icons.Outlined.Schedule, R.string.download_appearance_eta_summary)
    val SOURCE = SettingSpec(R.string.download_appearance_source_title, Icons.Outlined.Language, R.string.download_appearance_source_summary)
    val PARTS = SettingSpec(R.string.download_appearance_parts_title, Icons.Outlined.Splitscreen, R.string.download_appearance_parts_summary)
    val LIVE_STATS = SettingSpec(R.string.download_appearance_live_stats_title, Icons.Outlined.Speed, R.string.download_appearance_live_stats_summary)
    val ITEM_GRAPH = SettingSpec(R.string.download_appearance_item_graph_title, Icons.AutoMirrored.Outlined.ShowChart, R.string.download_appearance_item_graph_summary)
    val TOTAL_GRAPH = SettingSpec(R.string.download_appearance_total_graph_title, Icons.AutoMirrored.Outlined.ShowChart, R.string.download_appearance_total_graph_summary)
    val SORT = SettingSpec(
        R.string.download_appearance_sort_title, Icons.AutoMirrored.Outlined.Sort,
        keywords = listOf(R.string.downloads_sort_by_date, R.string.downloads_sort_by_name, R.string.downloads_sort_by_size, R.string.downloads_sort_by_status)
    )
    val TAP = SettingSpec(
        R.string.download_appearance_tap_title, Icons.Outlined.TouchApp,
        keywords = listOf(R.string.download_appearance_tap_open, R.string.download_appearance_tap_details, R.string.download_appearance_tap_share)
    )
    val SHEET = SettingSpec(R.string.download_appearance_sheet_title, Icons.Outlined.Tune)
    val PUSH_NOTIFICATIONS = SettingSpec(R.string.download_push_notifications_title, Icons.Outlined.Notifications, R.string.download_push_notifications_summary)
    val NOTIF_ACTIONS = SettingSpec(R.string.download_appearance_notif_actions_title, Icons.Outlined.SmartButton, R.string.download_appearance_notif_actions_summary)
    val NOTIF_SPEED = SettingSpec(R.string.download_appearance_notif_speed_title, Icons.AutoMirrored.Outlined.ShowChart, R.string.download_appearance_notif_speed_summary)
    val NOTIF_PROGRESS = SettingSpec(R.string.download_appearance_notif_progress_title, Icons.Outlined.LinearScale, R.string.download_appearance_notif_progress_summary)
    val NOTIF_QUIET = SettingSpec(R.string.download_appearance_notif_quiet_title, Icons.Outlined.NotificationsOff, R.string.download_appearance_notif_quiet_summary)
    val NOTIF_LIVE = SettingSpec(
        R.string.download_appearance_notif_live_title, Icons.Outlined.Bolt, R.string.download_appearance_notif_live_summary,
        isAvailable = { DownloadNotificationHelper.supportsLiveUpdates() }
    )
    val NOTIF_LIVE_BLOCKED = SettingSpec(
        R.string.download_appearance_notif_live_blocked_title, Icons.Outlined.Notifications, R.string.download_appearance_notif_live_blocked_summary
    )

    val LAYOUT = SettingsGroupSpec(
        R.string.download_appearance_section_layout,
        PROGRESS, DENSITY, THUMBNAIL, SPEED, ETA, SOURCE, PARTS, LIVE_STATS, ITEM_GRAPH, TOTAL_GRAPH
    )
    val LIBRARY = SettingsGroupSpec(R.string.download_appearance_section_library, SORT, TAP, SHEET)
    val NOTIFICATIONS = SettingsGroupSpec(
        R.string.download_section_notifications,
        PUSH_NOTIFICATIONS, NOTIF_ACTIONS, NOTIF_SPEED, NOTIF_PROGRESS, NOTIF_QUIET, NOTIF_LIVE
    )

    val groups = listOf(LAYOUT, LIBRARY, NOTIFICATIONS)
}
