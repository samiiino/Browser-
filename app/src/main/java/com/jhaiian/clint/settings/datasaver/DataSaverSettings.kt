package com.jhaiian.clint.settings.datasaver

import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataSaverOn
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PausePresentation
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object DataSaverSettings {
    val ENABLED = SettingSpec(R.string.data_saver_title, Icons.Outlined.DataSaverOn, R.string.data_saver_summary)
    val METERED_ONLY = SettingSpec(R.string.data_saver_metered_only_title, Icons.Outlined.SignalCellularAlt, R.string.data_saver_metered_only_summary)
    val DISABLE_IMAGES = SettingSpec(R.string.data_saver_disable_images_title, Icons.Outlined.HideImage, R.string.data_saver_disable_images_summary)
    val BLOCK_VIDEO = SettingSpec(R.string.data_saver_block_video_title, Icons.Outlined.VideocamOff, R.string.data_saver_block_video_summary)
    val DISABLE_AUTOPLAY = SettingSpec(R.string.data_saver_disable_autoplay_title, Icons.Outlined.PausePresentation, R.string.data_saver_disable_autoplay_summary)
    val BLOCK_PRELOAD = SettingSpec(R.string.data_saver_block_preload_title, Icons.Outlined.Block, R.string.data_saver_block_preload_summary)
    val BLOCK_FONTS = SettingSpec(R.string.data_saver_block_fonts_title, Icons.Outlined.TextFields, R.string.data_saver_block_fonts_summary)
    val BLOCK_FRAMES = SettingSpec(R.string.data_saver_block_frames_title, Icons.Outlined.Web, R.string.data_saver_block_frames_summary)
    val BLOCK_SCRIPTS = SettingSpec(R.string.data_saver_block_scripts_title, Icons.Outlined.Code, R.string.data_saver_block_scripts_summary)
    val BLOCK_CSS = SettingSpec(R.string.data_saver_block_css_title, Icons.Outlined.Style, R.string.data_saver_block_css_summary)
    val CACHE_FIRST = SettingSpec(R.string.data_saver_cache_first_title, Icons.Outlined.History, R.string.data_saver_cache_first_summary)
    val SEND_HEADER = SettingSpec(R.string.data_saver_send_header_title, Icons.Outlined.Speed, R.string.data_saver_send_header_summary)
    val DISABLE_SUGGESTIONS = SettingSpec(R.string.data_saver_disable_suggestions_title, Icons.Outlined.SearchOff, R.string.data_saver_disable_suggestions_summary)
    val DISABLE_FAVICONS = SettingSpec(R.string.data_saver_disable_favicons_title, Icons.Outlined.Language, R.string.data_saver_disable_favicons_summary)

    val DATA_SAVER = SettingsGroupSpec(R.string.data_saver_section, ENABLED, METERED_ONLY)
    val MEDIA = SettingsGroupSpec(R.string.data_saver_media_section, DISABLE_IMAGES, BLOCK_VIDEO, DISABLE_AUTOPLAY, BLOCK_PRELOAD)
    val LOADING = SettingsGroupSpec(
        R.string.data_saver_loading_section,
        BLOCK_FONTS, BLOCK_FRAMES, BLOCK_SCRIPTS, BLOCK_CSS, CACHE_FIRST, SEND_HEADER
    )
    val BROWSER = SettingsGroupSpec(R.string.data_saver_browser_section, DISABLE_SUGGESTIONS, DISABLE_FAVICONS)

    val groups = listOf(DATA_SAVER, MEDIA, LOADING, BROWSER)
}
