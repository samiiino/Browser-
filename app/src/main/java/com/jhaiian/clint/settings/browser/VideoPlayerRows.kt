package com.jhaiian.clint.settings.browser

import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.LinearScale
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.video.VideoSeekStyle
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object VideoPlayerRows {
    val ENABLED = SettingSpec(R.string.video_player_title, Icons.Outlined.SmartDisplay, R.string.video_player_summary)
    val SITE_FULLSCREEN = SettingSpec(R.string.video_player_site_fullscreen_title, Icons.Outlined.Fullscreen, R.string.video_player_site_fullscreen_summary)
    val FLOATING_BUTTON = SettingSpec(R.string.video_player_floating_button_title, Icons.Outlined.SmartButton, R.string.video_player_floating_button_summary)
    val AUTO_PIP = SettingSpec(R.string.video_player_auto_pip_title, Icons.Outlined.PictureInPictureAlt, R.string.video_player_auto_pip_summary)
    val GESTURES = SettingSpec(R.string.video_player_gestures_title, Icons.Outlined.TouchApp, R.string.video_player_gestures_summary)
    val REMEMBER_LEVELS = SettingSpec(R.string.video_player_remember_levels_title, Icons.Outlined.BrightnessMedium, R.string.video_player_remember_levels_summary)
    val DOUBLE_TAP = SettingSpec(R.string.video_player_double_tap_title, Icons.Outlined.FastForward, R.string.video_player_double_tap_summary)
    val HOLD_BOOST = SettingSpec(R.string.video_player_hold_boost_title, Icons.Outlined.Speed, R.string.video_player_hold_boost_summary)
    val SEEK_STYLE = SettingSpec(R.string.video_player_seek_style_title, Icons.Outlined.LinearScale, keywords = VideoSeekStyle.entries.map { it.label })
    val BUTTONS = SettingSpec(R.string.video_player_buttons_title, Icons.Outlined.Tune, R.string.video_player_buttons_summary)
    val SKIP = SettingSpec(R.string.video_player_skip_title, Icons.Outlined.Forward10)
    val HIDE_DELAY = SettingSpec(R.string.video_player_hide_delay_title, Icons.Outlined.Timer)
    val ACCENT_ICONS = SettingSpec(R.string.video_player_accent_icons_title, Icons.Outlined.Palette, R.string.video_player_accent_icons_summary)

    val PLAYER = SettingsGroupSpec(null, ENABLED, SITE_FULLSCREEN, FLOATING_BUTTON, AUTO_PIP)
    val TOUCH = SettingsGroupSpec(null, GESTURES, REMEMBER_LEVELS, DOUBLE_TAP, HOLD_BOOST)
    val CONTROLS = SettingsGroupSpec(null, SEEK_STYLE, BUTTONS, SKIP, HIDE_DELAY, ACCENT_ICONS)

    val groups = listOf(PLAYER, TOUCH, CONTROLS)
}
