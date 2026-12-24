package com.samvex.browser.browser.sheets

import com.samvex.browser.ui.icons.SamvexIcons

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.ui.SamvexSheetWindowInsets
import com.samvex.browser.ui.FaviconCache
import com.samvex.browser.ui.rememberSamvexSheetState
import com.samvex.browser.ui.rememberSheetFlingConnection
import com.samvex.browser.ui.theme.LocalSamvexColors
import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import com.samvex.browser.lucky.LuckyHandoff
import com.samvex.browser.lucky.luckyIcon
import com.samvex.browser.ui.SamvexDialogStatusBarEffect
import com.samvex.browser.ui.theme.SamvexColors

data class LinkLongPressRequest(val url: String, val linkText: String, val imageUrl: String = "", val imageAlt: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LinkLongPressSheet(request: LinkLongPressRequest, activity: MainActivity, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    val context = LocalContext.current
    val sheetState = rememberSamvexSheetState()
    val flingBoundaryConnection = rememberSheetFlingConnection(sheetState, consumeFling = false)
    var favicon by remember(request.url) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(request.url) {
        val faviconUrl = FaviconCache.faviconUrlFor(request.url)
        if (faviconUrl.isNotEmpty()) FaviconCache.load(context, faviconUrl, incognito = activity.isIncognitoActive()) { bmp -> favicon = bmp }
    }

    fun dismissAnd(action: () -> Unit) {
        onDismiss()
        action()
    }

    val hasLinkText = request.linkText.isNotEmpty() && request.linkText != request.url
    val isVideoLink = remember(request.url) { LuckyHandoff.isVideoLink(request.url) }
    val incognito = remember { activity.isIncognitoActive() }
    val groupsEnabled = remember { activity.isTabGroupsEnabled() }
    val listState = rememberLazyListState()
    val configuration = LocalConfiguration.current

    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val maxSheetHeight = if (isPortrait) {
        (configuration.screenHeightDp.dp * 0.8f).coerceAtLeast(320.dp)
    } else {
        (configuration.screenHeightDp.dp - 96.dp).coerceAtLeast(320.dp)
    }

    LongPressPopup(onDismiss = onDismiss) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkFaviconChip(favicon, colors)
                Column(Modifier.padding(start = 14.dp)) {
                    if (hasLinkText) {
                        Text(request.linkText, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text(request.url, color = colors.secondaryText, fontSize = 12.5.sp, maxLines = 2)
                }
            }

            LongPressSheetDivider()

            LongPressActionRow(SamvexIcons.OpenInNew, stringResource(R.string.link_open_in_new_tab)) {
                dismissAnd { activity.onLinkOpenInNewTab(request.url) }
            }
            LongPressActionRow(SamvexIcons.Tab, stringResource(R.string.link_open_new_tab_background)) {
                dismissAnd { activity.onLinkOpenNewTabBackground(request.url) }
            }
            if (groupsEnabled) {
                LongPressActionRow(SamvexIcons.Workspaces, stringResource(R.string.link_open_in_new_tab_in_group)) {
                    dismissAnd { activity.onLinkOpenInNewTabInGroup(request.url) }
                }
            }
            if (incognito) {
                LongPressActionRow(SamvexIcons.Visibility, stringResource(R.string.link_open_in_normal_tab)) {
                    dismissAnd { activity.onLinkOpenInNormalTab(request.url) }
                }
            } else {
                LongPressActionRow(SamvexIcons.VisibilityOff, stringResource(R.string.link_open_incognito)) {
                    dismissAnd { activity.onLinkOpenIncognito(request.url) }
                }
            }
            LongPressActionRow(SamvexIcons.ZoomIn, stringResource(R.string.link_preview_page)) {
                dismissAnd { activity.onLinkPreviewPage(request.url) }
            }
            LongPressActionRow(SamvexIcons.ContentCopy, stringResource(R.string.link_copy_address)) {
                dismissAnd { activity.onLinkCopyAddress(request.url) }
            }
            if (hasLinkText) {
                LongPressActionRow(SamvexIcons.ContentCopy, stringResource(R.string.link_copy_text)) {
                    dismissAnd { activity.onLinkCopyText(request.url, request.linkText) }
                }
            }
            LongPressActionRow(SamvexIcons.Share, stringResource(R.string.link_share)) {
                dismissAnd { activity.onLinkShare(request.url) }
            }
            if (isVideoLink) {
                LongPressActionRow(luckyIcon(), stringResource(R.string.lucky_play_with)) {
                    dismissAnd { activity.onLinkPlayWithLucky(request.url, request.linkText) }
                }
            }
            if (request.imageUrl.isNotEmpty()) {
                LongPressSheetDivider()
                LongPressActionRow(SamvexIcons.Download, stringResource(R.string.image_download)) {
                    dismissAnd { activity.onImageDownload(request.imageUrl, request.imageAlt) }
                }
                LongPressActionRow(SamvexIcons.Image, stringResource(R.string.image_preview)) {
                    dismissAnd { activity.onImagePreview(request.imageUrl) }
                }
                LongPressActionRow(SamvexIcons.OpenInNew, stringResource(R.string.image_open_in_new_tab)) {
                    dismissAnd { activity.onImageOpenInNewTab(request.imageUrl) }
                }
                LongPressActionRow(SamvexIcons.ContentCopy, stringResource(R.string.image_copy)) {
                    dismissAnd { activity.onImageCopy(request.imageUrl) }
                }
                LongPressActionRow(SamvexIcons.Share, stringResource(R.string.image_share)) {
                    dismissAnd { activity.onImageShare(request.imageUrl) }
                }
            }
    }
}

@Composable
private fun LinkFaviconChip(favicon: Bitmap?, colors: SamvexColors) {
    val chipShape = RoundedCornerShape(15.dp)
    Box(
        Modifier.size(40.dp).clip(chipShape).background(colors.surfaceVariant).border(1.dp, colors.popupStroke, chipShape),
        contentAlignment = Alignment.Center
    ) {
        if (favicon != null) {
            Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(22.dp))
        } else {
            Icon(SamvexIcons.Link, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
        }
    }
}
