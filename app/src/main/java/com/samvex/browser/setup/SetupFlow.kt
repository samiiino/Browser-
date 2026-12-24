package com.samvex.browser.setup

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.browser.BuiltInSearchEngine
import com.samvex.browser.browser.toolbar.ToolbarPrefs
import com.samvex.browser.settings.lookandfeel.LanguageSelectorDialog
import com.samvex.browser.settings.lookandfeel.languageSummaryText
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.CustomSearchEngineDialog
import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.listscreen.ConfirmDialogConfig
import com.samvex.browser.util.ignoreErrors
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LEVEL_CUSTOM = 3

private fun shieldLevel(s: SetupUiState): Int {
    val base = s.httpsOnly && s.blockThirdPartyCookies && s.stripTrackingParams &&
        s.globalPrivacyControl && s.doNotTrack && s.adBlock && s.incognitoKeyboard
    if (!base) return LEVEL_CUSTOM
    return when {
        !s.webRtcProtection && !s.clearOnExit && !s.screenshotBlocking -> 0
        s.webRtcProtection && !s.clearOnExit && !s.screenshotBlocking -> 1
        s.webRtcProtection && s.clearOnExit && s.screenshotBlocking -> 2
        else -> LEVEL_CUSTOM
    }
}

private fun applyShieldLevel(s: SetupUiState, level: Int) {
    s.httpsOnly = true
    s.blockThirdPartyCookies = true
    s.stripTrackingParams = true
    s.globalPrivacyControl = true
    s.doNotTrack = true
    s.adBlock = true
    s.incognitoKeyboard = true
    s.webRtcProtection = level >= 1
    s.clearOnExit = level >= 2
    s.screenshotBlocking = level >= 2
}

@Composable
fun SetupScreen(activity: SetupActivity, state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val haptics = rememberSetupHaptics()
    val scope = rememberCoroutineScope()
    val steps = state.steps
    val step = state.step
    val notifSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val go: (Int) -> Unit = { target ->
        val next = target.coerceIn(0, steps.lastIndex)
        if (next != state.index) {
            haptics.click()
            state.animateEntrance = true
            state.index = next
        }
    }
    val goNext: () -> Unit = { go(state.index + 1) }
    BackHandler(enabled = state.index > 0) { go(state.index - 1) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        activity.markNotificationsAsked()
        state.notificationsGranted = granted
        if (granted) haptics.confirm()
    }

    val googleTitle = stringResource(R.string.google_warning_title)
    val googleMessage = stringResource(R.string.google_warning_message)
    val googlePositive = stringResource(R.string.use_google_anyway)
    val googleNegative = stringResource(R.string.choose_another)

    val accessDone = (!notifSupported || state.notificationsGranted) && state.isDefaultBrowser
    val nextLabel = stringResource(
        when (step) {
            SetupStep.WELCOME -> R.string.fx_btn_start
            SetupStep.RESTORE -> R.string.fx_btn_fresh
            SetupStep.ACCESS -> if (accessDone) R.string.fx_btn_continue else R.string.fx_btn_skip
            SetupStep.DONE -> R.string.fx_btn_finish
            else -> R.string.fx_btn_continue
        }
    )
    val nextEnabled = step != SetupStep.WELCOME || state.consentChecked
    val onNext: () -> Unit = {
        when (step) {
            SetupStep.WELCOME -> if (state.consentChecked) goNext() else {
                haptics.reject()
                state.consentNudge++
            }
            SetupStep.SEARCH -> if (state.engine == "google") {
                state.confirmDialogConfig = ConfirmDialogConfig(
                    title = googleTitle,
                    message = googleMessage,
                    positiveLabel = googlePositive,
                    onPositive = { goNext() },
                    negativeLabel = googleNegative
                )
            } else goNext()
            SetupStep.ACCESS -> {
                activity.markNotificationsAsked()
                goNext()
            }
            SetupStep.DONE -> {
                haptics.confirm()
                activity.finishSetup()
            }
            else -> goNext()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            FxTopBar(state.index, steps)
            AnimatedContent(
                targetState = state.index,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    val enter = fadeIn(tween(320, delayMillis = 110)) +
                        slideInVertically(spring(dampingRatio = 0.9f, stiffness = 320f)) { dir * it / 10 } +
                        scaleIn(tween(380), initialScale = 0.97f)
                    val exit = fadeOut(tween(150)) + slideOutVertically(tween(240)) { -dir * it / 14 }
                    (enter togetherWith exit).using(SizeTransform(clip = false))
                },
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "fx_page"
            ) { target ->
                val page = steps[target.coerceIn(0, steps.lastIndex)]
                androidx.compose.runtime.CompositionLocalProvider(LocalSetupEntrance provides state.animateEntrance) {
                    when (page) {
                        SetupStep.WELCOME -> FxWelcome(activity, state)
                        SetupStep.RESTORE -> SetupRestorePage(activity, onRestoreComplete = { activity.restartAppAfterRestore() }) { start ->
                            FxRestore(state, start)
                        }
                        SetupStep.LOOK -> FxLook(activity, state)
                        SetupStep.LAYOUT -> FxLayout(state)
                        SetupStep.SEARCH -> FxSearch(state)
                        SetupStep.SHIELD -> FxShield(state)
                        SetupStep.ACCESS -> FxAccess(
                            state = state,
                            notifSupported = notifSupported,
                            onAllowNotifications = {
                                haptics.click()
                                if (notifSupported) ignoreErrors { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                            },
                            onSetDefault = {
                                haptics.click()
                                activity.requestDefaultBrowser()
                            }
                        )
                        SetupStep.DONE -> FxDone(state)
                    }
                }
            }
            FxDock(
                showBack = state.index > 0 && step != SetupStep.DONE,
                label = nextLabel,
                enabled = nextEnabled,
                finish = step == SetupStep.DONE,
                onBack = { go(state.index - 1) },
                onNext = onNext
            )
        }
    }
}

