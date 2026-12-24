package com.samvex.browser.settings.downloads

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownTextItem
import com.samvex.browser.ui.SamvexDropdownMenu
import com.samvex.browser.settings.common.SettingsGroup
import com.samvex.browser.settings.common.SettingsGroupSpec
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.settings.common.SettingsSectionLabel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.samvex.browser.ui.SamvexRadioButton
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexSlider
import com.samvex.browser.ui.SamvexSwitch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.downloads.DEFAULT_DOWNLOAD_PATH
import com.samvex.browser.downloads.SPEED_LIMIT_UNIT_MB
import com.samvex.browser.downloads.resolveStorageInfoText
import com.samvex.browser.downloads.uriToDisplayPath
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.settings.common.settingsSearchHighlight
import com.samvex.browser.ui.theme.SamvexColors
import com.samvex.browser.ui.theme.LocalSamvexColors
import android.content.Context
import android.net.Uri
import android.text.format.DateFormat
import androidx.compose.material.icons.Icons
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.downloads.DownloadManagerAppIds
import com.samvex.browser.downloads.autoOrCountLabel
import com.samvex.browser.downloads.autoSliderPosition
import com.samvex.browser.downloads.autoSliderValue
import com.samvex.browser.downloads.customDownloadManagerLabel
import java.util.Calendar

