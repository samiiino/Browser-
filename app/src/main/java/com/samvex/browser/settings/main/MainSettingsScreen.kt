package com.samvex.browser.settings.main

import com.samvex.browser.ui.icons.SamvexIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.settings.SettingsDestination
import com.samvex.browser.settings.SettingsListGroup
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.settings.common.SettingsSectionLabel
import com.samvex.browser.settings.common.settingsSearchHighlight
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons

@Composable
fun MainSettingsScreen(
    versionName: String,
    selected: SettingsDestination?,
    onSearchClick: () -> Unit,
    onDestinationClick: (SettingsDestination) -> Unit
) {
    SettingsScreenScaffold {
        SettingsSearchPill(onClick = onSearchClick)
        SettingsListGroup.entries.forEach { group ->
            group.label?.let { SettingsSectionLabel(stringResource(it)) }
            MainSettingsGroup(
                destinations = SettingsDestination.entries.filter { it.group == group },
                versionName = versionName,
                selected = selected,
                onDestinationClick = onDestinationClick
            )
        }
    }
}

@Composable
private fun MainSettingsGroup(
    destinations: List<SettingsDestination>,
    versionName: String,
    selected: SettingsDestination?,
    onDestinationClick: (SettingsDestination) -> Unit
) {
    val colors = LocalSamvexColors.current
    SettingsSection(colors.cardBackground) {
        destinations.forEachIndexed { index, destination ->
            if (index > 0) RowDivider(colors.divider)
            SettingsRow(
                icon = destination.icon,
                title = stringResource(destination.title),
                summary = destination.summary?.let { summaryRes ->
                    if (destination.summaryShowsVersion) stringResource(summaryRes, versionName) else stringResource(summaryRes)
                }.orEmpty(),
                colors = colors,
                selected = destination == selected,
                onClick = { onDestinationClick(destination) }
            )
        }
    }
}

@Composable
private fun SettingsSearchPill(onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(colors.cardBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp)
    ) {
        Icon(
            SamvexIcons.Search,
            contentDescription = null,
            tint = colors.iconTint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            stringResource(R.string.settings_search),
            color = colors.secondaryText,
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
