package com.jhaiian.clint.passwords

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
                if (state.unlocked) {
                    VaultContent(state, actions)
                } else {
                    LockedContent(actions.onUnlock)
                }
            }
            if (state.unlocked && !state.isLoading) {
                ExtendedFloatingActionButton(
                    onClick = { state.openEditor(null) },
                    containerColor = colors.buttonBackground,
                    contentColor = colors.buttonIconTint,
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.passwords_add), fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }
        }
        PasswordsDialogs(state, actions)
    }
}

@Composable
private fun PasswordsTopBar(state: PasswordsUiState, actions: PasswordsActions) {
    val colors = LocalClintColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val searching = state.searchActive && state.unlocked

    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = {
            if (searching) {
                state.searchActive = false
                state.query = ""
            } else {
                actions.onBack()
            }
        }) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = colors.onSurface
            )
        }
        if (searching) {
            ClintSearchField(
                query = state.query,
                onQueryChange = { state.query = it },
                hint = stringResource(R.string.passwords_search_hint),
                onClose = {
                    state.searchActive = false
                    state.query = ""
                }
            )
        } else {
            Text(
                stringResource(R.string.passwords_title),
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
            if (state.unlocked) {
                if (state.entries.isNotEmpty()) {
                    IconButton(onClick = { state.searchActive = true }) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.passwords_search_hint),
                            tint = colors.iconTint
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = colors.iconTint)
                    }
                    ClintDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        ClintDropdownTextItem(stringResource(R.string.passwords_import)) {
                            menuOpen = false
                            actions.onPickImportFile()
                        }
                        ClintDropdownTextItem(
                            stringResource(if (state.requireAuth) R.string.passwords_lock_turn_off else R.string.passwords_lock_turn_on)
                        ) {
                            menuOpen = false
                            if (state.requireAuth) state.confirmDisableAuth = true else actions.onSetRequireAuth(true)
                        }
                        if (state.entries.isNotEmpty()) {
                            ClintDropdownTextItem(stringResource(R.string.passwords_export)) {
                                menuOpen = false
                                state.exportChooser = true
                            }
                            ClintDropdownTextItem(stringResource(R.string.passwords_delete_all)) {
                                menuOpen = false
                                state.confirmDeleteAll = true
                            }
                        }
                    }
                }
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
        when {
            state.isLoading -> Box(Modifier.fillMaxSize())
            state.entries.isEmpty() -> EmptyVault(onImport = actions.onPickImportFile)
            visible.isEmpty() -> NoResults()
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
            .clip(RoundedCornerShape(24.dp))
            .background(colors.cardBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarTile(entry.displayTitle)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(
                entry.displayTitle,
                color = colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = entry.username.ifBlank { entry.host }
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        IconButton(onClick = onCopyPassword) {
            Icon(
                Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.passwords_copy_password),
                tint = colors.iconTint
            )
        }
    }
}

@Composable
private fun AvatarTile(name: String) {
    val colors = LocalClintColors.current
    val letter = name.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "#"
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
