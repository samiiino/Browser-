package com.samvex.browser.browser.dialogs

import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.theme.LocalSamvexColors
import android.text.Html
import android.widget.TextView

data class PopupAlertRequest(
    val sourceHost: String,
    val newUrl: String,
    val onAllow: () -> Unit,
    val onDeny: () -> Unit = {}
)

@Composable
internal fun PopupAlertDialog(request: PopupAlertRequest, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    val context = LocalContext.current

    SamvexDialog(
        title = stringResource(R.string.popup_alert_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_no)) { onDismiss(); request.onDeny() }
                SamvexDialogButton(stringResource(R.string.action_yes)) { onDismiss(); request.onAllow() }
            }
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {

            AndroidView(
                factory = { ctx ->
                    TextView(ctx).apply {
                        setTextColor(colors.onSurface.toArgb())
                        textSize = 14f
                    }
                },
                update = { tv ->
                    tv.setTextColor(colors.onSurface.toArgb())
                    tv.text = Html.fromHtml(
                        context.getString(R.string.popup_alert_message, request.sourceHost),
                        Html.FROM_HTML_MODE_COMPACT
                    )
                }
            )
            Text(
                stringResource(R.string.popup_alert_opens_label),
                color = colors.primary,
                fontSize = 11.sp,
                letterSpacing = 0.1.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp)
            )
            Surface(color = colors.cardBackground, shape = RoundedCornerShape(18.dp)) {
                Text(
                    request.newUrl,
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
