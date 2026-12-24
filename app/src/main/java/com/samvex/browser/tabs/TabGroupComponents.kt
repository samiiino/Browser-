package com.samvex.browser.tabs

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.foundation.layout.defaultMinSize
import com.samvex.browser.ui.SamvexDropdownMenu
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexCheckbox
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.LocalSamvexColors
import android.content.SharedPreferences
import androidx.compose.foundation.layout.RowScope
import com.samvex.browser.ui.SamvexColorSwatchGrid

object TabGroupPrefs {
    const val PREF_SHOW_GROUP_BAR = "show_tab_group_bar"
    const val PREF_TAB_GROUPS_ENABLED = "tab_groups_enabled"

    fun isEnabled(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_TAB_GROUPS_ENABLED, true)
}

data class TabGroupBarStyle(
    val showName: Boolean = true,
    val showCount: Boolean = true,
    val activeTitle: Boolean = true,
    val showClose: Boolean = true,
    val indicator: String = INDICATOR_LINE,
    val compact: Boolean = false
) {
    companion object {
        const val KEY_SHOW_NAME = "gbar_show_name"
        const val KEY_SHOW_COUNT = "gbar_show_count"
        const val KEY_ACTIVE_TITLE = "gbar_active_title"
        const val KEY_SHOW_CLOSE = "gbar_show_close"
        const val KEY_INDICATOR = "gbar_indicator"
        const val KEY_COMPACT = "gbar_compact"
        const val INDICATOR_LINE = "line"
        const val INDICATOR_PILL = "pill"
        const val INDICATOR_DOT = "dot"
        const val INDICATOR_NONE = "none"

        fun read(prefs: SharedPreferences) = TabGroupBarStyle(
            showName = prefs.getBoolean(KEY_SHOW_NAME, true),
            showCount = prefs.getBoolean(KEY_SHOW_COUNT, true),
            activeTitle = prefs.getBoolean(KEY_ACTIVE_TITLE, true),
            showClose = prefs.getBoolean(KEY_SHOW_CLOSE, true),
            indicator = prefs.getString(KEY_INDICATOR, INDICATOR_LINE) ?: INDICATOR_LINE,
            compact = prefs.getBoolean(KEY_COMPACT, false)
        )
    }
}

@Composable
internal fun rememberTabGroupBarStyle(): TabGroupBarStyle {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { androidx.preference.PreferenceManager.getDefaultSharedPreferences(context) }
    var style by remember { mutableStateOf(TabGroupBarStyle.read(prefs)) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key != null && key.startsWith("gbar_")) style = TabGroupBarStyle.read(prefs)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return style
}

data class TabGroupBarState(
    val group: TabGroup,
    val tabs: List<TabPreview>,
    val activeTabId: String
)

internal const val TAB_GROUP_NAME_MAX_LENGTH = 40

internal fun tabGroupTint(color: Int, isLight: Boolean, strong: Boolean = false): Color =
    Color(color).copy(alpha = if (strong) (if (isLight) 0.26f else 0.34f) else (if (isLight) 0.12f else 0.18f))

@Composable
internal fun tabGroupDisplayName(group: TabGroup): String =
    group.name.ifBlank { stringResource(R.string.tab_group_untitled) }

@Composable
internal fun TabGroupDot(color: Int, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(Color(color)))
}

