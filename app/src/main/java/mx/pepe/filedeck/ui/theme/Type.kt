package mx.pepe.filedeck.ui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * The design uses IBM Plex Sans / Mono. To keep the repo binary-free the app
 * falls back to the platform sans + monospace families. To match the design
 * exactly, drop IBM Plex .ttf files into app/src/main/res/font/ and replace
 * these with FontFamily(Font(R.font.ibm_plex_sans_*)).
 */
object FileDeckFonts {
    val sans: FontFamily = FontFamily.SansSerif
    val mono: FontFamily = FontFamily.Monospace
}
