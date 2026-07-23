package com.fpt.healthtracker.feature.dashboard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDismissibleScrim
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerErrorContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerFabAction
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerFabMenu
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerLoadingContent
import com.fpt.healthtracker.core.designsystem.component.screenContentPadding
import com.fpt.healthtracker.core.util.formatLocalizedDate
import com.fpt.healthtracker.feature.dashboard.presentation.component.CalorieProgress
import com.fpt.healthtracker.feature.dashboard.presentation.component.SummaryCard
import java.time.LocalDate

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
    val quickActions = listOf(
        HealthTrackerFabAction(
            label = stringResource(R.string.dashboard_add_meal),
            icon = Icons.Default.Restaurant,
            onClick = {
                isQuickActionExpanded = false
                onAddMeal(state.currentDate)
            }
        ),
        HealthTrackerFabAction(
            label = stringResource(R.string.dashboard_add_activity),
            icon = Icons.AutoMirrored.Filled.DirectionsRun,
            onClick = {
                isQuickActionExpanded = false
                onAddActivity(state.currentDate)
            }
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = screenContentPadding(
                includesFloatingActionButton = true
            ),
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingLarge
            )
        ) {
            item {
                DashboardHeader(date = state.currentDate)
            }

            when {
                state.isLoading -> item {
                    HealthTrackerLoadingContent(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = HealthTrackerDimens
                                    .stateContentVerticalPadding
                            )
                    )
                }

                state.errorMessage != null -> item {
                    HealthTrackerErrorContent(
                        message = state.errorMessage,
                        onRetry = onRetry,
                        retryLabel = stringResource(R.string.retry),
                        modifier = Modifier.padding(
                            vertical = HealthTrackerDimens
                                .stateContentVerticalPadding
                        )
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

        HealthTrackerDismissibleScrim(
            visible = isQuickActionExpanded,
            onDismiss = { isQuickActionExpanded = false }
        )

        HealthTrackerFabMenu(
            expanded = isQuickActionExpanded,
            actions = quickActions,
            collapsedContentDescription = stringResource(
                R.string.dashboard_open_quick_actions
            ),
            expandedContentDescription = stringResource(
                R.string.dashboard_close_quick_actions
            ),
            onToggle = {
                isQuickActionExpanded = !isQuickActionExpanded
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(HealthTrackerDimens.fabPadding)
        )
    }
}

@Composable
private fun DashboardHeader(date: LocalDate) {
    val locale = LocalConfiguration.current.locales[0]
    val formattedDate = remember(date, locale) {
        date.formatLocalizedDate(
            locale = locale,
            capitalizeFirstLetter = true
        )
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