@Composable
internal fun TabGroupBar(
    state: TabGroupBarState,
    onSelectTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onOpenGroup: () -> Unit,
    modifier: Modifier = Modifier,
    onCloseTab: ((String) -> Unit)? = null,
    style: TabGroupBarStyle = rememberTabGroupBarStyle()
) {
    val colors = LocalSamvexColors.current
    val listState = rememberLazyListState()
    val activeIndex = state.tabs.indexOfFirst { it.id == state.activeTabId }
    LaunchedEffect(state.activeTabId, state.tabs.size) {
        if (activeIndex >= 0) listState.animateScrollToItem(activeIndex)
    }
    val groupName = tabGroupDisplayName(state.group)
    val openDescription = stringResource(R.string.tab_group_bar_open_desc, groupName)
    val groupColor = Color(state.group.color)
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .height(if (style.compact) 34.dp else 42.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier
                .height(if (style.compact) 30.dp else 34.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenGroup)
                .semantics { contentDescription = openDescription }
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(groupColor))
            if (style.showName) {
                Text(
                    groupName,
                    color = colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 96.dp).padding(start = 8.dp)
                )
            }
            if (style.showCount) {
                Text(
                    state.tabs.size.toString(),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
            Icon(SamvexIcons.ExpandLess, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(18.dp))
        }
        Box(Modifier.padding(horizontal = 6.dp).width(1.dp).height(18.dp).background(colors.divider))
        LazyRow(
            state = listState,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(state.tabs, key = { it.id }) { tab ->
                TabGroupBarItem(
                    tab = tab,
                    active = tab.id == state.activeTabId,
                    groupColor = state.group.color,
                    style = style,
                    onClick = { onSelectTab(tab.id) },
                    onClose = onCloseTab?.let { close -> { close(tab.id) } }
                )
            }
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClickLabel = stringResource(R.string.tab_group_new_tab_in_group), onClick = onNewTab),
            contentAlignment = Alignment.Center
        ) {
            Icon(SamvexIcons.Add, contentDescription = stringResource(R.string.tab_group_new_tab_in_group), tint = colors.onSurface, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun TabGroupBarItem(tab: TabPreview, active: Boolean, groupColor: Int, style: TabGroupBarStyle, onClick: () -> Unit, onClose: (() -> Unit)? = null) {
    val colors = LocalSamvexColors.current
    val favicon = rememberTabFavicon(tab)
    val accent = Color(groupColor)
    val line by androidx.compose.animation.animateColorAsState(if (active) accent else Color.Transparent, label = "groupTabLine")
    val pillBg by androidx.compose.animation.animateColorAsState(if (active && style.indicator == TabGroupBarStyle.INDICATOR_PILL) accent.copy(alpha = 0.22f) else Color.Transparent, label = "groupTabPill")
    Column(
        Modifier
            .animateContentSize(androidx.compose.animation.core.spring(dampingRatio = 0.85f, stiffness = 380f))
            .height(if (style.compact) 30.dp else 38.dp)
            .clip(RoundedCornerShape(if (style.indicator == TabGroupBarStyle.INDICATOR_PILL) 19.dp else 12.dp))
            .background(pillBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (favicon != null && !tab.isIncognito) {
                Image(favicon.asImageBitmap(), contentDescription = tab.title, modifier = Modifier.size(20.dp))
            } else {
                Icon(
                    if (tab.isIncognito) SamvexIcons.VisibilityOff else SamvexIcons.Public,
                    contentDescription = tab.title,
                    tint = if (active) colors.onSurface else colors.secondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (active) {
                if (style.activeTitle) {
                    Text(
                        tab.title.ifBlank { stringResource(R.string.tab_group_untitled) },
                        color = colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 110.dp).padding(start = 7.dp)
                    )
                }
                if (onClose != null && style.showClose) {
                    Icon(
                        SamvexIcons.Close,
                        contentDescription = stringResource(R.string.close_tab),
                        tint = colors.secondaryText,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable(onClickLabel = stringResource(R.string.close_tab), onClick = onClose)
                            .padding(2.dp)
                    )
                }
            }
        }
        when (style.indicator) {
            TabGroupBarStyle.INDICATOR_LINE -> Box(Modifier.fillMaxWidth().height(2.5.dp).clip(CircleShape).background(line))
            TabGroupBarStyle.INDICATOR_DOT -> Box(Modifier.padding(top = 1.dp).size(5.dp).clip(CircleShape).background(line))
            else -> Unit
        }
    }
}

@Composable
internal fun TabGroupChipsRow(
    groups: List<TabGroup>,
    counts: Map<String, Int>,
    activeGroupId: String?,
    hoverTarget: DropTarget?,
    onChipClick: (TabGroup) -> Unit,
    onNewGroup: () -> Unit,
    onChipBounds: (String, Rect?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSamvexColors.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(groups, key = { it.id }) { group ->
            val hovered = hoverTarget == DropTarget.IntoGroup(group.id, viaChip = true)
            val highlighted = hovered || group.id == activeGroupId
            val scale by animateFloatAsState(if (hovered) 1.08f else 1f, tween(140), label = "chipScale")
            DisposableEffect(group.id) { onDispose { onChipBounds(group.id, null) } }
            Row(
                Modifier
                    .onGloballyPositioned { onChipBounds(group.id, it.boundsInRoot()) }
                    .widthIn(max = 200.dp)
                    .height(40.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(RoundedCornerShape(22.dp))
                    .background(tabGroupTint(group.color, colors.isLight, strong = hovered))
                    .border(1.5.dp, if (highlighted) Color(group.color) else Color.Transparent, RoundedCornerShape(22.dp))
                    .clickable { onChipClick(group) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabGroupDot(group.color, 10.dp)
                Text(
                    tabGroupDisplayName(group),
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 7.dp).weight(1f, fill = false)
                )
                Text(
                    (counts[group.id] ?: 0).toString(),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(colors.onSurface.copy(alpha = 0.10f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
        item(key = "chip:new") {
            Row(
                Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, colors.divider, RoundedCornerShape(22.dp))
                    .clickable(onClick = onNewGroup)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(SamvexIcons.Add, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                Text(
                    stringResource(R.string.tab_group_new),
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
internal fun TabGroupHeader(
    group: TabGroup,
    tabs: List<TabPreview>,
    containsActive: Boolean,
    highlighted: Boolean,
    selectionMode: Boolean,
    allSelected: Boolean,
    onToggleCollapsed: () -> Unit,
    onLongPress: () -> Unit,
    onToggleSelection: () -> Unit,
    onNewTab: () -> Unit,
    onEdit: () -> Unit,
    onSelectTabs: () -> Unit,
    onUngroup: () -> Unit,
    onCloseGroup: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
    longPressDragModifier: Modifier? = null
) {
    val colors = LocalSamvexColors.current
    val dragHandle = dragHandleModifier?.takeIf { !selectionMode }
    val shape: Shape = if (group.collapsed) RoundedCornerShape(24.dp) else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val chevronRotation by animateFloatAsState(if (group.collapsed) 0f else 180f, tween(200), label = "groupChevron")
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(tabGroupTint(group.color, colors.isLight, strong = highlighted))
            .border(if (highlighted) 2.dp else 0.dp, if (highlighted) Color(group.color) else Color.Transparent, shape)
            .combinedClickable(
                onClick = { if (selectionMode) onToggleSelection() else onToggleCollapsed() },
                onLongClick = if (longPressDragModifier == null) ({ if (!selectionMode) onLongPress() }) else null
            )
            .then(longPressDragModifier ?: Modifier)
            .padding(start = if (dragHandle != null) 6.dp else 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dragHandle != null) {
            Icon(
                SamvexIcons.DragIndicator,
                contentDescription = stringResource(R.string.tab_menu_drag_handle_desc),
                tint = colors.iconTint,
                modifier = dragHandle.padding(end = 6.dp).size(24.dp).padding(2.dp)
            )
        }
        if (selectionMode) {
            SamvexCheckbox(checked = allSelected, onCheckedChange = { onToggleSelection() }, modifier = Modifier.size(20.dp))
        } else {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(group.color).copy(alpha = if (colors.isLight) 0.30f else 0.40f)),
                contentAlignment = Alignment.Center
            ) {
                TabGroupDot(group.color, 14.dp)
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                tabGroupDisplayName(group),
                color = colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    pluralStringResource(R.plurals.tab_menu_tab_count, tabs.size, tabs.size),
                    color = colors.secondaryText,
                    fontSize = 12.sp
                )
                if (containsActive) {
                    Text(
                        stringResource(R.string.tab_group_current),
                        color = colors.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(group.color).copy(alpha = if (colors.isLight) 0.30f else 0.45f))
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }
        }
        if (group.collapsed) {
            TabGroupFaviconStack(tabs.take(4), modifier = Modifier.padding(start = 8.dp))
        }
        if (!selectionMode) {
            Box(
                Modifier
                    .padding(horizontal = 2.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.onSurface.copy(alpha = 0.08f))
                    .clickable(onClickLabel = stringResource(R.string.tab_group_new_tab_in_group), onClick = onNewTab),
                contentAlignment = Alignment.Center
            ) {
                Icon(SamvexIcons.Add, contentDescription = stringResource(R.string.tab_group_new_tab_in_group), tint = colors.onSurface, modifier = Modifier.size(20.dp))
            }
        }
        Icon(
            SamvexIcons.ExpandMore,
            contentDescription = stringResource(if (group.collapsed) R.string.tab_group_expand else R.string.tab_group_collapse),
            tint = colors.iconTint,
            modifier = Modifier.size(22.dp).rotate(chevronRotation)
        )
        if (!selectionMode) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(SamvexIcons.MoreVert, contentDescription = stringResource(R.string.tab_group_options_desc), tint = colors.iconTint, modifier = Modifier.size(20.dp))
                }
                TabGroupMenu(
                    expanded = menuExpanded,
                    collapsed = group.collapsed,
                    onDismiss = { menuExpanded = false },
                    onNewTab = onNewTab,
                    onEdit = onEdit,
                    onToggleCollapsed = onToggleCollapsed,
                    onSelectTabs = onSelectTabs,
                    onUngroup = onUngroup,
                    onCloseGroup = onCloseGroup
                )
            }
        } else {
            Spacer(Modifier.width(10.dp))
        }
    }
}

@Composable
private fun TabGroupFaviconStack(tabs: List<TabPreview>, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    if (tabs.isEmpty()) return
    val step = 14.dp
    val itemSize = 24.dp
    Box(modifier.width(itemSize + step * (tabs.size - 1)).height(itemSize)) {
        tabs.forEachIndexed { index, tab ->
            val favicon = rememberTabFavicon(tab)
            Box(
                Modifier
                    .offset(x = step * index)
                    .size(itemSize)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.5.dp, colors.surface, CircleShape)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (favicon != null && !tab.isIncognito) {
                    Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(16.dp))
                } else {
                    Icon(
                        if (tab.isIncognito) SamvexIcons.VisibilityOff else SamvexIcons.Public,
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabGroupMenu(
    expanded: Boolean,
    collapsed: Boolean,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onEdit: () -> Unit,
    onToggleCollapsed: () -> Unit,
    onSelectTabs: () -> Unit,
    onUngroup: () -> Unit,
    onCloseGroup: () -> Unit
) {
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Add, stringResource(R.string.tab_group_new_tab_in_group), checked = false) { onDismiss(); onNewTab() }
        ListMenuItem(SamvexIcons.Edit, stringResource(R.string.tab_group_edit), checked = false) { onDismiss(); onEdit() }
        ListMenuItem(
            if (collapsed) SamvexIcons.ExpandMore else SamvexIcons.ExpandLess,
            stringResource(if (collapsed) R.string.tab_group_expand else R.string.tab_group_collapse),
            checked = false
        ) { onDismiss(); onToggleCollapsed() }
        ListMenuItem(SamvexIcons.Checklist, stringResource(R.string.tab_group_select_tabs), checked = false) { onDismiss(); onSelectTabs() }
        ListMenuItem(SamvexIcons.LinkOff, stringResource(R.string.tab_group_ungroup), checked = false) { onDismiss(); onUngroup() }
        ListMenuItem(SamvexIcons.Close, stringResource(R.string.tab_group_close), checked = false) { onDismiss(); onCloseGroup() }
    }
}

@Composable
internal fun TabSelectionActionBar(
    hasSelection: Boolean,
    canUngroup: Boolean,
    groupsEnabled: Boolean,
    onGroup: () -> Unit,
    onMove: () -> Unit,
    onUngroup: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSamvexColors.current
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.cardBackground,
        shadowElevation = 6.dp
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            if (groupsEnabled) {
                SelectionAction(SamvexIcons.CreateNewFolder, stringResource(R.string.tab_selection_group), hasSelection, onGroup)
                SelectionAction(SamvexIcons.DriveFileMove, stringResource(R.string.tab_selection_move), hasSelection, onMove)
                SelectionAction(SamvexIcons.LinkOff, stringResource(R.string.tab_group_ungroup), hasSelection && canUngroup, onUngroup)
            }
            SelectionAction(SamvexIcons.Close, stringResource(R.string.action_close), hasSelection, onClose)
        }
    }
}

@Composable
private fun RowScope.SelectionAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.38f)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
        Text(
            label,
            color = colors.onSurface,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
        )
    }
}

@Composable
internal fun TabGroupEditorDialog(
    title: String,
    positiveLabel: String,
    initialName: String,
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    val colors = LocalSamvexColors.current
    var name by remember { mutableStateOf(initialName) }
    var color by remember { mutableIntStateOf(initialColor) }
    SamvexDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = positiveLabel,
                onPositive = { onConfirm(name.trim(), color) }
            )
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(tabGroupTint(color, colors.isLight))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabGroupDot(color, 12.dp)
                Text(
                    name.trim().ifBlank { stringResource(R.string.tab_group_untitled) },
                    color = colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            SamvexOutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= TAB_GROUP_NAME_MAX_LENGTH) name = it },
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                label = { Text(stringResource(R.string.tab_group_name_label)) },
                singleLine = true
            )
            Text(
                stringResource(R.string.tab_group_color_label),
                color = colors.secondaryText,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
            )
            SamvexColorSwatchGrid(
                presets = TabGroupColor.entries.map { it.argb },
                labels = TabGroupColor.entries.map { stringResource(it.labelRes) },
                selected = color,
                onSelect = { color = it }
            )
        }
    }
}

