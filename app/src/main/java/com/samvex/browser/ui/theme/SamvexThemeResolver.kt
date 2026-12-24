package com.samvex.browser.ui.theme

import androidx.compose.ui.graphics.luminance
import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

internal data class SamvexResolvedTheme(
    val primary: Color,
    val onPrimary: Color,
    val surface: Color,
    val onSurface: Color,
    val background: Color,
    val statusBar: Color,
    val navigationBar: Color,
    val addressBar: Color,
    val popupBackground: Color,
    val popupText: Color,
    val popupStroke: Color,
    val popupCheck: Color,
    val secondaryText: Color,
    val divider: Color,
    val surfaceVariant: Color,
    val buttonBackground: Color,
    val buttonTextColor: Color,
    val buttonIconTint: Color,
    val iconTint: Color,
    val cardBackground: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val isLight: Boolean
)

private val M3_DARK = darkColorScheme()
private val M3_LIGHT = lightColorScheme()

internal fun dynamicScheme(context: Context, isLight: Boolean): ColorScheme {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isLight) dynamicLightColorScheme(context) else dynamicDarkColorScheme(context)
    } else {
        if (isLight) M3_LIGHT else M3_DARK
    }
}

private fun materialYouBase(context: Context, isLight: Boolean): SamvexResolvedTheme {
    val s = dynamicScheme(context, isLight)
    return SamvexResolvedTheme(
        primary = s.primary,
        onPrimary = s.onPrimary,
        surface = s.surface,
        onSurface = s.onSurface,
        background = s.background,
        statusBar = s.surface,
        navigationBar = s.surface,
        addressBar = s.surfaceVariant,
        popupBackground = s.surfaceContainerHigh,
        popupText = s.onSurface,
        popupStroke = if (isLight) Color(0x1A000000) else Color(0x33FFFFFF),
        popupCheck = s.primary,
        secondaryText = s.onSurfaceVariant,
        divider = s.outlineVariant,
        surfaceVariant = s.surfaceVariant,
        buttonBackground = s.primary,
        buttonTextColor = s.onPrimary,
        buttonIconTint = s.onPrimary,
        iconTint = s.primary,
        cardBackground = s.surfaceContainerHigh,
        error = s.error,
        errorContainer = s.errorContainer,
        onErrorContainer = s.onErrorContainer,
        isLight = isLight
    )
}

private val ON_DARK = Color(0xFFFFFFFF)
private val ON_DARK_MEDIUM = Color(0x99FFFFFF)
private val ON_LIGHT = Color(0xDE000000)
private val ON_LIGHT_MEDIUM = Color(0x99000000)

private fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return if (la > lb) la / lb else lb / la
}

/** Nudges a colour toward white (dark themes) or black (light themes) until it reads clearly on the surface. */
private fun ensureContrast(color: Color, surface: Color, isLight: Boolean, minimum: Float = 3.5f): Color {
    var result = color
    var step = 0
    val target = if (isLight) Color.Black else Color.White
    while (contrastRatio(result, surface) < minimum && step < 12) {
        step++
        result = androidx.compose.ui.graphics.lerp(color, target, step * 0.07f)
    }
    return result.copy(alpha = color.alpha)
}

/** Picks black or white text, whichever is easier to read on the given fill. */
private fun readableOn(fill: Color): Color =
    if (contrastRatio(Color.White, fill) >= contrastRatio(Color.Black, fill)) Color.White else Color(0xFF111111)

private fun accentTheme(tones: AccentTones, darkButton: Color, isLight: Boolean): SamvexResolvedTheme {
    val surfaces = tones.base
    val onSurface = if (isLight) ON_LIGHT else ON_DARK
    val scheme = if (isLight) M3_LIGHT else M3_DARK
    val accent = ensureContrast(tones.primary, surfaces.surface, isLight)
    return SamvexResolvedTheme(
        primary = accent,
        onPrimary = readableOn(accent),
        surface = surfaces.surface,
        onSurface = onSurface,
        background = surfaces.background,
        statusBar = surfaces.surface,
        navigationBar = surfaces.surface,
        addressBar = surfaces.addressBar,
        popupBackground = surfaces.surface,
        popupText = onSurface,
        popupStroke = tones.popupStroke,
        popupCheck = accent,
        secondaryText = if (isLight) ON_LIGHT_MEDIUM else ON_DARK_MEDIUM,
        divider = if (isLight) Color(0x1A000000) else Color(0x22FFFFFF),
        surfaceVariant = if (isLight) Color(0x0A000000) else Color(0x1AFFFFFF),
        buttonBackground = if (isLight) accent else darkButton,
        buttonTextColor = if (isLight) readableOn(accent) else ON_DARK,
        buttonIconTint = if (isLight) readableOn(accent) else ON_DARK,
        iconTint = accent,
        cardBackground = androidx.compose.ui.graphics.lerp(surfaces.background, onSurface.copy(alpha = 1f), if (isLight) 0.05f else 0.075f),
        error = scheme.error,
        errorContainer = scheme.errorContainer,
        onErrorContainer = scheme.onErrorContainer,
        isLight = isLight
    )
}

