package com.samvex.browser.ui.listscreen

import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.theme.LocalSamvexColors

data class ConfirmDialogConfig(
    val title: String,
    val message: String,
    val positiveLabel: String,
    val onPositive: () -> Unit = {},
    val negativeLabel: String? = null,
    val onNegative: () -> Unit = {},
    val neutralLabel: String? = null,
    val onNeutral: () -> Unit = {},
    val cancelable: Boolean = true
)

@Composable
fun ConfirmDialogHost(config: ConfirmDialogConfig?, onDismiss: () -> Unit) {
    if (config == null) return
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = config.title,
        onDismiss = onDismiss,
        cancelable = config.cancelable,
        footer = {
            SamvexDialogFooter {
                config.neutralLabel?.let { label ->
                    SamvexDialogButton(label) { onDismiss(); config.onNeutral() }
                }
                config.negativeLabel?.let { label ->
                    SamvexDialogButton(label) { onDismiss(); config.onNegative() }
                }
                SamvexDialogButton(config.positiveLabel) { onDismiss(); config.onPositive() }
            }
        }
    ) {
        Text(config.message, color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
