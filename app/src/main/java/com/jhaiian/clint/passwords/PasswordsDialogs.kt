package com.jhaiian.clint.passwords

import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.ClintDialog
import com.jhaiian.clint.ui.ClintDialogActionFooter
import com.jhaiian.clint.ui.ClintDialogButton
import com.jhaiian.clint.ui.ClintDialogFooter
import com.jhaiian.clint.ui.ClintOutlinedPasswordField
import com.jhaiian.clint.ui.ClintOutlinedTextField
import com.jhaiian.clint.ui.ClintSlider
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ConfirmDialogHost
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
internal fun PasswordsDialogs(state: PasswordsUiState, actions: PasswordsActions) {
    state.detail?.let { entry ->
        val latest = state.entries.firstOrNull { it.id == entry.id }
        if (latest == null) state.detail = null else DetailDialog(latest, state, actions)
    }

    state.editor?.let { entry ->
        EditorDialog(
            initial = entry,
            onDismiss = { state.editor = null },
            onSave = { saved ->
                state.editor = null
                actions.onSave(saved)
            }
        )
    }

    state.importProgress?.let { ImportProgressDialog(it) }

    state.deleteTarget?.let { entry ->
        ConfirmDialogHost(
            ConfirmDialogConfig(
                title = stringResource(R.string.passwords_delete_title),
                message = stringResource(R.string.passwords_delete_message, entry.displayTitle),
                positiveLabel = stringResource(R.string.action_delete),
                negativeLabel = stringResource(R.string.action_cancel),
                onPositive = { actions.onDelete(entry) }
            )
        ) { state.deleteTarget = null }
    }

    if (state.confirmDeleteAll) {
        ConfirmDialogHost(
            ConfirmDialogConfig(
                title = stringResource(R.string.passwords_delete_all_title),
                message = stringResource(R.string.passwords_delete_all_message, state.entries.size),
                positiveLabel = stringResource(R.string.action_delete),
                negativeLabel = stringResource(R.string.action_cancel),
                onPositive = actions.onDeleteAll
            )
        ) { state.confirmDeleteAll = false }
    }

    if (state.confirmDisableAuth) {
        ConfirmDialogHost(
            ConfirmDialogConfig(
                title = stringResource(R.string.passwords_lock_off_title),
                message = stringResource(R.string.passwords_lock_off_message),
                positiveLabel = stringResource(R.string.passwords_lock_off_confirm),
                negativeLabel = stringResource(R.string.action_cancel),
                onPositive = { actions.onSetRequireAuth(false) }
            )
        ) { state.confirmDisableAuth = false }
    }

    if (state.exportChooser) ExportChooserDialog(state)

    if (state.exportPasswordPrompt) {
        PasswordPromptDialog(
            title = stringResource(R.string.passwords_export_encrypted_title),
            message = stringResource(R.string.passwords_export_encrypted_message),
            confirmWithRepeat = true,
            confirmLabel = stringResource(R.string.passwords_export),
            wrong = false,
            onDismiss = { state.exportPasswordPrompt = false },
            onConfirm = { password ->
                state.exportPasswordPrompt = false
                actions.onExportEncrypted(password)
            }
        )
    }

    if (state.csvWarning) {
        ConfirmDialogHost(
            ConfirmDialogConfig(
                title = stringResource(R.string.passwords_export_csv_warning_title),
                message = stringResource(R.string.passwords_export_csv_warning_message),
                positiveLabel = stringResource(R.string.passwords_export_anyway),
                negativeLabel = stringResource(R.string.action_cancel),
                onPositive = actions.onExportCsv
            )
        ) { state.csvWarning = false }
    }

    state.importBytes?.let { bytes ->
        PasswordPromptDialog(
            title = stringResource(R.string.passwords_import_encrypted_title),
            message = stringResource(R.string.passwords_import_encrypted_message),
            confirmWithRepeat = false,
            confirmLabel = stringResource(R.string.passwords_import),
            wrong = state.importPasswordWrong,
            onDismiss = {
                state.importBytes = null
                state.importPasswordWrong = false
            },
            onConfirm = { password ->
                state.importPasswordWrong = false
                actions.onImportEncrypted(bytes, password)
            }
        )
    }
}

