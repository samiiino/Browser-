package com.samvex.browser.browser.sheets

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.ui.rememberSamvexSheetState
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons
import com.samvex.browser.ui.SamvexDialogStatusBarEffect

data class PreviewLinkLongPressRequest(val url: String, val linkText: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreviewLinkLongPressSheet(request: PreviewLinkLongPressRequest, activity: MainActivity, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    val sheetState = rememberSamvexSheetState()

    fun dismissAnd(action: () -> Unit) {
        onDismiss()
        action()
    }

    val hasLinkText = request.linkText.isNotEmpty() && request.linkText != request.url

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = colors.popupBackground) {
        SamvexDialogStatusBarEffect()
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(SamvexIcons.Link, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
                Column(Modifier.padding(start = 12.dp)) {
                    if (hasLinkText) {
                        Text(request.linkText, color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text(request.url, color = colors.secondaryText, fontSize = 13.sp, maxLines = 2)
                }
            }

            ActionSheetDivider()
            ActionSheetRow(SamvexIcons.OpenInNew, stringResource(R.string.link_open_in_new_tab)) {
                dismissAnd { activity.onPreviewLinkOpenInNewTab(request.url) }
            }
            ActionSheetDivider()
            if (activity.isIncognitoActive()) {
                ActionSheetRow(SamvexIcons.Visibility, stringResource(R.string.link_open_in_normal_tab)) {
                    dismissAnd { activity.onPreviewLinkOpenInNormalTab(request.url) }
                }
            } else {
                ActionSheetRow(SamvexIcons.VisibilityOff, stringResource(R.string.link_open_incognito)) {
                    dismissAnd { activity.onPreviewLinkOpenIncognito(request.url) }
                }
            }
            ActionSheetDivider()
            ActionSheetRow(SamvexIcons.Tab, stringResource(R.string.preview_link_open_in_current_tab)) {
                dismissAnd { activity.onPreviewLinkOpenInCurrentTab(request.url) }
            }
            ActionSheetDivider()
            ActionSheetRow(SamvexIcons.ContentCopy, stringResource(R.string.link_copy_address)) {
                dismissAnd { activity.onPreviewLinkCopyAddress(request.url) }
            }
            if (hasLinkText) {
                ActionSheetDivider()
                ActionSheetRow(SamvexIcons.ContentCopy, stringResource(R.string.link_copy_text)) {
                    dismissAnd { activity.onPreviewLinkCopyText(request.url, request.linkText) }
                }
            }
            ActionSheetDivider()
            ActionSheetRow(SamvexIcons.Share, stringResource(R.string.link_share)) {
                dismissAnd { activity.onPreviewLinkShare(request.url) }
            }
        }
    }
}
