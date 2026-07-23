package com.fpt.healthtracker.feature.dashboard.presentation

sealed interface DashboardUiEvent {
    data object RetryClicked : DashboardUiEvent
}
