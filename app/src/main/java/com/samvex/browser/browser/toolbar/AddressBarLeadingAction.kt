package com.samvex.browser.browser.toolbar

import com.samvex.browser.ui.icons.SamvexIcons

import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.samvex.browser.R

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
        NONE, HOME -> SamvexIcons.Home
        NEW_TAB -> SamvexIcons.Add
        NEW_TAB_GROUPED -> SamvexIcons.Layers
        RELOAD -> if (isLoading) SamvexIcons.Close else SamvexIcons.Refresh
    }

    companion object {
        fun fromKey(key: String?): AddressBarLeadingAction? = entries.firstOrNull { it.key == key }

        fun resolve(prefs: SharedPreferences): AddressBarLeadingAction =
            fromKey(prefs.getString(PREF_ADDRESS_BAR_LEADING_ACTION, null))
                ?: if (prefs.getBoolean("show_home_button", true)) HOME else NONE
    }
}
