package com.fpt.healthtracker.feature.meal.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.presentation.component.DateSelector
import com.fpt.healthtracker.feature.meal.presentation.component.MealSection
import java.time.LocalDate
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import com.fpt.healthtracker.R

@Composable
fun MealDiaryScreenRoute(
    onAddFood: (MealType, LocalDate) -> Unit,
    viewModel: MealDiaryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MealDiaryScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onAddFood = onAddFood
    )
}

@Composable
fun MealDiaryScreen(
    state: MealDiaryUiState,
    onEvent: (MealDiaryUiEvent) -> Unit,
    onAddFood: (MealType, LocalDate) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DateSelector(
                selectedDate = state.selectedDate,
                onPrevious = {
                    onEvent(MealDiaryUiEvent.PreviousDateClicked)
                },
                onNext = {
                    onEvent(MealDiaryUiEvent.NextDateClicked)
                }
            )
        }

        items(
            items = MealType.entries,
            key = { it.name }
        ) { mealType ->
            MealSection(
                title = stringResource(mealType.labelRes()),
                entries = state.entriesFor(mealType),
                totalCalories = state.caloriesFor(mealType),
                onAddFood = {
                    onAddFood(mealType, state.selectedDate)
                },
                onDeleteEntry = { entryId ->
                    onEvent(
                        MealDiaryUiEvent.DeleteEntryClicked(entryId)
                    )
                }
            )
        }

        item {
            Text(
                text = stringResource(
                    R.string.daily_total_calories,
                    state.totalCalories.toInt()
                )
            )
        }
    }
}
