package com.samvex.browser.settings.browser

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object HomepageRows {
    val SCOPE = SettingSpec(R.string.homepage_scope_title, SamvexIcons.AccountCircle)
    val SEPARATE_TILES = SettingSpec(R.string.homepage_separate_tiles_title, SamvexIcons.Bookmarks, R.string.homepage_separate_tiles_summary)
    val PROFILE_RESET = SettingSpec(R.string.homepage_profile_reset_title, SamvexIcons.RestartAlt, R.string.homepage_profile_reset_summary)

    val HOMEPAGE = SettingSpec(R.string.homepage_title, SamvexIcons.Home, keywords = listOf(R.string.homepage_samvex, R.string.homepage_search_engine))
    val DESIGN = SettingSpec(
        R.string.homepage_design_title, SamvexIcons.Gradient,
        keywords = listOf(
            R.string.homepage_design_plain, R.string.homepage_design_gradient, R.string.homepage_design_solid,
            R.string.homepage_design_custom_gradient, R.string.homepage_design_image
        )
    )
    val BACKGROUND_COLOR = SettingSpec(R.string.homepage_bg_color_title, SamvexIcons.Palette)
    val GRADIENT_START = SettingSpec(R.string.homepage_gradient_start_title, SamvexIcons.ColorLens)
    val GRADIENT_END = SettingSpec(R.string.homepage_gradient_end_title, SamvexIcons.ColorLens)
    val GRADIENT_ANGLE = SettingSpec(R.string.homepage_gradient_angle_title, SamvexIcons.RotateRight)
    val IMAGE = SettingSpec(R.string.homepage_image_title, SamvexIcons.Image, R.string.homepage_image_summary)
    val IMAGE_SEPARATE_DARK = SettingSpec(R.string.homepage_image_dark_title, SamvexIcons.DarkMode, R.string.homepage_image_dark_summary)
    val IMAGE_DARK = SettingSpec(R.string.homepage_image_dark_pick_title, SamvexIcons.Image, R.string.homepage_image_summary)
    val FULL_BRIGHTNESS = SettingSpec(R.string.homepage_image_full_brightness_title, SamvexIcons.BrightnessHigh, R.string.homepage_image_full_brightness_summary)
    val IMAGE_DIM = SettingSpec(R.string.homepage_image_dim_title, SamvexIcons.Brightness6)
    val IMAGE_BLUR = SettingSpec(R.string.homepage_image_blur_title, SamvexIcons.BlurOn)
    val PARALLAX = SettingSpec(R.string.homepage_image_parallax_title, SamvexIcons.Layers, R.string.homepage_image_parallax_summary)

    val SHOW_QUICK_ACTIONS = SettingSpec(R.string.homepage_show_quick_actions_title, SamvexIcons.Apps, R.string.homepage_show_quick_actions_summary)
    val SHOW_FAVORITES = SettingSpec(R.string.homepage_show_favorites_title, SamvexIcons.Bookmark, R.string.homepage_show_favorites_summary)
    val SHOW_RECENT = SettingSpec(R.string.homepage_show_recent_title, SamvexIcons.History, R.string.homepage_show_recent_summary)
    val CENTER_CONTENT = SettingSpec(R.string.homepage_center_content_title, SamvexIcons.VerticalAlignCenter, R.string.homepage_center_content_summary)
    val SECTION_ORDER = SettingSpec(R.string.homepage_section_order_title, SamvexIcons.ViewAgenda)
    val QUICK_ACTIONS = SettingSpec(R.string.homepage_quick_actions_choose, SamvexIcons.Apps)
    val WIDGETS = SettingSpec(
        R.string.homepage_block_widgets, SamvexIcons.Widgets,
        keywords = listOf(R.string.homepage_widget_clock, R.string.homepage_widget_continue, R.string.homepage_widget_downloads)
    )
    val RECENT_COUNT = SettingSpec(R.string.homepage_recent_count_title, SamvexIcons.FormatListNumbered)
    val COLUMNS = SettingSpec(R.string.homepage_columns_title, SamvexIcons.GridView)

    val HERO_STYLE = SettingSpec(
        R.string.homepage_hero_style_title, SamvexIcons.Title,
        keywords = listOf(R.string.homepage_hero_full, R.string.homepage_hero_logo, R.string.homepage_hero_text, R.string.homepage_hero_none)
    )
    val TITLE_TEXT = SettingSpec(R.string.homepage_title_text_title, SamvexIcons.Edit)
    val GREETING = SettingSpec(R.string.homepage_greeting_title, SamvexIcons.WbSunny, R.string.homepage_greeting_summary)

    val VOICE = SettingSpec(R.string.homepage_voice_title, SamvexIcons.Mic, R.string.homepage_voice_summary)
    val CARD_OPACITY = SettingSpec(R.string.homepage_card_opacity_title, SamvexIcons.Opacity)
    val CARD_CORNER = SettingSpec(R.string.homepage_card_corner_title, SamvexIcons.RoundedCorner)

    val TILE_SHAPE = SettingSpec(
        R.string.homepage_tile_shape_title, SamvexIcons.Category,
        keywords = listOf(R.string.homepage_tile_squircle, R.string.homepage_tile_circle, R.string.homepage_tile_square)
    )
    val TILE_SIZE = SettingSpec(R.string.homepage_tile_size_title, SamvexIcons.ZoomIn)
    val TILE_LABELS = SettingSpec(R.string.homepage_tile_labels_title, SamvexIcons.TextFields, R.string.homepage_tile_labels_summary)
    val FOLDER_STYLE = SettingSpec(
        R.string.homepage_folder_style_title, SamvexIcons.Folder,
        keywords = listOf(R.string.homepage_folder_grid, R.string.homepage_folder_plain)
    )

    val PROFILE = SettingsGroupSpec(R.string.homepage_section_profile, SCOPE, SEPARATE_TILES, PROFILE_RESET)
    val HOMEPAGE_SECTION = SettingsGroupSpec(
        R.string.pref_category_homepage,
        HOMEPAGE, DESIGN, BACKGROUND_COLOR, GRADIENT_START, GRADIENT_END, GRADIENT_ANGLE,
        IMAGE, IMAGE_SEPARATE_DARK, IMAGE_DARK, FULL_BRIGHTNESS, IMAGE_DIM, IMAGE_BLUR, PARALLAX
    )
    val CONTENT = SettingsGroupSpec(
        R.string.homepage_section_content,
        SHOW_QUICK_ACTIONS, SHOW_FAVORITES, SHOW_RECENT, CENTER_CONTENT, SECTION_ORDER, QUICK_ACTIONS, WIDGETS, RECENT_COUNT, COLUMNS
    )
    val HEADER = SettingsGroupSpec(R.string.homepage_section_header, HERO_STYLE, TITLE_TEXT, GREETING)
    val SHORTCUTS = SettingsGroupSpec(R.string.homepage_section_shortcuts, VOICE, CARD_OPACITY, CARD_CORNER)
    val TILES = SettingsGroupSpec(R.string.homepage_section_tiles, TILE_SHAPE, TILE_SIZE, TILE_LABELS, FOLDER_STYLE)

    val groups = listOf(PROFILE, HOMEPAGE_SECTION, CONTENT, HEADER, SHORTCUTS, TILES)
}
