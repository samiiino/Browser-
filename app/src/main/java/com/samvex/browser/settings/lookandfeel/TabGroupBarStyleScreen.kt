package com.samvex.browser.settings.lookandfeel

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.settings.SettingsActivity
import com.samvex.browser.settings.browser.HomepageChoiceDialog
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroup
import com.samvex.browser.settings.common.SettingsGroupSpec
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.tabs.TabGroup
import com.samvex.browser.tabs.TabGroupBar
import com.samvex.browser.tabs.TabGroupBarState
import com.samvex.browser.tabs.TabGroupBarStyle
import com.samvex.browser.tabs.TabPreview
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.theme.LocalSamvexColors

object TabGroupBarStyleSettings {
    val NAME = SettingSpec(R.string.gbar_name_title, SamvexIcons.FormatSize, R.string.gbar_name_summary)
    val COUNT = SettingSpec(R.string.gbar_count_title, SamvexIcons.Tab, R.string.gbar_count_summary)
    val ACTIVE_TITLE = SettingSpec(R.string.gbar_active_title_title, SamvexIcons.ViewAgenda, R.string.gbar_active_title_summary)
    val CLOSE = SettingSpec(R.string.gbar_close_title, SamvexIcons.Close, R.string.gbar_close_summary)
    val INDICATOR = SettingSpec(
        R.string.gbar_indicator_title, SamvexIcons.Tune,
        keywords = listOf(R.string.gbar_indicator_line, R.string.gbar_indicator_pill, R.string.gbar_indicator_dot, R.string.gbar_indicator_none)
    )
    val COMPACT = SettingSpec(R.string.gbar_compact_title, SamvexIcons.UnfoldLess, R.string.gbar_compact_summary)

    val CONTENT = SettingsGroupSpec(R.string.gbar_section_content, NAME, COUNT, ACTIVE_TITLE, CLOSE)
    val LOOK = SettingsGroupSpec(R.string.gbar_section_look, INDICATOR, COMPACT)
    val groups = listOf(CONTENT, LOOK)
}

private const val DIALOG_INDICATOR = "indicator"

@Composable
private fun GroupBarPreview(style: TabGroupBarStyle) {
    val colors = LocalSamvexColors.current
    var active by remember { mutableIntStateOf(0) }
    val titles = listOf(
        stringResource(R.string.gbar_sample_tab_1),
        stringResource(R.string.gbar_sample_tab_2),
        stringResource(R.string.gbar_sample_tab_3)
    )
    val group = remember { TabGroup(id = "preview", name = "", color = 0xFF4F8CFF.toInt()) }
    val groupName = stringResource(R.string.gbar_sample_group)
    val tabs = remember(titles) {
        titles.mapIndexed { i, t -> TabPreview(id = "p$i", title = t, url = "", isIncognito = false, groupId = "preview") }
    }
    val state = TabGroupBarState(group.copy(name = groupName), tabs, tabs[active].id)
    Surface(color = colors.cardBackground, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 14.dp)) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(stringResource(R.string.gbar_preview_title), color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.gbar_preview_hint), color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            }
            Box(
                Modifier
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.background)
                    .padding(vertical = 6.dp)
            ) {
                Column {
                    TabGroupBar(
                        state = state,
                        onSelectTab = { id -> active = tabs.indexOfFirst { it.id == id }.coerceAtLeast(0) },
                        onNewTab = {},
                        onOpenGroup = {},
                        onCloseTab = {},
                        style = style
                    )
                    Row(
                        Modifier
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(21.dp))
                            .background(colors.onSurface.copy(alpha = 0.08f))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(SamvexIcons.Search, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.gbar_preview_address),
                            color = colors.secondaryText, fontSize = 14.sp, modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabGroupBarStylePane(activity: SettingsActivity) {
    val colors = LocalSamvexColors.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    var version by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val style = remember(version) { TabGroupBarStyle.read(prefs) }

    fun flip(key: String, current: Boolean) {
        prefs.edit().putBoolean(key, !current).apply()
        version++
    }

    val indicatorOptions = listOf(
        TabGroupBarStyle.INDICATOR_LINE to stringResource(R.string.gbar_indicator_line),
        TabGroupBarStyle.INDICATOR_PILL to stringResource(R.string.gbar_indicator_pill),
        TabGroupBarStyle.INDICATOR_DOT to stringResource(R.string.gbar_indicator_dot),
        TabGroupBarStyle.INDICATOR_NONE to stringResource(R.string.gbar_indicator_none)
    )

    SettingsScreenScaffold(
        header = { GroupBarPreview(style) },
        overlay = {
            if (dialog == DIALOG_INDICATOR) {
                HomepageChoiceDialog(
                    title = stringResource(R.string.gbar_indicator_title),
                    options = indicatorOptions,
                    current = style.indicator,
                    onConfirm = { picked ->
                        prefs.edit().putString(TabGroupBarStyle.KEY_INDICATOR, picked).apply()
                        version++
                        dialog = null
                    },
                    onDismiss = { dialog = null }
                )
            }
        }
    ) {
        SettingsGroup(TabGroupBarStyleSettings.CONTENT) {
            SettingsRow(
                TabGroupBarStyleSettings.NAME,
                onClick = { flip(TabGroupBarStyle.KEY_SHOW_NAME, style.showName) },
                trailing = { SamvexSwitch(checked = style.showName) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                TabGroupBarStyleSettings.COUNT,
                onClick = { flip(TabGroupBarStyle.KEY_SHOW_COUNT, style.showCount) },
                trailing = { SamvexSwitch(checked = style.showCount) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                TabGroupBarStyleSettings.ACTIVE_TITLE,
                onClick = { flip(TabGroupBarStyle.KEY_ACTIVE_TITLE, style.activeTitle) },
                trailing = { SamvexSwitch(checked = style.activeTitle) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                TabGroupBarStyleSettings.CLOSE,
                onClick = { flip(TabGroupBarStyle.KEY_SHOW_CLOSE, style.showClose) },
                trailing = { SamvexSwitch(checked = style.showClose) }
            )
        }
        SettingsGroup(TabGroupBarStyleSettings.LOOK) {
            SettingsRow(
                TabGroupBarStyleSettings.INDICATOR,
                onClick = { dialog = DIALOG_INDICATOR },
                summary = indicatorOptions.firstOrNull { it.first == style.indicator }?.second.orEmpty()
            )
            RowDivider(colors.divider)
            SettingsRow(
                TabGroupBarStyleSettings.COMPACT,
                onClick = { flip(TabGroupBarStyle.KEY_COMPACT, style.compact) },
                trailing = { SamvexSwitch(checked = style.compact) }
            )
        }
    }
}
