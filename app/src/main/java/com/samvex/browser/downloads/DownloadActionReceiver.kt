package com.samvex.browser.downloads

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DownloadActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_PAUSE  = "com.samvex.browser.DOWNLOAD_PAUSE"
        const val ACTION_RESUME = "com.samvex.browser.DOWNLOAD_RESUME"
        const val ACTION_CANCEL = "com.samvex.browser.DOWNLOAD_CANCEL"
        const val EXTRA_ID = "download_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) return
        val action = intent.action
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        SamvexDownloadManager.init(appContext).invokeOnCompletion {
            try {
                when (action) {
                    ACTION_PAUSE  -> SamvexDownloadManager.pauseByUser(appContext, id)
                    ACTION_RESUME -> SamvexDownloadManager.resume(appContext, id)
                    ACTION_CANCEL -> SamvexDownloadManager.cancel(appContext, id)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
