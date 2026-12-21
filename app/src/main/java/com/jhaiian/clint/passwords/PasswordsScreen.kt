package com.jhaiian.clint.passwords

import androidx.compose.material.icons.outlined.Settings
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.ClintDropdownMenu
import com.jhaiian.clint.ui.ClintDropdownTextItem
import com.jhaiian.clint.ui.listscreen.ClintSearchField
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
fun PasswordsScreen(
    state: PasswordsUiState,
    maxContentWidth: Dp?,
    actions: PasswordsActions
) {
    val colors = LocalClintColors.current
    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .then(if (maxContentWidth != null) Modifier.widthIn(max = maxContentWidth) else Modifier.fillMaxWidth())
                    .fillMaxSize()
            ) {
                PasswordsTopBar(state, actions)
                if (state.unlocked && state.showSettings) {
                    PasswordSettingsContent(state, actions)
                } else if (state.unlocked) {
                    VaultContent(state, actions)
                } else {
                    LockedContent(actions.onUnlock)
                }
            }
        }
        PasswordsDialogs(state, actions)
    }
}

@Composable
private fun PasswordsTopBar(state: PasswordsUiState, actions: PasswordsActions) {
    val colors = LocalClintColors.current
    val inSettings = state.showSettings && state.unlocked
    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
    ) {
        IconButton(
            onClick = { if (inSettings) state.showSettings = false else actions.onBack() },
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
        ) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
        }
        Text(
            stringResource(if (inSettings) R.string.passwords_settings_title else R.string.passwords_title),
            color = colors.onSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center)
        )
        if (state.unlocked && !inSettings) {
            Row(Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
                IconButton(onClick = { state.openEditor(null) }) {
                    Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.passwords_add), tint = colors.onSurface)
                }
                IconButton(onClick = { state.showSettings = true }) {
                    Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings), tint = colors.onSurface)
                }
            }
        }
    }
}

