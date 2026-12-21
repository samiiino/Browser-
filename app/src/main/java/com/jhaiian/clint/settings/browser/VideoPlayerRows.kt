package com.jhaiian.clint.settings.browser

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.video.VideoSeekStyle
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object VideoPlayerRows {
    val ENABLED = SettingSpec(R.string.video_player_title, ClintIcons.SmartDisplay, R.string.video_player_summary)
    val SITE_FULLSCREEN = SettingSpec(R.string.video_player_site_fullscreen_title, ClintIcons.Fullscreen, R.string.video_player_site_fullscreen_summary)
    val FLOATING_BUTTON = SettingSpec(R.string.video_player_floating_button_title, ClintIcons.SmartButton, R.string.video_player_floating_button_summary)
    val AUTO_PIP = SettingSpec(R.string.video_player_auto_pip_title, ClintIcons.PictureInPictureAlt, R.string.video_player_auto_pip_summary)
    val GESTURES = SettingSpec(R.string.video_player_gestures_title, ClintIcons.TouchApp, R.string.video_player_gestures_summary)
    val REMEMBER_LEVELS = SettingSpec(R.string.video_player_remember_levels_title, ClintIcons.BrightnessMedium, R.string.video_player_remember_levels_summary)
    val DOUBLE_TAP = SettingSpec(R.string.video_player_double_tap_title, ClintIcons.FastForward, R.string.video_player_double_tap_summary)
    val HOLD_BOOST = SettingSpec(R.string.video_player_hold_boost_title, ClintIcons.Speed, R.string.video_player_hold_boost_summary)
    val SEEK_STYLE = SettingSpec(R.string.video_player_seek_style_title, ClintIcons.LinearScale, keywords = VideoSeekStyle.entries.map { it.label })
    val BUTTONS = SettingSpec(R.string.video_player_buttons_title, ClintIcons.Tune, R.string.video_player_buttons_summary)
    val SKIP = SettingSpec(R.string.video_player_skip_title, ClintIcons.Forward10)
    val HIDE_DELAY = SettingSpec(R.string.video_player_hide_delay_title, ClintIcons.Timer)
    val ACCENT_ICONS = SettingSpec(R.string.video_player_accent_icons_title, ClintIcons.Palette, R.string.video_player_accent_icons_summary)

    val PLAYER = SettingsGroupSpec(null, ENABLED, SITE_FULLSCREEN, FLOATING_BUTTON, AUTO_PIP)
    val TOUCH = SettingsGroupSpec(null, GESTURES, REMEMBER_LEVELS, DOUBLE_TAP, HOLD_BOOST)
    val CONTROLS = SettingsGroupSpec(null, SEEK_STYLE, BUTTONS, SKIP, HIDE_DELAY, ACCENT_ICONS)

    val groups = listOf(PLAYER, TOUCH, CONTROLS)
}
