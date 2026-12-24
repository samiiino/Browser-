package com.samvex.browser.profiles

import android.content.Context
import com.samvex.browser.bookmarks.BookmarkManager
import com.samvex.browser.downloads.SamvexDownloadManager
import com.samvex.browser.history.SearchHistoryManager
import com.samvex.browser.settings.sitepermissions.SitePermissionManager
import com.samvex.browser.shortcuts.ShortcutStore
import com.samvex.browser.tabs.TabSessionManager

object ProfileWiper {

    fun eraseData(context: Context, profileId: String, keepDownloads: Boolean, synchronous: Boolean = false) {
        if (profileId == WebProfiles.DEFAULT_ID) return
        val app = context.applicationContext
        WebProfiles.clearData(profileId)
        WebProfiles.deleteProfileData(profileId)
        if (synchronous) TabSessionManager.removeProfile(app, profileId)
        val work = {
            if (!synchronous) TabSessionManager.removeProfile(app, profileId)
            ShortcutStore.clearProfile(app, profileId)
            BookmarkManager.removeProfile(app, profileId)
            SearchHistoryManager.removeProfile(app, profileId)
            SitePermissionManager.removeProfile(app, profileId)
            if (keepDownloads) SamvexDownloadManager.reassignProfile(app, profileId)
            else SamvexDownloadManager.removeProfileDownloads(app, profileId)
        }
        if (synchronous) work() else Thread { work() }.start()
    }

    fun purgeTemporary(context: Context, synchronous: Boolean) {
        ProfileRepository.all(context).filter { it.temporary }.forEach {
            eraseData(context, it.id, keepDownloads = false, synchronous = synchronous)
        }
    }
}
