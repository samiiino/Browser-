package com.samvex.browser.settings.browser

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.browser.video.VideoSeekStyle
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object VideoPlayerRows {
    val ENABLED = SettingSpec(R.string.video_player_title, SamvexIcons.SmartDisplay, R.string.video_player_summary)
    val SITE_FULLSCREEN = SettingSpec(R.string.video_player_site_fullscreen_title, SamvexIcons.Fullscreen, R.string.video_player_site_fullscreen_summary)
    val FLOATING_BUTTON = SettingSpec(R.string.video_player_floating_button_title, SamvexIcons.SmartButton, R.string.video_player_floating_button_summary)
    val AUTO_PIP = SettingSpec(R.string.video_player_auto_pip_title, SamvexIcons.PictureInPictureAlt, R.string.video_player_auto_pip_summary)
    val GESTURES = SettingSpec(R.string.video_player_gestures_title, SamvexIcons.TouchApp, R.string.video_player_gestures_summary)
    val REMEMBER_LEVELS = SettingSpec(R.string.video_player_remember_levels_title, SamvexIcons.BrightnessMedium, R.string.video_player_remember_levels_summary)
    val DOUBLE_TAP = SettingSpec(R.string.video_player_double_tap_title, SamvexIcons.FastForward, R.string.video_player_double_tap_summary)
    val HOLD_BOOST = SettingSpec(R.string.video_player_hold_boost_title, SamvexIcons.Speed, R.string.video_player_hold_boost_summary)
    val SEEK_STYLE = SettingSpec(R.string.video_player_seek_style_title, SamvexIcons.LinearScale, keywords = VideoSeekStyle.entries.map { it.label })
    val BUTTONS = SettingSpec(R.string.video_player_buttons_title, SamvexIcons.Tune, R.string.video_player_buttons_summary)
    val SKIP = SettingSpec(R.string.video_player_skip_title, SamvexIcons.Forward10)
    val HIDE_DELAY = SettingSpec(R.string.video_player_hide_delay_title, SamvexIcons.Timer)
    val ACCENT_ICONS = SettingSpec(R.string.video_player_accent_icons_title, SamvexIcons.Palette, R.string.video_player_accent_icons_summary)

    val PLAYER = SettingsGroupSpec(null, ENABLED, SITE_FULLSCREEN, FLOATING_BUTTON, AUTO_PIP)
    val TOUCH = SettingsGroupSpec(null, GESTURES, REMEMBER_LEVELS, DOUBLE_TAP, HOLD_BOOST)
    val CONTROLS = SettingsGroupSpec(null, SEEK_STYLE, BUTTONS, SKIP, HIDE_DELAY, ACCENT_ICONS)

    val groups = listOf(PLAYER, TOUCH, CONTROLS)
}
