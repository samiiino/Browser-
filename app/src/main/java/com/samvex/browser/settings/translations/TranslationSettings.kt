package com.samvex.browser.settings.translations

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object TranslationSettings {
    val OFFER = SettingSpec(R.string.translation_offer_title, SamvexIcons.Translate, R.string.translation_offer_summary)
    val BUTTON = SettingSpec(R.string.translation_button_title, SamvexIcons.SmartButton, R.string.translation_button_summary)
    val LANGUAGE_PREFERENCES = SettingSpec(R.string.translation_language_preferences_title, SamvexIcons.Tune, R.string.translation_language_preferences_summary)
    val NEVER_SITES = SettingSpec(R.string.translation_never_sites_title, SamvexIcons.Block)
    val DELETE_ALL = SettingSpec(R.string.translation_delete_all_title, SamvexIcons.DeleteSweep, R.string.translation_delete_all_summary)

    val GENERAL = SettingsGroupSpec(R.string.translation_section_general, OFFER, BUTTON)
    val AUTOMATIC = SettingsGroupSpec(R.string.translation_section_automatic, LANGUAGE_PREFERENCES, NEVER_SITES)
    val LANGUAGES = SettingsGroupSpec(R.string.translation_section_languages, DELETE_ALL)

    val groups = listOf(GENERAL, AUTOMATIC, LANGUAGES)
}
