package com.samvex.browser.settings.supportsamvex

import com.samvex.browser.ui.icons.SamvexIcons

import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.ui.theme.LocalSamvexColors
import io.noties.markwon.Markwon
import io.noties.markwon.image.ImagesPlugin

@Composable
fun SupportSamvexScreen(
    onBack: () -> Unit,
    onViewSupportersClick: () -> Unit
) {
    val colors = LocalSamvexColors.current
    Column(Modifier.fillMaxSize()) {
        SupportSamvexToolbar(onBack = onBack)
        Box(Modifier.weight(1f)) {
            SettingsScreenScaffold {
                SettingsSection(colors.cardBackground) {
                    Box(Modifier.padding(16.dp)) {
                        SupportSamvexDonationContent()
                    }
                }
                SettingsSection(colors.cardBackground) {
                    SettingsRow(
                        icon = SamvexIcons.Groups,
                        title = stringResource(R.string.support_samvex_view_supporters_title),
                        summary = stringResource(R.string.support_samvex_view_supporters_summary),
                        colors = colors,
                        onClick = onViewSupportersClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportSamvexToolbar(onBack: () -> Unit) {
    val colors = LocalSamvexColors.current
    Surface(color = colors.background, modifier = Modifier.statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(SamvexIcons.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
            }
            Text(
                stringResource(R.string.support_samvex_title),
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
        }
    }
}

@Composable
private fun SupportSamvexDonationContent() {
    val colors = LocalSamvexColors.current
    val context = LocalContext.current
    val markdown = stringResource(R.string.support_samvex_markdown)
    val onSurfaceArgb = colors.onSurface.toArgb()
    val linkArgb = colors.primary.toArgb()
    val markwon = remember(context) {
        Markwon.builder(context).usePlugin(ImagesPlugin.create()).build()
    }
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx ->
            TextView(ctx).apply {
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setLineSpacing(0f, 1.3f)
                movementMethod = LinkMovementMethod.getInstance()
            }
        },
        update = { tv ->
            tv.setTextColor(onSurfaceArgb)
            tv.setLinkTextColor(linkArgb)
            markwon.setMarkdown(tv, markdown)
        }
    )
}
