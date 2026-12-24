package com.samvex.browser.settings.find

import com.samvex.browser.settings.common.SettingsGroup
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.preference.PreferenceManager
import androidx.compose.ui.res.stringResource
import com.samvex.browser.R
import com.samvex.browser.browser.find.PREF_FIND_BAR_TOP
import com.samvex.browser.browser.find.PREF_FIND_RECENT
import com.samvex.browser.browser.find.PREF_FIND_REMEMBER_OPTIONS
import com.samvex.browser.browser.find.PREF_FIND_SAVE_RECENT
import com.samvex.browser.browser.find.PREF_FIND_SCROLL_MARKERS
import com.samvex.browser.settings.SettingsActivity
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
fun FindSettingsPane(activity: SettingsActivity) {
    val colors = LocalSamvexColors.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    var barTop by remember { mutableStateOf(prefs.getBoolean(PREF_FIND_BAR_TOP, false)) }
    var scrollMarkers by remember { mutableStateOf(prefs.getBoolean(PREF_FIND_SCROLL_MARKERS, true)) }
    var rememberOptions by remember { mutableStateOf(prefs.getBoolean(PREF_FIND_REMEMBER_OPTIONS, true)) }
    var saveRecent by remember { mutableStateOf(prefs.getBoolean(PREF_FIND_SAVE_RECENT, true)) }
    val clearedMessage = stringResource(R.string.find_recent_cleared)

    SettingsScreenScaffold {
        SettingsGroup(FindSettings.BAR) {
            SettingsRow(
                FindSettings.BAR_TOP,
                onClick = {
                    barTop = !barTop
                    prefs.edit().putBoolean(PREF_FIND_BAR_TOP, barTop).apply()
                },
                trailing = { SamvexSwitch(checked = barTop) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                FindSettings.SCROLL_MARKERS,
                onClick = {
                    scrollMarkers = !scrollMarkers
                    prefs.edit().putBoolean(PREF_FIND_SCROLL_MARKERS, scrollMarkers).apply()
                },
                trailing = { SamvexSwitch(checked = scrollMarkers) }
            )
        }

        SettingsGroup(FindSettings.SEARCH) {
            SettingsRow(
                FindSettings.REMEMBER_OPTIONS,
                onClick = {
                    rememberOptions = !rememberOptions
                    prefs.edit().putBoolean(PREF_FIND_REMEMBER_OPTIONS, rememberOptions).apply()
                },
                trailing = { SamvexSwitch(checked = rememberOptions) }
            )
        }

        SettingsGroup(FindSettings.HISTORY) {
            SettingsRow(
                FindSettings.SAVE_RECENT,
                onClick = {
                    saveRecent = !saveRecent
                    prefs.edit().putBoolean(PREF_FIND_SAVE_RECENT, saveRecent).apply()
                },
                trailing = { SamvexSwitch(checked = saveRecent) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                FindSettings.CLEAR_RECENT,
                onClick = {
                    prefs.edit().remove(PREF_FIND_RECENT).apply()
                    Toast.makeText(activity, clearedMessage, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}
