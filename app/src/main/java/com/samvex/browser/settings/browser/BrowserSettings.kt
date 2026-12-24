package com.samvex.browser.settings.browser

import com.samvex.browser.ui.icons.SamvexIcons

import com.samvex.browser.browser.BuiltInSearchEngine
import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object BrowserSettings {
    val SEARCH_ENGINE = SettingSpec(R.string.search_engine, SamvexIcons.Search, keywords = BuiltInSearchEngine.entries.map { it.titleRes } + R.string.engine_custom)
    val SEARCH_SUGGESTIONS_API = SettingSpec(R.string.search_suggestions_api, SamvexIcons.ManageSearch)
    val SUGGESTIONS = SettingSpec(R.string.pref_category_suggestions, SamvexIcons.ViewAgenda, R.string.suggestions_settings_summary)
    val HOMEPAGE = SettingSpec(R.string.homepage_title, SamvexIcons.Home, R.string.homepage_settings_summary)
    val DELETE_INACTIVE_TABS = SettingSpec(R.string.delete_inactive_tabs_title, SamvexIcons.AutoDelete, keywords = listOf(R.string.delete_inactive_tabs_summary_never, R.string.delete_inactive_tabs_summary_1_day, R.string.delete_inactive_tabs_summary_1_week, R.string.delete_inactive_tabs_summary_1_month))
    val JAVASCRIPT = SettingSpec(R.string.javascript_enabled, SamvexIcons.DesktopWindows, R.string.javascript_enabled_summary)
    val BACKGROUND_PLAYBACK = SettingSpec(R.string.background_playback_title, SamvexIcons.Headphones, R.string.background_playback_summary)
    val VIDEO_PLAYER = SettingSpec(R.string.video_player_title, SamvexIcons.SmartDisplay, R.string.video_player_summary)
    val TRANSLATIONS = SettingSpec(R.string.translation_settings_title, SamvexIcons.Translate, R.string.translation_settings_summary)
    val FIND_IN_PAGE = SettingSpec(R.string.find_settings_title, SamvexIcons.FindInPage, R.string.find_settings_summary)
    val USER_SCRIPTS = SettingSpec(R.string.user_scripts_title, SamvexIcons.Code, R.string.user_scripts_settings_summary)
    val BOOKMARKS = SettingSpec(R.string.bookmarks_title, SamvexIcons.Bookmark, R.string.bookmarks_settings_summary)
    val PROFILES = SettingSpec(R.string.profiles_title, SamvexIcons.AccountCircle, R.string.profiles_settings_summary)
    val SHORTCUT_MANAGER = SettingSpec(R.string.shortcut_manager_title, SamvexIcons.AddToHomeScreen, R.string.shortcut_manager_summary)
    val WEBSITE_BLOCKER = SettingSpec(R.string.website_blocker_title, SamvexIcons.Shield, R.string.website_blocker_settings_summary)
    val QUIVER_GUARD = SettingSpec(R.string.quiver_guard, SamvexIcons.Security, R.string.quiver_guard_description)
    val INCOGNITO_SEARCH_ENGINE = SettingSpec(R.string.incognito_search_engine_title, SamvexIcons.Search)
    val INCOGNITO_SEARCH_SUGGESTIONS_API = SettingSpec(R.string.incognito_search_suggestions_api_title, SamvexIcons.ManageSearch)
    val INCOGNITO_SEARCH_HISTORY = SettingSpec(R.string.incognito_search_history_title, SamvexIcons.VisibilityOff, R.string.incognito_search_history_summary)
    val REMEMBER_BROWSING_MODE = SettingSpec(R.string.remember_browsing_mode_title, SamvexIcons.Restore, R.string.remember_browsing_mode_summary)
    val CUSTOM_SELECT_MENUS = SettingSpec(R.string.custom_select_menus_title, SamvexIcons.ArrowDropDownCircle, R.string.custom_select_menus_summary)
    val CUSTOM_DATE_TIME_PICKERS = SettingSpec(R.string.custom_date_time_pickers_title, SamvexIcons.DateRange, R.string.custom_date_time_pickers_summary)
    val CUSTOM_COLOR_PICKER = SettingSpec(R.string.custom_color_picker_title, SamvexIcons.Palette, R.string.custom_color_picker_summary)
    val CUSTOM_JS_DIALOGS = SettingSpec(R.string.custom_js_dialogs_title, SamvexIcons.ChatBubble, R.string.custom_js_dialogs_summary)
    val CUSTOM_HTTP_AUTH = SettingSpec(R.string.custom_http_auth_title, SamvexIcons.Lock, R.string.custom_http_auth_summary)
    val CUSTOM_SSL_WARNINGS = SettingSpec(R.string.custom_ssl_warnings_title, SamvexIcons.Warning, R.string.custom_ssl_warnings_summary)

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
