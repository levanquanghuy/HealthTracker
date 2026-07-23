package com.fpt.healthtracker.feature.statistics.presentation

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.statistics.domain.model.WeeklyStatistics
import com.fpt.healthtracker.feature.statistics.presentation.component.CalorieBarChart
import com.fpt.healthtracker.feature.statistics.presentation.component.CalorieLineChart
import java.time.format.DateTimeFormatter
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when {
            state.isLoading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.errorMessage != null -> item {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp)
                )
            }

            state.statistics != null -> {
                item {
                    WeekSummary(statistics = state.statistics)
                }
                item {
                    ChartCard(
                        title = stringResource(R.string.statistics_bar_chart_title)
                    ) {
                        CalorieBarChart(
                            data = state.statistics.dailyStatistics,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    ChartCard(
                        title = stringResource(R.string.statistics_line_chart_title)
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
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val firstDate = statistics.dailyStatistics.firstOrNull()?.date
    val lastDate = statistics.dailyStatistics.lastOrNull()?.date

    Column {
        Text(
            text = stringResource(R.string.statistics_week_summary),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        if (firstDate != null && lastDate != null) {
            Text(
                text = "${firstDate.format(dateFormatter)} - ${lastDate.format(dateFormatter)}",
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

@Composable
private fun ChartCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}
