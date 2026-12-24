package com.samvex.browser.settings.privacy

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.browser.webview.SamvexAutofill
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object PrivacySettings {
    val BLOCK_THIRD_PARTY_COOKIES = SettingSpec(R.string.block_third_party_cookies, SamvexIcons.Cookie, R.string.block_third_party_cookies_summary)
    val CUSTOM_USER_AGENT = SettingSpec(R.string.custom_user_agent, SamvexIcons.Language, R.string.custom_user_agent_summary)
    val HTTPS_ONLY = SettingSpec(R.string.https_only, SamvexIcons.Lock, R.string.https_only_summary)
    val DO_NOT_TRACK = SettingSpec(R.string.do_not_track_title, SamvexIcons.VisibilityOff, R.string.do_not_track_summary)
    val STRIP_TRACKING_PARAMS = SettingSpec(R.string.strip_tracking_params_title, SamvexIcons.LinkOff, R.string.strip_tracking_params_summary)
    val GLOBAL_PRIVACY_CONTROL = SettingSpec(R.string.global_privacy_control_title, SamvexIcons.GppGood, R.string.global_privacy_control_summary)
    val WEBRTC_PROTECTION = SettingSpec(R.string.webrtc_protection_title, SamvexIcons.Videocam, R.string.webrtc_protection_summary)
    val APP_LOCK = SettingSpec(R.string.app_lock_title, SamvexIcons.PhonelinkLock, R.string.app_lock_summary)
    val APP_LOCK_TIMEOUT = SettingSpec(R.string.app_lock_timeout_title, SamvexIcons.Timer)
    val SCREENSHOT_BLOCKING = SettingSpec(R.string.screenshot_blocking_title, SamvexIcons.HideImage, R.string.screenshot_blocking_summary)
    val INCOGNITO_KEYBOARD = SettingSpec(R.string.incognito_keyboard_title, SamvexIcons.Keyboard, R.string.incognito_keyboard_summary)
    val CLIPBOARD_CLEAR = SettingSpec(R.string.clipboard_clear_title, SamvexIcons.ContentPasteOff)
    val CLEAR_ON_EXIT = SettingSpec(R.string.clear_on_exit_title, SamvexIcons.DeleteSweep, R.string.clear_on_exit_summary)
    val CLEAR_ON_EXIT_ITEMS = SettingSpec(R.string.clear_on_exit_items_title, SamvexIcons.Checklist)
    val AUTOFILL = SettingSpec(R.string.autofill_title, SamvexIcons.Password, R.string.autofill_summary, isAvailable = SamvexAutofill::isSupported)
    val AUTOFILL_SERVICE = SettingSpec(R.string.autofill_service_title, SamvexIcons.ManageAccounts, isAvailable = SamvexAutofill::isSupported)
    val PASSWORDS = SettingSpec(R.string.passwords_title, SamvexIcons.Key, R.string.passwords_settings_summary)
    val HISTORY = SettingSpec(R.string.history_title, SamvexIcons.History, R.string.history_summary)
    val DELETE_DATA = SettingSpec(R.string.delete_data_title, SamvexIcons.DeleteSweep, R.string.delete_data_settings_summary)

    val PRIVACY = SettingsGroupSpec(R.string.privacy_section_privacy, BLOCK_THIRD_PARTY_COOKIES, CUSTOM_USER_AGENT, HTTPS_ONLY, DO_NOT_TRACK)
    val TRACKING = SettingsGroupSpec(R.string.privacy_section_tracking, STRIP_TRACKING_PARAMS, GLOBAL_PRIVACY_CONTROL, WEBRTC_PROTECTION)
    val DEVICE = SettingsGroupSpec(R.string.privacy_section_device, APP_LOCK, APP_LOCK_TIMEOUT, SCREENSHOT_BLOCKING, INCOGNITO_KEYBOARD, CLIPBOARD_CLEAR, CLEAR_ON_EXIT, CLEAR_ON_EXIT_ITEMS)
    val AUTOFILL_SECTION = SettingsGroupSpec(R.string.privacy_section_autofill, AUTOFILL, AUTOFILL_SERVICE)
    val PASSWORDS_SECTION = SettingsGroupSpec(R.string.privacy_section_passwords, PASSWORDS)
    val HISTORY_SECTION = SettingsGroupSpec(R.string.privacy_section_history, HISTORY, DELETE_DATA)

    val groups = listOf(PRIVACY, TRACKING, DEVICE, PASSWORDS_SECTION, AUTOFILL_SECTION, HISTORY_SECTION)
}
