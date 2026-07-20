package com.fpt.healthtracker.feature.meal.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.core.util.formatQuantity
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.meal.domain.model.Food
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val addFoodDateFormatter = DateTimeFormatter.ofPattern(
    "dd/MM/yyyy",
    Locale.forLanguageTag("vi-VN")
)

@Composable
fun AddFoodScreenRoute(
    onBack: () -> Unit,
    onFoodAdded: () -> Unit,
    viewModel: AddFoodViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AddFoodEffect.FoodAdded -> onFoodAdded()
            }
        }
    }

    AddFoodScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    state: AddFoodUiState,
    onEvent: (AddFoodUiEvent) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = stringResource(R.string.add_food))
                        state.mealType?.let { mealType ->
                            val mealName = stringResource(mealType.labelRes())
                            val date = state.selectedDate
                            Text(
                                text = if (date == null) {
                                    mealName
                                } else {
                                    stringResource(
                                        R.string.meal_and_date,
                                        mealName,
                                        date.format(addFoodDateFormatter)
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = {
                    onEvent(AddFoodUiEvent.QueryChanged(it))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text(stringResource(R.string.search_food)) },
                placeholder = { Text(stringResource(R.string.search_food_hint)) },
                singleLine = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                }
            )

            OutlinedButton(
                onClick = {
                    onEvent(AddFoodUiEvent.CustomFoodClicked)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.custom_food))
            }

            Text(
                text = stringResource(R.string.food_list),
                modifier = Modifier.padding(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                ),
                style = MaterialTheme.typography.titleMedium
            )

            if (state.foods.isEmpty()) {
                Text(
                    text = if (state.query.isBlank()) {
                        stringResource(R.string.empty_food_list)
                    } else {
                        stringResource(R.string.food_not_found, state.query)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(
                        items = state.foods,
                        key = { it.id }
                    ) { food ->
                        FoodSearchResult(
                            food = food,
                            selected = state.selectedFood?.id == food.id,
                            onClick = {
                                onEvent(AddFoodUiEvent.FoodSelected(food))
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }

            SelectedFoodPanel(
                state = state,
                onQuantityChanged = {
                    onEvent(AddFoodUiEvent.QuantityChanged(it))
                },
                onAddClicked = {
                    onEvent(AddFoodUiEvent.AddClicked)
                }
            )
        }
    }

    if (state.showCustomFoodDialog) {
        CustomFoodDialog(
            state = state,
            onEvent = onEvent
        )
    }
}

@Composable
private fun FoodSearchResult(
    food: Food,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(
                        R.string.serving_quantity,
                        formatQuantity(food.servingSize),
                        food.servingUnit
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.calories, food.caloriesPerServing.roundToInt()),
                style = MaterialTheme.typography.labelLarge
            )

            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.selected),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SelectedFoodPanel(
    state: AddFoodUiState,
    onQuantityChanged: (String) -> Unit,
    onAddClicked: () -> Unit
) {
    Surface(
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val selectedFood = state.selectedFood

            if (selectedFood == null) {
                Text(
                    text = stringResource(R.string.select_food_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = selectedFood.name,
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = state.quantity,
                    onValueChange = onQuantityChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.quantity)) },
                    suffix = { Text(selectedFood.servingUnit) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                state.estimatedCalories?.let { calories ->
                    Text(
                        text = stringResource(R.string.estimated_calories, calories.roundToInt()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            state.errorMessageRes?.let { messageRes ->
                Text(
                    text = stringResource(messageRes),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = onAddClicked,
                enabled = selectedFood != null && !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSaving && !state.showCustomFoodDialog) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(text = stringResource(R.string.add_to_diary))
            }
        }
    }
}

@Composable
private fun CustomFoodDialog(
    state: AddFoodUiState,
    onEvent: (AddFoodUiEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!state.isSaving) {
                onEvent(AddFoodUiEvent.CustomFoodDismissed)
            }
        },
        title = { Text(stringResource(R.string.custom_food)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.customFoodName,
                    onValueChange = {
                        onEvent(AddFoodUiEvent.CustomFoodNameChanged(it))
                    },
                    label = { Text(stringResource(R.string.food_name)) },
                    singleLine = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.customServingSize,
                        onValueChange = {
                            onEvent(AddFoodUiEvent.CustomServingSizeChanged(it))
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.serving_size)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )

                    OutlinedTextField(
                        value = state.customServingUnit,
                        onValueChange = {
                            onEvent(AddFoodUiEvent.CustomServingUnitChanged(it))
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.serving_unit)) },
                        placeholder = { Text(stringResource(R.string.serving_unit_hint)) },
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = state.customCalories,
                    onValueChange = {
                        onEvent(AddFoodUiEvent.CustomCaloriesChanged(it))
                    },
                    label = { Text(stringResource(R.string.calories_per_serving)) },
                    suffix = { Text(stringResource(R.string.unit_kcal)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                state.errorMessageRes?.let { messageRes ->
                    Text(
                        text = stringResource(messageRes),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onEvent(AddFoodUiEvent.SaveCustomFoodClicked)
                },
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(stringResource(R.string.save_food))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onEvent(AddFoodUiEvent.CustomFoodDismissed)
                },
                enabled = !state.isSaving
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
