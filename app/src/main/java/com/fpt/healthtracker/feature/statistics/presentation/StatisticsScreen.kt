package com.fpt.healthtracker.feature.statistics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerErrorContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerLoadingContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerSectionCard
import com.fpt.healthtracker.core.designsystem.component.screenContentPadding
import com.fpt.healthtracker.core.util.formatLocalizedDate
import com.fpt.healthtracker.feature.statistics.domain.model.WeeklyStatistics
import com.fpt.healthtracker.feature.statistics.presentation.component.CalorieBarChart
import com.fpt.healthtracker.feature.statistics.presentation.component.CalorieLineChart
import java.time.format.FormatStyle
import kotlin.math.roundToInt

@Composable
fun StatisticsScreenRoute(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsScreen(state = state)
}

@Composable
fun StatisticsScreen(state: StatisticsUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(
            HealthTrackerDimens.spacingLarge
        )
    ) {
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

            state.errorMessageRes != null -> item {
                HealthTrackerErrorContent(
                    message = stringResource(state.errorMessageRes),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            vertical = HealthTrackerDimens
                                .stateContentVerticalPadding
                        )
                )
            }

            state.statistics != null -> {
                item {
                    WeekSummary(statistics = state.statistics)
                }
                item {
                    HealthTrackerSectionCard(
                        title = stringResource(
                            R.string.statistics_bar_chart_title
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CalorieBarChart(
                            data = state.statistics.dailyStatistics,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    HealthTrackerSectionCard(
                        title = stringResource(
                            R.string.statistics_line_chart_title
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CalorieLineChart(
                            data = state.statistics.dailyStatistics,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekSummary(statistics: WeeklyStatistics) {
    val locale = LocalConfiguration.current.locales[0]
    val firstDate = statistics.dailyStatistics.firstOrNull()?.date
    val lastDate = statistics.dailyStatistics.lastOrNull()?.date

    Column {
        Text(
            text = stringResource(R.string.statistics_week_summary),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        if (firstDate != null && lastDate != null) {
            val formattedRange = remember(firstDate, lastDate, locale) {
                firstDate.formatLocalizedDate(
                    locale = locale,
                    style = FormatStyle.MEDIUM
                ) to lastDate.formatLocalizedDate(
                    locale = locale,
                    style = FormatStyle.MEDIUM
                )
            }
            Text(
                text = stringResource(
                    R.string.date_range,
                    formattedRange.first,
                    formattedRange.second
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AverageCard(
                title = stringResource(R.string.statistics_average_consumed),
                calories = statistics.averageConsumedCalories.roundToInt(),
                icon = Icons.Default.Restaurant,
                iconColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            AverageCard(
                title = stringResource(R.string.statistics_average_burned),
                calories = statistics.averageBurnedCalories.roundToInt(),
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                iconColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AverageCard(
    title: String,
    calories: Int,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.statistics_kcal_per_day, calories),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
