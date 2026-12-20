package com.jhaiian.clint.settings.browser

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.video.VideoSeekStyle
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object VideoPlayerRows {
    val ENABLED = SettingSpec(R.string.video_player_title, Icons.Rounded.SmartDisplay, R.string.video_player_summary)
    val SITE_FULLSCREEN = SettingSpec(R.string.video_player_site_fullscreen_title, Icons.Rounded.Fullscreen, R.string.video_player_site_fullscreen_summary)
    val FLOATING_BUTTON = SettingSpec(R.string.video_player_floating_button_title, Icons.Rounded.SmartButton, R.string.video_player_floating_button_summary)
    val AUTO_PIP = SettingSpec(R.string.video_player_auto_pip_title, Icons.Rounded.PictureInPictureAlt, R.string.video_player_auto_pip_summary)
    val GESTURES = SettingSpec(R.string.video_player_gestures_title, Icons.Rounded.TouchApp, R.string.video_player_gestures_summary)
    val REMEMBER_LEVELS = SettingSpec(R.string.video_player_remember_levels_title, Icons.Rounded.BrightnessMedium, R.string.video_player_remember_levels_summary)
    val DOUBLE_TAP = SettingSpec(R.string.video_player_double_tap_title, Icons.Rounded.FastForward, R.string.video_player_double_tap_summary)
    val HOLD_BOOST = SettingSpec(R.string.video_player_hold_boost_title, Icons.Rounded.Speed, R.string.video_player_hold_boost_summary)
    val SEEK_STYLE = SettingSpec(R.string.video_player_seek_style_title, Icons.Rounded.LinearScale, keywords = VideoSeekStyle.entries.map { it.label })
    val BUTTONS = SettingSpec(R.string.video_player_buttons_title, Icons.Rounded.Tune, R.string.video_player_buttons_summary)
    val SKIP = SettingSpec(R.string.video_player_skip_title, Icons.Rounded.Forward10)
    val HIDE_DELAY = SettingSpec(R.string.video_player_hide_delay_title, Icons.Rounded.Timer)
    val ACCENT_ICONS = SettingSpec(R.string.video_player_accent_icons_title, Icons.Rounded.Palette, R.string.video_player_accent_icons_summary)

    val PLAYER = SettingsGroupSpec(null, ENABLED, SITE_FULLSCREEN, FLOATING_BUTTON, AUTO_PIP)
    val TOUCH = SettingsGroupSpec(null, GESTURES, REMEMBER_LEVELS, DOUBLE_TAP, HOLD_BOOST)
    val CONTROLS = SettingsGroupSpec(null, SEEK_STYLE, BUTTONS, SKIP, HIDE_DELAY, ACCENT_ICONS)

    val groups = listOf(PLAYER, TOUCH, CONTROLS)
}
