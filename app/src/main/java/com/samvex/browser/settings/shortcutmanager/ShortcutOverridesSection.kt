package com.samvex.browser.settings.shortcutmanager

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingsPickerOptionBottomSpacing
import com.samvex.browser.settings.common.SettingsPickerOptionContentPadding
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.settings.common.SettingsSectionLabel
import com.samvex.browser.shortcuts.ShortcutOrientation
import com.samvex.browser.shortcuts.ShortcutOverrides
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexRadioButton
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.SelectableCard
import com.samvex.browser.ui.theme.LocalSamvexColors

private val TEXT_ZOOM_OPTIONS = listOf(75, 90, 110, 125, 150, 175, 200)

private enum class OverrideDialog { DESKTOP, USER_AGENT, ORIENTATION, TEXT_SIZE, THEME, BACKGROUND_PLAYBACK }

@Composable
internal fun ShortcutOverridesSection(state: ShortcutSettingsUiState) {
    val colors = LocalSamvexColors.current
    val overrides = state.overrides
    var dialog by rememberSaveable { mutableStateOf<OverrideDialog?>(null) }
    fun update(transform: ShortcutOverrides.() -> ShortcutOverrides) {
        state.overrides = state.overrides.transform()
    }

    SettingsSectionLabel(stringResource(R.string.shortcut_overrides_title), Modifier.padding(top = 8.dp))
    Text(
        stringResource(R.string.shortcut_overrides_summary),
        color = colors.secondaryText,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
    )

    OverrideGroup(stringResource(R.string.shortcut_overrides_group_display)) {
        ChoiceRow(SamvexIcons.DesktopWindows, R.string.shortcut_override_desktop_title, desktopLabel(overrides.desktopMode)) { dialog = OverrideDialog.DESKTOP }
        ChoiceRow(
            SamvexIcons.Badge,
            R.string.shortcut_override_user_agent_title,
            overrides.userAgent ?: stringResource(R.string.shortcut_override_default)
        ) { dialog = OverrideDialog.USER_AGENT }
        ChoiceRow(SamvexIcons.ScreenRotation, R.string.shortcut_override_orientation_title, orientationLabel(overrides.orientation)) { dialog = OverrideDialog.ORIENTATION }
        ChoiceRow(SamvexIcons.FormatSize, R.string.shortcut_override_text_size_title, textSizeLabel(overrides.textZoom)) { dialog = OverrideDialog.TEXT_SIZE }
        ChoiceRow(SamvexIcons.DarkMode, R.string.shortcut_override_theme_title, themeLabel(overrides.darkMode)) { dialog = OverrideDialog.THEME }
        SwitchRow(SamvexIcons.Fullscreen, R.string.shortcut_override_fullscreen_title, R.string.shortcut_override_fullscreen_summary, overrides.fullscreen) {
            update { copy(fullscreen = !fullscreen) }
        }
        SwitchRow(SamvexIcons.BrightnessHigh, R.string.shortcut_override_screen_on_title, R.string.shortcut_override_screen_on_summary, overrides.keepScreenOn) {
            update { copy(keepScreenOn = !keepScreenOn) }
        }
        SwitchRow(SamvexIcons.Image, R.string.shortcut_override_splash_title, R.string.shortcut_override_splash_summary, overrides.splash) {
            update { copy(splash = !splash) }
        }
    }

    OverrideGroup(stringResource(R.string.shortcut_overrides_group_behavior)) {
        SwitchRow(SamvexIcons.Home, R.string.shortcut_override_open_at_start_title, R.string.shortcut_override_open_at_start_summary, overrides.openAtStart) {
            update { copy(openAtStart = !openAtStart) }
        }
        SwitchRow(SamvexIcons.AddLink, R.string.shortcut_override_capture_links_title, R.string.shortcut_override_capture_links_summary, overrides.captureLinks) {
            update { copy(captureLinks = !captureLinks) }
        }
        SwitchRow(SamvexIcons.Refresh, R.string.shortcut_override_pull_refresh_title, R.string.shortcut_override_pull_refresh_summary, overrides.pullToRefreshOff) {
            update { copy(pullToRefreshOff = !pullToRefreshOff) }
        }
        ChoiceRow(SamvexIcons.Headphones, R.string.shortcut_override_background_playback_title, onOffLabel(overrides.backgroundPlayback)) {
            dialog = OverrideDialog.BACKGROUND_PLAYBACK
        }
        SwitchRow(SamvexIcons.Notifications, R.string.shortcut_override_notifications_title, R.string.shortcut_override_notifications_summary, overrides.notificationChannel) {
            update { copy(notificationChannel = !notificationChannel) }
        }
    }

    OverrideGroup(stringResource(R.string.shortcut_overrides_group_privacy)) {
        SwitchRow(SamvexIcons.Lock, R.string.shortcut_override_app_lock_title, R.string.shortcut_override_app_lock_summary, overrides.appLock) {
            update { copy(appLock = !appLock) }
        }
        SwitchRow(SamvexIcons.Screenshot, R.string.shortcut_override_block_screenshots_title, R.string.shortcut_override_block_screenshots_summary, overrides.blockScreenshots) {
            update { copy(blockScreenshots = !blockScreenshots) }
        }
        SwitchRow(SamvexIcons.Block, R.string.shortcut_override_blocker_off_title, R.string.shortcut_override_blocker_off_summary, overrides.websiteBlockerOff) {
            update { copy(websiteBlockerOff = !websiteBlockerOff) }
        }
        SwitchRow(SamvexIcons.DataSaverOff, R.string.shortcut_override_data_saver_off_title, R.string.shortcut_override_data_saver_off_summary, overrides.dataSaverOff) {
            update { copy(dataSaverOff = !dataSaverOff) }
        }
        SwitchRow(SamvexIcons.Security, R.string.shortcut_override_quiver_guard_off_title, R.string.shortcut_override_quiver_guard_off_summary, overrides.quiverGuardOff) {
            update { copy(quiverGuardOff = !quiverGuardOff) }
        }
    }

    val onDismiss = { dialog = null }
    when (dialog) {
        OverrideDialog.DESKTOP -> ChoiceDialog(
            title = stringResource(R.string.shortcut_override_desktop_title),
            options = listOf(null, false, true),
            selected = overrides.desktopMode,
            label = { desktopLabel(it) },
            onSelect = { value -> update { copy(desktopMode = value) }; onDismiss() },
            onDismiss = onDismiss
        )
        OverrideDialog.USER_AGENT -> UserAgentDialog(
            current = overrides.userAgent.orEmpty(),
            onSave = { value -> update { copy(userAgent = value.trim().takeIf { it.isNotEmpty() }) }; onDismiss() },
            onDismiss = onDismiss
        )
        OverrideDialog.ORIENTATION -> ChoiceDialog(
            title = stringResource(R.string.shortcut_override_orientation_title),
            options = ShortcutOrientation.entries,
            selected = overrides.orientation,
            label = { orientationLabel(it) },
            onSelect = { value -> update { copy(orientation = value) }; onDismiss() },
            onDismiss = onDismiss
        )
        OverrideDialog.TEXT_SIZE -> ChoiceDialog(
            title = stringResource(R.string.shortcut_override_text_size_title),
            options = listOf<Int?>(null) + TEXT_ZOOM_OPTIONS,
            selected = overrides.textZoom,
            label = { textSizeLabel(it) },
            onSelect = { value -> update { copy(textZoom = value) }; onDismiss() },
            onDismiss = onDismiss
        )
        OverrideDialog.THEME -> ChoiceDialog(
            title = stringResource(R.string.shortcut_override_theme_title),
            options = listOf(null, true, false),
            selected = overrides.darkMode,
            label = { themeLabel(it) },
            onSelect = { value -> update { copy(darkMode = value) }; onDismiss() },
            onDismiss = onDismiss
        )
        OverrideDialog.BACKGROUND_PLAYBACK -> ChoiceDialog(
            title = stringResource(R.string.shortcut_override_background_playback_title),
            options = listOf(null, true, false),
            selected = overrides.backgroundPlayback,
            label = { onOffLabel(it) },
            onSelect = { value -> update { copy(backgroundPlayback = value) }; onDismiss() },
            onDismiss = onDismiss
        )
        null -> Unit
    }
}

