package com.samvex.browser.settings.supportsamvex

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.samvex.browser.R
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.ui.DocumentViewer
import com.samvex.browser.ui.OverlayHostActivity
import com.samvex.browser.ui.theme.SamvexComposeTheme

class SupportSamvexActivity : SamvexActivity(), OverlayHostActivity {

    override var overlayContent by mutableStateOf<(@Composable () -> Unit)?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            SamvexComposeTheme {
                Box {
                    SupportSamvexScreen(
                        onBack = { finish() },
                        onViewSupportersClick = {
                            DocumentViewer.show(
                                this@SupportSamvexActivity,
                                getString(R.string.document_viewer_supporters_title),
                                DocumentViewer.SUPPORTERS_URL
                            )
                        }
                    )
                    overlayContent?.invoke()
                }
            }
        }
    }
}
