package com.findit.campus.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.findit.campus.ui.theme.FindItMotion
import com.findit.campus.ui.theme.FindItSpace
import com.findit.campus.ui.theme.reducedMotion

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: RoundedCornerShape = RoundedCornerShape(12.dp)) {
    val reduce = reducedMotion()
    val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
    val base = MaterialTheme.colorScheme.surfaceContainer
    val alpha = if (reduce) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val pulse by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(FindItMotion.Slow * 3, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "skeleton pulse",
        )
        pulse
    }
    Box(
        modifier
            .clip(shape)
            .background(base.copy(alpha = if (reduce) 1f else alpha))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.Transparent,
                        highlight.copy(alpha = 0.35f * alpha),
                        Color.Transparent,
                    ),
                ),
            ),
    )
}

@Composable
fun BoardSkeleton(modifier: Modifier = Modifier, cards: Int = 3) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FindItSpace.sm)) {
        repeat(cards) {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(Modifier.padding(FindItSpace.sm), horizontalArrangement = Arrangement.spacedBy(FindItSpace.sm)) {
                    SkeletonBlock(Modifier.size(76.dp), RoundedCornerShape(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FindItSpace.xs)) {
                        SkeletonBlock(Modifier.fillMaxWidth().height(16.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(14.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.4f).height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineBanner(message: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            Modifier.padding(FindItSpace.md),
            horizontalArrangement = Arrangement.spacedBy(FindItSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSecondaryContainer)
            if (actionLabel != null && onAction != null) {
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun ErrorState(message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null, retryLabel: String = "Try again") {
    StatusPanel(
        icon = Icons.Outlined.ErrorOutline,
        title = "Something went wrong",
        body = message,
        modifier = modifier,
        container = MaterialTheme.colorScheme.errorContainer,
        content = MaterialTheme.colorScheme.onErrorContainer,
        actionLabel = if (onRetry != null) retryLabel else null,
        onAction = onRetry,
    )
}

@Composable
fun SuccessState(title: String, body: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    StatusPanel(
        icon = Icons.Outlined.CheckCircle,
        title = title,
        body = body,
        modifier = modifier,
        container = MaterialTheme.colorScheme.primaryContainer,
        content = MaterialTheme.colorScheme.onPrimaryContainer,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
private fun StatusPanel(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = container, contentColor = content) {
        Column(Modifier.padding(FindItSpace.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(FindItSpace.xs)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction, modifier = Modifier.heightIn(min = FindItSpace.touch)) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    confirm: Boolean = false,
) {
    val haptics = rememberFindItHaptics()
    Button(
        onClick = {
            if (confirm) haptics.confirm() else haptics.tick()
            onClick()
        },
        modifier = modifier.fillMaxWidth().heightIn(min = FindItSpace.touchLg),
        enabled = enabled,
    ) { Text(label) }
}
