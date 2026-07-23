package com.fpt.healthtracker.feature.meal.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.DateSelector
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

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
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

        AnimatedVisibility(
            visible = isAddMenuExpanded,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.scrim.copy(
                            alpha = 0.38f
                        )
                    )
                    .clickable {
                        isAddMenuExpanded = false
                    }
            )
        }

        MealAddFab(
            expanded = isAddMenuExpanded,
            onToggle = {
                isAddMenuExpanded = !isAddMenuExpanded
            },
            onMealTypeSelected = { mealType ->
                isAddMenuExpanded = false
                onAddFood(mealType, state.selectedDate)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }

    DeleteMealDialog(
        entryId = entryIdPendingDeletion,
        onDismiss = {
            entryIdPendingDeletion = null
        },
        onConfirm = { entryId ->
            onEvent(MealDiaryUiEvent.DeleteEntryClicked(entryId))
            entryIdPendingDeletion = null
        }
    )
}

@Composable
private fun MealAddFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onMealTypeSelected: (MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        label = "mealFabRotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() +
                scaleIn(initialScale = 0.8f) +
                slideInVertically { height -> height / 2 },
            exit = fadeOut() +
                scaleOut(targetScale = 0.8f) +
                slideOutVertically { height -> height / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    ExtendedFloatingActionButton(
                        onClick = {
                            onMealTypeSelected(mealType)
                        },
                        icon = {
                            Icon(
                                imageVector = mealType.icon(),
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(
                                    mealType.labelRes()
                                )
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FloatingActionButton(onClick = onToggle) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(
                    if (expanded) {
                        R.string.dashboard_close_quick_actions
                    } else {
                        R.string.add_food
                    }
                ),
                modifier = Modifier.graphicsLayer {
                    rotationZ = rotation
                }
            )
        }
    }
}

@Composable
private fun DeleteMealDialog(
    entryId: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    if (entryId == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.confirm_delete_title))
        },
        text = {
            Text(
                stringResource(
                    R.string.confirm_delete_meal_message
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(entryId)
                }
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun MealType.icon(): ImageVector {
    return when (this) {
        MealType.BREAKFAST -> Icons.Default.FreeBreakfast
        MealType.LUNCH -> Icons.Default.LunchDining
        MealType.DINNER -> Icons.Default.DinnerDining
        MealType.SNACK -> Icons.Default.BakeryDining
    }
}
