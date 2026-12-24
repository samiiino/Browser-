package com.samvex.browser.setup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.samvex.browser.R
import com.samvex.browser.browser.BuiltInSearchEngine
import com.samvex.browser.ui.ThemeSwatchUtils
import com.samvex.browser.ui.theme.rememberIsLightTheme

data class IntensitySwatchColors(
    val noTintBg: Color, val noTintSurface: Color,
    val softBg: Color, val softSurface: Color,
    val strongBg: Color, val strongSurface: Color,
    val pureBg: Color, val pureSurface: Color,
    val accent: Color
)

@Composable
fun rememberIntensitySwatchColors(theme: String, accent: String): IntensitySwatchColors {
    val context = LocalContext.current
    val isLight = rememberIsLightTheme(theme)
    return remember(theme, accent, isLight) {
        val accentColorInt = ThemeSwatchUtils.resolveSwatchColors(context, theme, accent).accent
        val (noTintBg, noTintSurface) = ThemeSwatchUtils.resolveNoTintSwatchBgSurface(context, theme, accent)
        val (softBg, softSurface) = ThemeSwatchUtils.resolveSoftTintSwatchBgSurface(context, theme, accent)
        val strongSwatch = ThemeSwatchUtils.resolveSwatchColors(context, theme, accent)
        val pure = if (isLight) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        IntensitySwatchColors(
            noTintBg = Color(noTintBg), noTintSurface = Color(noTintSurface),
            softBg = Color(softBg), softSurface = Color(softSurface),
            strongBg = Color(strongSwatch.bg),
            strongSurface = Color(strongSwatch.surface),
            pureBg = Color(pure), pureSurface = Color(pure),
            accent = Color(accentColorInt)
        )
    }
}

internal val SetupCuratedAccents = listOf(
    "material_you", "aurora", "nord", "catppuccin", "purple", "indigo", "blue", "cyan", "teal", "emerald", "matcha",
    "gold", "orange", "sunset_glow", "coral", "red", "sakura", "pink", "lavender", "charcoal"
)

internal fun engineHomeUrl(state: SetupUiState): String =
    if (state.engine == "custom") state.customEngineUrl
    else (BuiltInSearchEngine.of(state.engine) ?: BuiltInSearchEngine.DEFAULT).homeUrl

@Composable
internal fun engineDisplayName(state: SetupUiState): String {
    if (state.engine == "custom") return state.customEngineName.ifBlank { stringResource(R.string.engine_custom) }
    return stringResource((BuiltInSearchEngine.of(state.engine) ?: BuiltInSearchEngine.DEFAULT).titleRes)
}
