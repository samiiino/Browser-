package com.jhaiian.clint.settings.privacy

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ContentPasteOff
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.HideImage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VisibilityOff
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.webview.ClintAutofill
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object PrivacySettings {
    val BLOCK_THIRD_PARTY_COOKIES = SettingSpec(R.string.block_third_party_cookies, Icons.Rounded.Cookie, R.string.block_third_party_cookies_summary)
    val CUSTOM_USER_AGENT = SettingSpec(R.string.custom_user_agent, Icons.Rounded.Language, R.string.custom_user_agent_summary)
    val HTTPS_ONLY = SettingSpec(R.string.https_only, Icons.Rounded.Lock, R.string.https_only_summary)
    val DO_NOT_TRACK = SettingSpec(R.string.do_not_track_title, Icons.Rounded.VisibilityOff, R.string.do_not_track_summary)
    val STRIP_TRACKING_PARAMS = SettingSpec(R.string.strip_tracking_params_title, Icons.Rounded.LinkOff, R.string.strip_tracking_params_summary)
    val GLOBAL_PRIVACY_CONTROL = SettingSpec(R.string.global_privacy_control_title, Icons.Rounded.GppGood, R.string.global_privacy_control_summary)
    val WEBRTC_PROTECTION = SettingSpec(R.string.webrtc_protection_title, Icons.Rounded.Videocam, R.string.webrtc_protection_summary)
    val APP_LOCK = SettingSpec(R.string.app_lock_title, Icons.Rounded.PhonelinkLock, R.string.app_lock_summary)
    val APP_LOCK_TIMEOUT = SettingSpec(R.string.app_lock_timeout_title, Icons.Rounded.Timer)
    val SCREENSHOT_BLOCKING = SettingSpec(R.string.screenshot_blocking_title, Icons.Rounded.HideImage, R.string.screenshot_blocking_summary)
    val INCOGNITO_KEYBOARD = SettingSpec(R.string.incognito_keyboard_title, Icons.Rounded.Keyboard, R.string.incognito_keyboard_summary)
    val CLIPBOARD_CLEAR = SettingSpec(R.string.clipboard_clear_title, Icons.Rounded.ContentPasteOff)
    val CLEAR_ON_EXIT = SettingSpec(R.string.clear_on_exit_title, Icons.Rounded.DeleteSweep, R.string.clear_on_exit_summary)
    val CLEAR_ON_EXIT_ITEMS = SettingSpec(R.string.clear_on_exit_items_title, Icons.Rounded.Checklist)
    val AUTOFILL = SettingSpec(R.string.autofill_title, Icons.Rounded.Password, R.string.autofill_summary, isAvailable = ClintAutofill::isSupported)
    val AUTOFILL_SERVICE = SettingSpec(R.string.autofill_service_title, Icons.Rounded.ManageAccounts, isAvailable = ClintAutofill::isSupported)
    val PASSWORDS = SettingSpec(R.string.passwords_title, Icons.Rounded.Key, R.string.passwords_settings_summary)
    val HISTORY = SettingSpec(R.string.history_title, Icons.Rounded.History, R.string.history_summary)
    val DELETE_DATA = SettingSpec(R.string.delete_data_title, Icons.Rounded.DeleteSweep, R.string.delete_data_settings_summary)

    val PRIVACY = SettingsGroupSpec(R.string.privacy_section_privacy, BLOCK_THIRD_PARTY_COOKIES, CUSTOM_USER_AGENT, HTTPS_ONLY, DO_NOT_TRACK)
    val TRACKING = SettingsGroupSpec(R.string.privacy_section_tracking, STRIP_TRACKING_PARAMS, GLOBAL_PRIVACY_CONTROL, WEBRTC_PROTECTION)
    val DEVICE = SettingsGroupSpec(R.string.privacy_section_device, APP_LOCK, APP_LOCK_TIMEOUT, SCREENSHOT_BLOCKING, INCOGNITO_KEYBOARD, CLIPBOARD_CLEAR, CLEAR_ON_EXIT, CLEAR_ON_EXIT_ITEMS)
    val AUTOFILL_SECTION = SettingsGroupSpec(R.string.privacy_section_autofill, AUTOFILL, AUTOFILL_SERVICE)
    val PASSWORDS_SECTION = SettingsGroupSpec(R.string.privacy_section_passwords, PASSWORDS)
    val HISTORY_SECTION = SettingsGroupSpec(R.string.privacy_section_history, HISTORY, DELETE_DATA)

    val groups = listOf(PRIVACY, TRACKING, DEVICE, PASSWORDS_SECTION, AUTOFILL_SECTION, HISTORY_SECTION)
}
