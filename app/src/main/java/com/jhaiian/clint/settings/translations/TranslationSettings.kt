package com.jhaiian.clint.settings.translations

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object TranslationSettings {
    val OFFER = SettingSpec(R.string.translation_offer_title, Icons.Rounded.Translate, R.string.translation_offer_summary)
    val BUTTON = SettingSpec(R.string.translation_button_title, Icons.Rounded.SmartButton, R.string.translation_button_summary)
    val LANGUAGE_PREFERENCES = SettingSpec(R.string.translation_language_preferences_title, Icons.Rounded.Tune, R.string.translation_language_preferences_summary)
    val NEVER_SITES = SettingSpec(R.string.translation_never_sites_title, Icons.Rounded.Block)
    val DELETE_ALL = SettingSpec(R.string.translation_delete_all_title, Icons.Rounded.DeleteSweep, R.string.translation_delete_all_summary)

    val GENERAL = SettingsGroupSpec(R.string.translation_section_general, OFFER, BUTTON)
    val AUTOMATIC = SettingsGroupSpec(R.string.translation_section_automatic, LANGUAGE_PREFERENCES, NEVER_SITES)
    val LANGUAGES = SettingsGroupSpec(R.string.translation_section_languages, DELETE_ALL)

    val groups = listOf(GENERAL, AUTOMATIC, LANGUAGES)
}
