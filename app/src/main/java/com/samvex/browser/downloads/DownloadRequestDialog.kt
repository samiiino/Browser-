package com.samvex.browser.downloads

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownTextItem
import com.samvex.browser.ui.SamvexDropdownMenu

import com.samvex.browser.R

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentManager
import com.samvex.browser.settings.common.dialogSectionBackground
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.settings.downloads.DownloadSettingsKeys
import com.samvex.browser.ui.SamvexDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.samvex.browser.ui.SamvexScheduleDateTimeRows
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexSlider
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig
import com.samvex.browser.ui.listscreen.ConfirmDialogHost
import com.samvex.browser.ui.theme.LocalSamvexColors
import com.samvex.browser.util.formatFileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import androidx.compose.material.icons.Icons
import androidx.compose.ui.unit.TextUnit
import androidx.preference.PreferenceManager
import com.samvex.browser.lucky.luckyIcon
import okhttp3.Request
import com.samvex.browser.util.get

data class DownloadRequestSubmission(
    val filename: String,
    val retryEnabled: Boolean,
    val unmeteredOnly: Boolean,
    val splitParts: Int,
    val multithreadingParts: Int,
    val speedLimitBytesPerSec: Long,
    val locationMode: String,
    val customLocationUri: String?,
    val categorizeEnabled: Boolean,
    val scheduledStartAtMillis: Long,
    val concurrentSegments: Int,
    val startPaused: Boolean = false
)

