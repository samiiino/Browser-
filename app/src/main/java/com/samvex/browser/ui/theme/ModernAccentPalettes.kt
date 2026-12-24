package com.samvex.browser.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Curated, designer-style palettes. Instead of hand-picking eleven values per mode, each palette is
 * described by a light accent, a dark accent and (optionally) a tint colour; every surface is derived
 * from those so the whole set stays consistent in contrast and saturation.
 */
private val LightBase = Color(0xFFFFFFFF)
private val DarkBase = Color(0xFF0F0F14)
private val DarkPure = Color(0xFF000000)

private fun lightTones(primary: Color, tint: Color): AccentTones {
    fun surface(amount: Float) = lerp(LightBase, tint, amount)
    return AccentTones(
        primary = primary,
        popupStroke = primary.copy(alpha = 0.10f),
        base = Surfaces(surface(0.10f), surface(0.05f), surface(0.17f)),
        soft = Surfaces(surface(0.06f), surface(0.03f), surface(0.12f)),
        pureAddressBar = surface(0.14f),
        pureCard = surface(0.07f),
        strong = Surfaces(surface(0.17f), surface(0.11f), surface(0.27f))
    )
}

private fun darkTones(primary: Color, tint: Color): AccentTones {
    fun surface(amount: Float) = lerp(DarkBase, tint, amount)
    return AccentTones(
        primary = primary,
        popupStroke = primary.copy(alpha = 0.20f),
        base = Surfaces(surface(0.14f), surface(0.07f), surface(0.22f)),
        soft = Surfaces(surface(0.09f), surface(0.04f), surface(0.16f)),
        pureAddressBar = lerp(DarkPure, tint, 0.12f),
        pureCard = lerp(DarkPure, tint, 0.06f),
        strong = Surfaces(surface(0.20f), surface(0.11f), surface(0.30f))
    )
}

private fun modernPalette(
    lightPrimary: Long,
    darkPrimary: Long,
    lightTint: Long = lightPrimary,
    darkTint: Long = darkPrimary
): AccentPalette {
    val dark = Color(darkPrimary)
    return AccentPalette(
        light = lightTones(Color(lightPrimary), Color(lightTint)),
        dark = darkTones(dark, Color(darkTint)),
        darkButton = lerp(dark, Color.Black, 0.38f)
    )
}

internal val MODERN_ACCENT_PALETTES: Map<String, AccentPalette> = mapOf(
    "aurora" to modernPalette(0xFF6A4CF0, 0xFFA797FF),
    "nord" to modernPalette(0xFF3F6A9B, 0xFF88C0D0, lightTint = 0xFF5E81AC, darkTint = 0xFF81A1C1),
    "dracula" to modernPalette(0xFF7B4BC9, 0xFFBD93F9, darkTint = 0xFF6272A4),
    "rose_pine" to modernPalette(0xFFB4546C, 0xFFEBBCBA, lightTint = 0xFFD7827E, darkTint = 0xFF9C7FB5),
    "tokyo_night" to modernPalette(0xFF3C5BA8, 0xFF7AA2F7, darkTint = 0xFF5B72C9),
    "catppuccin" to modernPalette(0xFF8839EF, 0xFFCBA6F7, darkTint = 0xFF9399E8),
    "gruvbox" to modernPalette(0xFFA5660F, 0xFFFABD2F, lightTint = 0xFFD79921, darkTint = 0xFFD79921),
    "sunset_glow" to modernPalette(0xFFD9480F, 0xFFFF9E64),
    "matcha" to modernPalette(0xFF4B7A1F, 0xFFA8D672),
    "sakura" to modernPalette(0xFFC2255C, 0xFFF783AC),
    "mocha" to modernPalette(0xFF8B5E3C, 0xFFD2A679)
)
