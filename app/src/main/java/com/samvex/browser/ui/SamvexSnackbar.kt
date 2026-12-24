package com.samvex.browser.ui

import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.samvex.browser.ui.theme.LocalSamvexColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Icon
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.samvex.browser.R
import com.samvex.browser.ui.icons.SamvexIcons
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityManager

interface SnackbarHostActivity {
    val snackbarHostState: SnackbarHostState
}

const val UNDO_SNACKBAR_TIMEOUT_MS = 3000L

private fun Any.recommendedSnackbarTimeout(timeoutMs: Long): Long {
    val context = this as? Context ?: return timeoutMs
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return timeoutMs
    val manager = context.getSystemService(AccessibilityManager::class.java) ?: return timeoutMs
    return manager.getRecommendedTimeoutMillis(
        timeoutMs.toInt(),
        AccessibilityManager.FLAG_CONTENT_TEXT or AccessibilityManager.FLAG_CONTENT_CONTROLS
    ).toLong()
}

fun <T> T.showSamvexSnackbar(
    message: String,
    actionLabel: String? = null,
    timeoutMs: Long? = null,
    onAction: (() -> Unit)? = null
) where T : SnackbarHostActivity, T : LifecycleOwner {
    val startContext = this as? Context
    if (startContext != null && actionLabel != null && actionLabel == startContext.getString(R.string.download_started_view_action)) {
        val startPrefix = startContext.getString(R.string.toast_downloading, "")
        if (startPrefix.isNotBlank() && message.startsWith(startPrefix)) {
            com.samvex.browser.downloads.SamvexDownloadToast.start(message.removePrefix(startPrefix))
            return
        }
    }
    lifecycleScope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val timeout = timeoutMs?.let { ms ->
            val effective = recommendedSnackbarTimeout(ms)
            launch {
                delay(effective)
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        }
        val duration = if (timeoutMs != null) SnackbarDuration.Indefinite else SnackbarDuration.Long
        val ctx = this@showSamvexSnackbar as? Context
        val result = if (ctx != null && actionLabel != null && actionLabel == ctx.getString(R.string.download_started_view_action)) {
            val prefix = ctx.getString(R.string.toast_downloading, "")
            snackbarHostState.showSnackbar(
                SamvexDownloadSnackbarVisuals(
                    message = message,
                    subtitle = if (prefix.isNotBlank() && message.startsWith(prefix)) ctx.getString(R.string.download_toast_subtitle) else null,
                    actionLabel = ctx.getString(R.string.download_toast_details),
                    duration = duration
                )
            )
        } else {
            snackbarHostState.showSnackbar(message = message, actionLabel = actionLabel, duration = duration)
        }
        timeout?.cancel()
        if (result == SnackbarResult.ActionPerformed) onAction?.invoke()
    }
}

class SamvexDownloadSnackbarVisuals(
    override val message: String,
    val subtitle: String?,
    override val actionLabel: String,
    override val duration: SnackbarDuration
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
}

class SamvexDestinationSnackbarVisuals(
    override val message: String,
    val destination: String,
    override val actionLabel: String
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite
}

class SamvexTwoActionSnackbarVisuals(
    override val message: String,
    override val actionLabel: String,
    val secondaryActionLabel: String,
    val onSecondaryAction: () -> Unit
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite
}

fun <T> T.showSamvexTwoActionSnackbar(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    secondaryActionLabel: String,
    onSecondaryAction: () -> Unit
) where T : SnackbarHostActivity, T : LifecycleOwner {
    lifecycleScope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val timeout = launch {
            delay(recommendedSnackbarTimeout(UNDO_SNACKBAR_TIMEOUT_MS))
            snackbarHostState.currentSnackbarData?.dismiss()
        }
        val result = snackbarHostState.showSnackbar(
            SamvexTwoActionSnackbarVisuals(message, actionLabel, secondaryActionLabel, onSecondaryAction)
        )
        timeout.cancel()
        if (result == SnackbarResult.ActionPerformed) onAction()
    }
}

private const val DESTINATION_SNACKBAR_TIMEOUT_MS = 3000L

