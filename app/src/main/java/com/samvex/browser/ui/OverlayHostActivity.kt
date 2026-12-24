package com.samvex.browser.ui

import androidx.compose.runtime.Composable

interface OverlayHostActivity {
    var overlayContent: (@Composable () -> Unit)?
}