@Composable
private fun PasswordSearchPill(state: PasswordsUiState) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(colors.cardBackground)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(22.dp))
        Box(Modifier.weight(1f).padding(start = 14.dp), contentAlignment = Alignment.CenterStart) {
            if (state.query.isEmpty()) {
                Text(stringResource(R.string.passwords_search_hint), color = colors.secondaryText, fontSize = 16.sp)
            }
            androidx.compose.foundation.text.BasicTextField(
                value = state.query,
                onValueChange = { state.query = it },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = colors.onSurface, fontSize = 16.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingsHeading(text: String) {
    Text(
        text.uppercase(),
        color = LocalClintColors.current.secondaryText,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 28.dp, end = 16.dp, top = 22.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(LocalClintColors.current.cardBackground)
            .padding(vertical = 6.dp),
        content = content
    )
}

@Composable
private fun SettingsLine(title: String, value: String? = null, switch: Boolean? = null, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Row(
        Modifier.fillMaxWidth().height(60.dp).clickable(onClick = onClick).padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (value != null) Text(value, color = colors.secondaryText, fontSize = 15.sp)
        if (switch != null) com.jhaiian.clint.ui.ClintSwitch(checked = switch)
    }
}

@Composable
private fun PasswordSettingsContent(state: PasswordsUiState, actions: PasswordsActions) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { androidx.preference.PreferenceManager.getDefaultSharedPreferences(context) }
    var useManager by remember {
        mutableStateOf(prefs.getBoolean(com.jhaiian.clint.browser.webview.ClintAutofill.PREF_AUTOFILL_ENABLED, true))
    }
    var askToSave by remember { mutableStateOf(PasswordsSavePolicy.asks(context)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp)) {
        SettingsHeading(stringResource(R.string.passwords_settings_switch_heading))
        SettingsCard {
            SettingsLine(stringResource(R.string.passwords_use_clint_manager), switch = useManager) {
                useManager = !useManager
                prefs.edit().putBoolean(com.jhaiian.clint.browser.webview.ClintAutofill.PREF_AUTOFILL_ENABLED, useManager).apply()
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingsCard {
            SettingsLine(
                stringResource(R.string.passwords_save_passwords),
                value = stringResource(if (askToSave) R.string.passwords_save_always_ask else R.string.passwords_save_never)
            ) {
                askToSave = !askToSave
                PasswordsSavePolicy.setAsks(context, askToSave)
            }
            SettingsLine(stringResource(R.string.passwords_require_device_lock), switch = state.requireAuth) {
                if (state.requireAuth) state.confirmDisableAuth = true else actions.onSetRequireAuth(true)
            }
            if (state.entries.isNotEmpty()) {
                SettingsLine(stringResource(R.string.passwords_delete_all)) { state.confirmDeleteAll = true }
            }
        }
        SettingsHeading(stringResource(R.string.passwords_settings_transfer_heading))
        SettingsCard {
            SettingsLine(stringResource(R.string.passwords_import)) { actions.onPickImportFile() }
            if (state.entries.isNotEmpty()) {
                SettingsLine(stringResource(R.string.passwords_export)) { state.exportChooser = true }
            }
        }
    }
}

@Composable
private fun LockedContent(onUnlock: () -> Unit) {
    val colors = LocalClintColors.current
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HeroIcon(Icons.Outlined.Lock)
        Text(
            stringResource(R.string.passwords_locked_title),
            color = colors.onSurface,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            stringResource(R.string.passwords_locked_message),
            color = colors.secondaryText,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
        )
        Button(
            onClick = onUnlock,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.buttonBackground,
                contentColor = colors.buttonTextColor
            )
        ) {
            Text(stringResource(R.string.passwords_unlock_button), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun VaultContent(state: PasswordsUiState, actions: PasswordsActions) {
    val visible = remember(state.entries, state.query) { filterEntries(state.entries, state.query) }
    Column(Modifier.fillMaxSize()) {
        if (state.noScreenLock) NoScreenLockBanner()
        if (state.entries.isNotEmpty()) PasswordSearchPill(state)
        when {
            state.isLoading -> Box(Modifier.fillMaxSize())
            state.entries.isEmpty() -> EmptyVault(onImport = actions.onPickImportFile)
            visible.isEmpty() -> NoResults()
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(visible, key = { it.id }) { entry ->
                    PasswordRow(
                        entry = entry,
                        onClick = { state.detail = entry },
                        onCopyPassword = { actions.onCopyPassword(entry) }
                    )
                }
            }
        }
    }
}

private fun filterEntries(entries: List<PasswordEntry>, query: String): List<PasswordEntry> {
    val sorted = entries.sortedBy { it.displayTitle.lowercase() }
    val needle = query.trim().lowercase()
    if (needle.isEmpty()) return sorted
    return sorted.filter {
        it.title.lowercase().contains(needle) ||
            it.url.lowercase().contains(needle) ||
            it.username.lowercase().contains(needle)
    }
}

@Composable
private fun PasswordRow(entry: PasswordEntry, onClick: () -> Unit, onCopyPassword: () -> Unit) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarTile(entry)
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(
                entry.displayTitle,
                color = colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = entry.username.ifBlank { entry.host }
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = colors.secondaryText,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AvatarTile(entry: PasswordEntry) {
    val colors = LocalClintColors.current
    val favicon = if (entry.url.isBlank()) null else com.jhaiian.clint.ui.rememberClintFavicon(entry.url)
    val letter = entry.displayTitle.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "#"
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardBackground),
        contentAlignment = Alignment.Center
    ) {
        if (favicon != null) {
            androidx.compose.foundation.Image(
                favicon.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
        } else {
            Text(letter, color = colors.onSurface.copy(alpha = 0.85f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HeroIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colors = LocalClintColors.current
    Box(
        Modifier.size(96.dp).clip(CircleShape).background(colors.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(44.dp))
    }
}

@Composable
private fun EmptyVault(onImport: () -> Unit) {
    val colors = LocalClintColors.current
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HeroIcon(Icons.Outlined.Key)
        Text(
            stringResource(R.string.passwords_empty_title),
            color = colors.onSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            stringResource(R.string.passwords_empty_message),
            color = colors.secondaryText,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )
        Text(
            stringResource(R.string.passwords_import),
            color = colors.primary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onImport)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun NoResults() {
    val colors = LocalClintColors.current
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.SearchOff, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.passwords_no_results), color = colors.secondaryText, fontSize = 15.sp)
    }
}

@Composable
private fun NoScreenLockBanner() {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.colorErrorContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Warning, contentDescription = null, tint = colors.colorOnErrorContainer, modifier = Modifier.size(22.dp))
        Text(
            stringResource(R.string.passwords_no_screen_lock),
            color = colors.colorOnErrorContainer,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
