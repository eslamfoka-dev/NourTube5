package com.nourtube.app.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * NourTube 5 "Midnight Cinema" design tokens (owner decision 2026-12-25: a fresh identity,
 * explicitly NOT the old NOUR red/black). A cinema-at-night palette: deep blue-black surfaces and
 * a single warm amber accent, like the glow of a projector lamp.
 *
 * These vals are the single source of truth; [Theme.kt] maps them into the Material3 color
 * schemes, and components read the scheme — never these constants directly.
 */

// ---- Dark (primary) ----
val McBackground = Color(0xFF0B0E14)
val McSurface = Color(0xFF141926)
val McSurfaceVariant = Color(0xFF1C2333)
val McAccent = Color(0xFFFFB300)
val McOnAccent = Color(0xFF1A1200)
val McTextPrimary = Color(0xFFF2F4F8)
val McTextMuted = Color(0xFF9AA4B2)
val McError = Color(0xFFFF5252)
val McOutline = Color(0xFF2A3348)

// ---- Light ----
val McLightBackground = Color(0xFFF7F8FA)
val McLightSurface = Color(0xFFFFFFFF)
val McLightSurfaceVariant = Color(0xFFE8EBF0)
val McLightAccent = Color(0xFFE65100)
val McLightOnAccent = Color(0xFFFFFFFF)
val McLightTextPrimary = Color(0xFF14181F)
val McLightTextMuted = Color(0xFF5A6472)
val McLightError = Color(0xFFD32F2F)
val McLightOutline = Color(0xFFC9D1DC)

// ---- Legacy names (pre-NT5 callers inside :core-ui) ----
// Kept as aliases onto the new palette so nothing that still references the old tokens breaks;
// new code should use the Mc* tokens / the Material color scheme.
val NourTubeRed = McAccent
val NourTubeRedDark = Color(0xFFCC8F00)
val NourTubeBackground = McBackground
val NourTubeSurface = McSurface
val NourTubeLightBackground = McLightBackground
val NourTubeLightSurface = McLightSurface
