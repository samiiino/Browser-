package com.samvex.browser.browser.delegates

import android.graphics.Bitmap
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.home.HomeEditRequest
import com.samvex.browser.browser.home.HomeSiteTile
import com.samvex.browser.browser.home.HomeTileStore
import com.samvex.browser.browser.home.isSamvexHomeUrl
import com.samvex.browser.browser.home.newHomeTileId
import com.samvex.browser.browser.home.readHomepageLayout
import com.samvex.browser.profiles.WebProfiles
import com.samvex.browser.ui.showSamvexSnackbar

internal fun MainActivity.openCreateFavorite() {
    val tab = tabManager.activeTab ?: return
    val url = tab.webView.url
    if (url.isNullOrEmpty() || isSamvexHomeUrl(url)) return
    val title = tab.title.trim().takeIf { it.isNotEmpty() && it != url }.orEmpty()
    uiState.favoriteRequest = HomeEditRequest(null, url, title)
}

internal fun MainActivity.saveFavorite(url: String, title: String, icon: Bitmap?) {
    val profileId = uiState.activeTabId?.let { WebProfiles.profileOfTab(it) } ?: WebProfiles.DEFAULT_ID
    val tileProfile = if (readHomepageLayout(this, prefs, profileId).separateTiles) profileId else null
    val appContext = applicationContext
    val site = HomeSiteTile(newHomeTileId(), url, title, icon != null)
    Thread {
        val tiles = HomeTileStore.load(appContext, tileProfile)
        HomeTileStore.saveAsync(appContext, tiles + site, icon?.let { site.id to it }, tileProfile) {
            if (!isFinishing && !isDestroyed) showSamvexSnackbar(message = getString(R.string.home_favorite_added))
        }
    }.start()
}
