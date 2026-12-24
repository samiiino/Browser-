package com.samvex.browser.setup

import com.samvex.browser.ui.icons.SamvexIcons

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.theme.LocalSamvexColors
import com.samvex.browser.util.ignoreErrors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.BreakIterator
import androidx.compose.ui.text.TextStyle
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig

internal data class PageMetrics(val wide: Boolean, val heroHeight: Dp) {
    val align: TextAlign get() = TextAlign.Start
}

internal val LocalSetupEntrance = staticCompositionLocalOf { true }
internal val LocalSetupWide = staticCompositionLocalOf { false }

internal class SetupHaptics(private val feedback: HapticFeedback) {
    fun tick() = feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
    fun click() = feedback.performHapticFeedback(HapticFeedbackType.ContextClick)
    fun confirm() = feedback.performHapticFeedback(HapticFeedbackType.Confirm)
    fun reject() = feedback.performHapticFeedback(HapticFeedbackType.Reject)
    fun toggle(on: Boolean) = feedback.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
}

@Composable
internal fun rememberSetupHaptics(): SetupHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { SetupHaptics(feedback) }
}

@Composable
internal fun rememberEntranceProgress(): Animatable<Float, AnimationVector1D> {
    val entrance = LocalSetupEntrance.current
    return remember { Animatable(if (entrance) 0f else 1f) }
}

@Composable
internal fun Modifier.rise(order: Int): Modifier {
    val progress = rememberEntranceProgress()
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(140L + order * 75L)
            progress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 140f))
        }
    }
    return this.graphicsLayer {
        val v = progress.value
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * 36.dp.toPx()
    }
}

@Composable
internal fun SetupPage(
    metrics: PageMetrics,
    scrollState: ScrollState,
    hero: @Composable (Modifier) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    CompositionLocalProvider(LocalSetupWide provides metrics.wide) {
    if (metrics.wide) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                hero(Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(24.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(vertical = 24.dp),
                    content = content
                )
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            hero(
                Modifier
                    .fillMaxWidth()
                    .height(metrics.heroHeight)
            )
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 16.dp),
                content = content
            )
        }
    }
    }
}

@Composable
internal fun PageHeader(title: String, body: String, metrics: PageMetrics) {
    val colors = LocalSamvexColors.current
    Text(
        text = title,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = colors.onSurface,
        textAlign = metrics.align,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() }
            .rise(0)
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.secondaryText,
        textAlign = metrics.align,
        modifier = Modifier
            .fillMaxWidth()
            .rise(1)
    )
}

@Composable
internal fun SectionTitle(text: String, metrics: PageMetrics, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = colors.secondaryText,
        textAlign = metrics.align,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
internal fun SetupCaptionText(text: String, metrics: PageMetrics, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = LocalSamvexColors.current.secondaryText,
        textAlign = metrics.align,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
    )
}

private fun graphemes(text: String): List<String> {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(text)
    val parts = ArrayList<String>()
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        parts.add(text.substring(start, end))
        start = end
        end = iterator.next()
    }
    return parts
}

private fun isRtlText(text: String): Boolean = text.any {
    val d = Character.getDirectionality(it)
    d == Character.DIRECTIONALITY_RIGHT_TO_LEFT || d == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RevealTitle(text: String, centered: Boolean) {
    val colors = LocalSamvexColors.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val size = when {
            maxWidth < 330.dp -> 36.sp
            maxWidth < 420.dp -> 44.sp
            else -> 54.sp
        }
        val style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = size, lineHeight = size * 1.12f)
        val semanticsModifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = text
                heading()
            }
        if (isRtlText(text)) {
            Text(
                text = text,
                style = style,
                color = colors.onSurface,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                modifier = semanticsModifier.rise(1)
            )
        } else {
            val words = remember(text) { text.split(' ').filter { it.isNotEmpty() }.map { graphemes(it) } }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FlowRow(
                    horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
                    modifier = semanticsModifier
                ) {
                    var order = 0
                    words.forEachIndexed { w, glyphs ->
                        Row {
                            glyphs.forEach { glyph ->
                                RevealGlyph(glyph, order++, style)
                            }
                            if (w < words.lastIndex) RevealGlyph(" ", order, style)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RevealGlyph(glyph: String, order: Int, style: TextStyle) {
    val colors = LocalSamvexColors.current
    val progress = rememberEntranceProgress()
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(260L + order * 70L)
            progress.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 170f))
        }
    }
    Text(
        text = glyph,
        style = style,
        color = colors.onSurface,
        modifier = Modifier.graphicsLayer {
            val v = progress.value
            alpha = v.coerceIn(0f, 1f)
            translationY = (1f - v) * 48.dp.toPx()
        }
    )
}

@Composable
internal fun IconTile(icon: ImageVector, selected: Boolean = false, size: Dp = 42.dp) {
    val colors = LocalSamvexColors.current
    val container by animateColorAsState(if (selected) colors.primary else colors.onSurface.copy(alpha = 0.08f), label = "icon_tile_bg")
    val tint by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "icon_tile_tint")
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.31f))
            .background(container)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.52f))
    }
}

@Composable
internal fun FeatureRow(icon: ImageVector, title: String, body: String, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.onSurface, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }
    }
}

@Composable
internal fun SetupToggleCard(
    icon: ImageVector,
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSamvexColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.cardBackground)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(start = 18.dp, top = 14.dp, bottom = 14.dp, end = 16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.onSurface.copy(alpha = 0.9f), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }
        Spacer(Modifier.width(10.dp))
        SamvexSwitch(checked = checked)
    }
}

@Composable
internal fun ChoiceCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit
) {
    val colors = LocalSamvexColors.current
    val container by animateColorAsState(
        if (selected) colors.onSurface.copy(alpha = 0.14f) else colors.cardBackground,
        label = "choice_card_bg"
    )
    val lift by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 300f), label = "choice_card_lift")
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = 1f + 0.03f * lift
                scaleY = 1f + 0.03f * lift
            }
            .clip(RoundedCornerShape(20.dp))
            .background(container)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp)
        ) {
            preview()
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colors.onSurface else colors.secondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(20.dp)
                .graphicsLayer {
                    scaleX = lift
                    scaleY = lift
                    alpha = lift.coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(colors.primary)
        ) {
            Icon(SamvexIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
internal fun SetupActionButton(
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    dimmed: Boolean = false,
    iconAtEnd: Boolean = false,
    minHeight: Dp = 48.dp
) {
    val colors = LocalSamvexColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "button_press")
    val container by animateColorAsState(
        when {
            primary && dimmed -> colors.primary.copy(alpha = 0.38f)
            primary -> colors.primary
            else -> colors.cardBackground
        },
        label = "button_container"
    )
    val content by animateColorAsState(if (primary) colors.onPrimary else colors.onSurface, label = "button_content")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = minHeight)
            .clip(CircleShape)
            .background(container)
            .then(if (primary) Modifier else Modifier.border(1.dp, colors.divider, CircleShape))
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        if (icon != null && !iconAtEnd) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (icon != null && iconAtEnd) {
            Spacer(Modifier.width(8.dp))
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        }
    }
}

