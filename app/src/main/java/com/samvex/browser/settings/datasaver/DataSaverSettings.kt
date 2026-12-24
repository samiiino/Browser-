package com.samvex.browser.settings.datasaver

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object DataSaverSettings {
    val ENABLED = SettingSpec(R.string.data_saver_title, SamvexIcons.DataSaverOn, R.string.data_saver_summary)
    val METERED_ONLY = SettingSpec(R.string.data_saver_metered_only_title, SamvexIcons.SignalCellularAlt, R.string.data_saver_metered_only_summary)
    val DISABLE_IMAGES = SettingSpec(R.string.data_saver_disable_images_title, SamvexIcons.HideImage, R.string.data_saver_disable_images_summary)
    val BLOCK_VIDEO = SettingSpec(R.string.data_saver_block_video_title, SamvexIcons.VideocamOff, R.string.data_saver_block_video_summary)
    val DISABLE_AUTOPLAY = SettingSpec(R.string.data_saver_disable_autoplay_title, SamvexIcons.PausePresentation, R.string.data_saver_disable_autoplay_summary)
    val BLOCK_PRELOAD = SettingSpec(R.string.data_saver_block_preload_title, SamvexIcons.Block, R.string.data_saver_block_preload_summary)
    val BLOCK_FONTS = SettingSpec(R.string.data_saver_block_fonts_title, SamvexIcons.TextFields, R.string.data_saver_block_fonts_summary)
    val BLOCK_FRAMES = SettingSpec(R.string.data_saver_block_frames_title, SamvexIcons.Web, R.string.data_saver_block_frames_summary)
    val BLOCK_SCRIPTS = SettingSpec(R.string.data_saver_block_scripts_title, SamvexIcons.Code, R.string.data_saver_block_scripts_summary)
    val BLOCK_CSS = SettingSpec(R.string.data_saver_block_css_title, SamvexIcons.Style, R.string.data_saver_block_css_summary)
    val CACHE_FIRST = SettingSpec(R.string.data_saver_cache_first_title, SamvexIcons.History, R.string.data_saver_cache_first_summary)
    val SEND_HEADER = SettingSpec(R.string.data_saver_send_header_title, SamvexIcons.Speed, R.string.data_saver_send_header_summary)
    val DISABLE_SUGGESTIONS = SettingSpec(R.string.data_saver_disable_suggestions_title, SamvexIcons.SearchOff, R.string.data_saver_disable_suggestions_summary)
    val DISABLE_FAVICONS = SettingSpec(R.string.data_saver_disable_favicons_title, SamvexIcons.Language, R.string.data_saver_disable_favicons_summary)

    val DATA_SAVER = SettingsGroupSpec(R.string.data_saver_section, ENABLED, METERED_ONLY)
    val MEDIA = SettingsGroupSpec(R.string.data_saver_media_section, DISABLE_IMAGES, BLOCK_VIDEO, DISABLE_AUTOPLAY, BLOCK_PRELOAD)
    val LOADING = SettingsGroupSpec(
        R.string.data_saver_loading_section,
        BLOCK_FONTS, BLOCK_FRAMES, BLOCK_SCRIPTS, BLOCK_CSS, CACHE_FIRST, SEND_HEADER
    )
    val BROWSER = SettingsGroupSpec(R.string.data_saver_browser_section, DISABLE_SUGGESTIONS, DISABLE_FAVICONS)

    val groups = listOf(DATA_SAVER, MEDIA, LOADING, BROWSER)
}