fun <T> T.showSamvexDestinationSnackbar(
    message: String,
    destination: String,
    actionLabel: String,
    onAction: () -> Unit
) where T : SnackbarHostActivity, T : LifecycleOwner {
    lifecycleScope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val timeout = launch {
            delay(DESTINATION_SNACKBAR_TIMEOUT_MS)
            snackbarHostState.currentSnackbarData?.dismiss()
        }
        val result = snackbarHostState.showSnackbar(
            SamvexDestinationSnackbarVisuals(message, destination, actionLabel)
        )
        timeout.cancel()
        if (result == SnackbarResult.ActionPerformed) onAction()
    }
}

@Composable
private fun SwipeToDismissSnackbar(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    val flingVelocityPx = with(LocalDensity.current) { 500.dp.toPx() }
    Box(
        modifier = Modifier
            .onSizeChanged { widthPx = it.width.toFloat() }
            .graphicsLayer {
                translationX = offsetX
                alpha = if (widthPx > 0f) (1f - abs(offsetX) / widthPx).coerceIn(0f, 1f) else 1f
            }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta -> offsetX += delta },
                onDragStopped = { velocity ->
                    val shouldDismiss = abs(offsetX) > widthPx * 0.35f ||
                        (abs(velocity) > flingVelocityPx && velocity * offsetX > 0f)
                    if (shouldDismiss) {
                        val target = if (offsetX >= 0f) widthPx else -widthPx
                        try {
                            animate(offsetX, target, animationSpec = tween(150)) { value, _ -> offsetX = value }
                        } finally {
                            onDismiss()
                        }
                    } else {
                        animate(offsetX, 0f, animationSpec = spring()) { value, _ -> offsetX = value }
                    }
                }
            )
    ) {
        content()
    }
}

