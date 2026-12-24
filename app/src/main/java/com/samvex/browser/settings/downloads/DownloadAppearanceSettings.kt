package com.samvex.browser.settings.downloads

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.downloads.DownloadNotificationHelper
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object DownloadAppearanceSettings {
    val PROGRESS = SettingSpec(
        R.string.download_appearance_progress_title, SamvexIcons.DonutLarge,
        keywords = listOf(R.string.download_appearance_progress_ring, R.string.download_appearance_progress_bar)
    )
    val DENSITY = SettingSpec(
        R.string.download_appearance_density_title, SamvexIcons.LinearScale,
        keywords = listOf(R.string.download_appearance_density_compact, R.string.download_appearance_density_comfortable, R.string.download_appearance_density_spacious)
    )
    val THUMBNAIL = SettingSpec(R.string.download_appearance_thumbnail_title, SamvexIcons.Image, R.string.download_appearance_thumbnail_summary)
    val SPEED = SettingSpec(R.string.download_appearance_speed_title, SamvexIcons.Bolt, R.string.download_appearance_speed_summary)
    val ETA = SettingSpec(R.string.download_appearance_eta_title, SamvexIcons.Schedule, R.string.download_appearance_eta_summary)
    val SOURCE = SettingSpec(R.string.download_appearance_source_title, SamvexIcons.Language, R.string.download_appearance_source_summary)
    val PARTS = SettingSpec(R.string.download_appearance_parts_title, SamvexIcons.Splitscreen, R.string.download_appearance_parts_summary)
    val LIVE_STATS = SettingSpec(R.string.download_appearance_live_stats_title, SamvexIcons.Speed, R.string.download_appearance_live_stats_summary)
    val ITEM_GRAPH = SettingSpec(R.string.download_appearance_item_graph_title, SamvexIcons.ShowChart, R.string.download_appearance_item_graph_summary)
    val TOTAL_GRAPH = SettingSpec(R.string.download_appearance_total_graph_title, SamvexIcons.ShowChart, R.string.download_appearance_total_graph_summary)
    val SORT = SettingSpec(
        R.string.download_appearance_sort_title, SamvexIcons.Sort,
        keywords = listOf(R.string.downloads_sort_by_date, R.string.downloads_sort_by_name, R.string.downloads_sort_by_size, R.string.downloads_sort_by_status)
    )
    val TAP = SettingSpec(
        R.string.download_appearance_tap_title, SamvexIcons.TouchApp,
        keywords = listOf(R.string.download_appearance_tap_open, R.string.download_appearance_tap_details, R.string.download_appearance_tap_share)
    )
    val SHEET = SettingSpec(R.string.download_appearance_sheet_title, SamvexIcons.Tune)
    val PUSH_NOTIFICATIONS = SettingSpec(R.string.download_push_notifications_title, SamvexIcons.Notifications, R.string.download_push_notifications_summary)
    val NOTIF_ACTIONS = SettingSpec(R.string.download_appearance_notif_actions_title, SamvexIcons.SmartButton, R.string.download_appearance_notif_actions_summary)
    val NOTIF_SPEED = SettingSpec(R.string.download_appearance_notif_speed_title, SamvexIcons.ShowChart, R.string.download_appearance_notif_speed_summary)
    val NOTIF_PROGRESS = SettingSpec(R.string.download_appearance_notif_progress_title, SamvexIcons.LinearScale, R.string.download_appearance_notif_progress_summary)
    val NOTIF_QUIET = SettingSpec(R.string.download_appearance_notif_quiet_title, SamvexIcons.NotificationsOff, R.string.download_appearance_notif_quiet_summary)
    val NOTIF_LIVE = SettingSpec(
        R.string.download_appearance_notif_live_title, SamvexIcons.Bolt, R.string.download_appearance_notif_live_summary,
        isAvailable = { DownloadNotificationHelper.supportsLiveUpdates() }
    )
    val NOTIF_LIVE_BLOCKED = SettingSpec(
        R.string.download_appearance_notif_live_blocked_title, SamvexIcons.Notifications, R.string.download_appearance_notif_live_blocked_summary
    )

    val LIBRARY = SettingsGroupSpec(R.string.download_appearance_section_library, SORT, TAP, SHEET)
    val NOTIFICATIONS = SettingsGroupSpec(
        R.string.download_section_notifications,
        PUSH_NOTIFICATIONS, NOTIF_ACTIONS, NOTIF_SPEED, NOTIF_PROGRESS, NOTIF_QUIET, NOTIF_LIVE
    )

    val groups = listOf(LIBRARY, NOTIFICATIONS)
}
