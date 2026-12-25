package com.nourtube.app.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = McAccent,
    onPrimary = McOnAccent,
    secondary = McAccent,
    onSecondary = McOnAccent,
    primaryContainer = McSurfaceVariant,
    onPrimaryContainer = McTextPrimary,
    background = McBackground,
    onBackground = McTextPrimary,
    surface = McSurface,
    onSurface = McTextPrimary,
    surfaceVariant = McSurfaceVariant,
    onSurfaceVariant = McTextMuted,
    error = McError,
    outline = McOutline,
)

private val LightColors = lightColorScheme(
    primary = McLightAccent,
    onPrimary = McLightOnAccent,
    secondary = McLightAccent,
    onSecondary = McLightOnAccent,
    primaryContainer = McLightSurfaceVariant,
    onPrimaryContainer = McLightTextPrimary,
    background = McLightBackground,
    onBackground = McLightTextPrimary,
    surface = McLightSurface,
    onSurface = McLightTextPrimary,
    surfaceVariant = McLightSurfaceVariant,
    onSurfaceVariant = McLightTextMuted,
    error = McLightError,
    outline = McLightOutline,
)

/**
 * Midnight Cinema shape tokens: cards 20dp, thumbnails 16dp, chips fully round.
 * Material3 maps: extraLarge is the floating bottom bar (24dp); large = cards; medium =
 * thumbnails; small/extraSmall = small controls.
 */
val NourTubeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * NourTube's theme — "Midnight Cinema" since NourTube 5 (see [Color.kt]). Selectable
 * (System/Light/Dark) via the [darkTheme] flag the app resolves from the user's setting; defaults
 * to dark so any caller that doesn't pass it keeps the primary dark identity. The cinema sections
 * (IPTV/TikTok) keep their own palettes by design and do not follow this scheme.
 */
@Composable
fun NourTubeTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NourTubeTypography,
        shapes = NourTubeShapes,
        content = content,
    )
}
