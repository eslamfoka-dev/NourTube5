package com.nourtube.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.StringRes

/**
 * The bottom-bar style setting, kept for compatibility with the persisted preference and the
 * Settings picker. Up to NourTube 4 this chose between six NOUR-letter light styles; NourTube 5's
 * "Midnight Cinema" identity ships ONE unified floating bar (owner decision 2026-12-25: a fresh
 * identity, not the old NOUR brand), so every value renders the same bar and the picker is inert
 * until a future release gives it meaning again.
 */
enum class NavStyle(@StringRes val labelRes: Int) {
    AURORA(R.string.nav_style_aurora),
    LIGHTBOX(R.string.nav_style_lightbox),
    THREAD(R.string.nav_style_thread),
    MARQUEE(R.string.nav_style_marquee),
    EMBER(R.string.nav_style_ember),
    FILAMENT(R.string.nav_style_filament),
}

/**
 * Download counts shown as a badge on a tab (the Library tab in NourTube 5). The three states are
 * distinguished by colour: running = accent, paused = muted, failed = error. When several are
 * non-zero the badge shows the most urgent one (failed > running > paused); the tab's content
 * description spells out all three for TalkBack.
 */
data class NavBadge(val running: Int = 0, val paused: Int = 0, val failed: Int = 0) {
    val isEmpty: Boolean get() = running == 0 && paused == 0 && failed == 0
    val anyActive: Boolean get() = running > 0
}

/** One tab's data. [label]/[contentDescription] are resolved by the caller (it has the resources). */
data class NourNavTab(
    val route: String,
    val icon: ImageVector,
    val label: String,
    val contentDescription: String,
    val badge: NavBadge? = null,
)

/**
 * NourTube 5's floating bottom bar: a rounded (24dp) elevated pill floating 16dp from the sides
 * and 12dp above the bottom edge, instead of the old full-width NOUR bar. Selected tab gets an
 * amber pill behind its icon. Purely presentational — navigation wiring stays in `NourTubeApp`.
 */
@Composable
fun NourNavBar(
    tabs: List<NourNavTab>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    style: NavStyle,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            tonalElevation = 3.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    FloatingNavItem(
                        tab = tab,
                        selected = tab.route == currentRoute,
                        onClick = { onNavigate(tab.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    tab: NourNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics(mergeDescendants = true) { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 30.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (selected) scheme.primary else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.contentDescription,
                    tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            val badge = tab.badge
            if (badge != null && !badge.isEmpty) {
                val (count, color, onColor) = when {
                    badge.failed > 0 -> Triple(badge.failed, scheme.error, scheme.onError)
                    badge.running > 0 -> Triple(badge.running, scheme.primary, scheme.onPrimary)
                    else -> Triple(badge.paused, scheme.onSurfaceVariant, scheme.surface)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > 9) "9+" else count.toString(),
                        color = onColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Text(
            text = tab.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
        )
    }
}

/** The four-point "Nour spark" light star, drawn programmatically (no asset). Kept from the old bar. */
@Composable
fun NourSpark(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = minOf(size.width, size.height) / 2f
        val inner = outer * 0.34f
        val path = Path().apply {
            moveTo(cx, cy - outer)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + outer, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + outer)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - outer, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(path, color)
    }
}

/** Legacy colour tokens of the retired NOUR bar, re-pointed at the Midnight Cinema palette. */
object NourNavColors {
    val Bar = Color(0xFF141926)
    val Accent = Color(0xFFFFB300)
    val AccentDark = Color(0xFFCC8F00)
    val Amber = Color(0xFFFFB300)
    val AmberHot = Color(0xFFFFC94D)
    val FilamentCold = Color(0xFF4A3A10)
    val Inactive = Color.White.copy(alpha = 0.62f)
    val Ghost = Color.White.copy(alpha = 0.085f)
}
