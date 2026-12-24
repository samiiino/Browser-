package com.samvex.browser.browser.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.ui.theme.LocalSamvexColors

internal val LongPressCardCorner = 20.dp

internal val LongPressContentMaxWidth = 480.dp

@Composable
internal fun LongPressActionRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    Row(
        Modifier.fillMaxWidth().height(44.dp).clickable(onClick = onClick).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = colors.onSurface.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
        Text(text, color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.padding(start = 16.dp))
    }
}

@Composable
internal fun LongPressPopup(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalSamvexColors.current
    val configuration = LocalConfiguration.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .heightIn(max = (configuration.screenHeightDp.dp * 0.7f).coerceAtLeast(260.dp)),
            shape = RoundedCornerShape(24.dp),
            color = colors.popupBackground,
            border = BorderStroke(1.dp, colors.popupStroke),
            shadowElevation = 12.dp
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp), content = content)
        }
    }
}

@Composable
internal fun LongPressSheetDivider() {
    HorizontalDivider(color = LocalSamvexColors.current.divider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
}
