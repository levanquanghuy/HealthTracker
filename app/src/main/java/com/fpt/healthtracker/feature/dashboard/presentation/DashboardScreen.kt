package com.fpt.healthtracker.feature.dashboard.presentation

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.dashboard.presentation.component.CalorieProgress
import com.fpt.healthtracker.feature.dashboard.presentation.component.SummaryCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreenRoute(
    onAddMeal: (LocalDate) -> Unit,
    onAddActivity: (LocalDate) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        state = state,
        onRetry = {
            viewModel.onEvent(DashboardUiEvent.RetryClicked)
        },
        onAddMeal = onAddMeal,
        onAddActivity = onAddActivity
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onRetry: () -> Unit,
    onAddMeal: (LocalDate) -> Unit,
    onAddActivity: (LocalDate) -> Unit
) {
    var isQuickActionExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DashboardHeader(date = state.currentDate)
            }

            when {
                state.isLoading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> item {
                    ErrorContent(
                        message = state.errorMessage,
                        onRetry = onRetry
                    )
                }

                state.summary != null -> {
                    item {
                        CalorieProgress(summary = state.summary)
                    }
                    item {
                        SummaryCard(summary = state.summary)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isQuickActionExpanded,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.scrim.copy(
                            alpha = 0.42f
                        )
                    )
                    .clickable {
                        isQuickActionExpanded = false
                    }
            )
        }

        DashboardQuickActionFab(
            expanded = isQuickActionExpanded,
            onToggle = {
                isQuickActionExpanded = !isQuickActionExpanded
            },
            onAddMeal = {
                isQuickActionExpanded = false
                onAddMeal(state.currentDate)
            },
            onAddActivity = {
                isQuickActionExpanded = false
                onAddActivity(state.currentDate)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }
}

@Composable
private fun DashboardHeader(date: LocalDate) {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", locale)
    val formattedDate = date
        .format(formatter)
        .replaceFirstChar { firstCharacter ->
            if (firstCharacter.isLowerCase()) {
                firstCharacter.titlecase(locale)
            } else {
                firstCharacter.toString()
            }
        }

    Column {
        Text(
            text = stringResource(R.string.dashboard_greeting),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardQuickActionFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddMeal: () -> Unit,
    onAddActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        label = "quickActionRotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() +
                scaleIn(initialScale = 0.8f) +
                slideInVertically { height -> height / 2 },
            exit = fadeOut() +
                scaleOut(targetScale = 0.8f) +
                slideOutVertically { height -> height / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExtendedFloatingActionButton(
                    onClick = onAddMeal,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(
                                R.string.dashboard_add_meal
                            )
                        )
                    }
                )
                ExtendedFloatingActionButton(
                    onClick = onAddActivity,
                    icon = {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.DirectionsRun,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(
                                R.string.dashboard_add_activity
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FloatingActionButton(onClick = onToggle) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(
                    if (expanded) {
                        R.string.dashboard_close_quick_actions
                    } else {
                        R.string.dashboard_open_quick_actions
                    }
                ),
                modifier = Modifier.graphicsLayer {
                    rotationZ = rotation
                }
            )
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.retry))
        }
    }
}
