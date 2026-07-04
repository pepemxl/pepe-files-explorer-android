package mx.pepe.filedeck.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import mx.pepe.filedeck.data.settings.ThemeMode

/**
 * The design's semantic color tokens (bg/surface/surface2/border/text/text2/text3
 * + accent/accentWeak). Not Material3's scheme — these map 1:1 to the .dc.html vars.
 */
@Immutable
data class FileDeckColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val border: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val accent: Color,
    val accentWeak: Color,
    val isDark: Boolean,
)

fun fileDeckColors(theme: ThemeMode, accent: Color): FileDeckColors {
    val dark = theme == ThemeMode.DARK
    // accent-weak = accent at ~0x2b (dark) / ~0x1c (light) alpha, per the design.
    val weak = accent.copy(alpha = if (dark) 0.17f else 0.11f)
    return if (dark) FileDeckColors(
        bg = Color(0xFF0F1216),
        surface = Color(0xFF171B21),
        surface2 = Color(0xFF1E242C),
        border = Color(0xFF262D36),
        text = Color(0xFFE6E9EE),
        text2 = Color(0xFF9AA4B0),
        text3 = Color(0xFF6B7480),
        accent = accent,
        accentWeak = weak,
        isDark = true,
    ) else FileDeckColors(
        bg = Color(0xFFF3F5F8),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFEAEEF3),
        border = Color(0xFFDFE4EB),
        text = Color(0xFF161A1F),
        text2 = Color(0xFF586170),
        text3 = Color(0xFF98A2AF),
        accent = accent,
        accentWeak = weak,
        isDark = false,
    )
}

/** Parse "#RRGGBB" (or "#AARRGGBB") into a Compose [Color]. */
fun parseHexColor(hex: String): Color = runCatching {
    val clean = hex.removePrefix("#")
    val v = clean.toLong(16)
    if (clean.length <= 6) Color(0xFF000000 or v) else Color(v)
}.getOrDefault(Color(0xFF3B82F6))
