package com.jhaiian.clint.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.theme.LocalClintColors

internal enum class TrayFilter { NORMAL, INCOGNITO, GROUPS }

internal fun TabPreview.matchesTrayFilter(filter: TrayFilter): Boolean = when (filter) {
    TrayFilter.NORMAL -> !isIncognito
    TrayFilter.INCOGNITO -> isIncognito
    TrayFilter.GROUPS -> !isIncognito && groupId != null
}

@Composable
internal fun TabTraySwitcher(
    selected: TrayFilter,
    counts: Map<TrayFilter, Int>,
    showGroups: Boolean,
    onSelect: (TrayFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val filters = if (showGroups) TrayFilter.values().toList() else listOf(TrayFilter.NORMAL, TrayFilter.INCOGNITO)
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .height(46.dp)
            .clip(CircleShape)
            .background(colors.cardBackground)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        filters.forEach { filter ->
            val active = filter == selected
            val fill by animateColorAsState(if (active) colors.primary else colors.cardBackground, label = "trayFill")
            val content = if (active) colors.onPrimary else colors.onSurface.copy(alpha = 0.8f)
            val (icon, label) = when (filter) {
                TrayFilter.NORMAL -> Icons.Outlined.Tab to stringResource(R.string.tray_filter_tabs)
                TrayFilter.INCOGNITO -> Icons.Outlined.VisibilityOff to stringResource(R.string.tray_filter_incognito)
                TrayFilter.GROUPS -> Icons.Outlined.GridView to stringResource(R.string.tray_filter_groups)
            }
            Row(
                Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .clickable { onSelect(filter) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwitcherContent(icon, label, counts[filter] ?: 0, content)
            }
        }
    }
}

@Composable
private fun SwitcherContent(icon: ImageVector, label: String, count: Int, tint: androidx.compose.ui.graphics.Color) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    Text(
        "$label $count",
        color = tint,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
internal fun TabTrayActionBar(
    incognito: Boolean,
    showNewGroup: Boolean,
    onNewTab: () -> Unit,
    onToggleMode: () -> Unit,
    onNewGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    Row(
        modifier.fillMaxWidth().padding(horizontal = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrayRoundButton(
            icon = if (incognito) Icons.Outlined.Tab else Icons.Outlined.VisibilityOff,
            description = stringResource(if (incognito) R.string.tray_filter_tabs else R.string.tray_filter_incognito),
            onClick = onToggleMode
        )
        TabTrayNewTabFab(onNewTab)
        if (showNewGroup) {
            TrayRoundButton(Icons.Outlined.CreateNewFolder, stringResource(R.string.tab_group_new), onNewGroup)
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
private fun TrayRoundButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(colors.cardBackground).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = colors.onSurface.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
    }
}

@Composable
internal fun TabTrayNewTabFab(onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Box(
        Modifier
            .size(64.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(colors.primary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.new_tab), tint = colors.onPrimary, modifier = Modifier.size(30.dp))
    }
}

@Composable
internal fun TabGroupViewBar(
    group: TabGroup,
    count: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val colors = LocalClintColors.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrayRoundButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.tray_group_back), onBack)
        Box(
            Modifier
                .padding(start = 12.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(tabGroupTint(group.color, colors.isLight, strong = true))
        )
        Text(
            group.name.ifBlank { stringResource(R.string.tab_group_untitled) },
            color = colors.onSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
        Text("$count", color = colors.secondaryText, fontSize = 14.sp, modifier = Modifier.padding(end = 10.dp))
        TrayRoundButton(Icons.Outlined.Edit, stringResource(R.string.tab_group_edit), onEdit)
    }
}
