package com.samvex.browser.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.samvex.browser.customtheme.CUSTOM_THEME_REVISION_PREF
import com.samvex.browser.customtheme.isCustomAccent
import com.samvex.browser.customtheme.resolveCustomPalette
import com.samvex.browser.customtheme.toSamvexColors
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.preference.PreferenceManager
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.ui.LocalSystemBars
import com.samvex.browser.ui.SystemBars
import com.samvex.browser.util.get

data class SamvexColors(
    val background: Color,
    val onSurface: Color,
    val secondaryText: Color,
    val cardBackground: Color,
    val buttonBackground: Color,
    val surfaceVariant: Color,
    val popupBackground: Color,
    val primary: Color,
    val iconTint: Color,
    val divider: Color,
    val popupText: Color,
    val surface: Color,
    val buttonIconTint: Color,
    val popupStroke: Color,
    val popupCheck: Color,
    val onPrimary: Color,
    val colorError: Color,
    val colorErrorContainer: Color,
    val colorOnErrorContainer: Color,
    val buttonTextColor: Color,
    val addressBarColor: Color,
    val isLight: Boolean
)

val LocalSamvexColors = compositionLocalOf<SamvexColors> {
    error("SamvexComposeTheme not applied")
}

private fun SamvexColors(resolved: SamvexResolvedTheme) = SamvexColors(
    background = resolved.background,
    onSurface = resolved.onSurface,
    secondaryText = resolved.secondaryText,
    cardBackground = resolved.cardBackground,
    buttonBackground = resolved.buttonBackground,
    surfaceVariant = resolved.surfaceVariant,
    popupBackground = resolved.popupBackground,
    primary = resolved.primary,
    iconTint = resolved.iconTint,
    divider = resolved.divider,
    popupText = resolved.popupText,
    surface = resolved.surface,
    buttonIconTint = resolved.buttonIconTint,
    popupStroke = resolved.popupStroke,
    popupCheck = resolved.popupCheck,
    onPrimary = resolved.onPrimary,
    colorError = resolved.error,
    colorErrorContainer = resolved.errorContainer,
    colorOnErrorContainer = resolved.onErrorContainer,
    buttonTextColor = resolved.buttonTextColor,
    addressBarColor = resolved.addressBar,
    isLight = resolved.isLight
)

fun resolveSamvexColors(context: Context, isLight: Boolean, accent: String, intensity: SurfaceIntensity): SamvexColors {
    // Samvex ships a single black-and-white theme; saved accents and custom themes are ignored.
    return SamvexColors(resolveSamvexTheme(context, if (isLight) "light" else "dark", accent, intensity))
}

@Composable
fun rememberAppTheme(): String {
    val context = LocalContext.current
    return remember(context) { PreferenceManager.getDefaultSharedPreferences(context)[AppearancePrefs.THEME] }
}

@Composable
fun SamvexComposeTheme(theme: String = rememberAppTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val isLightTheme = rememberIsLightTheme(theme)
    val resolvedTheme = if (isLightTheme) "light" else "dark"
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    val accent = prefs[AppearancePrefs.ACCENT]
    val intensity = prefs[AppearancePrefs.INTENSITY]

    val revision = prefs.getLong(CUSTOM_THEME_REVISION_PREF, 0L)

    val samvexColors = remember(resolvedTheme, accent, intensity, revision) {
        resolveSamvexColors(context, isLightTheme, accent, intensity)
    }

    val isLight = samvexColors.isLight
    val base = if (isLight) lightColorScheme() else darkColorScheme()
    val colorScheme = base.copy(
        primary = samvexColors.primary,
        onPrimary = samvexColors.onPrimary,
        background = samvexColors.background,
        onBackground = samvexColors.onSurface,
        surface = samvexColors.cardBackground,
        onSurface = samvexColors.onSurface,
        surfaceVariant = samvexColors.surfaceVariant,
        onSurfaceVariant = samvexColors.secondaryText,
        error = samvexColors.colorError,
        errorContainer = samvexColors.colorErrorContainer,
        onErrorContainer = samvexColors.colorOnErrorContainer
    )

    val systemBars = (context as? SamvexActivity)?.systemBars ?: remember(context) { SystemBars.read(context) }
    CompositionLocalProvider(LocalSamvexColors provides samvexColors, LocalSystemBars provides systemBars) {
        MaterialTheme(colorScheme = colorScheme, shapes = SamvexShapes, content = content)
    }
}
