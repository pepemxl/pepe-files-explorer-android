package mx.pepe.filedeck.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import mx.pepe.filedeck.data.settings.ThemeMode

/** Access the design tokens anywhere via `FileDeckTheme.colors`. */
val LocalFileDeckColors = staticCompositionLocalOf<FileDeckColors> {
    error("FileDeckColors not provided")
}

object FileDeckTheme {
    val colors: FileDeckColors
        @Composable get() = LocalFileDeckColors.current
}

@Composable
fun FileDeckTheme(
    theme: ThemeMode,
    accentHex: String,
    content: @Composable () -> Unit,
) {
    val accent = parseHexColor(accentHex)
    val colors = fileDeckColors(theme, accent)

    // A thin Material3 scheme so M3 components (ripples, text fields) look right;
    // the app draws with FileDeckColors tokens directly.
    val scheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.accent, background = colors.bg, surface = colors.surface,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            onBackground = colors.text, onSurface = colors.text,
        )
    } else {
        lightColorScheme(
            primary = colors.accent, background = colors.bg, surface = colors.surface,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            onBackground = colors.text, onSurface = colors.text,
        )
    }

    CompositionLocalProvider(
        LocalFileDeckColors provides colors,
        LocalContentColor provides colors.text,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
