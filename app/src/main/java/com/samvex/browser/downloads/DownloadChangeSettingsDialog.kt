package com.samvex.browser.downloads

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownTextItem
import com.samvex.browser.ui.SamvexDropdownMenu

import android.widget.Toast

import com.samvex.browser.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.settings.common.dialogSectionBackground
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons

@Composable
fun DownloadChangeSettingsDialog(item: DownloadItem, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalSamvexColors.current

    var retryEnabled by remember(item.id) { mutableStateOf(item.retryEnabled) }
    var unmeteredOnly by remember(item.id) { mutableStateOf(item.unmeteredOnly) }
    val (initAmount, initUnit) = remember(item.id) { speedLimitBytesToAmountAndUnit(context, item.speedLimitBytesPerSec) }
    var speedLimitText by remember(item.id) { mutableStateOf(if (initAmount > 0) initAmount.toString() else "") }
    val kbLabel = stringResource(R.string.speed_limit_unit_kb)
    val mbLabel = stringResource(R.string.speed_limit_unit_mb)
    var unitLabel by remember(item.id) { mutableStateOf(if (initUnit == SPEED_LIMIT_UNIT_MB) mbLabel else kbLabel) }
    var unitMenuOpen by remember { mutableStateOf(false) }

    SamvexDialog(
        title = stringResource(R.string.download_change_settings_dialog_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.action_save),
                onPositive = {
                    val amount = speedLimitText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val unit = if (unitLabel == mbLabel) SPEED_LIMIT_UNIT_MB else SPEED_LIMIT_UNIT_KB
                    val bytesPerSec = resolveSpeedLimitBytesPerSec(context, amount, unit)
                    SamvexDownloadManager.updateDownloadSettings(
                        context, item.id,
                        retryEnabled = retryEnabled,
                        unmeteredOnly = unmeteredOnly,
                        speedLimitBytesPerSec = bytesPerSec
                    )
                    Toast.makeText(context, context.getString(R.string.download_change_settings_saved), Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            )
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(
                stringResource(R.string.download_change_settings_dialog_info),
                color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)
            )

            SettingsSection(colors.dialogSectionBackground) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { retryEnabled = !retryEnabled }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.download_retry_enabled_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.download_retry_enabled_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        SamvexSwitch(checked = retryEnabled)
                    }

                    Row(
                        Modifier.fillMaxWidth().clickable { unmeteredOnly = !unmeteredOnly }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.download_unmetered_only_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.download_dialog_unmetered_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        SamvexSwitch(checked = unmeteredOnly)
                    }

                    Text(
                        stringResource(R.string.download_dialog_speed_limit_title), color = colors.onSurface,
                        fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        stringResource(R.string.download_dialog_speed_limit_desc), color = colors.secondaryText,
                        fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SamvexOutlinedTextField(
                            value = speedLimitText,
                            onValueChange = { speedLimitText = it.filter { c -> c.isDigit() } },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Box(Modifier.padding(start = 8.dp)) {
                            Row(
                                Modifier
                                    .clickable { unitMenuOpen = true }
                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(unitLabel, color = colors.onSurface, fontSize = 14.sp)
                                Icon(SamvexIcons.ArrowDownward, contentDescription = null, tint = colors.iconTint, modifier = Modifier.padding(start = 2.dp))
                            }
                            SamvexDropdownMenu(
                                expanded = unitMenuOpen,
                                onDismissRequest = { unitMenuOpen = false },
                                modifier = Modifier.width(120.dp)
                            ) {
                                SamvexDropdownTextItem(kbLabel) { unitLabel = kbLabel; unitMenuOpen = false }
                                SamvexDropdownTextItem(mbLabel) { unitLabel = mbLabel; unitMenuOpen = false }
                            }
                        }
                    }
                }
            }
        }
    }
}
