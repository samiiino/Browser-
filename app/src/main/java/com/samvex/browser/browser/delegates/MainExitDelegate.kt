package com.samvex.browser.browser.delegates

import com.samvex.browser.browser.MainActivity
import com.samvex.browser.privacy.PrivacyPrefs
import com.samvex.browser.profiles.ProfileWiper
import com.samvex.browser.util.SamvexExit

internal fun MainActivity.exitSamvex() {
    recordBrowsingMode()
    if (PrivacyPrefs.closesTabsOnExit(prefs)) discardSavedTabs() else saveTabs(blocking = true)
    ProfileWiper.purgeTemporary(this, synchronous = true)
    SamvexExit.run(this)
}
