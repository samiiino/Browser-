package com.samvex.browser.blocker

import android.content.Context
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig
import com.samvex.browser.util.get
import com.samvex.browser.util.set

fun Context.takeWebsiteBlockerListsChangedNotice(): ConfirmDialogConfig? {
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    if (!prefs[WebsiteBlocker.LISTS_CHANGED_NOTICE]) return null
    prefs[WebsiteBlocker.LISTS_CHANGED_NOTICE] = false
    return ConfirmDialogConfig(
        title = getString(R.string.website_blocker_lists_changed_title),
        message = getString(R.string.website_blocker_lists_changed_message),
        positiveLabel = getString(R.string.action_ok)
    )
}