@Composable
fun DownloadSettingsScreen(
    state: DownloadSettingsUiState,
    onPickFolder: () -> Unit,
    onScheduleTimeClick: (isStart: Boolean) -> Unit,
    onIgnoreBatteryOptClick: () -> Unit,
    onGrantAllFilesAccessClick: () -> Unit,
    onCustomizeClick: () -> Unit
) {
    val colors = LocalSamvexColors.current
    val context = LocalContext.current

    val customDownloadManagerName = remember(state.customDownloadManagerPackage) {
        state.customDownloadManagerPackage?.let { customDownloadManagerLabel(context, it) }
    }
    val downloadManagerSummary = if (state.downloadManagerApp == DownloadManagerAppIds.CUSTOM) {
        customDownloadManagerName ?: stringResource(R.string.download_manager_option_custom)
    } else {
        stringResource(downloadManagerOptionLabelRes(state.downloadManagerApp))
    }
    val storageInfoText = remember(state.locationMode, state.customUri, state.measurementSystemDecimal) {
        resolveStorageInfoText(context, state.locationMode, state.customUri)
    }
    val scheduleStartText = remember(state.scheduleStartMinutes) { formatMinutesOfDay(context, state.scheduleStartMinutes) }
    val scheduleEndText = remember(state.scheduleEndMinutes) { formatMinutesOfDay(context, state.scheduleEndMinutes) }

    SettingsScreenScaffold(
        overlay = {
            when (state.openDialog) {
                DownloadSettingsDialog.MEASUREMENT_SYSTEM -> MeasurementSystemDialog(
                    current = state.measurementSystemDecimal, onSelect = { state.measurementSystemDecimal = it; state.openDialog = null }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.RETRY_COUNT -> RetryCountDialog(
                    current = state.retryCount, onConfirm = { state.retryCount = it; state.openDialog = null }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.RETRY_INTERVAL -> RetryIntervalDialog(
                    current = state.retryInterval, onConfirm = { state.retryInterval = it; state.openDialog = null }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.SPEED_LIMIT -> SpeedLimitDialog(
                    currentAmount = state.speedLimitAmount, currentUnit = state.speedLimitUnit,
                    onConfirm = { amount, unit ->
                        state.speedLimitAmount = amount
                        state.speedLimitUnit = unit
                        state.openDialog = null
                    }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.TOTAL_SPEED_LIMIT -> SpeedLimitDialog(
                    currentAmount = state.totalSpeedLimitAmount, currentUnit = state.totalSpeedLimitUnit,
                    onConfirm = { amount, unit ->
                        state.totalSpeedLimitAmount = amount
                        state.totalSpeedLimitUnit = unit
                        state.openDialog = null
                    }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.DOWNLOAD_MANAGER -> DownloadManagerDialog(
                    current = state.downloadManagerApp, customPackage = state.customDownloadManagerPackage,
                    onSelect = { state.downloadManagerApp = it; state.openDialog = null },
                    onSelectCustom = { state.selectCustomDownloadManager(it); state.openDialog = null },
                    onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.DIALOG_UI -> DownloadDialogUiDialog(
                    current = state.dialogUi, onSelect = { state.dialogUi = it; state.openDialog = null }, onDismiss = { state.openDialog = null }
                )
                DownloadSettingsDialog.DUPLICATE_HANDLING -> DuplicateHandlingDialog(
                    current = state.duplicateHandling, onSelect = { state.duplicateHandling = it; state.openDialog = null }, onDismiss = { state.openDialog = null }
                )
                null -> {}
            }
        }
    ) {
        DownloadSettingsHero(
            location = if (state.locationMode == DownloadSettingsKeys.MODE_CUSTOM) stringResource(R.string.download_location_option_custom) else DEFAULT_DOWNLOAD_PATH,
            storage = storageInfoText
        )

        SettingsGroup(DownloadSettings.APPEARANCE_SECTION) {
            SettingsRow(DownloadSettings.APPEARANCE, onClick = onCustomizeClick)
        }

        DownloadGroup(DownloadSettings.LOCATION, defaultOpen = true) {
            val savedLocationsTitle = stringResource(DownloadSettings.SAVED_LOCATIONS.title)
            Column(Modifier.settingsSearchHighlight(savedLocationsTitle, colors.primary).padding(16.dp)) {
                DownloadLocationDropdown(mode = state.locationMode, colors = colors, onModeSelected = { if (state.selectLocationMode(it)) onPickFolder() })
                if (state.locationMode == DownloadSettingsKeys.MODE_CUSTOM) {
                    SavedLocationsList(
                        title = savedLocationsTitle,
                        locations = state.savedLocations,
                        selected = state.customUri,
                        colors = colors,
                        onSelect = { state.selectSavedLocation(it) },
                        onRemove = { state.removeSavedLocation(it) },
                        onAdd = onPickFolder
                    )
                } else {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .alpha(0.4f)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(SamvexIcons.Folder, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
                        Text(
                            DEFAULT_DOWNLOAD_PATH, color = colors.onSurface, fontSize = 14.sp, fontFamily = FontFamily.Monospace,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
                Text(storageInfoText, color = colors.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            }
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.CATEGORIZE,
                onClick = { state.categorizeDownloads = !state.categorizeDownloads },
                trailing = { SamvexSwitch(checked = state.categorizeDownloads) }
            )
        }

        DownloadGroup(DownloadSettings.GENERAL, defaultOpen = true) {
            SettingsRow(
                DownloadSettings.DUPLICATE_HANDLING,
                onClick = { state.openDialog = DownloadSettingsDialog.DUPLICATE_HANDLING },
                summary = stringResource(duplicateHandlingLabelRes(state.duplicateHandling))
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.QUICK_DOWNLOAD,
                onClick = { state.quickDownload = !state.quickDownload },
                trailing = { SamvexSwitch(checked = state.quickDownload) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.QUICK_DOWNLOAD_IMAGES,
                onClick = { if (!state.quickDownload) state.quickDownloadImages = !state.quickDownloadImages },
                enabled = !state.quickDownload,
                trailing = { SamvexSwitch(checked = state.quickDownloadImages && !state.quickDownload) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.DETECT_MEGA,
                onClick = { state.detectMegaLinks = !state.detectMegaLinks },
                trailing = { SamvexSwitch(checked = state.detectMegaLinks) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.KEEP_SCREEN_ON,
                onClick = { state.keepScreenOn = !state.keepScreenOn },
                trailing = { SamvexSwitch(checked = state.keepScreenOn) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.LOG,
                onClick = { state.downloadLog = !state.downloadLog },
                trailing = { SamvexSwitch(checked = state.downloadLog) }
            )
        }

        DownloadGroup(DownloadSettings.DIALOG_UI_SECTION) {
            SettingsRow(
                DownloadSettings.DIALOG_UI,
                onClick = { state.openDialog = DownloadSettingsDialog.DIALOG_UI },
                summary = stringResource(if (state.dialogUi == DownloadSettingsKeys.DIALOG_UI_COMPACT) R.string.download_dialog_ui_compact else R.string.download_dialog_ui_standard)
            )
        }

        DownloadGroup(DownloadSettings.HISTORY) {
            SettingsRow(
                DownloadSettings.HISTORY_NORMAL,
                onClick = { state.historyNormal = !state.historyNormal },
                trailing = { SamvexSwitch(checked = state.historyNormal) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.HISTORY_INCOGNITO,
                onClick = { state.historyIncognito = !state.historyIncognito },
                trailing = { SamvexSwitch(checked = state.historyIncognito) }
            )
        }

        DownloadGroup(DownloadSettings.NETWORK) {
            SettingsRow(
                DownloadSettings.UNMETERED_ONLY,
                onClick = { state.unmeteredOnly = !state.unmeteredOnly },
                trailing = { SamvexSwitch(checked = state.unmeteredOnly) }
            )
        }

        DownloadGroup(DownloadSettings.SCHEDULING) {
            SettingsRow(
                DownloadSettings.SCHEDULE_ENABLED,
                onClick = { state.scheduleEnabled = !state.scheduleEnabled },
                summary = stringResource(R.string.download_schedule_enabled_summary, scheduleStartText, scheduleEndText),
                trailing = { SamvexSwitch(checked = state.scheduleEnabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.SCHEDULE_START,
                onClick = { if (state.scheduleEnabled) onScheduleTimeClick(true) },
                summary = scheduleStartText,
                enabled = state.scheduleEnabled
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.SCHEDULE_END,
                onClick = { if (state.scheduleEnabled) onScheduleTimeClick(false) },
                summary = scheduleEndText,
                enabled = state.scheduleEnabled
            )
        }

        DownloadGroup(DownloadSettings.CONCURRENT_SECTION) {
            SliderSettingsCard(
                DownloadSettings.CONCURRENT,
                value = state.concurrentDownloads,
                valueRange = 1..24,
                summary = if (state.concurrentDownloads == 24) {
                    stringResource(R.string.download_concurrent_value_easter_egg)
                } else {
                    pluralStringResource(R.plurals.download_concurrent_value, state.concurrentDownloads, state.concurrentDownloads)
                },
                colors = colors,
                onValueChange = { state.concurrentDownloads = it }
            )
        }

        DownloadGroup(DownloadSettings.SPLIT_PARTS_SECTION) {
            SliderSettingsCard(
                DownloadSettings.SPLIT_PARTS,
                autoHint = true,
                value = autoSliderPosition(state.splitParts, 32),
                valueRange = 1..33,
                summary = autoOrCountLabel(state.splitParts, R.plurals.download_split_parts_value),
                colors = colors,
                onValueChange = { state.splitParts = autoSliderValue(it, 32) }
            )
        }

        DownloadGroup(DownloadSettings.MULTITHREADING_SECTION) {
            SliderSettingsCard(
                DownloadSettings.MULTITHREADING,
                autoHint = true,
                value = autoSliderPosition(state.multithreadingParts, 8),
                valueRange = 1..9,
                summary = autoOrCountLabel(state.multithreadingParts, R.plurals.download_multithreading_value),
                colors = colors,
                onValueChange = { state.multithreadingParts = autoSliderValue(it, 8) }
            )
        }

        DownloadGroup(DownloadSettings.STREAM_SEGMENTS) {
            SliderSettingsCard(
                DownloadSettings.CONCURRENT_SEGMENTS,
                autoHint = true,
                value = autoSliderPosition(state.concurrentSegments, 24),
                valueRange = 1..25,
                summary = autoOrCountLabel(state.concurrentSegments, R.plurals.download_concurrent_segments_value),
                colors = colors,
                onValueChange = { state.concurrentSegments = autoSliderValue(it, 24) }
            )
        }

        DownloadGroup(DownloadSettings.SPEED_LIMIT_SECTION) {
            val unitLabel = stringResource(if (state.speedLimitUnit == SPEED_LIMIT_UNIT_MB) R.string.speed_limit_unit_mb else R.string.speed_limit_unit_kb)
            SettingsRow(
                DownloadSettings.SPEED_LIMIT,
                onClick = { state.openDialog = DownloadSettingsDialog.SPEED_LIMIT },
                summary = if (state.speedLimitAmount <= 0) {
                    stringResource(R.string.download_speed_limit_unlimited)
                } else {
                    stringResource(R.string.download_speed_limit_value, state.speedLimitAmount, unitLabel)
                }
            )
            RowDivider(colors.divider)
            val totalUnitLabel = stringResource(if (state.totalSpeedLimitUnit == SPEED_LIMIT_UNIT_MB) R.string.speed_limit_unit_mb else R.string.speed_limit_unit_kb)
            SettingsRow(
                DownloadSettings.TOTAL_SPEED_LIMIT,
                onClick = { state.openDialog = DownloadSettingsDialog.TOTAL_SPEED_LIMIT },
                summary = if (state.totalSpeedLimitAmount <= 0) {
                    stringResource(R.string.download_total_speed_limit_unlimited)
                } else {
                    stringResource(R.string.download_speed_limit_value, state.totalSpeedLimitAmount, totalUnitLabel)
                }
            )
        }

        DownloadGroup(DownloadSettings.RETRY) {
            SettingsRow(
                DownloadSettings.RETRY_ENABLED,
                onClick = { state.retryEnabled = !state.retryEnabled },
                trailing = { SamvexSwitch(checked = state.retryEnabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.RETRY_UNRECOVERABLE,
                onClick = { if (state.retryEnabled) state.retryUnrecoverable = !state.retryUnrecoverable },
                enabled = state.retryEnabled,
                trailing = { SamvexSwitch(checked = state.retryUnrecoverable) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.RETRY_COUNT,
                onClick = { if (state.retryEnabled) state.openDialog = DownloadSettingsDialog.RETRY_COUNT },
                summary = if (state.retryCount == 0) {
                    stringResource(R.string.download_retry_count_unlimited)
                } else {
                    stringResource(R.string.download_retry_count_value, state.retryCount)
                },
                enabled = state.retryEnabled
            )
            RowDivider(colors.divider)
            SettingsRow(
                DownloadSettings.RETRY_INTERVAL,
                onClick = { if (state.retryEnabled) state.openDialog = DownloadSettingsDialog.RETRY_INTERVAL },
                summary = stringResource(R.string.download_retry_interval_value, state.retryInterval),
                enabled = state.retryEnabled
            )
        }

        DownloadGroup(DownloadSettings.MEASUREMENT) {
            SettingsRow(
                DownloadSettings.MEASUREMENT_SYSTEM,
                onClick = { state.openDialog = DownloadSettingsDialog.MEASUREMENT_SYSTEM },
                summary = stringResource(if (state.measurementSystemDecimal) R.string.measurement_system_summary_decimal else R.string.measurement_system_summary_binary)
            )
        }

        DownloadGroup(DownloadSettings.PERMISSIONS) {
            SettingsRow(
                DownloadSettings.IGNORE_BATTERY_OPT,
                onClick = { if (!state.ignoringBatteryOptimizations) onIgnoreBatteryOptClick() },
                summary = stringResource(if (state.ignoringBatteryOptimizations) R.string.download_ignore_battery_opt_granted else R.string.download_ignore_battery_opt_summary),
                enabled = !state.ignoringBatteryOptimizations
            )
            if (state.showGrantAllFilesAccessRow) {
                RowDivider(colors.divider)
                SettingsRow(
                    DownloadSettings.GRANT_ALL_FILES_ACCESS,
                    onClick = { if (!state.allFilesAccessGranted) onGrantAllFilesAccessClick() },
                    summary = stringResource(if (state.allFilesAccessGranted) R.string.download_grant_all_files_access_granted else R.string.download_grant_all_files_access_summary),
                    enabled = !state.allFilesAccessGranted
                )
            }
        }

        DownloadGroup(DownloadSettings.MANAGER_SECTION) {
            SettingsRow(
                DownloadSettings.MANAGER,
                onClick = { state.openDialog = DownloadSettingsDialog.DOWNLOAD_MANAGER },
                summary = downloadManagerSummary
            )
        }
    }
}

@Composable
private fun SavedLocationsList(
    title: String,
    locations: List<Uri>,
    selected: Uri?,
    colors: SamvexColors,
    onSelect: (Uri) -> Unit,
    onRemove: (Uri) -> Unit,
    onAdd: () -> Unit
) {
    Text(
        title, color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp, start = 4.dp)
    )
    locations.forEach { uri ->
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelect(uri) }
                .padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SamvexRadioButton(selected = uri == selected)
            Text(
                uriToDisplayPath(uri), color = colors.onSurface, fontSize = 14.sp, fontFamily = FontFamily.Monospace,
                maxLines = 1, overflow = TextOverflow.MiddleEllipsis, modifier = Modifier.weight(1f).padding(start = 8.dp)
            )
            IconButton(onClick = { onRemove(uri) }) {
                Icon(
                    SamvexIcons.Delete,
                    contentDescription = stringResource(R.string.download_location_remove),
                    tint = colors.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onAdd)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(SamvexIcons.CreateNewFolder, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
        Text(
            stringResource(R.string.download_location_add_new), color = colors.primary, fontSize = 14.sp,
            fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
private fun DownloadLocationDropdown(mode: String, colors: SamvexColors, onModeSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var anchorWidthPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    val options = listOf(
        DownloadSettingsKeys.MODE_DEFAULT to stringResource(R.string.download_location_option_default),
        DownloadSettingsKeys.MODE_CUSTOM to stringResource(R.string.download_location_option_custom)
    )
    val selectedLabel = options.firstOrNull { it.first == mode }?.second ?: options[0].second

    Box(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates -> anchorWidthPx = coordinates.size.width }
    ) {
        SamvexOutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text(stringResource(R.string.download_location_label)) },
            trailingIcon = { Icon(SamvexIcons.ArrowDownward, contentDescription = null, tint = colors.iconTint) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(6.dp))
                .clickable { expanded = true }
        )
        SamvexDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(with(density) { anchorWidthPx.toDp() })
        ) {
            options.forEach { (key, label) ->
                SamvexDropdownTextItem(label) { expanded = false; onModeSelected(key) }
            }
        }
    }
}

@Composable
private fun SliderSettingsCard(
    spec: SettingSpec,
    value: Int,
    valueRange: IntRange,
    summary: String,
    colors: SamvexColors,
    onValueChange: (Int) -> Unit,
    autoHint: Boolean = false
) {
    val title = stringResource(spec.title)
    val description = spec.summary?.let { stringResource(it) }.orEmpty() +
        if (autoHint) "\n" + stringResource(R.string.download_setting_auto_hint) else ""
    Column(Modifier.fillMaxWidth().settingsSearchHighlight(title, colors.primary).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(spec.icon, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text(title, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(description, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        SamvexSlider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = (valueRange.last - valueRange.first - 1).coerceAtLeast(0),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
        Text(summary, color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
    }
}

private fun downloadManagerOptionLabelRes(appId: String): Int = when (appId) {
    DownloadManagerAppIds.ONEDM -> R.string.download_manager_option_1dm
    DownloadManagerAppIds.ONEDM_PLUS -> R.string.download_manager_option_1dm_plus
    DownloadManagerAppIds.ONEDM_LITE -> R.string.download_manager_option_1dm_lite
    DownloadManagerAppIds.ADM -> R.string.download_manager_option_adm
    else -> R.string.download_manager_option_samvex
}

private fun formatMinutesOfDay(context: Context, minutes: Int): String {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, minutes / 60)
        set(Calendar.MINUTE, minutes % 60)
    }
    return DateFormat.getTimeFormat(context).format(cal.time)
}


@Composable
private fun DownloadSettingsHero(location: String, storage: String) {
    val white = androidx.compose.ui.graphics.Color.White
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(26.dp))
            .background(com.samvex.browser.downloads.DownloadAccent)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(52.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(white.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(SamvexIcons.Download, contentDescription = null, tint = white, modifier = Modifier.size(28.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(stringResource(R.string.downloads_title), color = white, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(
                location, color = white.copy(alpha = 0.9f), fontSize = 13.sp, fontFamily = FontFamily.Monospace,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp)
            )
            Text(storage, color = white.copy(alpha = 0.75f), fontSize = 12.sp, maxLines = 2, modifier = Modifier.padding(top = 2.dp))
        }
    }
}


/** A settings group that only composes its rows while open, so the long download settings page stays light. */
@Composable
internal fun DownloadGroup(group: SettingsGroupSpec, defaultOpen: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalSamvexColors.current
    var expanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(defaultOpen) }
    val label = group.label
    if (label == null) {
        SettingsSection(colors.cardBackground, bottomSpacing = 12.dp, content = content)
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { SettingsSectionLabel(stringResource(label)) }
        Icon(if (expanded) SamvexIcons.ExpandLess else SamvexIcons.ExpandMore, contentDescription = null, tint = colors.iconTint)
    }
    if (expanded) SettingsSection(colors.cardBackground, bottomSpacing = 12.dp, content = content)
}
