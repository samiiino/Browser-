package com.jhaiian.clint.browser
import com.jhaiian.clint.ui.status.formatCompactCount
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.rounded.VisibilityOff

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.delegates.clipboardHasText
import com.jhaiian.clint.browser.delegates.copyCurrentPageLink
import com.jhaiian.clint.browser.delegates.pasteAndGo
import com.jhaiian.clint.browser.delegates.pasteIntoSearch
import com.jhaiian.clint.browser.delegates.openTranslatePage
import com.jhaiian.clint.ui.theme.LocalClintColors
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.browser.menu.MenuTriggerButton
import com.jhaiian.clint.browser.toolbar.ToolbarButton
import com.jhaiian.clint.browser.toolbar.searchBarShape
import com.jhaiian.clint.mediacapture.MediaCaptureStore
import com.jhaiian.clint.profiles.ProfileToolbarButton
import com.jhaiian.clint.translation.EmptyPageTranslationState
import com.jhaiian.clint.browser.toolbar.AddressBarLeadingAction
import com.jhaiian.clint.util.UrlDisplayMode
import com.jhaiian.clint.util.urlDisplayParts
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

@Composable
private fun AddressBarLeadingButton(
    action: AddressBarLeadingAction,
    isPageLoading: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val description = stringResource(
        if (action == AddressBarLeadingAction.RELOAD && isPageLoading) R.string.stop else action.titleRes
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(if (compact) 34.dp else 38.dp)
            .clip(CircleShape)
            .clickable(onClickLabel = description, onClick = onClick)
    ) {
        Icon(
            imageVector = action.icon(isPageLoading),
            contentDescription = description,
            tint = colors.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
internal fun AddressBarRow(
    activity: MainActivity,
    isIncognito: Boolean,
    addressBarText: String,
    isSecure: Boolean,
    tabCountText: String,
    isMediaCaptureEnabled: Boolean,
    activeTabId: String?,
    onAddressBarClick: () -> Unit,
    onTabCountClick: () -> Unit,
    onMediaCaptureClick: () -> Unit,
    onSwipeTabChange: (Int) -> Boolean,
    onSiteInfoClick: () -> Unit = {},
    leadingAction: AddressBarLeadingAction = AddressBarLeadingAction.NONE,
    homeButtonOnRight: Boolean = false,
    urlDisplayMode: UrlDisplayMode = UrlDisplayMode.SIMPLE,
    onLeadingClick: () -> Unit = {},
    isPageLoading: Boolean = false,
    openTabsSwipeDirection: Int = 0,
    isBottomBar: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val mediaCaptureCount = if (isMediaCaptureEnabled && activeTabId != null) {
        val items by MediaCaptureStore.observe(activeTabId).collectAsState()
        items.size
    } else 0
    val addressBarHint = stringResource(
        R.string.search_bar_hint,
        engineDisplayName(
            searchEngineFor(activity.prefs, activity.uiState.isIncognito),
            customSearchEngineName(activity.prefs, activity.uiState.isIncognito)
        )
    )
    val haptic = LocalHapticFeedback.current
    var showEditMenu by remember { mutableStateOf(false) }
    var canPaste by remember { mutableStateOf(false) }
    val activeWebView = remember(activeTabId, activity.uiState.tabsRevision) {
        activity.tabManager.find(activeTabId)?.webView
    }
    val translationState by (activeWebView?.translator?.state ?: EmptyPageTranslationState).collectAsState()
    val showTranslateButton = activity.uiState.showTranslateButton && addressBarText.isNotEmpty() &&
        (translationState.canTranslate || translationState.isRequested)
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var swipeDirection by remember { mutableIntStateOf(0) }
    val swipeThresholdPx = with(density) { 56.dp.toPx() }
    val maxDragPx = with(density) { 72.dp.toPx() }
    var verticalDrag by remember { mutableFloatStateOf(0f) }
    val openTabsThresholdPx = with(density) { 40.dp.toPx() }
    val openTabsFlingPx = with(density) { 600.dp.toPx() }
    val maxVerticalNudgePx = with(density) { 10.dp.toPx() }
    val verticalDragState = rememberDraggableState { delta -> verticalDrag += delta }
    LaunchedEffect(addressBarText) {
        if (swipeDirection != 0) {
            kotlinx.coroutines.delay(240)
            swipeDirection = 0
        }
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = if (activity.uiState.toolbarLayout.compact) 3.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isIncognito) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = stringResource(R.string.incognito),
                tint = colors.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(end = 8.dp).size(20.dp)
            )
        }
        val showLeading = leadingAction != AddressBarLeadingAction.NONE
        val compactBar = activity.uiState.toolbarLayout.compact
        Surface(
            color = androidx.compose.ui.graphics.lerp(colors.surface, colors.onSurface.copy(alpha = 1f), if (colors.isLight) 0.07f else 0.10f),
            shape = searchBarShape(activity.uiState.toolbarLayout.searchShape),
            modifier = Modifier
                .weight(1f)
                .height(if (compactBar) 44.dp else 54.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp)
            ) {
                if (showLeading && !homeButtonOnRight) {
                    AddressBarLeadingButton(leadingAction, isPageLoading, compactBar, onLeadingClick)
                }
                val hasSiteInfo = addressBarText.isNotEmpty()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .then(
                            if (hasSiteInfo) {
                                Modifier.clickable(
                                    onClickLabel = stringResource(R.string.site_info_title),
                                    onClick = onSiteInfoClick
                                )
                            } else Modifier
                        )
                ) {
                    Icon(
                        imageVector = if (!hasSiteInfo) Icons.Outlined.Search else if (isSecure) Icons.Outlined.Lock else Icons.Outlined.WarningAmber,
                        contentDescription = if (hasSiteInfo) stringResource(R.string.site_info_title) else null,
                        tint = if (hasSiteInfo && !isSecure) colors.colorError else colors.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                    onClick = onAddressBarClick,
                    onLongClick = {
                        canPaste = activity.clipboardHasText()
                        if (addressBarText.isNotEmpty() || canPaste) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showEditMenu = true
                        }
                    }
                )
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragOffset = (dragOffset + delta).coerceIn(-maxDragPx, maxDragPx)
                    },
                    onDragStopped = {
                        val value = dragOffset
                        val settle: suspend (Float) -> Unit = { start ->
                            androidx.compose.animation.core.animate(start, 0f, animationSpec = tween(220)) { v, _ -> dragOffset = v }
                        }
                        when {
                            value <= -swipeThresholdPx -> {
                                swipeDirection = -1
                                if (onSwipeTabChange(-1)) dragOffset = 0f else settle(value)
                            }
                            value >= swipeThresholdPx -> {
                                swipeDirection = 1
                                if (onSwipeTabChange(1)) dragOffset = 0f else settle(value)
                            }
                            else -> settle(value)
                        }
                    }
                )
                .draggable(
                    orientation = Orientation.Vertical,
                    enabled = openTabsSwipeDirection != 0,
                    state = verticalDragState,
                    onDragStopped = { velocity ->
                        val distance = verticalDrag * openTabsSwipeDirection
                        val fling = velocity * openTabsSwipeDirection
                        verticalDrag = 0f
                        if (distance >= openTabsThresholdPx || (distance > 0f && fling >= openTabsFlingPx)) onTabCountClick()
                    }
                )
                ) {
            if (showEditMenu) {
                AddressBarEditMenu(
                    above = isBottomBar,
                    showCopy = addressBarText.isNotEmpty(),
                    showPaste = canPaste,
                    onCopy = {
                        showEditMenu = false
                        activity.copyCurrentPageLink(addressBarText)
                    },
                    onPaste = {
                        showEditMenu = false
                        activity.pasteIntoSearch(isBottomBar)
                    },
                    onPasteAndGo = {
                        showEditMenu = false
                        activity.pasteAndGo(isBottomBar)
                    },
                    onDismiss = { showEditMenu = false }
                )
            }
                AnimatedContent(
                    targetState = addressBarText,
                    transitionSpec = {
                        if (swipeDirection < 0) {
                            (slideInHorizontally(tween(220)) { it } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(220)))
                        } else if (swipeDirection > 0) {
                            (slideInHorizontally(tween(220)) { -it } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(220)) { it } + fadeOut(tween(220)))
                        } else {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().graphicsLayer {
                        translationX = dragOffset
                        translationY = (verticalDrag * openTabsSwipeDirection).coerceIn(0f, maxVerticalNudgePx) * openTabsSwipeDirection
                    }
                ) { text ->
                    val dim = colors.secondaryText
                    val display = if (text.isEmpty()) {
                        buildAnnotatedString { append(addressBarHint) }
                    } else {
                        val parts = urlDisplayParts(text, urlDisplayMode)
                        buildAnnotatedString {
                            if (parts.prefix.isNotEmpty()) withStyle(SpanStyle(color = dim)) { append(parts.prefix) }
                            withStyle(SpanStyle(color = colors.onSurface, fontWeight = FontWeight.Medium)) { append(parts.host) }
                            if (parts.rest.isNotEmpty()) withStyle(SpanStyle(color = dim)) { append(parts.rest) }
                        }
                    }
                    Text(
                        text = display,
                        color = if (text.isEmpty()) colors.secondaryText else colors.onSurface,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                }
                if (showTranslateButton) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                onClickLabel = stringResource(R.string.translation_menu_translate),
                                onClick = { activity.openTranslatePage() }
                            )
                    ) {
                        if (translationState.isTranslating) {
                            CircularProgressIndicator(
                                color = colors.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = stringResource(R.string.translation_menu_translate),
                                tint = if (translationState.isTranslated) colors.primary else colors.onSurface.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (showLeading && homeButtonOnRight) {
                    AddressBarLeadingButton(leadingAction, isPageLoading, compactBar, onLeadingClick)
                }
        activity.uiState.toolbarLayout.visibleButtons.forEach { button ->
            when (button) {
                ToolbarButton.MEDIA_CAPTURE -> {
                    if (isMediaCaptureEnabled) {
                        Box(
                            modifier = Modifier
                                .padding(start = 2.dp)
                                .size(36.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (mediaCaptureCount > 0) colors.primary.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable(onClick = onMediaCaptureClick)
                            ) {
                                Icon(
                                    imageVector = if (mediaCaptureCount > 0) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle,
                                    contentDescription = stringResource(R.string.menu_media_capture),
                                    tint = if (mediaCaptureCount > 0) colors.primary else colors.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (mediaCaptureCount > 0) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .defaultMinSize(minWidth = 13.dp)
                                        .height(13.dp)
                                        .clip(RoundedCornerShape(8.5.dp))
                                        .background(colors.primary)
                                        .padding(horizontal = 3.dp)
                                ) {
                                    Text(
                                        text = formatCompactCount(mediaCaptureCount.toLong()),
                                        color = colors.onPrimary,
                                        fontSize = 9.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                ToolbarButton.PROFILE -> {
                    if (!isIncognito) ProfileToolbarButton(activity)
                }
                ToolbarButton.TAB_COUNT -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = 30.dp, height = 28.dp)
                            .border(2.dp, colors.onSurface.copy(alpha = 0.85f), RoundedCornerShape(9.dp))
                            .combinedClickable(
                                onClick = onTabCountClick,
                                onLongClickLabel = stringResource(if (isIncognito) R.string.new_incognito_tab else R.string.new_tab),
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isIncognito) activity.onNewIncognitoTab() else activity.onNewTab()
                                }
                            )
                    ) {
                        Text(
                            text = tabCountText,
                            color = colors.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                ToolbarButton.MENU -> {
                    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        MenuTriggerButton(activity)
                    }
                }
            }
        }
            }
        }
    }
}

private class AddressBarEditMenuPositionProvider(
    private val above: Boolean,
    private val gapPx: Int,
    private val insetPx: Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.left + insetPx
        } else {
            anchorBounds.right - insetPx - popupContentSize.width
        }
        val y = if (above) anchorBounds.top - gapPx - popupContentSize.height else anchorBounds.bottom + gapPx
        return IntOffset(
            x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        )
    }
}

@Composable
private fun AddressBarEditMenu(
    above: Boolean,
    showCopy: Boolean,
    showPaste: Boolean,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onPasteAndGo: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val positionProvider = remember(above, density) {
        with(density) {
            AddressBarEditMenuPositionProvider(above, 6.dp.roundToPx(), 16.dp.roundToPx())
        }
    }
    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            color = colors.popupBackground,
            contentColor = colors.popupText,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.popupStroke),
            shadowElevation = 6.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                if (showCopy) AddressBarEditMenuAction(stringResource(R.string.action_copy), onCopy)
                if (showPaste) {
                    AddressBarEditMenuAction(stringResource(R.string.address_bar_paste), onPaste)
                    AddressBarEditMenuAction(stringResource(R.string.address_bar_paste_and_go), onPasteAndGo)
                }
            }
        }
    }
}

@Composable
private fun AddressBarEditMenuAction(text: String, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = colors.popupText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