// ───────────────────────── chrome ─────────────────────────

@Composable
private fun stepName(step: SetupStep): String = stringResource(
    when (step) {
        SetupStep.WELCOME -> R.string.fx_name_welcome
        SetupStep.RESTORE -> R.string.fx_name_restore
        SetupStep.LOOK -> R.string.fx_name_look
        SetupStep.LAYOUT -> R.string.fx_name_layout
        SetupStep.SEARCH -> R.string.fx_name_search
        SetupStep.SHIELD -> R.string.fx_name_shield
        SetupStep.ACCESS -> R.string.fx_name_access
        SetupStep.DONE -> R.string.fx_name_done
    }
)

@Composable
private fun FxTopBar(index: Int, steps: List<SetupStep>) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    Column(
        Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 14.dp, bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInVertically(spring(stiffness = 420f)) { dir * it } + fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(200)) { -dir * it } + fadeOut(tween(120)))
                },
                label = "fx_counter"
            ) { i ->
                Text(
                    stringResource(R.string.fx_step_counter, i + 1),
                    color = colors.onSurface, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp
                )
            }
            Text(
                stringResource(R.string.fx_step_total, steps.size),
                color = colors.secondaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Crossfade(targetState = steps[index.coerceIn(0, steps.lastIndex)], label = "fx_name") { s ->
                Text(
                    stepName(s).uppercase(),
                    color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            steps.indices.forEach { i ->
                val fill by animateFloatAsState(if (i <= index) 1f else 0f, tween(420), label = "fx_seg")
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.onSurface.copy(alpha = 0.12f))
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun FxDock(
    showBack: Boolean,
    label: String,
    enabled: Boolean,
    finish: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = 0.55f, stiffness = 600f), label = "fx_press")
    val container by animateColorAsState(if (enabled) colors.primary else colors.primary.copy(alpha = 0.3f), tween(250), label = "fx_btn_bg")
    val backLabel = stringResource(R.string.back)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(colors.cardBackground)
                .border(1.dp, colors.divider, RoundedCornerShape(36.dp))
                .padding(8.dp)
        ) {
            AnimatedVisibility(
                visible = showBack,
                enter = expandHorizontally(spring(stiffness = 400f)) + fadeIn(),
                exit = shrinkHorizontally(tween(200)) + fadeOut(tween(120))
            ) {
                Row {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.08f))
                            .clickable(role = Role.Button, onClickLabel = backLabel, onClick = onBack)
                    ) {
                        Icon(SamvexIcons.ArrowBack, contentDescription = backLabel, tint = colors.onSurface, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(container)
                    .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onNext)
            ) {
                AnimatedContent(
                    targetState = label,
                    transitionSpec = { (fadeIn(tween(200, 60)) + slideInVertically { it / 3 }) togetherWith (fadeOut(tween(100)) + slideOutVertically { -it / 3 }) },
                    label = "fx_btn_label"
                ) { text ->
                    Text(text, color = colors.onPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(Modifier.width(10.dp))
                Icon(
                    if (finish) SamvexIcons.Explore else SamvexIcons.ArrowForward,
                    contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FxOrb(icon: ImageVector) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val transition = rememberInfiniteTransition(label = "fx_orb")
    val pulse by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart), label = "fx_pulse"
    )
    val ring = colors.primary
    Box(Modifier.size(92.dp).rise(0), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val base = size.minDimension / 2f
            drawCircle(
                color = ring.copy(alpha = (1f - pulse) * 0.4f),
                radius = base * (0.72f + 0.28f * pulse),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(colors.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
private fun FxPage(
    step: SetupStep,
    state: SetupUiState,
    icon: ImageVector?,
    title: String,
    body: String,
    eyebrow: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(state.scrollState(step))
                .padding(horizontal = 24.dp)
                .padding(top = 18.dp, bottom = 12.dp)
        ) {
            if (icon != null) {
                FxOrb(icon)
                Spacer(Modifier.height(18.dp))
            }
            if (eyebrow != null) {
                Text(
                    eyebrow.uppercase(), color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp,
                    modifier = Modifier.rise(1)
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                title, color = colors.onSurface, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.rise(1)
            )
            Spacer(Modifier.height(10.dp))
            Text(body, color = colors.secondaryText, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.rise(2))
            Spacer(Modifier.height(24.dp))
            content()
        }
    }
}

// ───────────────────────── shared pieces ─────────────────────────

@Composable
private fun FxLabel(text: String, modifier: Modifier = Modifier) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    Text(
        text.uppercase(), color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
        modifier = modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun FxIconBadge(icon: ImageVector, on: Boolean = false, size: Dp = 42.dp) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val bg by animateColorAsState(if (on) colors.primary else colors.onSurface.copy(alpha = 0.08f), label = "fx_badge_bg")
    val tint by animateColorAsState(if (on) colors.onPrimary else colors.onSurface, label = "fx_badge_tint")
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.34f)).background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun FxToggleRow(
    icon: ImageVector,
    title: String,
    desc: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.cardBackground)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(14.dp)
    ) {
        FxIconBadge(icon, on = checked)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        SamvexSwitch(checked = checked)
    }
}

@Composable
private fun FxSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.cardBackground)
            .padding(4.dp)
    ) {
        val segment = maxWidth / options.size
        val x by animateDpAsState(segment * selected.coerceAtLeast(0), spring(dampingRatio = 0.8f, stiffness = 380f), label = "fx_seg_x")
        val alpha by animateFloatAsState(if (selected >= 0) 1f else 0f, tween(200), label = "fx_seg_alpha")
        Box(
            Modifier
                .offset(x = x)
                .width(segment)
                .height(46.dp)
                .graphicsLayer { this.alpha = alpha }
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primary)
        )
        Row {
            options.forEachIndexed { i, label ->
                val on = i == selected
                val tint by animateColorAsState(if (on) colors.onPrimary else colors.secondaryText, label = "fx_seg_tint")
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .selectable(selected = on, role = Role.Tab, onClick = { onSelect(i) }),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun FxSelectTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val lift by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.55f, stiffness = 320f), label = "fx_tile_lift")
    val stroke by animateColorAsState(if (selected) colors.primary else colors.divider, tween(220), label = "fx_tile_stroke")
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .graphicsLayer {
                val s = 1f + 0.035f * lift
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(colors.cardBackground)
            .border(if (selected) 2.dp else 1.dp, stroke, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            content = content
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(20.dp)
                .graphicsLayer {
                    scaleX = lift
                    scaleY = lift
                    alpha = lift.coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(SamvexIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(13.dp))
        }
    }
}

