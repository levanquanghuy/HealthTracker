package com.fpt.healthtracker.feature.statistics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.statistics.domain.usecase.GetWeeklyStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    getWeeklyStatistics: GetWeeklyStatisticsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState> = getWeeklyStatistics(LocalDate.now())
        .map { statistics ->
            StatisticsUiState(
                statistics = statistics,
                isLoading = false
            )
        }
        .catch {
            emit(
                StatisticsUiState(
                    isLoading = false,
                    errorMessageRes = R.string.statistics_load_error
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState()
        )
}
