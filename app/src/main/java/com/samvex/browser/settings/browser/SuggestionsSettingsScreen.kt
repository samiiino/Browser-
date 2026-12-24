package com.samvex.browser.settings.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.preference.PreferenceManager
import com.samvex.browser.settings.SettingsActivity
import com.samvex.browser.settings.common.SettingsScreenScaffold

@Composable
fun SuggestionsSettingsPane(activity: SettingsActivity) {
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    SettingsScreenScaffold {
        SuggestionSettingsSection()
    }
}