// ───────────────────────── pages ─────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FxWelcome(activity: SetupActivity, state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val haptics = rememberSetupHaptics()
    var languageOpen by remember { mutableStateOf(false) }
    if (languageOpen) {
        LanguageSelectorDialog(
            current = state.language,
            onSelect = {
                languageOpen = false
                activity.selectLanguage(it)
            },
            onDismiss = { languageOpen = false }
        )
    }
    val chips = listOf(
        SamvexIcons.Download to R.string.fx_chip_downloads,
        SamvexIcons.Block to R.string.fx_chip_adblock,
        SamvexIcons.OndemandVideo to R.string.fx_chip_grabber,
        SamvexIcons.Shield to R.string.fx_chip_private,
        SamvexIcons.Lock to R.string.fx_chip_https
    )
    FxPage(
        step = SetupStep.WELCOME,
        state = state,
        icon = SamvexIcons.Public,
        eyebrow = stringResource(R.string.fx_welcome_eyebrow),
        title = stringResource(R.string.app_name),
        body = stringResource(R.string.fx_welcome_body)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chips.forEachIndexed { i, (icon, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .rise(3 + i)
                        .clip(CircleShape)
                        .background(colors.cardBackground)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(stringResource(label), color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .rise(8)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBackground)
                .clickable(role = Role.Button) { languageOpen = true }
                .padding(14.dp)
        ) {
            FxIconBadge(SamvexIcons.Language)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.pref_language_title), color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(languageSummaryText(state.language), color = colors.secondaryText, fontSize = 13.sp)
            }
            Icon(SamvexIcons.KeyboardArrowRight, contentDescription = null, tint = colors.secondaryText)
        }
        Spacer(Modifier.height(10.dp))
        FxConsent(activity, state, haptics, Modifier.rise(9))
    }
}

