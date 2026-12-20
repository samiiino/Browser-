package com.jhaiian.clint.browser.toolbar

import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.ui.graphics.vector.ImageVector
import com.jhaiian.clint.R

const val PREF_ADDRESS_BAR_LEADING_ACTION = "address_bar_leading_action"

enum class AddressBarLeadingAction(
    val key: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int
) {
    NONE("none", R.string.leading_action_none, R.string.leading_action_none_desc),
    HOME("home", R.string.home, R.string.leading_action_home_desc),
    NEW_TAB("new_tab", R.string.new_tab, R.string.leading_action_new_tab_desc),
    NEW_TAB_GROUPED("new_tab_grouped", R.string.new_tab_in_group, R.string.leading_action_new_tab_grouped_desc),
    RELOAD("reload", R.string.refresh, R.string.leading_action_reload_desc);

    fun icon(isLoading: Boolean = false): ImageVector = when (this) {
        NONE, HOME -> Icons.Rounded.Home
        NEW_TAB -> Icons.Rounded.Add
        NEW_TAB_GROUPED -> Icons.Rounded.LibraryAdd
        RELOAD -> if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh
    }

    companion object {
        fun fromKey(key: String?): AddressBarLeadingAction? = entries.firstOrNull { it.key == key }

        fun resolve(prefs: SharedPreferences): AddressBarLeadingAction =
            fromKey(prefs.getString(PREF_ADDRESS_BAR_LEADING_ACTION, null))
                ?: if (prefs.getBoolean("show_home_button", true)) HOME else NONE
    }
}