@Composable
internal fun TabGroupPickerDialog(
    groups: List<TabGroup>,
    counts: Map<String, Int>,
    onPick: (String) -> Unit,
    onNewGroup: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.tab_group_move_title),
        onDismiss = onDismiss
    ) {
        groups.forEach { group ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onPick(group.id) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabGroupDot(group.color, 14.dp)
                Text(
                    tabGroupDisplayName(group),
                    color = colors.onSurface,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 14.dp)
                )
                if (group.isIncognito) {
                    Icon(SamvexIcons.VisibilityOff, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.padding(start = 8.dp).size(16.dp))
                }
                Text(
                    pluralStringResource(R.plurals.tab_menu_tab_count, counts[group.id] ?: 0, counts[group.id] ?: 0),
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onNewGroup)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(SamvexIcons.Add, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            Text(
                stringResource(R.string.tab_group_new),
                color = colors.primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

/** A whole group shown as one filled card with a 2x2 preview of its tabs; tapping it opens the group sheet. */
@Composable
internal fun TabGroupCard(
    group: TabGroup,
    tabs: List<TabPreview>,
    onOpen: () -> Unit,
    onNewTab: () -> Unit,
    onEdit: () -> Unit,
    onSelectTabs: () -> Unit,
    onUngroup: () -> Unit,
    onCloseGroup: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    highlighted: Boolean = false,
    active: Boolean = false
) {
    val colors = LocalSamvexColors.current
    val cardBg by androidx.compose.animation.animateColorAsState(if (active) TrayAccent else colors.cardBackground, label = "groupCardBg")
    val onCard = if (active) TrayOnAccent else colors.onSurface
    val dropScale by animateFloatAsState(if (highlighted) 1.04f else 1f, spring(dampingRatio = 0.6f), label = "groupDropScale")
    var menuOpen by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val dot = tabGroupTint(group.color, colors.isLight, strong = true)
    Column(
        modifier
            .fillMaxWidth()
            .then(if (compact) Modifier else Modifier.aspectRatio(0.82f))
            .graphicsLayer { scaleX = dropScale; scaleY = dropScale }
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlighted) androidx.compose.ui.graphics.lerp(TrayAccent, Color.White, 0.22f) else cardBg)
            .clickable(onClick = onOpen)
            .padding(start = 4.dp, end = 0.dp, top = 0.dp, bottom = 4.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .padding(start = 4.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(dot)
                    .border(1.5.dp, onCard.copy(alpha = 0.35f), CircleShape)
            )
            Text(
                group.name.ifBlank { pluralStringResource(R.plurals.tab_menu_tab_count, tabs.size, tabs.size) },
                color = if (highlighted) TrayOnAccent else onCard,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 9.dp)
            )
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                    Icon(SamvexIcons.MoreVert, contentDescription = null, tint = if (highlighted) TrayOnAccent else onCard, modifier = Modifier.size(19.dp))
                }
                SamvexDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    ListMenuItem(SamvexIcons.Add, stringResource(R.string.tab_group_new_tab_in_group), checked = false) { menuOpen = false; onNewTab() }
                    ListMenuItem(SamvexIcons.Edit, stringResource(R.string.tab_group_edit), checked = false) { menuOpen = false; onEdit() }
                    ListMenuItem(SamvexIcons.Checklist, stringResource(R.string.tab_group_select_tabs), checked = false) { menuOpen = false; onSelectTabs() }
                    ListMenuItem(SamvexIcons.LinkOff, stringResource(R.string.tab_group_ungroup), checked = false) { menuOpen = false; onUngroup() }
                    ListMenuItem(SamvexIcons.Close, stringResource(R.string.tab_group_close), checked = false) { menuOpen = false; onCloseGroup() }
                }
            }
        }
        val shown = tabs.take(4)
        @Composable
        fun Thumb(tab: TabPreview?, modifier: Modifier) {
            val bitmap by androidx.compose.runtime.produceState<android.graphics.Bitmap?>(
                tab?.let { TabThumbnailCache.peek(it.id) }, tab?.id
            ) {
                if (tab != null && value == null) {
                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        TabThumbnailCache.get(context, tab.id)
                    }
                }
            }
            Box(
                modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(onCard.copy(alpha = 0.12f))
            ) {
                bitmap?.let {
                    Image(
                        it.asImageBitmap(),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        if (compact) {
            Row(
                Modifier.fillMaxWidth().padding(end = 4.dp).height(84.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0..3) Thumb(shown.getOrNull(i), Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                Modifier.fillMaxWidth().weight(1f).padding(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (rowIndex in 0..1) {
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (colIndex in 0..1) {
                            Thumb(shown.getOrNull(rowIndex * 2 + colIndex), Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
            }
        }
    }
}
