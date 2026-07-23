package com.fpt.healthtracker.feature.dashboard.presentation

import com.fpt.healthtracker.feature.dashboard.domain.model.DailySummary
import java.time.LocalDate

data class DashboardUiState(
    val currentDate: LocalDate = LocalDate.now(),
    val summary: DailySummary? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
