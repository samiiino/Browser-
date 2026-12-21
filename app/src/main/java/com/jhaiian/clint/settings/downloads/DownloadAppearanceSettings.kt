package com.jhaiian.clint.settings.downloads

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.downloads.DownloadNotificationHelper
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object DownloadAppearanceSettings {
    val PROGRESS = SettingSpec(
        R.string.download_appearance_progress_title, ClintIcons.DonutLarge,
        keywords = listOf(R.string.download_appearance_progress_ring, R.string.download_appearance_progress_bar)
    )
    val DENSITY = SettingSpec(
        R.string.download_appearance_density_title, ClintIcons.LinearScale,
        keywords = listOf(R.string.download_appearance_density_compact, R.string.download_appearance_density_comfortable, R.string.download_appearance_density_spacious)
    )
    val THUMBNAIL = SettingSpec(R.string.download_appearance_thumbnail_title, ClintIcons.Image, R.string.download_appearance_thumbnail_summary)
    val SPEED = SettingSpec(R.string.download_appearance_speed_title, ClintIcons.Bolt, R.string.download_appearance_speed_summary)
    val ETA = SettingSpec(R.string.download_appearance_eta_title, ClintIcons.Schedule, R.string.download_appearance_eta_summary)
    val SOURCE = SettingSpec(R.string.download_appearance_source_title, ClintIcons.Language, R.string.download_appearance_source_summary)
    val PARTS = SettingSpec(R.string.download_appearance_parts_title, ClintIcons.Splitscreen, R.string.download_appearance_parts_summary)
    val LIVE_STATS = SettingSpec(R.string.download_appearance_live_stats_title, ClintIcons.Speed, R.string.download_appearance_live_stats_summary)
    val ITEM_GRAPH = SettingSpec(R.string.download_appearance_item_graph_title, ClintIcons.ShowChart, R.string.download_appearance_item_graph_summary)
    val TOTAL_GRAPH = SettingSpec(R.string.download_appearance_total_graph_title, ClintIcons.ShowChart, R.string.download_appearance_total_graph_summary)
    val SORT = SettingSpec(
        R.string.download_appearance_sort_title, ClintIcons.Sort,
        keywords = listOf(R.string.downloads_sort_by_date, R.string.downloads_sort_by_name, R.string.downloads_sort_by_size, R.string.downloads_sort_by_status)
    )
    val TAP = SettingSpec(
        R.string.download_appearance_tap_title, ClintIcons.TouchApp,
        keywords = listOf(R.string.download_appearance_tap_open, R.string.download_appearance_tap_details, R.string.download_appearance_tap_share)
    )
    val SHEET = SettingSpec(R.string.download_appearance_sheet_title, ClintIcons.Tune)
    val PUSH_NOTIFICATIONS = SettingSpec(R.string.download_push_notifications_title, ClintIcons.Notifications, R.string.download_push_notifications_summary)
    val NOTIF_ACTIONS = SettingSpec(R.string.download_appearance_notif_actions_title, ClintIcons.SmartButton, R.string.download_appearance_notif_actions_summary)
    val NOTIF_SPEED = SettingSpec(R.string.download_appearance_notif_speed_title, ClintIcons.ShowChart, R.string.download_appearance_notif_speed_summary)
    val NOTIF_PROGRESS = SettingSpec(R.string.download_appearance_notif_progress_title, ClintIcons.LinearScale, R.string.download_appearance_notif_progress_summary)
    val NOTIF_QUIET = SettingSpec(R.string.download_appearance_notif_quiet_title, ClintIcons.NotificationsOff, R.string.download_appearance_notif_quiet_summary)
    val NOTIF_LIVE = SettingSpec(
        R.string.download_appearance_notif_live_title, ClintIcons.Bolt, R.string.download_appearance_notif_live_summary,
        isAvailable = { DownloadNotificationHelper.supportsLiveUpdates() }
    )
    val NOTIF_LIVE_BLOCKED = SettingSpec(
        R.string.download_appearance_notif_live_blocked_title, ClintIcons.Notifications, R.string.download_appearance_notif_live_blocked_summary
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
