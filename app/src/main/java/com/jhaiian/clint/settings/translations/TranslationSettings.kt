package com.jhaiian.clint.settings.translations

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object TranslationSettings {
    val OFFER = SettingSpec(R.string.translation_offer_title, ClintIcons.Translate, R.string.translation_offer_summary)
    val BUTTON = SettingSpec(R.string.translation_button_title, ClintIcons.SmartButton, R.string.translation_button_summary)
    val LANGUAGE_PREFERENCES = SettingSpec(R.string.translation_language_preferences_title, ClintIcons.Tune, R.string.translation_language_preferences_summary)
    val NEVER_SITES = SettingSpec(R.string.translation_never_sites_title, ClintIcons.Block)
    val DELETE_ALL = SettingSpec(R.string.translation_delete_all_title, ClintIcons.DeleteSweep, R.string.translation_delete_all_summary)

    val GENERAL = SettingsGroupSpec(R.string.translation_section_general, OFFER, BUTTON)
    val AUTOMATIC = SettingsGroupSpec(R.string.translation_section_automatic, LANGUAGE_PREFERENCES, NEVER_SITES)
    val LANGUAGES = SettingsGroupSpec(R.string.translation_section_languages, DELETE_ALL)

    val groups = listOf(GENERAL, AUTOMATIC, LANGUAGES)
}
