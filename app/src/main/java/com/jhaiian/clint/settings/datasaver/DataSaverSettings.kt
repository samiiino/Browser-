package com.jhaiian.clint.settings.datasaver

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object DataSaverSettings {
    val ENABLED = SettingSpec(R.string.data_saver_title, ClintIcons.DataSaverOn, R.string.data_saver_summary)
    val METERED_ONLY = SettingSpec(R.string.data_saver_metered_only_title, ClintIcons.SignalCellularAlt, R.string.data_saver_metered_only_summary)
    val DISABLE_IMAGES = SettingSpec(R.string.data_saver_disable_images_title, ClintIcons.HideImage, R.string.data_saver_disable_images_summary)
    val BLOCK_VIDEO = SettingSpec(R.string.data_saver_block_video_title, ClintIcons.VideocamOff, R.string.data_saver_block_video_summary)
    val DISABLE_AUTOPLAY = SettingSpec(R.string.data_saver_disable_autoplay_title, ClintIcons.PausePresentation, R.string.data_saver_disable_autoplay_summary)
    val BLOCK_PRELOAD = SettingSpec(R.string.data_saver_block_preload_title, ClintIcons.Block, R.string.data_saver_block_preload_summary)
    val BLOCK_FONTS = SettingSpec(R.string.data_saver_block_fonts_title, ClintIcons.TextFields, R.string.data_saver_block_fonts_summary)
    val BLOCK_FRAMES = SettingSpec(R.string.data_saver_block_frames_title, ClintIcons.Web, R.string.data_saver_block_frames_summary)
    val BLOCK_SCRIPTS = SettingSpec(R.string.data_saver_block_scripts_title, ClintIcons.Code, R.string.data_saver_block_scripts_summary)
    val BLOCK_CSS = SettingSpec(R.string.data_saver_block_css_title, ClintIcons.Style, R.string.data_saver_block_css_summary)
    val CACHE_FIRST = SettingSpec(R.string.data_saver_cache_first_title, ClintIcons.History, R.string.data_saver_cache_first_summary)
    val SEND_HEADER = SettingSpec(R.string.data_saver_send_header_title, ClintIcons.Speed, R.string.data_saver_send_header_summary)
    val DISABLE_SUGGESTIONS = SettingSpec(R.string.data_saver_disable_suggestions_title, ClintIcons.SearchOff, R.string.data_saver_disable_suggestions_summary)
    val DISABLE_FAVICONS = SettingSpec(R.string.data_saver_disable_favicons_title, ClintIcons.Language, R.string.data_saver_disable_favicons_summary)

    val DATA_SAVER = SettingsGroupSpec(R.string.data_saver_section, ENABLED, METERED_ONLY)
    val MEDIA = SettingsGroupSpec(R.string.data_saver_media_section, DISABLE_IMAGES, BLOCK_VIDEO, DISABLE_AUTOPLAY, BLOCK_PRELOAD)
    val LOADING = SettingsGroupSpec(
        R.string.data_saver_loading_section,
        BLOCK_FONTS, BLOCK_FRAMES, BLOCK_SCRIPTS, BLOCK_CSS, CACHE_FIRST, SEND_HEADER
    )
    val BROWSER = SettingsGroupSpec(R.string.data_saver_browser_section, DISABLE_SUGGESTIONS, DISABLE_FAVICONS)

    val groups = listOf(DATA_SAVER, MEDIA, LOADING, BROWSER)
}
