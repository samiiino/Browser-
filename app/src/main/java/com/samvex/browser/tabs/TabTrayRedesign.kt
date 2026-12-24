package com.samvex.browser.tabs

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.roundToInt
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexDropdownMenu
import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.listscreen.ListMenuItem
import com.samvex.browser.ui.theme.LocalSamvexColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Small outlined rounded square holding the tab count, used in the pill and the bottom bar. */
@Composable
internal fun TabCountBox(count: Int, tint: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(width = 23.dp, height = 21.dp)
            .border(1.6.dp, tint, RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (count > 99) ":)" else count.toString(),
            color = tint,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/** Icon-only pill: tabs (with count), incognito, groups. */
@Composable
internal fun TabTrayPill(
    selected: TrayFilter,
    normalCount: Int,
    showGroups: Boolean,
    onSelect: (TrayFilter) -> Unit
) {
    val colors = LocalSamvexColors.current
    val filters = if (showGroups) TrayFilter.values().toList() else listOf(TrayFilter.NORMAL, TrayFilter.INCOGNITO)
    Row(
        Modifier
            .clip(CircleShape)
            .background(colors.cardBackground)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        filters.forEach { filter ->
            val active = filter == selected
            val tint = if (active) TrayOnAccent else colors.onSurface.copy(alpha = 0.85f)
            Box(
                Modifier
                    .size(width = 48.dp, height = 36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) TrayAccent else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(filter) },
                contentAlignment = Alignment.Center
            ) {
                when (filter) {
                    TrayFilter.NORMAL -> TabCountBox(normalCount, tint)
                    TrayFilter.INCOGNITO -> Icon(SamvexIcons.VisibilityOff, contentDescription = stringResource(R.string.tray_filter_incognito), tint = tint, modifier = Modifier.size(21.dp))
                    TrayFilter.GROUPS -> Icon(SamvexIcons.GridView, contentDescription = stringResource(R.string.tray_filter_groups), tint = tint, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}

/** Bottom bar: layout toggle, clean up, big new-tab button, tab count, close all. */
@Composable
internal fun TabTrayBottomBar(
    tabCount: Int,
    listView: Boolean,
    onToggleLayout: () -> Unit,
    onClean: (() -> Unit)?,
    onNewTab: () -> Unit,
    onBackToTab: () -> Unit,
    onCloseAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSamvexColors.current
    val tint = colors.onSurface.copy(alpha = 0.9f)
    Row(
        modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleLayout) {
            Icon(if (listView) SamvexIcons.GridView else SamvexIcons.ViewAgenda, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        IconButton(onClick = { onClean?.invoke() }, enabled = onClean != null) {
            Icon(
                SamvexIcons.CleaningServices,
                contentDescription = null,
                tint = if (onClean != null) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(22.dp)
            )
        }
        Box(
            Modifier
                .size(width = 62.dp, height = 44.dp)
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(TrayAccent)
                .clickable(onClick = onNewTab),
            contentAlignment = Alignment.Center
        ) {
            Icon(SamvexIcons.Add, contentDescription = stringResource(R.string.new_tab), tint = TrayOnAccent, modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = onBackToTab) { TabCountBox(tabCount, tint) }
        IconButton(onClick = onCloseAll) {
            Icon(SamvexIcons.Delete, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

/** Floating sheet showing one group's tabs in two columns, with a new-tab button underneath. */
@Composable
internal fun TabGroupSheet(
    group: TabGroup,
    tabs: List<TabPreview>,
    activeTabId: String?,
    onDismiss: () -> Unit,
    onOpenTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onEdit: () -> Unit,
    onSelectTabs: () -> Unit,
    onUngroup: () -> Unit,
    onCloseGroup: () -> Unit,
    onRemoveFromGroup: (String) -> Unit = {}
) {
    val colors = LocalSamvexColors.current
    val context = LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    var menuOpen by remember { mutableStateOf(false) }
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragPointer by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var grab by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var dragSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var sheetBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    var rootOrigin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val cardBounds = remember { mutableMapOf<String, androidx.compose.ui.geometry.Rect>() }
    val outside = dragId != null && !sheetBounds.contains(dragPointer)
    val sheetAlpha by androidx.compose.animation.core.animateFloatAsState(if (outside) 0.45f else 1f, label = "sheetDragAlpha")
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 8.dp, top = 40.dp, bottom = 12.dp)
                .onGloballyPositioned { sheetBounds = it.boundsInRoot() }
                .graphicsLayer { alpha = sheetAlpha }
                .clip(RoundedCornerShape(36.dp))
                .background(colors.surface)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(52.dp)) {
                    IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) {
                        Icon(SamvexIcons.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
                    }
                    Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(tabGroupTint(group.color, colors.isLight, strong = true)))
                        Text(
                            group.name.ifBlank { pluralStringResource(R.plurals.tab_menu_tab_count, tabs.size, tabs.size) },
                            color = colors.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(SamvexIcons.MoreVert, contentDescription = null, tint = colors.onSurface)
                        }
                        SamvexDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            ListMenuItem(SamvexIcons.Edit, stringResource(R.string.tab_group_edit), checked = false) { menuOpen = false; onEdit() }
                            ListMenuItem(SamvexIcons.Checklist, stringResource(R.string.tab_group_select_tabs), checked = false) { menuOpen = false; onSelectTabs() }
                            ListMenuItem(SamvexIcons.LinkOff, stringResource(R.string.tab_group_ungroup), checked = false) { menuOpen = false; onUngroup() }
                            ListMenuItem(SamvexIcons.Close, stringResource(R.string.tab_group_close), checked = false) { menuOpen = false; onCloseGroup() }
                        }
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 84.dp)
                ) {
                    items(tabs, key = { it.id }) { preview ->
                        val thumbnail by produceState<Bitmap?>(TabThumbnailCache.peek(preview.id), preview.id) {
                            if (value == null) value = withContext(Dispatchers.IO) { TabThumbnailCache.get(context, preview.id) }
                        }
                        Box(Modifier.padding(3.dp).alpha(if (dragId == preview.id) 0.25f else 1f)) {
                            TabMenuCard(
                                longPressDragModifier = Modifier
                                    .onGloballyPositioned { cardBounds[preview.id] = it.boundsInRoot() }
                                    .pointerInput(preview.id) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { off ->
                                                val b = cardBounds[preview.id] ?: return@detectDragGesturesAfterLongPress
                                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                dragId = preview.id
                                                dragSize = androidx.compose.ui.unit.IntSize(b.width.toInt(), b.height.toInt())
                                                grab = off
                                                dragPointer = b.topLeft + off
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                if (dragId == preview.id) dragPointer += amount
                                            },
                                            onDragEnd = {
                                                val id = dragId
                                                val dropOutside = !sheetBounds.contains(dragPointer)
                                                dragId = null
                                                if (id != null && dropOutside) onRemoveFromGroup(id)
                                            },
                                            onDragCancel = { dragId = null }
                                        )
                                    },
                                preview = preview,
                                isActive = preview.id == activeTabId,
                                thumbnail = thumbnail,
                                selectionMode = false,
                                selected = false,
                                dragHandleModifier = Modifier,
                                onOpen = { onOpenTab(preview.id) },
                                onEnterSelection = {},
                                onToggleSelect = {},
                                onClose = { onCloseTab(preview.id) },
                                showDragHandle = false
                            )
                        }
                    }
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .size(54.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(TrayAccent)
                    .clickable(onClick = onNewTab),
                contentAlignment = Alignment.Center
            ) {
                Icon(SamvexIcons.Add, contentDescription = stringResource(R.string.tab_group_new_tab_in_group), tint = TrayOnAccent, modifier = Modifier.size(26.dp))
            }
        }
        val draggedId = dragId
        val draggedPreview = draggedId?.let { id -> tabs.firstOrNull { it.id == id } }
        if (draggedPreview != null) {
            val thumb by produceState<Bitmap?>(TabThumbnailCache.peek(draggedPreview.id), draggedPreview.id) {
                if (value == null) value = withContext(Dispatchers.IO) { TabThumbnailCache.get(context, draggedPreview.id) }
            }
            val topLeft = dragPointer - grab - rootOrigin
            Box(
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()) }
                    .size(with(density) { dragSize.width.toDp() }, with(density) { dragSize.height.toDp() })
                    .graphicsLayer { scaleX = 1.05f; scaleY = 1.05f }
                    .shadow(14.dp, RoundedCornerShape(24.dp))
            ) {
                TabMenuCard(
                    preview = draggedPreview,
                    isActive = draggedPreview.id == activeTabId,
                    thumbnail = thumb,
                    selectionMode = false,
                    selected = false,
                    dragHandleModifier = Modifier,
                    onOpen = {},
                    onEnterSelection = {},
                    onToggleSelect = {},
                    onClose = {},
                    showDragHandle = false,
                    longPressDragModifier = Modifier
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(if (outside) TrayAccent else colors.surface)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    stringResource(if (outside) R.string.tab_group_release_hint else R.string.tab_group_drag_out_hint),
                    color = if (outside) TrayOnAccent else colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


/** Single fixed accent for the tab tray (selected pill segment, + buttons, group cards). */
internal val TrayAccent = androidx.compose.ui.graphics.Color(0xFF3D6BE8)
internal val TrayOnAccent = androidx.compose.ui.graphics.Color.White
