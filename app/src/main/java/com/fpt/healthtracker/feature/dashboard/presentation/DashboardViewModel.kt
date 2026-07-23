package com.fpt.healthtracker.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.feature.dashboard.domain.usecase.GetDailySummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDailySummary: GetDailySummaryUseCase
) : ViewModel() {

    private val refreshKey = MutableStateFlow(0)
    private val today = LocalDate.now()

    val uiState: StateFlow<DashboardUiState> = refreshKey
        .flatMapLatest {
            getDailySummary(today)
                .map { summary ->
                    DashboardUiState(
                        currentDate = today,
                        summary = summary,
                        isLoading = false
                    )
                }
                .catch {
                    emit(
                        DashboardUiState(
                            currentDate = today,
                            isLoading = false,
                            errorMessage = "Không thể tải dữ liệu hôm nay"
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState(currentDate = today)
        )

    fun onEvent(event: DashboardUiEvent) {
        when (event) {
            DashboardUiEvent.RetryClicked -> refreshKey.update { it + 1 }
        }
    }
}