private fun SamvexResolvedTheme.withSurfaces(surfaces: Surfaces): SamvexResolvedTheme = copy(
    surface = surfaces.surface,
    background = surfaces.background,
    statusBar = surfaces.surface,
    navigationBar = surfaces.surface,
    addressBar = surfaces.addressBar,
    popupBackground = surfaces.surface,
    cardBackground = androidx.compose.ui.graphics.lerp(surfaces.background, onSurface.copy(alpha = 1f), if (isLight) 0.05f else 0.075f)
)

private fun SamvexResolvedTheme.withPureSurfaces(addressBar: Color?, card: Color?): SamvexResolvedTheme {
    val pure = if (isLight) Color.White else Color.Black
    return copy(
        surface = pure,
        background = pure,
        statusBar = pure,
        navigationBar = pure,
        addressBar = addressBar ?: pure,
        popupBackground = pure,
        cardBackground = card ?: pure
    )
}

private fun SamvexResolvedTheme.withStrongMaterialYou(context: Context): SamvexResolvedTheme {
    val s = dynamicScheme(context, isLight)
    val pct = 0.16f
    return copy(
        surface = lerp(s.surfaceContainer, s.primary, pct),
        background = lerp(background, s.primary, pct),
        statusBar = lerp(s.surfaceContainer, s.primary, pct),
        navigationBar = lerp(s.surfaceContainer, s.primary, pct),
        addressBar = lerp(s.surfaceContainerHighest, s.primary, pct + 0.04f),
        popupBackground = lerp(popupBackground, s.primary, pct),
        cardBackground = lerp(cardBackground, s.primary, pct)
    )
}

private fun SamvexResolvedTheme.withSoftMaterialYou(context: Context): SamvexResolvedTheme {
    val s = dynamicScheme(context, isLight)
    return copy(
        surface = s.surfaceContainer,
        statusBar = s.surfaceContainer,
        navigationBar = s.surfaceContainer,
        addressBar = s.surfaceContainerHighest
    )
}

private fun SamvexResolvedTheme.withPureMaterialYou(context: Context): SamvexResolvedTheme {
    val s = dynamicScheme(context, isLight)
    return withPureSurfaces(s.surfaceContainerHigh, s.surfaceContainer).copy(popupBackground = s.surfaceContainerHigh)
}

/** Samvex uses one standard monochrome theme: black and white, following light, dark or the system setting. */
internal fun resolveSamvexTheme(context: Context, theme: String, accent: String, intensity: SurfaceIntensity): SamvexResolvedTheme {
    val isLight = ThemeMode.isLight(theme)
    val scheme = if (isLight) M3_LIGHT else M3_DARK
    val background = if (isLight) Color(0xFFFFFFFF) else Color(0xFF000000)
    val surface = if (isLight) Color(0xFFFFFFFF) else Color(0xFF0B0B0B)
    val card = if (isLight) Color(0xFFF1F1F1) else Color(0xFF1C1C1C)
    val bar = if (isLight) Color(0xFFEFEFEF) else Color(0xFF1C1C1C)
    val onSurface = if (isLight) Color(0xFF111111) else Color(0xFFFFFFFF)
    val primary = if (isLight) Color(0xFF111111) else Color(0xFFFFFFFF)
    val onPrimary = if (isLight) Color(0xFFFFFFFF) else Color(0xFF000000)
    return SamvexResolvedTheme(
        primary = primary,
        onPrimary = onPrimary,
        surface = surface,
        onSurface = onSurface,
        background = background,
        statusBar = background,
        navigationBar = background,
        addressBar = bar,
        popupBackground = if (isLight) Color(0xFFFFFFFF) else Color(0xFF141414),
        popupText = onSurface,
        popupStroke = if (isLight) Color(0x1F000000) else Color(0x2EFFFFFF),
        popupCheck = primary,
        secondaryText = if (isLight) Color(0x99000000) else Color(0x99FFFFFF),
        divider = if (isLight) Color(0x1A000000) else Color(0x22FFFFFF),
        surfaceVariant = if (isLight) Color(0x0A000000) else Color(0x1AFFFFFF),
        buttonBackground = if (isLight) Color(0xFF111111) else Color(0xFF2A2A2A),
        buttonTextColor = if (isLight) Color(0xFFFFFFFF) else Color(0xFFFFFFFF),
        buttonIconTint = if (isLight) Color(0xFFFFFFFF) else Color(0xFFFFFFFF),
        iconTint = onSurface,
        cardBackground = card,
        error = scheme.error,
        errorContainer = scheme.errorContainer,
        onErrorContainer = scheme.onErrorContainer,
        isLight = isLight
    )
}
