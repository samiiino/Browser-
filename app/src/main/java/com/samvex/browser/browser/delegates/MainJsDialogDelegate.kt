package com.samvex.browser.browser.delegates

import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.dialogs.JsDialogRequest

internal fun MainActivity.isCustomJsDialogsEnabled(): Boolean =
    prefs.getBoolean("custom_js_dialogs_enabled", true)

internal fun MainActivity.onJsDialogRequest(request: JsDialogRequest) {
    uiState.jsDialogRequest?.cancel()
    uiState.jsDialogRequest = request
}
