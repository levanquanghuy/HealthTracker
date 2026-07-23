package com.fpt.healthtracker.feature.statistics.presentation

import com.fpt.healthtracker.feature.statistics.domain.model.WeeklyStatistics

data class StatisticsUiState(
    val statistics: WeeklyStatistics? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
