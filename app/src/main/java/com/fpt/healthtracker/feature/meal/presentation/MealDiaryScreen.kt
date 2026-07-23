package com.fpt.healthtracker.feature.meal.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.LunchDining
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.DateSelector
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerConfirmationDialog
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDismissibleScrim
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerFabAction
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerFabMenu
import com.fpt.healthtracker.core.designsystem.component.screenContentPadding
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.presentation.component.MealSection
import java.time.LocalDate
import kotlin.math.roundToInt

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
    var entryIdPendingDeletion by remember {
        mutableStateOf<Int?>(null)
    }
    var isAddMenuExpanded by rememberSaveable {
        mutableStateOf(false)
    }
    val fabActions = MealType.entries.map { mealType ->
        HealthTrackerFabAction(
            label = stringResource(mealType.labelRes()),
            icon = mealType.icon(),
            onClick = {
                isAddMenuExpanded = false
                onAddFood(mealType, state.selectedDate)
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = screenContentPadding(
                includesFloatingActionButton = true
            ),
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingMedium
            )
        ) {
            item {
                DateSelector(
                    selectedDate = state.selectedDate,
                    onPrevious = {
                        onEvent(MealDiaryUiEvent.PreviousDateClicked)
                    },
                    onNext = {
                        onEvent(MealDiaryUiEvent.NextDateClicked)
                    },
                    onDateSelected = {
                        onEvent(MealDiaryUiEvent.DateSelected(it))
                    }
                )
            }

            item {
                Text(
                    text = stringResource(
                        R.string.daily_total_calories,
                        state.totalCalories.roundToInt()
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Start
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
                    onDeleteEntry = { entryId ->
                        entryIdPendingDeletion = entryId
                    }
                )
            }
        }

        HealthTrackerDismissibleScrim(
            visible = isAddMenuExpanded,
            onDismiss = { isAddMenuExpanded = false }
        )

        HealthTrackerFabMenu(
            expanded = isAddMenuExpanded,
            actions = fabActions,
            collapsedContentDescription = stringResource(
                R.string.add_food
            ),
            expandedContentDescription = stringResource(
                R.string.dashboard_close_quick_actions
            ),
            onToggle = {
                isAddMenuExpanded = !isAddMenuExpanded
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(HealthTrackerDimens.fabPadding)
        )
    }

    entryIdPendingDeletion?.let { entryId ->
        HealthTrackerConfirmationDialog(
            title = stringResource(R.string.confirm_delete_title),
            message = stringResource(
                R.string.confirm_delete_meal_message
            ),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                onEvent(MealDiaryUiEvent.DeleteEntryClicked(entryId))
                entryIdPendingDeletion = null
            },
            onDismiss = {
                entryIdPendingDeletion = null
            }
        )
    }
}

private fun MealType.icon(): ImageVector {
    return when (this) {
        MealType.BREAKFAST -> Icons.Default.FreeBreakfast
        MealType.LUNCH -> Icons.Default.LunchDining
        MealType.DINNER -> Icons.Default.DinnerDining
        MealType.SNACK -> Icons.Default.BakeryDining
    }
}