@Composable
private fun FxConsent(activity: SetupActivity, state: SetupUiState, haptics: SetupHaptics, modifier: Modifier) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val shake = remember { Animatable(1f) }
    LaunchedEffect(state.consentNudge) {
        if (state.consentNudge > 0) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(520, easing = LinearEasing))
        }
    }
    val checked = state.consentChecked
    val stroke by animateColorAsState(
        when {
            checked -> colors.primary
            shake.value < 1f -> colors.colorError
            else -> colors.divider
        },
        label = "fx_consent_stroke"
    )
    val fill by animateFloatAsState(if (checked) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 420f), label = "fx_consent_fill")
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .graphicsLayer { translationX = sin(shake.value * PI.toFloat() * 6f) * (1f - shake.value) * 14.dp.toPx() }
            .fillMaxWidth()
            .clip(shape)
            .border(if (checked) 2.dp else 1.dp, stroke, shape)
            .background(colors.cardBackground)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Checkbox) {
                    haptics.toggle(it)
                    state.consentChecked = it
                }
                .padding(14.dp)
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (checked) colors.primary else colors.secondaryText.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            scaleX = fill
                            scaleY = fill
                        }
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(SamvexIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(stringResource(R.string.fx_consent_text), color = colors.onSurface, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
        }
        Row(Modifier.padding(start = 56.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Text(
                stringResource(R.string.document_viewer_privacy_policy_title),
                color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(role = Role.Button) { activity.openPrivacyPolicy() }
            )
            Text(
                stringResource(R.string.document_viewer_terms_title),
                color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(role = Role.Button) { activity.openTerms() }
            )
        }
    }
}

@Composable
private fun FxRestore(state: SetupUiState, startRestore: () -> Unit) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    FxPage(
        step = SetupStep.RESTORE,
        state = state,
        icon = SamvexIcons.Restore,
        title = stringResource(R.string.fx_restore_title),
        body = stringResource(R.string.fx_restore_body)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .rise(3)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(colors.cardBackground)
                .border(1.dp, colors.divider, RoundedCornerShape(26.dp))
                .clickable(role = Role.Button, onClick = startRestore)
                .padding(18.dp)
        ) {
            FxIconBadge(SamvexIcons.SettingsBackupRestore, on = true, size = 52.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.fx_restore_import), color = colors.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fx_restore_import_desc), color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Icon(SamvexIcons.KeyboardArrowRight, contentDescription = null, tint = colors.secondaryText)
        }
    }
}

@Composable
private fun FxThemeMock(bg: Color, bar: Color, line: Color, accent: Color, modifier: Modifier = Modifier) {
    Box(modifier.background(bg)) {
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 10.dp, end = 10.dp)
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(bar)
        )
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(8.dp)).background(bar))
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(line))
            Box(Modifier.fillMaxWidth(0.65f).height(5.dp).clip(CircleShape).background(line))
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 9.dp)
                .size(width = 22.dp, height = 7.dp)
                .clip(CircleShape)
                .background(accent)
        )
    }
}

