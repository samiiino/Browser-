package com.samvex.browser.tabs

import com.samvex.browser.ui.icons.SamvexIcons

import com.samvex.browser.ui.SamvexDropdownMenu
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.samvex.browser.ui.listscreen.ListMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexCheckbox
import com.samvex.browser.ui.FaviconCache
import com.samvex.browser.ui.theme.LocalSamvexColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import android.net.Uri
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.preference.PreferenceManager
import com.samvex.browser.browser.home.isSamvexHomeUrl
import com.samvex.browser.profiles.BrowserProfile
import com.samvex.browser.profiles.ProfileRepository
import com.samvex.browser.profiles.WebProfiles
import com.samvex.browser.ui.SharpFavicon
import com.samvex.browser.util.PREF_STRIP_URL_SCHEME
import com.samvex.browser.util.stripUrlForDisplay

private val IncognitoCardBackground = Color(0xFF2A2A31)
private val IncognitoOnCard = Color(0xFFEDEDF2)
private val IncognitoOnCardSecondary = Color(0xFFAEAEBB)
private val IncognitoAccent = Color(0xFF9D8CF5)

@Composable
internal fun TabMenuCard(
    preview: TabPreview,
    isActive: Boolean,
    thumbnail: Bitmap?,
    selectionMode: Boolean,
    selected: Boolean,
    dragHandleModifier: Modifier,
    onOpen: () -> Unit,
    onEnterSelection: () -> Unit,
    onToggleSelect: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleMute: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    mergeHighlighted: Boolean = false,
    showDragHandle: Boolean = true,
    longPressDragModifier: Modifier? = null
) {
    val colors = LocalSamvexColors.current
    val favicon = rememberTabFavicon(preview)
    val profile = rememberTabProfile(preview)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberTabPressScale(interactionSource, mergeHighlighted)
    val filledActive = isActive && !preview.isIncognito
    val borderWidth = rememberTabBorderWidth(isActive && preview.isIncognito, mergeHighlighted)
    val accentColor = when {
        preview.isIncognito -> IncognitoAccent
        filledActive -> colors.onPrimary
        else -> colors.primary
    }
    val cardBg = when {
        preview.isIncognito -> IncognitoCardBackground
        filledActive -> colors.primary
        else -> colors.cardBackground
    }
    val onCard = when {
        preview.isIncognito -> IncognitoOnCard
        filledActive -> colors.onPrimary
        else -> colors.onSurface
    }
    val onCardSecondary = when {
        preview.isIncognito -> IncognitoOnCardSecondary
        filledActive -> colors.onPrimary.copy(alpha = 0.8f)
        else -> colors.secondaryText
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, if (mergeHighlighted) TrayAccent else accentColor, RoundedCornerShape(20.dp)) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { if (selectionMode) onToggleSelect() else onOpen() },
                onLongClick = if (longPressDragModifier == null) ({ if (!selectionMode) onEnterSelection() }) else null
            )
            .then(longPressDragModifier ?: Modifier),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 6.dp, end = 2.dp, top = 5.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = selectionMode,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.6f),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SamvexCheckbox(checked = selected, onCheckedChange = { onToggleSelect() }, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                }
                AnimatedVisibility(
                    visible = !selectionMode,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.6f),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.6f)
                ) {
                    Box(
                        Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(onCard.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (favicon != null && !preview.isIncognito) {
                            Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(
                                if (preview.isIncognito) SamvexIcons.VisibilityOff else SamvexIcons.Public,
                                contentDescription = null,
                                tint = if (preview.isIncognito) IncognitoAccent else onCardSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                if (preview.isPinned) {
                    Icon(
                        SamvexIcons.PushPin,
                        contentDescription = stringResource(R.string.tab_pinned),
                        tint = accentColor,
                        modifier = Modifier.padding(start = 6.dp).size(14.dp)
                    )
                }
                Text(
                    preview.title.ifBlank { stringResource(R.string.new_tab) },
                    color = onCard,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
                AnimatedVisibility(visible = !selectionMode, enter = fadeIn(tween(150)), exit = fadeOut(tween(120))) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val audio = preview.audio
                        if (audio != null && (audio.audible || audio.muted)) {
                            IconButton(onClick = onToggleMute, modifier = Modifier.size(26.dp)) {
                                Icon(
                                    if (audio.muted) SamvexIcons.VolumeOff else SamvexIcons.VolumeUp,
                                    contentDescription = stringResource(if (audio.muted) R.string.tab_unmute_desc else R.string.tab_mute_desc),
                                    tint = if (audio.muted) onCardSecondary else accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (showDragHandle) {
                            Icon(
                                SamvexIcons.DragIndicator,
                                contentDescription = stringResource(R.string.tab_menu_drag_handle_desc),
                                tint = onCardSecondary,
                                modifier = dragHandleModifier.size(22.dp).padding(2.dp)
                            )
                        }
                        TabPinMenuButton(preview.isPinned, onTogglePin, onCardSecondary, 26.dp, 16.dp)
                        IconButton(onClick = onClose, modifier = Modifier.size(26.dp)) {
                            Icon(
                                SamvexIcons.Close,
                                contentDescription = stringResource(R.string.close_tab),
                                tint = onCardSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(start = 4.dp, end = 4.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (preview.isIncognito) Color(0xFF1C1C21) else colors.surfaceVariant)
            ) {
                if (thumbnail != null) {
                    Image(
                        thumbnail.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High
                    )
                } else {
                    Icon(
                        if (preview.isIncognito) SamvexIcons.VisibilityOff else SamvexIcons.Public,
                        contentDescription = null,
                        tint = onCardSecondary,
                        modifier = Modifier.size(36.dp).align(Alignment.Center)
                    )
                }

                if (profile != null) {
                    Row(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(profile.color)))
                        Text(
                            profile.name,
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 5.dp).widthIn(max = 90.dp)
                        )
                    }
                }

                if (preview.isIncognito) {
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            SamvexIcons.VisibilityOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TabMenuListRow(
    preview: TabPreview,
    isActive: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    dragHandleModifier: Modifier,
    onOpen: () -> Unit,
    onEnterSelection: () -> Unit,
    onToggleSelect: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleMute: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    mergeHighlighted: Boolean = false,
    showDragHandle: Boolean = true,
    longPressDragModifier: Modifier? = null
) {
    val colors = LocalSamvexColors.current
    val favicon = rememberTabFavicon(preview)
    val profile = rememberTabProfile(preview)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberTabPressScale(interactionSource, mergeHighlighted)
    val borderWidth = rememberTabBorderWidth(false, mergeHighlighted)
    val accentColor = if (preview.isIncognito) IncognitoAccent else colors.primary
    val rowBg = when {
        preview.isIncognito -> IncognitoCardBackground
        isActive -> androidx.compose.ui.graphics.lerp(colors.cardBackground, colors.onSurface, 0.14f)
        else -> colors.cardBackground
    }
    val onRow = if (preview.isIncognito) IncognitoOnCard else colors.onSurface
    val onRowSecondary = if (preview.isIncognito) IncognitoOnCardSecondary else colors.secondaryText
    val context = LocalContext.current
    val stripUrlScheme = remember {
        runCatching {
            com.samvex.browser.util.UrlDisplayMode.resolve(PreferenceManager.getDefaultSharedPreferences(context)) !=
                com.samvex.browser.util.UrlDisplayMode.FULL
        }.getOrDefault(true)
    }
    val host = remember(preview.url, stripUrlScheme) {
        if (stripUrlScheme) {
            if (preview.url.startsWith("http://", true) || preview.url.startsWith("https://", true)) {
                stripUrlForDisplay(preview.url)
            } else {
                runCatching { Uri.parse(preview.url).host }.getOrNull().orEmpty()
            }
        } else {
            preview.url.takeUnless { isSamvexHomeUrl(it) }.orEmpty()
        }
    }
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier
            .fillMaxWidth()
            .height(TabListRowHeight)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .clip(shape)
            .background(rowBg)
            .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, if (mergeHighlighted) TrayAccent else accentColor, shape) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { if (selectionMode) onToggleSelect() else onOpen() },
                onLongClick = if (longPressDragModifier == null) ({ if (!selectionMode) onEnterSelection() }) else null
            )
            .then(longPressDragModifier ?: Modifier)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(
            visible = selectionMode,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.6f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.6f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SamvexCheckbox(checked = selected, onCheckedChange = { onToggleSelect() }, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
            }
        }
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (preview.isIncognito) Color(0xFF1C1C21) else colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (favicon != null && !preview.isIncognito) {
                Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(20.dp))
            } else {
                Icon(
                    if (preview.isIncognito) SamvexIcons.VisibilityOff else SamvexIcons.Public,
                    contentDescription = null,
                    tint = if (preview.isIncognito) IncognitoAccent else onRowSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (preview.isPinned) {
                    Icon(
                        SamvexIcons.PushPin,
                        contentDescription = stringResource(R.string.tab_pinned),
                        tint = accentColor,
                        modifier = Modifier.padding(end = 4.dp).size(14.dp)
                    )
                }
                Text(
                    preview.title.ifBlank { stringResource(R.string.new_tab) },
                    color = onRow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            if (host.isNotEmpty() || profile != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (profile != null) {
                        Box(Modifier.padding(end = 5.dp).size(8.dp).clip(CircleShape).background(Color(profile.color)))
                    }
                    Text(
                        host.ifEmpty { profile?.name.orEmpty() },
                        color = onRowSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        AnimatedVisibility(visible = !selectionMode, enter = fadeIn(tween(150)), exit = fadeOut(tween(120))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val audio = preview.audio
                if (audio != null && (audio.audible || audio.muted)) {
                    IconButton(onClick = onToggleMute, modifier = Modifier.size(36.dp)) {
                        Icon(
                            if (audio.muted) SamvexIcons.VolumeOff else SamvexIcons.VolumeUp,
                            contentDescription = stringResource(if (audio.muted) R.string.tab_unmute_desc else R.string.tab_mute_desc),
                            tint = if (audio.muted) onRowSecondary else accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (showDragHandle) {
                    Icon(
                        SamvexIcons.DragIndicator,
                        contentDescription = stringResource(R.string.tab_menu_drag_handle_desc),
                        tint = onRowSecondary,
                        modifier = dragHandleModifier.size(36.dp).padding(8.dp)
                    )
                }
                TabPinMenuButton(preview.isPinned, onTogglePin, onRowSecondary, 36.dp, 18.dp)
                IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                    Icon(
                        SamvexIcons.Close,
                        contentDescription = stringResource(R.string.close_tab),
                        tint = onRowSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabPinMenuButton(
    pinned: Boolean,
    onTogglePin: () -> Unit,
    tint: Color,
    buttonSize: Dp,
    iconSize: Dp
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.size(buttonSize)) {
            Icon(
                SamvexIcons.MoreVert,
                contentDescription = stringResource(R.string.tab_menu_more_options),
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
        SamvexDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            ListMenuItem(
                if (pinned) SamvexIcons.PushPin else SamvexIcons.PushPin,
                stringResource(if (pinned) R.string.tab_menu_unpin_tab else R.string.tab_menu_pin_tab),
                checked = false
            ) {
                expanded = false; onTogglePin()
            }
        }
    }
}

internal val TabListRowHeight = 64.dp

@Composable
internal fun SwipeToCloseContainer(
    enabled: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var offset by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    var settleJob by remember { mutableStateOf<Job?>(null) }
    val flingThreshold = with(LocalDensity.current) { 900.dp.toPx() }

    fun settleTo(target: Float, velocity: Float = 0f, onSettled: (() -> Unit)? = null) {
        settleJob?.cancel()
        settleJob = scope.launch {
            animate(
                initialValue = offset,
                targetValue = target,
                initialVelocity = velocity,
                animationSpec = if (target == 0f) spring(dampingRatio = 0.62f, stiffness = 420f) else spring(dampingRatio = 1f, stiffness = 520f)
            ) { value, _ -> offset = value }
            if (onSettled != null) {
                onSettled()
                delay(450)
                offset = 0f
            }
        }
    }

    LaunchedEffect(enabled) {
        if (!enabled && offset != 0f) settleTo(0f)
    }

    val draggableState = rememberDraggableState { delta -> offset += delta }
    Box(
        modifier
            .onSizeChanged { width = it.width }
            .graphicsLayer {
                val progress = if (width > 0) (abs(offset) / width).coerceIn(0f, 1f) else 0f
                translationX = offset
                rotationZ = if (width > 0) (offset / width) * 9f else 0f
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.85f)
                val scale = 1f - 0.08f * progress
                scaleX = scale
                scaleY = scale
                alpha = (1f - progress * 1.1f).coerceIn(0f, 1f)
            }
            .draggable(
                state = draggableState,
                orientation = Orientation.Horizontal,
                enabled = enabled,
                onDragStarted = { settleJob?.cancel() },
                onDragStopped = { velocity ->
                    val direction = if (offset != 0f) sign(offset) else sign(velocity)
                    val flung = abs(velocity) > flingThreshold && sign(velocity) == direction
                    if (width > 0 && direction != 0f && (abs(offset) > width * 0.4f || flung)) {
                        settleTo(direction * width * 1.15f, velocity.coerceIn(-6000f, 6000f), onClose)
                    } else {
                        settleTo(0f)
                    }
                }
            )
    ) {
        content()
    }
}

@Composable
private fun rememberTabProfile(preview: TabPreview): BrowserProfile? {
    val appContext = LocalContext.current
    return remember(preview.profileId) {
        if (preview.profileId == WebProfiles.DEFAULT_ID) null
        else ProfileRepository.get(appContext, preview.profileId)
    }
}

@Composable
private fun rememberTabPressScale(interactionSource: MutableInteractionSource, mergeHighlighted: Boolean): Float {
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> pressed = true
                is PressInteraction.Release, is PressInteraction.Cancel -> pressed = false
            }
        }
    }
    val scale by animateFloatAsState(
        when {
            mergeHighlighted -> 0.9f
            pressed -> 0.95f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f),
        label = "cardPressScale"
    )
    return scale
}

@Composable
private fun rememberTabBorderWidth(isActive: Boolean, mergeHighlighted: Boolean): Dp {
    val width by animateDpAsState(
        when {
            mergeHighlighted -> 3.dp
            isActive -> 2.5.dp
            else -> 0.dp
        },
        label = "cardBorderWidth"
    )
    return width
}

@Composable
internal fun TabMenuSectionHeader(isIncognitoSection: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    Row(
        modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isIncognitoSection) SamvexIcons.VisibilityOff else SamvexIcons.Public,
            contentDescription = null,
            tint = if (isIncognitoSection) IncognitoAccent else colors.secondaryText,
            modifier = Modifier.size(14.dp)
        )
        Text(
            stringResource(if (isIncognitoSection) R.string.tabs_section_incognito else R.string.tabs_section_normal),
            color = if (isIncognitoSection) IncognitoAccent else colors.secondaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
internal fun NewTabButton(text: String, iconRes: ImageVector, modifier: Modifier = Modifier, tonal: Boolean = false, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    val container = if (tonal) colors.onSurface.copy(alpha = 0.08f) else colors.buttonBackground
    val content = if (tonal) colors.onSurface else colors.buttonTextColor
    val iconTint = if (tonal) colors.onSurface else colors.buttonIconTint
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        Icon(iconRes, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
internal fun rememberTabFavicon(tab: TabPreview): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(tab.url, tab.isIncognito) { mutableStateOf<Bitmap?>(null) }
    var sharp by remember(tab.url, tab.isIncognito) {
        mutableStateOf(if (tab.isIncognito) null else SharpFavicon.cached(tab.url))
    }
    LaunchedEffect(tab.url, tab.isIncognito) {
        val faviconUrl = FaviconCache.faviconUrlFor(tab.url)
        if (faviconUrl.isEmpty()) return@LaunchedEffect
        FaviconCache.load(context, faviconUrl, incognito = tab.isIncognito) { bmp -> bitmap = bmp }
    }
    LaunchedEffect(tab.url, tab.isIncognito) {
        if (!tab.isIncognito && sharp == null) sharp = SharpFavicon.load(context, tab.url)
    }
    return SharpFavicon.pick(bitmap, sharp)
}
