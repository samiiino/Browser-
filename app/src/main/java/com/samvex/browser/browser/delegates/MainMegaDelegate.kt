package com.samvex.browser.browser.delegates

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.downloads.SamvexDownloadManager
import com.samvex.browser.downloads.DownloadCategories
import com.samvex.browser.downloads.DownloadFileHelper
import com.samvex.browser.downloads.DownloadsActivity
import com.samvex.browser.downloads.MegaDownloadEntry
import com.samvex.browser.downloads.mega.MegaDownloadDialog
import com.samvex.browser.downloads.mega.MegaFileInfo
import com.samvex.browser.downloads.mega.MegaFolderSubmission
import com.samvex.browser.downloads.mega.MegaLink
import com.samvex.browser.downloads.mega.MegaSource
import com.samvex.browser.downloads.resolveSpeedLimitBytesPerSec
import com.samvex.browser.settings.downloads.DownloadSettingsKeys
import com.samvex.browser.ui.showSamvexSnackbar
import com.samvex.browser.ui.theme.SamvexComposeTheme
import com.samvex.browser.browser.MegaOffer
import com.samvex.browser.util.get
import com.samvex.browser.downloads.DownloadManagerAppIds

internal fun MainActivity.maybeOfferMegaDownload(webView: WebView, url: String) {
    val tabId = tabManager.tabs.firstOrNull { it.webView === webView }?.id ?: return
    val link = MegaLink.parse(url)
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    if (link == null ||
        !prefs[DownloadSettingsKeys.DETECT_MEGA_LINKS] ||
        prefs[DownloadSettingsKeys.DOWNLOAD_MANAGER] != DownloadManagerAppIds.SAMVEX
    ) {
        uiState.megaOffers.remove(tabId)
        return
    }
    val offer = MegaOffer(link, webView.settings.userAgentString)
    if (uiState.megaOffers[tabId] != offer) uiState.megaOffers[tabId] = offer
}

internal fun MainActivity.openMegaOffer(offer: MegaOffer) {
    if (overlayContent != null) return
    showMegaDownload(offer.link, offer.userAgent, allowQuick = false)
}

internal fun MainActivity.showMegaDownload(link: MegaLink, userAgent: String, allowQuick: Boolean = true) {
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    val locationMode = prefs[DownloadSettingsKeys.DOWNLOAD_LOCATION_MODE]
    val customUri = prefs.getString(DownloadSettingsKeys.PREF_DOWNLOAD_CUSTOM_URI, null)?.let { Uri.parse(it) }
    val unmeteredOnly = prefs[DownloadSettingsKeys.UNMETERED_ONLY]

    overlayContent = {
        SamvexComposeTheme {
            MegaDownloadDialog(
                link = link,
                userAgent = userAgent,
                initialLocationMode = locationMode,
                initialCustomUri = customUri,
                initialUnmeteredOnly = unmeteredOnly,
                onLaunchFolderPicker = { onPicked ->
                    downloadDialogFolderPickerCallback = { uri ->
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                        onPicked(uri)
                    }
                    launchDownloadDialogFolderPicker()
                },
                onFileResolved = { info ->
                    if (link is MegaLink.File) showMegaFileDialog(link, info, userAgent, allowQuick)
                },
                onDownloadFolder = { submission ->
                    overlayContent = null
                    startMegaFolderDownload(submission, userAgent)
                },
                onDismiss = { overlayContent = null }
            )
        }
    }
}

private fun MainActivity.showMegaFileDialog(link: MegaLink.File, info: MegaFileInfo, userAgent: String, allowQuick: Boolean) {
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    mountDownloadRequestDialog(
        allowQuick = allowQuick,
        url = link.url,
        onCopyLink = { copyDownloadRequestLink(link.url) },
        initialFilename = info.name,
        contentLengthBytes = info.size,
        checkStorage = true,
        showOptions = true,
        initialLocationMode = prefs[DownloadSettingsKeys.DOWNLOAD_LOCATION_MODE],
        initialCustomUri = prefs.getString(DownloadSettingsKeys.PREF_DOWNLOAD_CUSTOM_URI, null)?.let { Uri.parse(it) },
        initialRetryEnabled = prefs[DownloadSettingsKeys.RETRY_ENABLED],
        initialUnmeteredOnly = prefs[DownloadSettingsKeys.UNMETERED_ONLY],
        initialSplitParts = prefs[DownloadSettingsKeys.SPLIT_PARTS],
        initialMultithreadingParts = prefs[DownloadSettingsKeys.MULTITHREADING_PARTS],
        initialSpeedLimitAmount = prefs[DownloadSettingsKeys.SPEED_LIMIT_AMOUNT],
        initialSpeedLimitUnit = prefs[DownloadSettingsKeys.SPEED_LIMIT_UNIT],
        onSubmit = { submission, dismiss, _ ->
            dismiss()
            SamvexDownloadManager.enqueueMega(
                this,
                listOf(MegaDownloadEntry(MegaSource(link.url, link.handle, link.key), submission.filename, info.size, info.downloadUrl)),
                userAgent,
                submission.retryEnabled, submission.unmeteredOnly, submission.splitParts, submission.multithreadingParts,
                submission.speedLimitBytesPerSec, submission.locationMode, submission.customLocationUri,
                submission.scheduledStartAtMillis, submission.categorizeEnabled,
                startPaused = submission.startPaused
            )
            if (submission.startPaused) showDownloadAddedSnackbar(submission.filename)
            else showDownloadStartedSnackbar(submission.filename, submission.locationMode, submission.customLocationUri)
        }
    )
}

private fun MainActivity.startMegaFolderDownload(submission: MegaFolderSubmission, userAgent: String) {
    if (submission.entries.isEmpty()) {
        if (submission.skipped > 0) showSamvexSnackbar(message = getString(R.string.mega_all_skipped))
        return
    }
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    SamvexDownloadManager.enqueueMega(
        this, submission.entries, userAgent,
        retryEnabled = prefs[DownloadSettingsKeys.RETRY_ENABLED],
        unmeteredOnly = submission.unmeteredOnly,
        splitParts = prefs[DownloadSettingsKeys.SPLIT_PARTS],
        multithreadingParts = prefs[DownloadSettingsKeys.MULTITHREADING_PARTS],
        speedLimitBytesPerSec = resolveSpeedLimitBytesPerSec(
            this,
            prefs[DownloadSettingsKeys.SPEED_LIMIT_AMOUNT],
            prefs[DownloadSettingsKeys.SPEED_LIMIT_UNIT]
        ),
        locationMode = submission.locationMode,
        customLocationUri = submission.customLocationUri,
        categorizeEnabled = DownloadCategories.isEnabled(this),
        startPaused = submission.startPaused
    )
    if (DownloadFileHelper.isCustomLocationAccessible(this, submission.locationMode, submission.customLocationUri)) {
        val count = submission.entries.size
        if (!submission.startPaused) {
            com.samvex.browser.downloads.SamvexDownloadToast.start(null)
            return
        }
        showSamvexSnackbar(
            message = resources.getQuantityString(
                if (submission.startPaused) R.plurals.mega_folder_added_paused else R.plurals.mega_folder_started, count, count
            ),
            actionLabel = getString(R.string.download_started_view_action),
            onAction = { DownloadsActivity.open(this) }
        )
    }
}
