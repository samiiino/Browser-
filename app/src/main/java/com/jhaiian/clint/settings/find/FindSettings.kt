package com.jhaiian.clint.settings.find

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object FindSettings {
    val BAR_TOP = SettingSpec(R.string.find_bar_top_title, ClintIcons.VerticalAlignTop, R.string.find_bar_top_summary)
    val SCROLL_MARKERS = SettingSpec(R.string.find_scroll_markers_title, ClintIcons.LinearScale, R.string.find_scroll_markers_summary)
    val REMEMBER_OPTIONS = SettingSpec(R.string.find_remember_options_title, ClintIcons.Restore, R.string.find_remember_options_summary)
    val SAVE_RECENT = SettingSpec(R.string.find_save_recent_title, ClintIcons.History, R.string.find_save_recent_summary)
    val CLEAR_RECENT = SettingSpec(R.string.find_clear_recent_title, ClintIcons.DeleteSweep, R.string.find_clear_recent_summary)

    val BAR = SettingsGroupSpec(R.string.find_section_bar, BAR_TOP, SCROLL_MARKERS)
    val SEARCH = SettingsGroupSpec(R.string.find_section_search, REMEMBER_OPTIONS)
    val HISTORY = SettingsGroupSpec(R.string.find_section_history, SAVE_RECENT, CLEAR_RECENT)

    val groups = listOf(BAR, SEARCH, HISTORY)
}