@Composable
private fun ExportChooserDialog(state: PasswordsUiState) {
    val colors = LocalClintColors.current
    ClintDialog(
        title = stringResource(R.string.passwords_export),
        onDismiss = { state.exportChooser = false }
    ) {
        ChooserCard(
            title = stringResource(R.string.passwords_export_encrypted_option),
            summary = stringResource(R.string.passwords_export_encrypted_option_desc),
            onClick = {
                state.exportChooser = false
                state.exportPasswordPrompt = true
            }
        )
        ChooserCard(
            title = stringResource(R.string.passwords_export_csv_option),
            summary = stringResource(R.string.passwords_export_csv_option_desc),
            onClick = {
                state.exportChooser = false
                state.csvWarning = true
            }
        )
        Box(Modifier.height(8.dp).background(Color.Transparent))
        Text(
            stringResource(R.string.passwords_export_hint),
            color = colors.secondaryText,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ChooserCard(title: String, summary: String, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(title, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(summary, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun PasswordPromptDialog(
    title: String,
    message: String,
    confirmWithRepeat: Boolean,
    confirmLabel: String,
    wrong: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (CharArray) -> Unit
) {
    val colors = LocalClintColors.current
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val mismatch = confirmWithRepeat && repeat.isNotEmpty() && repeat != password
    val tooShort = confirmWithRepeat && password.isNotEmpty() && password.length < 8
    val canConfirm = password.isNotEmpty() && (!confirmWithRepeat || (password.length >= 8 && password == repeat))

    ClintDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            ClintDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = confirmLabel,
                positiveEnabled = canConfirm,
                onPositive = { onConfirm(password.toCharArray()) }
            )
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message, color = colors.onSurface, fontSize = 14.sp, lineHeight = 20.sp)
            ClintOutlinedPasswordField(
                value = password,
                onValueChange = { password = it },
                passwordVisible = visible,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.passwords_field_password)) },
                isError = wrong || tooShort,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = { VisibilityToggle(visible) { visible = !visible } }
            )
            if (confirmWithRepeat) {
                ClintOutlinedPasswordField(
                    value = repeat,
                    onValueChange = { repeat = it },
                    passwordVisible = visible,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.passwords_field_repeat)) },
                    isError = mismatch,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            }
            val error = when {
                wrong -> stringResource(R.string.passwords_import_wrong_password)
                tooShort -> stringResource(R.string.passwords_export_password_short)
                mismatch -> stringResource(R.string.passwords_export_password_mismatch)
                else -> null
            }
            if (error != null) Text(error, color = colors.colorError, fontSize = 12.sp)
        }
    }
}

@Composable
private fun VisibilityToggle(visible: Boolean, onToggle: () -> Unit) {
    val colors = LocalClintColors.current
    IconButton(onClick = onToggle) {
        Icon(
            if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = stringResource(if (visible) R.string.passwords_hide else R.string.passwords_show),
            tint = colors.iconTint
        )
    }
}

