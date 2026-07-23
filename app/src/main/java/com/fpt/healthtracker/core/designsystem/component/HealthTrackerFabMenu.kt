package com.fpt.healthtracker.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector

private const val SCRIM_ALPHA = 0.4f
private const val EXPANDED_ROTATION_DEGREES = 45f
private const val ACTION_INITIAL_SCALE = 0.8f

data class HealthTrackerFabAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HealthTrackerDismissibleScrim(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxSize(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.scrim.copy(
                        alpha = SCRIM_ALPHA
                    )
                )
                .clickable(onClick = onDismiss)
        )
    }
}

@Composable
fun HealthTrackerFabMenu(
    expanded: Boolean,
    actions: List<HealthTrackerFabAction>,
    collapsedContentDescription: String,
    expandedContentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) {
            EXPANDED_ROTATION_DEGREES
        } else {
            0f
        },
        label = "fabMenuRotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() +
                scaleIn(initialScale = ACTION_INITIAL_SCALE) +
                slideInVertically { height -> height / 2 },
            exit = fadeOut() +
                scaleOut(targetScale = ACTION_INITIAL_SCALE) +
                slideOutVertically { height -> height / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(
                    HealthTrackerDimens.spacingMedium
                )
            ) {
                actions.forEach { action ->
                    ExtendedFloatingActionButton(
                        onClick = action.onClick,
                        icon = {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = null
                            )
                        },
                        text = { Text(text = action.label) }
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(
                HealthTrackerDimens.spacingLarge
            )
        )

        FloatingActionButton(onClick = onToggle) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = if (expanded) {
                    expandedContentDescription
                } else {
                    collapsedContentDescription
                },
                modifier = Modifier.graphicsLayer {
                    rotationZ = rotation
                }
            )
        }
    }
}
