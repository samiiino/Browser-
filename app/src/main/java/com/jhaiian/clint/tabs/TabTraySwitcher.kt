package com.jhaiian.clint.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