@Composable
private fun DetailDialog(entry: PasswordEntry, state: PasswordsUiState, actions: PasswordsActions) {
    val colors = LocalClintColors.current
    var revealed by remember(entry.id) { mutableStateOf(false) }
    ClintDialog(
        title = entry.displayTitle,
        onDismiss = { state.detail = null },
        footer = {
            ClintDialogFooter {
                ClintDialogButton(stringResource(R.string.action_delete), color = colors.colorError) {
                    state.detail = null
                    state.deleteTarget = entry
                }
                ClintDialogButton(stringResource(R.string.passwords_edit)) {
                    state.detail = null
                    state.openEditor(entry)
                }
                ClintDialogButton(stringResource(R.string.action_close)) { state.detail = null }
            }
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entry.url.isNotBlank()) {
                DetailField(
                    label = stringResource(R.string.passwords_field_website),
                    value = entry.url,
                    actionIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    actionDescription = stringResource(R.string.passwords_open_site),
                    onAction = { actions.onOpenSite(entry) }
                )
            }
            if (entry.username.isNotBlank()) {
                DetailField(
                    label = stringResource(R.string.passwords_field_username),
                    value = entry.username,
                    actionIcon = Icons.Outlined.ContentCopy,
                    actionDescription = stringResource(R.string.passwords_copy_username),
                    onAction = { actions.onCopyUsername(entry) }
                )
            }
            DetailField(
                label = stringResource(R.string.passwords_field_password),
                value = if (revealed) entry.password else "\u2022".repeat(entry.password.length.coerceIn(8, 20)),
                monospace = revealed,
                actionIcon = Icons.Outlined.ContentCopy,
                actionDescription = stringResource(R.string.passwords_copy_password),
                onAction = { actions.onCopyPassword(entry) },
                secondaryIcon = if (revealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                secondaryDescription = stringResource(if (revealed) R.string.passwords_hide else R.string.passwords_show),
                onSecondary = { revealed = !revealed }
            )
            if (entry.notes.isNotBlank()) {
                DetailField(label = stringResource(R.string.passwords_field_notes), value = entry.notes)
            }
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
    monospace: Boolean = false,
    actionIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    actionDescription: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    secondaryDescription: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceVariant)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                value,
                color = colors.onSurface,
                fontSize = 15.sp,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        if (secondaryIcon != null && onSecondary != null) {
            IconButton(onClick = onSecondary) {
                Icon(secondaryIcon, contentDescription = secondaryDescription, tint = colors.iconTint, modifier = Modifier.size(22.dp))
            }
        }
        if (actionIcon != null && onAction != null) {
            IconButton(onClick = onAction) {
                Icon(actionIcon, contentDescription = actionDescription, tint = colors.iconTint, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun EditorDialog(initial: PasswordEntry, onDismiss: () -> Unit, onSave: (PasswordEntry) -> Unit) {
    val colors = LocalClintColors.current
    val isNew = initial.id == 0L
    var title by remember { mutableStateOf(initial.title) }
    var url by remember { mutableStateOf(initial.url) }
    var username by remember { mutableStateOf(initial.username) }
    var password by remember { mutableStateOf(initial.password) }
    var notes by remember { mutableStateOf(initial.notes) }
    var visible by remember { mutableStateOf(isNew) }
    var showGenerator by remember { mutableStateOf(false) }
    var options by remember { mutableStateOf(GeneratorOptions()) }
    val strength = remember(password) { PasswordGenerator.strengthOf(password) }
    val canSave = password.isNotEmpty() && (url.isNotBlank() || title.isNotBlank() || username.isNotBlank())

    ClintDialog(
        title = stringResource(if (isNew) R.string.passwords_add else R.string.passwords_edit),
        onDismiss = onDismiss,
        footer = {
            ClintDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.action_save),
                positiveEnabled = canSave,
                onPositive = {
                    val titleWasAuto = initial.title.isBlank() ||
                        initial.title.equals(initial.host, ignoreCase = true) ||
                        initial.title.equals(initial.url, ignoreCase = true)
                    val finalTitle = if (!isNew && titleWasAuto && title.trim() == initial.title.trim()) {
                        PasswordHosts.hostOf(url).ifEmpty { title.trim() }
                    } else title.trim()
                    onSave(
                        initial.copy(
                            title = finalTitle,
                            url = url.trim(),
                            username = username.trim(),
                            password = password,
                            notes = notes.trim()
                        )
                    )
                }
            )
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClintOutlinedTextField(
                value = title, onValueChange = { title = it }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.passwords_field_title)) }
            )
            ClintOutlinedTextField(
                value = url, onValueChange = { url = it }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                label = { Text(stringResource(R.string.passwords_field_website)) }
            )
            ClintOutlinedTextField(
                value = username, onValueChange = { username = it }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                label = { Text(stringResource(R.string.passwords_field_username)) }
            )
            ClintOutlinedPasswordField(
                value = password,
                onValueChange = { password = it },
                passwordVisible = visible,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.passwords_field_password)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Row {
                        IconButton(onClick = { showGenerator = !showGenerator }) {
                            Icon(
                                Icons.Outlined.Casino,
                                contentDescription = stringResource(R.string.passwords_generate),
                                tint = if (showGenerator) colors.primary else colors.iconTint
                            )
                        }
                        VisibilityToggle(visible) { visible = !visible }
                    }
                }
            )
            StrengthMeter(strength)
            if (showGenerator) {
                GeneratorPanel(
                    options = options,
                    onOptionsChange = { options = it },
                    onGenerate = {
                        password = PasswordGenerator.generate(options)
                        visible = true
                    }
                )
            }
            ClintOutlinedTextField(
                value = notes, onValueChange = { notes = it }, minLines = 2, maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.passwords_field_notes)) }
            )
        }
    }
}