@Composable
private fun FxLook(activity: SetupActivity, state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val haptics = rememberSetupHaptics()
    val options = listOf(
        Triple("system", R.string.theme_system, SamvexIcons.BrightnessAuto),
        Triple("light", R.string.theme_light, SamvexIcons.LightMode),
        Triple("dark", R.string.theme_dark, SamvexIcons.DarkMode)
    )
    val lightBg = Color(0xFFF3F3F3)
    val lightBar = Color(0xFFFFFFFF)
    val lightLine = Color(0xFFD2D2D2)
    val darkBg = Color(0xFF101010)
    val darkBar = Color(0xFF262626)
    val darkLine = Color(0xFF3A3A3A)
    FxPage(
        step = SetupStep.LOOK,
        state = state,
        icon = SamvexIcons.Palette,
        title = stringResource(R.string.fx_look_title),
        body = stringResource(R.string.fx_look_body)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().rise(3)) {
            options.forEach { (key, label, icon) ->
                val selected = state.theme == key
                FxSelectTile(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            haptics.tick()
                            activity.selectTheme(key)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Box(Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(14.dp))) {
                        when (key) {
                            "light" -> FxThemeMock(lightBg, lightBar, lightLine, Color(0xFF111111), Modifier.matchParentSize())
                            "dark" -> FxThemeMock(darkBg, darkBar, darkLine, Color(0xFFF2F2F2), Modifier.matchParentSize())
                            else -> {
                                FxThemeMock(lightBg, lightBar, lightLine, Color(0xFF111111), Modifier.matchParentSize())
                                FxThemeMock(
                                    darkBg, darkBar, darkLine, Color(0xFFF2F2F2),
                                    Modifier.matchParentSize().drawWithContent {
                                        clipRect(left = size.width / 2f) { this@drawWithContent.drawContent() }
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, tint = if (selected) colors.onSurface else colors.secondaryText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(label),
                            color = if (selected) colors.onSurface else colors.secondaryText,
                            fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FxPhoneMock(position: String, selected: Boolean) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val bar by animateColorAsState(if (selected) colors.primary else colors.onSurface.copy(alpha = 0.35f), label = "fx_phone_bar")
    val shape = RoundedCornerShape(11.dp)
    Box(
        Modifier
            .size(width = 46.dp, height = 76.dp)
            .clip(shape)
            .border(1.5.dp, colors.onSurface.copy(alpha = 0.25f), shape)
    ) {
        if (position != "bottom") {
            Box(Modifier.align(Alignment.TopCenter).padding(5.dp).fillMaxWidth().height(9.dp).clip(CircleShape).background(bar))
        }
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(3) {
                Box(
                    Modifier
                        .fillMaxWidth(if (it == 2) 0.6f else 1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(colors.onSurface.copy(alpha = 0.15f))
                )
            }
        }
        when (position) {
            "bottom" -> Box(Modifier.align(Alignment.BottomCenter).padding(5.dp).fillMaxWidth().height(9.dp).clip(CircleShape).background(bar))
            "split" -> Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(4) { Box(Modifier.size(5.dp).clip(CircleShape).background(bar)) }
            }
        }
    }
}

@Composable
private fun FxLayout(state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val haptics = rememberSetupHaptics()
    val hideOnScroll = state.scrollHideMode != "off"
    val positions = listOf(
        Triple("top", R.string.address_bar_position_top, R.string.address_bar_position_top_desc),
        Triple("bottom", R.string.address_bar_position_bottom, R.string.address_bar_position_bottom_desc),
        Triple("split", R.string.address_bar_position_split, R.string.address_bar_position_split_desc)
    )
    val menus = listOf("popup" to R.string.menu_style_popup, "bottom_sheet" to R.string.menu_style_bottom_sheet)
    FxPage(
        step = SetupStep.LAYOUT,
        state = state,
        icon = SamvexIcons.Tune,
        title = stringResource(R.string.fx_layout_title),
        body = stringResource(R.string.fx_layout_body)
    ) {
        FxLabel(stringResource(R.string.fx_layout_bar), Modifier.rise(3))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().rise(3)) {
            positions.forEach { (key, title, _) ->
                val selected = state.addressBarPosition == key
                FxSelectTile(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            haptics.tick()
                            state.addressBarPosition = key
                            state.scrollHideMode = if (hideOnScroll) ToolbarPrefs.fullScrollHideMode(key) else "off"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    FxPhoneMock(key, selected)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(title),
                        color = if (selected) colors.onSurface else colors.secondaryText,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1
                    )
                }
            }
        }
        Crossfade(targetState = state.addressBarPosition, label = "fx_bar_desc", modifier = Modifier.padding(top = 10.dp).rise(3)) { key ->
            positions.firstOrNull { it.first == key }?.let {
                Text(stringResource(it.third), color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        FxLabel(stringResource(R.string.fx_layout_menu), Modifier.rise(4))
        FxSegmented(
            options = menus.map { stringResource(it.second) },
            selected = menus.indexOfFirst { it.first == state.menuStyle },
            onSelect = {
                if (state.menuStyle != menus[it].first) {
                    haptics.tick()
                    state.menuStyle = menus[it].first
                }
            },
            modifier = Modifier.rise(4)
        )
        Spacer(Modifier.height(22.dp))
        FxToggleRow(
            icon = SamvexIcons.UnfoldLess,
            title = stringResource(R.string.fx_layout_hide),
            desc = stringResource(R.string.fx_layout_hide_desc),
            checked = hideOnScroll,
            modifier = Modifier.rise(5)
        ) { enabled ->
            haptics.toggle(enabled)
            state.scrollHideMode = if (enabled) ToolbarPrefs.fullScrollHideMode(state.addressBarPosition) else "off"
        }
    }
}

@Composable
private fun FxEngineTile(
    initial: String,
    title: String,
    body: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val badgeBg by animateColorAsState(if (selected) colors.primary else colors.onSurface.copy(alpha = 0.1f), label = "fx_engine_bg")
    val badgeFg by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "fx_engine_fg")
    val stroke by animateColorAsState(if (selected) colors.primary else colors.divider, label = "fx_engine_stroke")
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .clip(shape)
            .background(colors.cardBackground)
            .border(if (selected) 2.dp else 1.dp, stroke, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(badgeBg), contentAlignment = Alignment.Center) {
                Text(initial.uppercase(), color = badgeFg, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.weight(1f))
            if (onEdit != null) {
                Icon(
                    SamvexIcons.Tune, contentDescription = null, tint = colors.secondaryText,
                    modifier = Modifier.size(20.dp).clickable(role = Role.Button, onClick = onEdit)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(title, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(body, color = colors.secondaryText, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FxSearch(state: SetupUiState) {
    val haptics = rememberSetupHaptics()
    var editorOpen by remember { mutableStateOf(false) }
    val hasCustom = state.customEngineName.isNotBlank() && state.customEngineUrl.isNotBlank()
    if (editorOpen) {
        CustomSearchEngineDialog(
            initialName = state.customEngineName,
            initialUrl = state.customEngineUrl,
            onConfirm = { name, url ->
                state.customEngineName = name
                state.customEngineUrl = url
                state.engine = "custom"
                editorOpen = false
                haptics.confirm()
            },
            onDismiss = { editorOpen = false }
        )
    }
    val select: (String) -> Unit = { key ->
        if (state.engine != key) {
            haptics.tick()
            state.engine = key
        }
    }
    val tiles = BuiltInSearchEngine.entries.map { it.key } + "custom"
    FxPage(
        step = SetupStep.SEARCH,
        state = state,
        icon = SamvexIcons.Search,
        title = stringResource(R.string.fx_search_title),
        body = stringResource(R.string.fx_search_body)
    ) {
        tiles.chunked(2).forEachIndexed { row, pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).rise(3 + row)
            ) {
                pair.forEach { key ->
                    if (key == "custom") {
                        val name = if (hasCustom) state.customEngineName else stringResource(R.string.engine_custom)
                        FxEngineTile(
                            initial = name.take(1),
                            title = name,
                            body = if (hasCustom) state.customEngineUrl else stringResource(R.string.engine_custom_desc),
                            selected = state.engine == "custom",
                            modifier = Modifier.weight(1f),
                            onEdit = { editorOpen = true },
                            onClick = { if (hasCustom) select("custom") else editorOpen = true }
                        )
                    } else {
                        val engine = BuiltInSearchEngine.entries.first { it.key == key }
                        val title = stringResource(engine.titleRes)
                        FxEngineTile(
                            initial = title.take(1),
                            title = title,
                            body = stringResource(engine.descRes),
                            selected = state.engine == key,
                            modifier = Modifier.weight(1f),
                            onClick = { select(key) }
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FxShield(state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val haptics = rememberSetupHaptics()
    val level = shieldLevel(state)
    val names = listOf(R.string.fx_level_standard, R.string.fx_level_strong, R.string.fx_level_max, R.string.fx_level_custom)
    val descs = listOf(R.string.fx_level_standard_desc, R.string.fx_level_strong_desc, R.string.fx_level_max_desc, R.string.fx_level_custom_desc)
    FxPage(
        step = SetupStep.SHIELD,
        state = state,
        icon = SamvexIcons.Shield,
        title = stringResource(R.string.fx_shield_title),
        body = stringResource(R.string.fx_shield_body)
    ) {
        FxSegmented(
            options = names.take(3).map { stringResource(it) },
            selected = if (level == LEVEL_CUSTOM) -1 else level,
            onSelect = {
                haptics.tick()
                applyShieldLevel(state, it)
            },
            modifier = Modifier.rise(3)
        )
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .rise(4)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBackground)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) { i ->
                    val on = level != LEVEL_CUSTOM && i <= 2 - level
                    val bar by animateColorAsState(
                        if (level == LEVEL_CUSTOM) colors.onSurface.copy(alpha = 0.18f)
                        else if (on) colors.primary else colors.onSurface.copy(alpha = 0.12f),
                        tween(300), label = "fx_meter"
                    )
                    val w by animateDpAsState(if (on) 40.dp else 28.dp, spring(stiffness = 300f), label = "fx_meter_w")
                    Box(Modifier.width(w).height(7.dp).clip(CircleShape).background(bar))
                }
            }
            Spacer(Modifier.width(18.dp))
            AnimatedContent(
                targetState = level,
                transitionSpec = { (fadeIn(tween(220, 80)) + slideInVertically { it / 4 }) togetherWith fadeOut(tween(120)) },
                label = "fx_level_text"
            ) { l ->
                Column {
                    Text(stringResource(names[l]), color = colors.onSurface, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(descs[l]), color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .rise(5)
                .clip(CircleShape)
                .clickable(role = Role.Button) {
                    haptics.click()
                    state.shieldDetailsOpen = !state.shieldDetailsOpen
                }
                .padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(
                stringResource(if (state.shieldDetailsOpen) R.string.fx_finetune_hide else R.string.fx_finetune_show),
                color = colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(4.dp))
            val rotation by animateFloatAsState(if (state.shieldDetailsOpen) 180f else 0f, spring(stiffness = 300f), label = "fx_chev")
            Icon(
                SamvexIcons.ExpandMore, contentDescription = null, tint = colors.primary,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = rotation }
            )
        }
        AnimatedVisibility(
            visible = state.shieldDetailsOpen,
            enter = expandVertically(spring(stiffness = 300f)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(220)) + fadeOut(tween(120))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                val tick: (Boolean) -> Unit = { haptics.toggle(it) }
                FxToggleRow(SamvexIcons.Block, stringResource(R.string.fx_t_ads), stringResource(R.string.fx_t_ads_desc), state.adBlock) { tick(it); state.adBlock = it }
                FxToggleRow(SamvexIcons.Lock, stringResource(R.string.fx_t_https), stringResource(R.string.fx_t_https_desc), state.httpsOnly) { tick(it); state.httpsOnly = it }
                FxToggleRow(SamvexIcons.Security, stringResource(R.string.fx_t_cookies), stringResource(R.string.fx_t_cookies_desc), state.blockThirdPartyCookies) { tick(it); state.blockThirdPartyCookies = it }
                FxToggleRow(SamvexIcons.Link, stringResource(R.string.fx_t_strip), stringResource(R.string.fx_t_strip_desc), state.stripTrackingParams) { tick(it); state.stripTrackingParams = it }
                FxToggleRow(SamvexIcons.Shield, stringResource(R.string.fx_t_gpc), stringResource(R.string.fx_t_gpc_desc), state.globalPrivacyControl) { tick(it); state.globalPrivacyControl = it }
                FxToggleRow(SamvexIcons.Policy, stringResource(R.string.fx_t_dnt), stringResource(R.string.fx_t_dnt_desc), state.doNotTrack) { tick(it); state.doNotTrack = it }
                FxToggleRow(SamvexIcons.Keyboard, stringResource(R.string.fx_t_kb), stringResource(R.string.fx_t_kb_desc), state.incognitoKeyboard) { tick(it); state.incognitoKeyboard = it }
                FxToggleRow(SamvexIcons.Public, stringResource(R.string.fx_t_webrtc), stringResource(R.string.fx_t_webrtc_desc), state.webRtcProtection) { tick(it); state.webRtcProtection = it }
                FxToggleRow(SamvexIcons.Restore, stringResource(R.string.fx_t_wipe), stringResource(R.string.fx_t_wipe_desc), state.clearOnExit) { tick(it); state.clearOnExit = it }
                FxToggleRow(SamvexIcons.PhonelinkLock, stringResource(R.string.fx_t_shots), stringResource(R.string.fx_t_shots_desc), state.screenshotBlocking) { tick(it); state.screenshotBlocking = it }
            }
        }
    }
}

@Composable
private fun FxAccessCard(
    icon: ImageVector,
    title: String,
    desc: String,
    done: Boolean,
    actionLabel: String,
    doneLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val stroke by animateColorAsState(if (done) colors.primary else colors.divider, label = "fx_access_stroke")
    val shape = RoundedCornerShape(24.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cardBackground)
            .border(if (done) 2.dp else 1.dp, stroke, shape)
            .padding(16.dp)
    ) {
        FxIconBadge(icon, on = done, size = 48.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        AnimatedContent(
            targetState = done,
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.5f, stiffness = 300f), initialScale = 0.7f)) togetherWith fadeOut(tween(120))
            },
            label = "fx_access_state"
        ) { isDone ->
            if (isDone) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(SamvexIcons.CheckCircle, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(doneLabel, color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    actionLabel, color = colors.onPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.primary)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun FxAccess(
    state: SetupUiState,
    notifSupported: Boolean,
    onAllowNotifications: () -> Unit,
    onSetDefault: () -> Unit
) {
    FxPage(
        step = SetupStep.ACCESS,
        state = state,
        icon = SamvexIcons.NotificationsActive,
        title = stringResource(R.string.fx_access_title),
        body = stringResource(R.string.fx_access_body)
    ) {
        if (notifSupported) {
            FxAccessCard(
                icon = SamvexIcons.Notifications,
                title = stringResource(R.string.fx_notif_title),
                desc = stringResource(R.string.fx_notif_desc),
                done = state.notificationsGranted,
                actionLabel = stringResource(R.string.fx_notif_action),
                doneLabel = stringResource(R.string.fx_notif_on),
                onAction = onAllowNotifications,
                modifier = Modifier.rise(3)
            )
            Spacer(Modifier.height(12.dp))
        }
        FxAccessCard(
            icon = SamvexIcons.OpenInBrowser,
            title = stringResource(R.string.fx_default_title),
            desc = stringResource(R.string.fx_default_desc),
            done = state.isDefaultBrowser,
            actionLabel = stringResource(R.string.fx_default_action),
            doneLabel = stringResource(R.string.fx_default_on),
            onAction = onSetDefault,
            modifier = Modifier.rise(4)
        )
    }
}

@Composable
private fun FxDone(state: SetupUiState) {
    val colors = com.samvex.browser.ui.theme.LocalSamvexColors.current
    val ring = remember { Animatable(0f) }
    val tick = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        ring.animateTo(1f, tween(650))
        tick.animateTo(1f, tween(420))
    }
    val primary = colors.primary
    val themeLabel = stringResource(
        when (state.theme) {
            "light" -> R.string.theme_light
            "dark" -> R.string.theme_dark
            else -> R.string.theme_system
        }
    )
    val barLabel = stringResource(
        when (state.addressBarPosition) {
            "bottom" -> R.string.address_bar_position_bottom
            "split" -> R.string.address_bar_position_split
            else -> R.string.address_bar_position_top
        }
    )
    val shieldNames = listOf(R.string.fx_level_standard, R.string.fx_level_strong, R.string.fx_level_max, R.string.fx_level_custom)
    val shieldLabel = stringResource(shieldNames[shieldLevel(state)])
    val adsLabel = stringResource(if (state.adBlock) R.string.fx_on else R.string.fx_off)
    val rows = listOf(
        Triple(SamvexIcons.Search, R.string.fx_sum_search, engineDisplayName(state)),
        Triple(SamvexIcons.BrightnessAuto, R.string.fx_sum_theme, themeLabel),
        Triple(SamvexIcons.ViewAgenda, R.string.fx_sum_bar, barLabel),
        Triple(SamvexIcons.Shield, R.string.fx_sum_shield, shieldLabel),
        Triple(SamvexIcons.Block, R.string.fx_sum_ads, adsLabel)
    )
    FxPage(
        step = SetupStep.DONE,
        state = state,
        icon = null,
        title = stringResource(R.string.fx_done_title),
        body = stringResource(R.string.fx_done_body)
    ) {
        Canvas(Modifier.size(96.dp).rise(0)) {
            val stroke = 5.dp.toPx()
            drawArc(
                color = primary, startAngle = -90f, sweepAngle = 360f * ring.value, useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft = Offset(stroke, stroke),
                size = androidx.compose.ui.geometry.Size(size.width - stroke * 2, size.height - stroke * 2)
            )
            val a = Offset(size.width * 0.30f, size.height * 0.52f)
            val b = Offset(size.width * 0.45f, size.height * 0.67f)
            val c = Offset(size.width * 0.72f, size.height * 0.36f)
            val t = tick.value
            if (t > 0f) {
                val firstT = (t * 2f).coerceAtMost(1f)
                drawLine(primary, a, Offset(a.x + (b.x - a.x) * firstT, a.y + (b.y - a.y) * firstT), stroke, StrokeCap.Round)
                if (t > 0.5f) {
                    val s = (t - 0.5f) * 2f
                    drawLine(primary, b, Offset(b.x + (c.x - b.x) * s, b.y + (c.y - b.y) * s), stroke, StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Column(
            Modifier
                .rise(2)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(colors.cardBackground)
                .padding(vertical = 6.dp)
        ) {
            rows.forEachIndexed { i, (icon, label, value) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(label), color = colors.secondaryText, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(value, color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (i < rows.lastIndex) {
                    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(colors.divider))
                }
            }
        }
    }
}
