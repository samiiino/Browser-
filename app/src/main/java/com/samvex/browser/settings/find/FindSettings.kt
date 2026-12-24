package com.samvex.browser.settings.find

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object FindSettings {
    val BAR_TOP = SettingSpec(R.string.find_bar_top_title, SamvexIcons.VerticalAlignTop, R.string.find_bar_top_summary)
    val SCROLL_MARKERS = SettingSpec(R.string.find_scroll_markers_title, SamvexIcons.LinearScale, R.string.find_scroll_markers_summary)
    val REMEMBER_OPTIONS = SettingSpec(R.string.find_remember_options_title, SamvexIcons.Restore, R.string.find_remember_options_summary)
    val SAVE_RECENT = SettingSpec(R.string.find_save_recent_title, SamvexIcons.History, R.string.find_save_recent_summary)
    val CLEAR_RECENT = SettingSpec(R.string.find_clear_recent_title, SamvexIcons.DeleteSweep, R.string.find_clear_recent_summary)

    val BAR = SettingsGroupSpec(R.string.find_section_bar, BAR_TOP, SCROLL_MARKERS)
    val SEARCH = SettingsGroupSpec(R.string.find_section_search, REMEMBER_OPTIONS)
    val HISTORY = SettingsGroupSpec(R.string.find_section_history, SAVE_RECENT, CLEAR_RECENT)

    val groups = listOf(BAR, SEARCH, HISTORY)
}
