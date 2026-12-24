package com.samvex.browser.ui.theme

import com.samvex.browser.util.EnumPref
import com.samvex.browser.util.StringPref

object AppearancePrefs {
    val THEME = StringPref("app_theme", ThemeMode.SYSTEM)
    val ACCENT = StringPref("accent_color", "aurora")
    val INTENSITY = EnumPref("surface_intensity", SurfaceIntensity.SOFT_TINT, SurfaceIntensity.entries, SurfaceIntensity::key)
}
