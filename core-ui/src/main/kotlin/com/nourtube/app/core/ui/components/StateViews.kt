package com.nourtube.app.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nourtube.app.core.ui.R

/**
 * NourTube 5 unified screen states (Midnight Cinema design system): every main tab shows loading,
 * empty, error and offline the same way instead of each screen inventing its own. Skeleton rows
 * shimmer while content loads; Empty/Error/Offline share one centred layout with an optional
 * Retry button.
 */

/** One shimmering placeholder block. The pulse is a plain alpha animation (no extra dependency). */
@Composable
fun SkeletonBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)),
    )
}

/** A list of video-card-shaped skeleton rows (16:9 thumbnail + two text lines). */
@Composable
fun SkeletonVideoList(count: Int = 3, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        repeat(count) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBox(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium))
                SkeletonBox(Modifier.fillMaxWidth(0.85f).height(14.dp))
                SkeletonBox(Modifier.fillMaxWidth(0.5f).height(12.dp))
            }
        }
    }
}

/** Centred empty state: icon, message, optional action. */
@Composable
fun EmptyState(
    message: String = stringResource(R.string.cui_empty_default),
    icon: ImageVector = Icons.Filled.Inbox,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    StateLayout(icon = icon, title = message, message = null, modifier = modifier, actionLabel = actionLabel, onAction = onAction)
}

/** Centred error state with a Retry button when [onRetry] is given. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.cui_error_title),
    onRetry: (() -> Unit)? = null,
) {
    StateLayout(
        icon = Icons.Filled.ErrorOutline,
        title = title,
        message = message,
        modifier = modifier,
        actionLabel = if (onRetry != null) stringResource(R.string.cui_retry) else null,
        onAction = onRetry,
    )
}

/** Centred offline state with a Retry button when [onRetry] is given. */
@Composable
fun OfflineState(
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    StateLayout(
        icon = Icons.Filled.CloudOff,
        title = stringResource(R.string.cui_offline_title),
        message = stringResource(R.string.cui_offline_message),
        modifier = modifier,
        actionLabel = if (onRetry != null) stringResource(R.string.cui_retry) else null,
        onAction = onRetry,
    )
}

@Composable
private fun StateLayout(
    icon: ImageVector,
    title: String,
    message: String?,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        if (message != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
