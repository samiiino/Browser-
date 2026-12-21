package com.jhaiian.clint.settings.browser

import com.jhaiian.clint.ui.icons.ClintIcons

import com.jhaiian.clint.browser.BuiltInSearchEngine
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object BrowserSettings {
    val SEARCH_ENGINE = SettingSpec(R.string.search_engine, ClintIcons.Search, keywords = BuiltInSearchEngine.entries.map { it.titleRes } + R.string.engine_custom)
    val SEARCH_SUGGESTIONS_API = SettingSpec(R.string.search_suggestions_api, ClintIcons.ManageSearch)
    val SUGGESTIONS = SettingSpec(R.string.pref_category_suggestions, ClintIcons.ViewAgenda, R.string.suggestions_settings_summary)
    val HOMEPAGE = SettingSpec(R.string.homepage_title, ClintIcons.Home, R.string.homepage_settings_summary)
    val DELETE_INACTIVE_TABS = SettingSpec(R.string.delete_inactive_tabs_title, ClintIcons.AutoDelete, keywords = listOf(R.string.delete_inactive_tabs_summary_never, R.string.delete_inactive_tabs_summary_1_day, R.string.delete_inactive_tabs_summary_1_week, R.string.delete_inactive_tabs_summary_1_month))
    val JAVASCRIPT = SettingSpec(R.string.javascript_enabled, ClintIcons.DesktopWindows, R.string.javascript_enabled_summary)
    val BACKGROUND_PLAYBACK = SettingSpec(R.string.background_playback_title, ClintIcons.Headphones, R.string.background_playback_summary)
    val VIDEO_PLAYER = SettingSpec(R.string.video_player_title, ClintIcons.SmartDisplay, R.string.video_player_summary)
    val TRANSLATIONS = SettingSpec(R.string.translation_settings_title, ClintIcons.Translate, R.string.translation_settings_summary)
    val FIND_IN_PAGE = SettingSpec(R.string.find_settings_title, ClintIcons.FindInPage, R.string.find_settings_summary)
    val USER_SCRIPTS = SettingSpec(R.string.user_scripts_title, ClintIcons.Code, R.string.user_scripts_settings_summary)
    val BOOKMARKS = SettingSpec(R.string.bookmarks_title, ClintIcons.Bookmark, R.string.bookmarks_settings_summary)
    val PROFILES = SettingSpec(R.string.profiles_title, ClintIcons.AccountCircle, R.string.profiles_settings_summary)
    val SHORTCUT_MANAGER = SettingSpec(R.string.shortcut_manager_title, ClintIcons.AddToHomeScreen, R.string.shortcut_manager_summary)
    val WEBSITE_BLOCKER = SettingSpec(R.string.website_blocker_title, ClintIcons.Shield, R.string.website_blocker_settings_summary)
    val QUIVER_GUARD = SettingSpec(R.string.quiver_guard, ClintIcons.Security, R.string.quiver_guard_description)
    val INCOGNITO_SEARCH_ENGINE = SettingSpec(R.string.incognito_search_engine_title, ClintIcons.Search)
    val INCOGNITO_SEARCH_SUGGESTIONS_API = SettingSpec(R.string.incognito_search_suggestions_api_title, ClintIcons.ManageSearch)
    val INCOGNITO_SEARCH_HISTORY = SettingSpec(R.string.incognito_search_history_title, ClintIcons.VisibilityOff, R.string.incognito_search_history_summary)
    val REMEMBER_BROWSING_MODE = SettingSpec(R.string.remember_browsing_mode_title, ClintIcons.Restore, R.string.remember_browsing_mode_summary)
    val CUSTOM_SELECT_MENUS = SettingSpec(R.string.custom_select_menus_title, ClintIcons.ArrowDropDownCircle, R.string.custom_select_menus_summary)
    val CUSTOM_DATE_TIME_PICKERS = SettingSpec(R.string.custom_date_time_pickers_title, ClintIcons.DateRange, R.string.custom_date_time_pickers_summary)
    val CUSTOM_COLOR_PICKER = SettingSpec(R.string.custom_color_picker_title, ClintIcons.Palette, R.string.custom_color_picker_summary)
    val CUSTOM_JS_DIALOGS = SettingSpec(R.string.custom_js_dialogs_title, ClintIcons.ChatBubble, R.string.custom_js_dialogs_summary)
    val CUSTOM_HTTP_AUTH = SettingSpec(R.string.custom_http_auth_title, ClintIcons.Lock, R.string.custom_http_auth_summary)
    val CUSTOM_SSL_WARNINGS = SettingSpec(R.string.custom_ssl_warnings_title, ClintIcons.Warning, R.string.custom_ssl_warnings_summary)

    val SEARCH = SettingsGroupSpec(R.string.pref_category_search, SEARCH_ENGINE, SEARCH_SUGGESTIONS_API, SUGGESTIONS)
    val HOMEPAGE_SECTION = SettingsGroupSpec(R.string.pref_category_homepage, HOMEPAGE)
    val TABS = SettingsGroupSpec(R.string.pref_category_tabs, DELETE_INACTIVE_TABS)
    val WEB_CONTENT = SettingsGroupSpec(R.string.pref_category_web_content, JAVASCRIPT, BACKGROUND_PLAYBACK, VIDEO_PLAYER, TRANSLATIONS, FIND_IN_PAGE, USER_SCRIPTS)
    val TOOLS = SettingsGroupSpec(R.string.pref_category_tools, BOOKMARKS, PROFILES, SHORTCUT_MANAGER)
    val PROTECTION = SettingsGroupSpec(R.string.pref_category_protection, WEBSITE_BLOCKER, QUIVER_GUARD)
    val INCOGNITO = SettingsGroupSpec(R.string.pref_category_incognito, INCOGNITO_SEARCH_ENGINE, INCOGNITO_SEARCH_SUGGESTIONS_API, INCOGNITO_SEARCH_HISTORY, REMEMBER_BROWSING_MODE)
    val CUSTOM_PROMPTS = SettingsGroupSpec(R.string.pref_category_custom_prompts, CUSTOM_SELECT_MENUS, CUSTOM_DATE_TIME_PICKERS, CUSTOM_COLOR_PICKER, CUSTOM_JS_DIALOGS, CUSTOM_HTTP_AUTH, CUSTOM_SSL_WARNINGS)

    val groups = listOf(SEARCH, HOMEPAGE_SECTION, TABS, WEB_CONTENT, TOOLS, PROTECTION, INCOGNITO, CUSTOM_PROMPTS)
}
