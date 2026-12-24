package com.samvex.browser.browser.delegates

import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.dialogs.DateTimePickerRequest
import com.samvex.browser.browser.dialogs.DateTimePickerType
import java.lang.ref.WeakReference

class DateTimePickerBridge(private val activity: MainActivity, private val webView: WebView) {

    @JavascriptInterface
    fun isEnabled(): Boolean = activity.prefs.getBoolean("custom_date_time_pickers_enabled", true)

    @JavascriptInterface
    fun onDateTimeOpen(id: String, type: String, value: String) {
        activity.runOnUiThread {
            if (activity.tabManager.activeTab?.webView !== webView) return@runOnUiThread
            val pickerType = DateTimePickerType.fromInputType(type) ?: return@runOnUiThread
            activity.uiState.dateTimePickerRequest = DateTimePickerRequest(id, pickerType, value, WeakReference(webView))
        }
    }
}