@Composable
fun SamvexSnackbarHost(hostState: SnackbarHostState, bottomOffsetPx: Int = 0) {
    val colors = LocalSamvexColors.current
    val toastShape = RoundedCornerShape(22.dp)
    val toastModifier = Modifier
        .widthIn(max = 560.dp)
        .shadow(12.dp, toastShape)
    val lift = with(LocalDensity.current) { bottomOffsetPx.toDp() }
    val liveToast by com.samvex.browser.downloads.SamvexDownloadToast.state.collectAsState()
    var lastLiveToast by remember { mutableStateOf<com.samvex.browser.downloads.DownloadToastState?>(null) }
    SideEffect { if (liveToast != null) lastLiveToast = liveToast }
    val onDownloadsPage = androidx.compose.ui.platform.LocalContext.current is com.samvex.browser.downloads.DownloadsActivity
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (bottomOffsetPx > 0) Modifier else Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = if (bottomOffsetPx > 0) lift + 12.dp else 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = liveToast != null && !onDownloadsPage,
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars),
            enter = androidx.compose.animation.slideInVertically { -it } + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.slideOutVertically { -it } + androidx.compose.animation.fadeOut()
        ) {
            (liveToast ?: lastLiveToast)?.let { LiveDownloadToast(it, toastModifier.fillMaxWidth(), toastShape) }
        }
        val current = hostState.currentSnackbarData
        var lastTop by remember { mutableStateOf(false) }
        val atTop = if (current != null) current.visuals is SamvexDownloadSnackbarVisuals else lastTop
        SideEffect { lastTop = atTop }
        SnackbarHost(
            hostState,
            modifier = if (atTop) Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars)
            else Modifier.align(Alignment.BottomCenter)
        ) { data ->
            val visuals = data.visuals
            SwipeToDismissSnackbar(onDismiss = { data.dismiss() }) {
                if (visuals is SamvexDownloadSnackbarVisuals) {
                    Row(
                        modifier = toastModifier
                            .fillMaxWidth()
                            .background(colors.popupBackground, toastShape)
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(SamvexIcons.Download, contentDescription = null, tint = colors.popupText.copy(alpha = 0.55f), modifier = Modifier.size(26.dp))
                        Column(Modifier.weight(1f).padding(start = 16.dp, end = 8.dp)) {
                            Text(visuals.message, color = colors.popupText, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (visuals.subtitle != null) {
                                Text(visuals.subtitle, color = colors.popupText.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        TextButton(onClick = { data.performAction() }) {
                            Text(visuals.actionLabel, color = Color(0xFF6C93FF), fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        }
                    }
                } else if (visuals is SamvexDestinationSnackbarVisuals) {
                    Snackbar(
                        action = {
                            TextButton(onClick = { data.performAction() }) {
                                Text(visuals.actionLabel, color = colors.primary, fontWeight = FontWeight.Medium)
                            }
                        },
                        modifier = toastModifier,
                        shape = toastShape,
                        containerColor = colors.popupBackground,
                        contentColor = colors.popupText
                    ) {
                        Column {
                            Text(visuals.message, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                visuals.destination,
                                color = colors.primary,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else if (visuals is SamvexTwoActionSnackbarVisuals) {
                    Snackbar(
                        action = {
                            Row {
                                TextButton(onClick = { data.dismiss(); visuals.onSecondaryAction() }) {
                                    Text(visuals.secondaryActionLabel, color = colors.primary, fontWeight = FontWeight.Medium)
                                }
                                TextButton(onClick = { data.performAction() }) {
                                    Text(visuals.actionLabel, color = colors.primary, fontWeight = FontWeight.Medium)
                                }
                            }
                        },
                        modifier = toastModifier,
                        shape = toastShape,
                        containerColor = colors.popupBackground,
                        contentColor = colors.popupText
                    ) {
                        Text(visuals.message, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                } else {
                    Snackbar(
                        snackbarData = data,
                        modifier = toastModifier,
                        shape = toastShape,
                        containerColor = colors.popupBackground,
                        contentColor = colors.popupText,
                        actionColor = colors.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveDownloadToast(state: com.samvex.browser.downloads.DownloadToastState, modifier: Modifier, shape: RoundedCornerShape) {
    val colors = LocalSamvexColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val accent = Color(0xFF6C93FF)
    val title: String
    val subtitle: String
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    when (state) {
        is com.samvex.browser.downloads.DownloadToastState.Active -> {
            title = when {
                state.count > 1 -> androidx.compose.ui.res.pluralStringResource(R.plurals.download_toast_active_many, state.count, state.count)
                !state.name.isNullOrBlank() -> androidx.compose.ui.res.stringResource(R.string.toast_downloading, state.name)
                else -> androidx.compose.ui.res.stringResource(R.string.downloading)
            }
            subtitle = androidx.compose.ui.res.stringResource(R.string.download_toast_subtitle)
            icon = SamvexIcons.Download
        }
        is com.samvex.browser.downloads.DownloadToastState.Complete -> {
            title = androidx.compose.ui.res.stringResource(R.string.download_toast_complete)
            subtitle = if (state.remaining > 0) androidx.compose.ui.res.stringResource(R.string.download_toast_remaining, state.remaining) else state.name
            icon = SamvexIcons.CheckCircle
        }
        is com.samvex.browser.downloads.DownloadToastState.Failed -> {
            title = androidx.compose.ui.res.stringResource(R.string.download_toast_failed)
            subtitle = if (state.remaining > 0) androidx.compose.ui.res.stringResource(R.string.download_toast_remaining, state.remaining) else state.name
            icon = SamvexIcons.ErrorOutline
        }
    }
    var drag by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    Row(
        modifier = modifier
            .graphicsLayer {
                translationX = drag.x
                translationY = drag.y.coerceAtMost(0f)
                alpha = (1f - (kotlin.math.abs(drag.x) / 600f + kotlin.math.abs(drag.y) / 300f)).coerceIn(0.2f, 1f)
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(drag.x) > 120.dp.toPx() || drag.y < -50.dp.toPx()) {
                            com.samvex.browser.downloads.SamvexDownloadToast.dismiss()
                        }
                        drag = androidx.compose.ui.geometry.Offset.Zero
                    },
                    onDragCancel = { drag = androidx.compose.ui.geometry.Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        drag += amount
                    }
                )
            }
            .background(colors.popupBackground, shape)
            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (state is com.samvex.browser.downloads.DownloadToastState.Active) colors.popupText.copy(alpha = 0.55f) else accent,
            modifier = Modifier.size(26.dp)
        )
        Column(Modifier.weight(1f).padding(start = 16.dp, end = 8.dp)) {
            Text(title, color = colors.popupText, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = colors.popupText.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        TextButton(onClick = {
            com.samvex.browser.downloads.SamvexDownloadToast.dismiss()
            com.samvex.browser.downloads.DownloadsActivity.open(context)
        }) {
            Text(androidx.compose.ui.res.stringResource(R.string.download_toast_details), color = accent, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        }
    }
}
