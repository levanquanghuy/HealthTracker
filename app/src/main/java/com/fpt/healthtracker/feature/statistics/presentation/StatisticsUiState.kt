package com.fpt.healthtracker.feature.statistics.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.statistics.domain.model.WeeklyStatistics

data class StatisticsUiState(
    val statistics: WeeklyStatistics? = null,
    val isLoading: Boolean = true,
    @param:StringRes val errorMessageRes: Int? = null
)