@Composable
private fun OverrideGroup(label: String, content: @Composable () -> Unit) {
    val colors = LocalSamvexColors.current
    Text(
        label,
        color = colors.secondaryText,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
    )
    SettingsSection(colors.cardBackground, bottomSpacing = 16.dp) { content() }
}

@Composable
private fun ChoiceRow(icon: ImageVector, titleRes: Int, value: String, onClick: () -> Unit) {
    SettingsRow(
        icon = icon,
        title = stringResource(titleRes),
        summary = value,
        colors = LocalSamvexColors.current,
        onClick = onClick
    )
}

@Composable
private fun SwitchRow(icon: ImageVector, titleRes: Int, summaryRes: Int, checked: Boolean, onToggle: () -> Unit) {
    SettingsRow(
        icon = icon,
        title = stringResource(titleRes),
        summary = stringResource(summaryRes),
        colors = LocalSamvexColors.current,
        onClick = onToggle,
        trailing = { SamvexSwitch(checked = checked) }
    )
}

@Composable
private fun desktopLabel(value: Boolean?): String = when (value) {
    true -> stringResource(R.string.shortcut_override_desktop_desktop)
    false -> stringResource(R.string.shortcut_override_desktop_mobile)
    null -> stringResource(R.string.shortcut_override_default)
}

