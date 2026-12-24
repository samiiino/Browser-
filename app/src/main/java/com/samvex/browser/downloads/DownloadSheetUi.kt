package com.samvex.browser.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.tabs.TrayAccent
import com.samvex.browser.tabs.TrayOnAccent
import com.samvex.browser.ui.SamvexDialogStatusBarEffect
import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.theme.LocalSamvexColors

/** Single accent used across the downloads UI. */
internal val DownloadAccent = TrayAccent
internal val DownloadOnAccent = TrayOnAccent

/**
 * Bottom sheet used by the download dialogs: fixed header and footer, scrolling middle,
 * so the action buttons never get pushed off screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DownloadSheetShell(
    title: String,
    onDismiss: () -> Unit,
    footer: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalSamvexColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.popupBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
    ) {
        SamvexDialogStatusBarEffect()
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().imePadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        title,
                        color = colors.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(colors.onSurface.copy(alpha = 0.08f)).clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(SamvexIcons.Close, contentDescription = null, tint = colors.onSurface, modifier = Modifier.size(18.dp))
                    }
                }
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) { content() }
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = footer
                )
            }
        }
    }
}

@Composable
internal fun SheetCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalSamvexColors.current
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.cardBackground),
        content = content
    )
}

@Composable
internal fun SheetIconTile(icon: ImageVector, size: Dp = 44.dp, tint: Color = DownloadOnAccent, background: Color = DownloadAccent) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(14.dp)).background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
internal fun SheetPrimaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(if (enabled) DownloadAccent else DownloadAccent.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = DownloadOnAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
internal fun SheetSecondaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = LocalSamvexColors.current
    Box(
        modifier
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(colors.onSurface.copy(alpha = if (enabled) 0.10f else 0.05f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) colors.onSurface else colors.secondaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

internal fun downloadKindIcon(extension: String): ImageVector = when (extension.lowercase()) {
    "mp4", "mkv", "webm", "avi", "mov", "m4v", "3gp", "m3u8", "ts", "flv" -> SamvexIcons.MediaFilm
    "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif", "heic" -> SamvexIcons.Image
    "mp3", "m4a", "wav", "flac", "ogg", "aac", "opus" -> SamvexIcons.MusicNote
    "apk", "xapk", "apks" -> SamvexIcons.Android
    "zip", "rar", "7z", "tar", "gz", "xz" -> SamvexIcons.FolderZip
    "pdf", "doc", "docx", "txt", "epub", "xls", "xlsx", "ppt", "pptx" -> SamvexIcons.Description
    else -> SamvexIcons.InsertDriveFile
}