@Composable
private fun StrengthMeter(strength: PasswordStrength) {
    val colors = LocalClintColors.current
    if (strength == PasswordStrength.EMPTY) return
    val tone = when (strength.level) {
        1 -> colors.colorError
        2 -> Color(0xFFE8833A)
        3 -> Color(0xFFD9B100)
        else -> Color(0xFF3FA66B)
    }
    Column(Modifier.padding(horizontal = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            for (i in 1..5) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i <= strength.level) tone else colors.divider)
                )
            }
        }
        Text(
            stringResource(strength.labelRes),
            color = colors.secondaryText,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun GeneratorPanel(
    options: GeneratorOptions,
    onOptionsChange: (GeneratorOptions) -> Unit,
    onGenerate: () -> Unit
) {
    val colors = LocalClintColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceVariant)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.passwords_generator_length, options.length),
                color = colors.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
        ClintSlider(
            value = options.length.toFloat(),
            onValueChange = { onOptionsChange(options.copy(length = it.toInt())) },
            valueRange = 8f..48f,
            steps = 39
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OptionChip("a-z", options.lowercase, Modifier.weight(1f)) { onOptionsChange(options.copy(lowercase = !options.lowercase)) }
            OptionChip("A-Z", options.uppercase, Modifier.weight(1f)) { onOptionsChange(options.copy(uppercase = !options.uppercase)) }
            OptionChip("0-9", options.digits, Modifier.weight(1f)) { onOptionsChange(options.copy(digits = !options.digits)) }
            OptionChip("#\$%", options.symbols, Modifier.weight(1f)) { onOptionsChange(options.copy(symbols = !options.symbols)) }
        }
        Box(
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primary)
                .clickable(onClick = onGenerate)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.passwords_generate),
                color = colors.onPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.primary.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) colors.primary else colors.secondaryText,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun ImportProgressDialog(progress: ImportProgress) {
    val colors = LocalClintColors.current
    androidx.compose.ui.window.Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.popupBackground,
            contentColor = colors.popupText
        ) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    stringResource(R.string.passwords_importing_title),
                    color = colors.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                )
                val barModifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(8.dp).clip(RoundedCornerShape(4.dp))
                if (progress.total > 0) {
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { (progress.done.toFloat() / progress.total).coerceIn(0f, 1f) },
                        modifier = barModifier, color = colors.primary, trackColor = colors.surfaceVariant
                    )
                } else {
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = barModifier, color = colors.primary, trackColor = colors.surfaceVariant
                    )
                }
                Text(
                    if (progress.total > 0) stringResource(progress.stageRes) + " · " + progress.done + " / " + progress.total
                    else stringResource(progress.stageRes),
                    color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}
