package com.jhaiian.clint.settings.privacy

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.webview.ClintAutofill
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object PrivacySettings {
    val BLOCK_THIRD_PARTY_COOKIES = SettingSpec(R.string.block_third_party_cookies, ClintIcons.Cookie, R.string.block_third_party_cookies_summary)
    val CUSTOM_USER_AGENT = SettingSpec(R.string.custom_user_agent, ClintIcons.Language, R.string.custom_user_agent_summary)
    val HTTPS_ONLY = SettingSpec(R.string.https_only, ClintIcons.Lock, R.string.https_only_summary)
    val DO_NOT_TRACK = SettingSpec(R.string.do_not_track_title, ClintIcons.VisibilityOff, R.string.do_not_track_summary)
    val STRIP_TRACKING_PARAMS = SettingSpec(R.string.strip_tracking_params_title, ClintIcons.LinkOff, R.string.strip_tracking_params_summary)
    val GLOBAL_PRIVACY_CONTROL = SettingSpec(R.string.global_privacy_control_title, ClintIcons.GppGood, R.string.global_privacy_control_summary)
    val WEBRTC_PROTECTION = SettingSpec(R.string.webrtc_protection_title, ClintIcons.Videocam, R.string.webrtc_protection_summary)
    val APP_LOCK = SettingSpec(R.string.app_lock_title, ClintIcons.PhonelinkLock, R.string.app_lock_summary)
    val APP_LOCK_TIMEOUT = SettingSpec(R.string.app_lock_timeout_title, ClintIcons.Timer)
    val SCREENSHOT_BLOCKING = SettingSpec(R.string.screenshot_blocking_title, ClintIcons.HideImage, R.string.screenshot_blocking_summary)
    val INCOGNITO_KEYBOARD = SettingSpec(R.string.incognito_keyboard_title, ClintIcons.Keyboard, R.string.incognito_keyboard_summary)
    val CLIPBOARD_CLEAR = SettingSpec(R.string.clipboard_clear_title, ClintIcons.ContentPasteOff)
    val CLEAR_ON_EXIT = SettingSpec(R.string.clear_on_exit_title, ClintIcons.DeleteSweep, R.string.clear_on_exit_summary)
    val CLEAR_ON_EXIT_ITEMS = SettingSpec(R.string.clear_on_exit_items_title, ClintIcons.Checklist)
    val AUTOFILL = SettingSpec(R.string.autofill_title, ClintIcons.Password, R.string.autofill_summary, isAvailable = ClintAutofill::isSupported)
    val AUTOFILL_SERVICE = SettingSpec(R.string.autofill_service_title, ClintIcons.ManageAccounts, isAvailable = ClintAutofill::isSupported)
    val PASSWORDS = SettingSpec(R.string.passwords_title, ClintIcons.Key, R.string.passwords_settings_summary)
    val HISTORY = SettingSpec(R.string.history_title, ClintIcons.History, R.string.history_summary)
    val DELETE_DATA = SettingSpec(R.string.delete_data_title, ClintIcons.DeleteSweep, R.string.delete_data_settings_summary)

    val PRIVACY = SettingsGroupSpec(R.string.privacy_section_privacy, BLOCK_THIRD_PARTY_COOKIES, CUSTOM_USER_AGENT, HTTPS_ONLY, DO_NOT_TRACK)
    val TRACKING = SettingsGroupSpec(R.string.privacy_section_tracking, STRIP_TRACKING_PARAMS, GLOBAL_PRIVACY_CONTROL, WEBRTC_PROTECTION)
    val DEVICE = SettingsGroupSpec(R.string.privacy_section_device, APP_LOCK, APP_LOCK_TIMEOUT, SCREENSHOT_BLOCKING, INCOGNITO_KEYBOARD, CLIPBOARD_CLEAR, CLEAR_ON_EXIT, CLEAR_ON_EXIT_ITEMS)
    val AUTOFILL_SECTION = SettingsGroupSpec(R.string.privacy_section_autofill, AUTOFILL, AUTOFILL_SERVICE)
    val PASSWORDS_SECTION = SettingsGroupSpec(R.string.privacy_section_passwords, PASSWORDS)
    val HISTORY_SECTION = SettingsGroupSpec(R.string.privacy_section_history, HISTORY, DELETE_DATA)

    val groups = listOf(PRIVACY, TRACKING, DEVICE, PASSWORDS_SECTION, AUTOFILL_SECTION, HISTORY_SECTION)
}