@Composable
private fun orientationLabel(value: ShortcutOrientation): String = when (value) {
    ShortcutOrientation.AUTO -> stringResource(R.string.shortcut_override_orientation_auto)
    ShortcutOrientation.PORTRAIT -> stringResource(R.string.shortcut_override_orientation_portrait)
    ShortcutOrientation.LANDSCAPE -> stringResource(R.string.shortcut_override_orientation_landscape)
    ShortcutOrientation.DEFAULT -> stringResource(R.string.shortcut_override_default)
}

@Composable
private fun textSizeLabel(value: Int?): String =
    if (value == null) stringResource(R.string.shortcut_override_default) else stringResource(R.string.shortcut_override_text_size_value, value)

@Composable
private fun themeLabel(value: Boolean?): String = when (value) {
    true -> stringResource(R.string.shortcut_override_theme_dark)
    false -> stringResource(R.string.shortcut_override_theme_light)
    null -> stringResource(R.string.shortcut_override_default)
}

@Composable
private fun onOffLabel(value: Boolean?): String = when (value) {
    true -> stringResource(R.string.shortcut_override_on)
    false -> stringResource(R.string.shortcut_override_off)
    null -> stringResource(R.string.shortcut_override_default)
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDialog(title = title, onDismiss = onDismiss) {
        options.forEach { option ->
            val isSelected = option == selected
            SelectableCard(
                selected = isSelected,
                onClick = { onSelect(option) },
                cardBackground = colors.surfaceVariant,
                primary = colors.primary,
                contentPadding = SettingsPickerOptionContentPadding,
                bottomSpacing = SettingsPickerOptionBottomSpacing
            ) {
                SamvexRadioButton(selected = isSelected)
                Text(
                    label(option),
                    color = colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun UserAgentDialog(current: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    var value by rememberSaveable { mutableStateOf(current) }
    SamvexDialog(
        title = stringResource(R.string.shortcut_override_user_agent_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.action_save),
                onPositive = { onSave(value) }
            )
        }
    ) {
        Text(
            stringResource(R.string.shortcut_override_user_agent_message),
            color = colors.secondaryText,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        SamvexOutlinedTextField(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            label = { Text(stringResource(R.string.shortcut_override_user_agent_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
        )
    }
}