@Composable
fun DownloadRequestDialog(
    url: String,
    onCopyLink: () -> Unit,
    initialFilename: String,
    contentLengthBytes: Long,
    fileSizeDisplayOverride: String? = null,
    fetchUrl: String? = null,
    fetchUserAgent: String = "",
    checkStorage: Boolean,
    showOptions: Boolean,
    showSchedule: Boolean = showOptions,
    showStorageInfo: Boolean = showOptions,
    showSplitAndMultithreading: Boolean = showOptions,
    showConcurrentSegments: Boolean = false,
    initialConcurrentSegments: Int = 12,
    initialLocationMode: String,
    initialCustomUri: Uri?,
    initialCategorizeEnabled: Boolean? = null,
    initialRetryEnabled: Boolean = false,
    initialUnmeteredOnly: Boolean = false,
    initialSplitParts: Int = 1,
    initialMultithreadingParts: Int = 1,
    initialSpeedLimitAmount: Int = 0,
    initialSpeedLimitUnit: String = DEFAULT_SPEED_LIMIT_UNIT,
    showAddButton: Boolean = true,
    batchCount: Int = 0,
    largestFileBytes: Long = -1L,
    onPlay: ((filename: String) -> Unit)? = null,
    onPlayWithLucky: ((filename: String) -> Unit)? = null,
    fragmentManager: FragmentManager,
    onLaunchFolderPicker: (onPicked: (Uri) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (DownloadRequestSubmission, onDismiss: () -> Unit, onRename: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSamvexColors.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val filenameFocusRequester = remember { FocusRequester() }

    val dot = initialFilename.lastIndexOf('.')
    var filename by remember { mutableStateOf(if (dot > 0) initialFilename.substring(0, dot) else initialFilename) }
    var extension by remember { mutableStateOf(if (dot > 0) initialFilename.substring(dot + 1) else "") }
    var nameEdited by remember { mutableStateOf(false) }

    var effectiveContentLength by remember { mutableStateOf(contentLengthBytes) }
    var fileSizeText by remember {
        mutableStateOf(
            fileSizeDisplayOverride
                ?: if (fetchUrl != null) context.getString(R.string.download_dialog_file_size_fetching)
                else if (contentLengthBytes > 0L) context.getString(R.string.download_dialog_file_size_value, formatFileSize(contentLengthBytes))
                else context.getString(R.string.download_dialog_file_size_unknown)
        )
    }

    LaunchedEffect(fetchUrl) {
        if (fetchUrl == null) return@LaunchedEffect
        val ua = fetchUserAgent.ifEmpty { "Mozilla/5.0" }
        val probe = withContext(Dispatchers.IO) { probeDownload(fetchUrl, ua, initialFilename) }
        val result = probe.size
        if (!nameEdited && probe.filename != initialFilename) {
            val refinedDot = probe.filename.lastIndexOf('.')
            filename = if (refinedDot > 0) probe.filename.substring(0, refinedDot) else probe.filename
            extension = if (refinedDot > 0) probe.filename.substring(refinedDot + 1) else ""
        }
        effectiveContentLength = result
        fileSizeText = if (result > 0L) context.getString(R.string.download_dialog_file_size_value, formatFileSize(result))
            else context.getString(R.string.download_dialog_file_size_unknown)
    }

    var locationMode by remember { mutableStateOf(initialLocationMode) }
    var customUri by remember { mutableStateOf(initialCustomUri) }
    var locationMenuOpen by remember { mutableStateOf(false) }
    val storageInfoText = remember(locationMode, customUri) {
        if (showStorageInfo) resolveStorageInfoText(context, locationMode, customUri) else ""
    }
    var categorizeEnabled by remember { mutableStateOf(initialCategorizeEnabled ?: DownloadCategories.isEnabled(context)) }
    val destinationPreviewText = remember(locationMode, customUri, filename, extension, categorizeEnabled) {
        if (!categorizeEnabled || batchCount > 0) return@remember null
        val resolvedFilename = if (extension.isNotBlank()) "$filename.$extension" else filename
        val basePath = if (locationMode == DownloadSettingsKeys.MODE_CUSTOM) customUri?.let { uriToDisplayPath(it) } else DEFAULT_DOWNLOAD_PATH
        basePath?.let { it.trimEnd('/') + "/" + DownloadCategories.categorySubpathDisplay(categorizeEnabled, resolvedFilename) + resolvedFilename }
    }

    var retryEnabled by remember { mutableStateOf(initialRetryEnabled) }
    var unmeteredOnly by remember { mutableStateOf(initialUnmeteredOnly) }
    var splitParts by remember { mutableStateOf(initialSplitParts.coerceIn(0, 32)) }
    var multithreadingParts by remember { mutableStateOf(initialMultithreadingParts.coerceIn(0, 8)) }
    var concurrentSegments by remember { mutableStateOf(initialConcurrentSegments.coerceIn(0, 24)) }

    var speedLimitText by remember { mutableStateOf(if (initialSpeedLimitAmount > 0) initialSpeedLimitAmount.toString() else "") }
    val kbLabel = stringResource(R.string.speed_limit_unit_kb)
    val mbLabel = stringResource(R.string.speed_limit_unit_mb)
    var speedUnitLabel by remember { mutableStateOf(if (initialSpeedLimitUnit == SPEED_LIMIT_UNIT_MB) mbLabel else kbLabel) }
    var speedUnitMenuOpen by remember { mutableStateOf(false) }

    var scheduleEnabled by remember { mutableStateOf(false) }
    var scheduledMillis by remember { mutableStateOf(0L) }
    var blockingError by remember { mutableStateOf<ConfirmDialogConfig?>(null) }

    val compact = remember {
        prefs[DownloadSettingsKeys.DOWNLOAD_DIALOG_UI] == DownloadSettingsKeys.DIALOG_UI_COMPACT
    }
    val footerButtonModifier = if (compact) Modifier.height(36.dp) else Modifier
    val footerButtonPadding = if (compact) PaddingValues(horizontal = 12.dp, vertical = 0.dp) else ButtonDefaults.TextButtonContentPadding
    val footerTextSize = if (compact) 13.sp else TextUnit.Unspecified

    fun pickCustomFolder() {
        onLaunchFolderPicker { uri ->
            DownloadSavedLocations.add(context, uri)
            customUri = uri
        }
    }

    fun submitRequest(startPaused: Boolean = false) {
        val resolvedFilename = if (extension.isNotBlank()) "$filename.$extension" else filename
        if (checkStorage) {
            val storageError = checkStorageAvailable(context, effectiveContentLength, locationMode, customUri)
            if (storageError != null) {
                blockingError = ConfirmDialogConfig(
                    title = context.getString(R.string.download_error_storage_title),
                    message = storageError,
                    positiveLabel = context.getString(R.string.action_ok)
                )
                return
            }
        }
        val fat32Error = checkFat32FileSizeLimit(context, largestFileBytes.takeIf { it > 0L } ?: effectiveContentLength, locationMode, customUri)
        if (fat32Error != null) {
            blockingError = ConfirmDialogConfig(
                title = context.getString(R.string.download_error_fat32_title),
                message = fat32Error,
                positiveLabel = context.getString(R.string.action_ok)
            )
            return
        }
        val effectiveScheduledMillis = if (showSchedule && scheduleEnabled) scheduledMillis else 0L
        if (!startPaused && effectiveScheduledMillis > 0L && effectiveScheduledMillis <= System.currentTimeMillis()) {
            blockingError = ConfirmDialogConfig(
                title = context.getString(R.string.download_schedule_invalid_title),
                message = context.getString(R.string.download_schedule_past_time_error),
                positiveLabel = context.getString(R.string.action_ok)
            )
            return
        }
        val speedAmount = speedLimitText.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val speedUnit = if (speedUnitLabel == mbLabel) SPEED_LIMIT_UNIT_MB else SPEED_LIMIT_UNIT_KB
        val speedLimitBytesPerSec = resolveSpeedLimitBytesPerSec(context, speedAmount, speedUnit)
        val submission = DownloadRequestSubmission(
            filename = resolvedFilename,
            retryEnabled = retryEnabled,
            unmeteredOnly = unmeteredOnly,
            splitParts = splitParts,
            multithreadingParts = multithreadingParts,
            speedLimitBytesPerSec = speedLimitBytesPerSec,
            locationMode = locationMode,
            customLocationUri = customUri?.toString(),
            categorizeEnabled = categorizeEnabled,
            scheduledStartAtMillis = if (startPaused) 0L else effectiveScheduledMillis,
            concurrentSegments = concurrentSegments,
            startPaused = startPaused
        )
        onSubmit(submission, onDismiss) {
            if (batchCount == 0) {
                filenameFocusRequester.requestFocus()
                keyboardController?.show()
            }
        }
    }

    val canPlay = onPlay != null && batchCount == 0 && isStreamableWebUrl(url) && isPlayableVideoExtension(extension)
    fun playVideo() {
        onPlay?.invoke(if (extension.isNotBlank()) "$filename.$extension" else filename)
    }
    val canPlayWithLucky = canPlay && onPlayWithLucky != null
    fun playWithLucky() {
        onPlayWithLucky?.invoke(filename)
    }

    fun toggleSchedule() {
        scheduleEnabled = !scheduleEnabled
        if (scheduleEnabled) {
            scheduledMillis = Calendar.getInstance().apply { add(Calendar.MINUTE, 1) }.timeInMillis
            if (needsExactAlarmPermissionRationale(context)) blockingError = exactAlarmPermissionDialogConfig(context)
        }
    }

    fun selectLocationMode(mode: String) {
        locationMode = mode
        if (mode == DownloadSettingsKeys.MODE_CUSTOM && customUri == null) pickCustomFolder()
    }

    DownloadSheetShell(
        title = stringResource(R.string.download_dialog_title),
        onDismiss = onDismiss,
        footer = {
            if (showAddButton) {
                val addEnabled = !(showSchedule && scheduleEnabled)
                SheetSecondaryButton(
                    stringResource(R.string.action_add),
                    onClick = { submitRequest(startPaused = true) },
                    enabled = addEnabled,
                    modifier = Modifier.weight(0.8f)
                )
            }
            SheetPrimaryButton(
                stringResource(R.string.action_download),
                onClick = { submitRequest() },
                modifier = Modifier.weight(1.4f)
            )
        }
    ) {
        if (compact) {
            CompactDownloadRequestContent(
                batchCount = batchCount,
                url = url, onCopyLink = onCopyLink,
                filename = filename, onFilenameChange = { filename = it; nameEdited = true },
                extension = extension, onExtensionChange = { extension = it; nameEdited = true },
                filenameFocusRequester = filenameFocusRequester,
                fileSizeText = fileSizeText,
                canPlay = canPlay, onPlay = { playVideo() },
                onPlayWithLucky = if (canPlayWithLucky) ({ playWithLucky() }) else null,
                locationMode = locationMode, onLocationModeSelected = { selectLocationMode(it) },
                customUri = customUri, onPickFolder = { pickCustomFolder() }, onSelectFolder = { customUri = it },
                showStorageInfo = showStorageInfo, storageInfoText = storageInfoText,
                categorizeEnabled = categorizeEnabled, onCategorizeToggle = { categorizeEnabled = !categorizeEnabled },
                destinationPreviewText = destinationPreviewText,
                showOptions = showOptions,
                retryEnabled = retryEnabled, onRetryToggle = { retryEnabled = !retryEnabled },
                unmeteredOnly = unmeteredOnly, onUnmeteredToggle = { unmeteredOnly = !unmeteredOnly },
                showSplitAndMultithreading = showSplitAndMultithreading,
                splitParts = splitParts, onSplitPartsChange = { splitParts = it },
                multithreadingParts = multithreadingParts, onMultithreadingPartsChange = { multithreadingParts = it },
                showConcurrentSegments = showConcurrentSegments,
                concurrentSegments = concurrentSegments, onConcurrentSegmentsChange = { concurrentSegments = it },
                speedLimitText = speedLimitText, onSpeedLimitTextChange = { speedLimitText = it },
                speedUnitLabel = speedUnitLabel, kbLabel = kbLabel, mbLabel = mbLabel, onSpeedUnitChange = { speedUnitLabel = it },
                showSchedule = showSchedule,
                scheduleEnabled = scheduleEnabled, onScheduleToggle = { toggleSchedule() },
                scheduledMillis = scheduledMillis, onScheduledMillisChange = { scheduledMillis = it }
            )
        } else {
            Column(
                Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (batchCount > 0) {
                    SheetCard {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            SheetIconTile(SamvexIcons.FolderZip)
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(
                                    stringResource(R.string.media_capture_selected_count, batchCount),
                                    color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                                )
                                Text(fileSizeText, color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                } else {
                    SheetCard {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SheetIconTile(downloadKindIcon(extension))
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(fileSizeText, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (extension.isNotBlank()) extension.uppercase() else stringResource(R.string.download_dialog_section_file),
                                        color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                if (canPlayWithLucky) DownloadLuckyButton(compact = false, onClick = { playWithLucky() })
                                if (canPlay) DownloadPlayButton(compact = false, onClick = { playVideo() })
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                SamvexOutlinedTextField(
                                    value = filename, onValueChange = { filename = it; nameEdited = true },
                                    modifier = Modifier.weight(1f).focusRequester(filenameFocusRequester),
                                    label = { Text(stringResource(R.string.download_dialog_filename_hint)) }, singleLine = true
                                )
                                SamvexOutlinedTextField(
                                    value = extension, onValueChange = { extension = it; nameEdited = true },
                                    modifier = Modifier.width(92.dp).padding(start = 8.dp),
                                    label = { Text(stringResource(R.string.download_dialog_extension_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) }, singleLine = true
                                )
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.cardBackground)
                            .clickable { onCopyLink() }.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(SamvexIcons.Link, contentDescription = stringResource(R.string.download_dialog_link_clip_label), tint = colors.iconTint, modifier = Modifier.size(18.dp))
                        Text(
                            url, color = colors.secondaryText, fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                        )
                        Icon(SamvexIcons.ContentCopy, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(16.dp))
                    }
                }

                SheetCard {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        var locationAnchorWidthPx by remember { mutableStateOf(0) }
                        val density = LocalDensity.current
                        Box(Modifier.onGloballyPositioned { coordinates -> locationAnchorWidthPx = coordinates.size.width }) {
                            Row(
                                Modifier.fillMaxWidth().clickable { locationMenuOpen = true }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SheetIconTile(
                                    SamvexIcons.Folder, size = 40.dp,
                                    tint = colors.onSurface, background = colors.onSurface.copy(alpha = 0.10f)
                                )
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(stringResource(R.string.download_location_label), color = colors.secondaryText, fontSize = 11.sp)
                                    Text(
                                        if (locationMode == DownloadSettingsKeys.MODE_CUSTOM) stringResource(R.string.download_location_option_custom) else stringResource(R.string.download_location_option_default),
                                        color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 1.dp)
                                    )
                                }
                                Icon(SamvexIcons.ExpandMore, contentDescription = null, tint = colors.iconTint)
                            }
                            SamvexDropdownMenu(
                                expanded = locationMenuOpen,
                                onDismissRequest = { locationMenuOpen = false },
                                modifier = Modifier.width(with(density) { locationAnchorWidthPx.toDp() })
                            ) {
                                SamvexDropdownTextItem(stringResource(R.string.download_location_option_default)) { locationMode = DownloadSettingsKeys.MODE_DEFAULT; locationMenuOpen = false }
                                SamvexDropdownTextItem(stringResource(R.string.download_location_option_custom)) {
                                    locationMenuOpen = false
                                    selectLocationMode(DownloadSettingsKeys.MODE_CUSTOM)
                                }
                            }
                        }
                        if (locationMode == DownloadSettingsKeys.MODE_CUSTOM) {
                            SavedLocationFolderRow(
                                customUri = customUri, compact = false,
                                onSelect = { customUri = it }, onAddNew = { pickCustomFolder() }
                            )
                        }
                        if (showStorageInfo && storageInfoText.isNotEmpty()) {
                            Text(storageInfoText, color = colors.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                        Row(
                            Modifier.fillMaxWidth().clickable { categorizeEnabled = !categorizeEnabled }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(stringResource(R.string.download_categorize_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.download_categorize_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                            SamvexSwitch(checked = categorizeEnabled)
                        }
                        destinationPreviewText?.let {
                            Text(
                                it, color = colors.secondaryText, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                }

                if (showOptions) {
                    var advancedOpen by remember { mutableStateOf(false) }
                    SheetCard {
                        Row(
                            Modifier.fillMaxWidth().clickable { advancedOpen = !advancedOpen }.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SheetIconTile(
                                SamvexIcons.Tune, size = 40.dp,
                                tint = colors.onSurface, background = colors.onSurface.copy(alpha = 0.10f)
                            )
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(stringResource(R.string.download_sheet_more_options), color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.download_sheet_more_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp))
                            }
                            Icon(if (advancedOpen) SamvexIcons.ExpandLess else SamvexIcons.ExpandMore, contentDescription = null, tint = colors.iconTint)
                        }
                        androidx.compose.animation.AnimatedVisibility(visible = advancedOpen) {
                            Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
                            Row(
                                Modifier.fillMaxWidth().clickable { retryEnabled = !retryEnabled }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.download_retry_enabled_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(stringResource(R.string.download_retry_enabled_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                                SamvexSwitch(checked = retryEnabled)
                            }
                            Row(
                                Modifier.fillMaxWidth().clickable { unmeteredOnly = !unmeteredOnly }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.download_unmetered_only_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(stringResource(R.string.download_dialog_unmetered_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                                SamvexSwitch(checked = unmeteredOnly)
                            }

                            if (showSplitAndMultithreading) {
                                Text(
                                    stringResource(R.string.download_split_parts_title), color = colors.onSurface,
                                    fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp)
                                )
                                Text(
                                    autoOrCountLabel(splitParts, R.plurals.download_split_parts_value),
                                    color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                                )
                                SamvexSlider(
                                    value = autoSliderPosition(splitParts, 32).toFloat(),
                                    onValueChange = { splitParts = autoSliderValue(it.toInt(), 32) },
                                    valueRange = 1f..33f, steps = 31
                                )

                                Text(
                                    stringResource(R.string.download_multithreading_title), color = colors.onSurface,
                                    fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp)
                                )
                                Text(
                                    autoOrCountLabel(multithreadingParts, R.plurals.download_multithreading_value),
                                    color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                                )
                                SamvexSlider(
                                    value = autoSliderPosition(multithreadingParts, 8).toFloat(),
                                    onValueChange = { multithreadingParts = autoSliderValue(it.toInt(), 8) },
                                    valueRange = 1f..9f, steps = 7
                                )
                            }

                            if (showConcurrentSegments) {
                                Text(
                                    stringResource(R.string.download_concurrent_segments_title), color = colors.onSurface,
                                    fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp)
                                )
                                Text(
                                    autoOrCountLabel(concurrentSegments, R.plurals.download_concurrent_segments_value),
                                    color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                                )
                                SamvexSlider(
                                    value = autoSliderPosition(concurrentSegments, 24).toFloat(),
                                    onValueChange = { concurrentSegments = autoSliderValue(it.toInt(), 24) },
                                    valueRange = 1f..25f, steps = 23
                                )
                            }

                            Text(
                                stringResource(R.string.download_dialog_speed_limit_title), color = colors.onSurface,
                                fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                stringResource(R.string.download_dialog_speed_limit_desc), color = colors.secondaryText,
                                fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SamvexOutlinedTextField(
                                    value = speedLimitText,
                                    onValueChange = { speedLimitText = it.filter { c -> c.isDigit() } },
                                    modifier = Modifier.weight(1f),
                                    label = { Text(stringResource(R.string.download_dialog_speed_limit_hint)) },
                                    singleLine = true
                                )
                                Box(Modifier.padding(start = 8.dp)) {
                                    Row(
                                        Modifier.clickable { speedUnitMenuOpen = true }.padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(speedUnitLabel, color = colors.onSurface, fontSize = 14.sp)
                                        Icon(SamvexIcons.ArrowDownward, contentDescription = null, tint = colors.iconTint, modifier = Modifier.padding(start = 2.dp))
                                    }
                                    SamvexDropdownMenu(
                                        expanded = speedUnitMenuOpen,
                                        onDismissRequest = { speedUnitMenuOpen = false },
                                        modifier = Modifier.width(120.dp)
                                    ) {
                                        SamvexDropdownTextItem(kbLabel) { speedUnitLabel = kbLabel; speedUnitMenuOpen = false }
                                        SamvexDropdownTextItem(mbLabel) { speedUnitLabel = mbLabel; speedUnitMenuOpen = false }
                                    }
                                }
                            }

                            if (showSchedule) {
                                Row(
                                    Modifier.fillMaxWidth().clickable { toggleSchedule() }.padding(vertical = 6.dp).padding(top = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(R.string.download_schedule_this_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text(stringResource(R.string.download_schedule_this_summary), color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                    }
                                    SamvexSwitch(checked = scheduleEnabled)
                                }
                                if (scheduleEnabled) {
                                    SamvexScheduleDateTimeRows(
                                        scheduledMillis = scheduledMillis,
                                        onScheduledMillisChange = { scheduledMillis = it }
                                    )
                                }
                            }
                            }
                        }
                    }
                }
            }
        }
    }

    ConfirmDialogHost(blockingError) { blockingError = null }
}

@Composable
internal fun DownloadPlayButton(compact: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    TextButton(
        onClick = onClick,
        modifier = if (compact) Modifier.height(32.dp) else Modifier,
        contentPadding = PaddingValues(horizontal = if (compact) 8.dp else 12.dp, vertical = 0.dp)
    ) {
        Icon(
            SamvexIcons.PlayArrow,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(if (compact) 16.dp else 20.dp)
        )
        Text(
            stringResource(R.string.action_play),
            color = colors.primary,
            fontWeight = FontWeight.Medium,
            fontSize = if (compact) 13.sp else TextUnit.Unspecified,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
internal fun DownloadLuckyButton(compact: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    IconButton(onClick = onClick, modifier = Modifier.size(if (compact) 32.dp else 40.dp)) {
        Icon(
            luckyIcon(),
            contentDescription = stringResource(R.string.lucky_play_with),
            tint = colors.primary,
            modifier = Modifier.size(if (compact) 18.dp else 22.dp)
        )
    }
}

@Composable
private fun DialogSectionLabel(text: String) {
    val colors = LocalSamvexColors.current
    Text(text, color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
}

private class DownloadProbeResult(val size: Long, val filename: String)

private fun probeDownload(url: String, userAgent: String, initialFilename: String): DownloadProbeResult {
    var size = -1L
    var contentType: String? = null
    var contentDisposition: String? = null
    try {
        val request = Request.Builder().url(url).head().header("User-Agent", userAgent).build()
        SamvexDownloadManager.httpClient.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                size = response.header("Content-Length")?.toLongOrNull() ?: -1L
                contentType = response.header("Content-Type")
                contentDisposition = response.header("Content-Disposition")
            }
        }
    } catch (_: Throwable) {
    }
    var filename = DownloadFilenameResolver.refine(
        DownloadFilenameResolver.applyContentDisposition(initialFilename, contentDisposition),
        contentType,
        null
    )
    if (size > 0L && !DownloadFilenameResolver.needsSniffing(filename)) return DownloadProbeResult(size, filename)
    try {
        val request = Request.Builder().url(url).get()
            .header("User-Agent", userAgent)
            .header("Range", "bytes=0-${DownloadFilenameResolver.SNIFF_BYTES - 1}")
            .build()
        SamvexDownloadManager.httpClient.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                if (size <= 0L) {
                    size = response.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
                        ?: response.header("Content-Length")?.toLongOrNull()?.takeIf { response.code == 200 } ?: -1L
                }
                val head = runCatching { DownloadFilenameResolver.readHead(response.body.byteStream()) }.getOrNull()
                filename = DownloadFilenameResolver.refine(
                    DownloadFilenameResolver.applyContentDisposition(filename, contentDisposition ?: response.header("Content-Disposition")),
                    contentType ?: response.header("Content-Type"),
                    head
                )
            }
        }
    } catch (_: Throwable) {
    }
    return DownloadProbeResult(size, filename)
}
