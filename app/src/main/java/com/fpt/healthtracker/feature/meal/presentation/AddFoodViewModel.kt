package com.fpt.healthtracker.feature.meal.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.navigation.Destination
import com.fpt.healthtracker.core.util.formatQuantity
import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.domain.usecase.AddCustomFoodUseCase
import com.fpt.healthtracker.feature.meal.domain.usecase.AddMealEntryUseCase
import com.fpt.healthtracker.feature.meal.domain.usecase.SearchFoodsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddFoodViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchFoods: SearchFoodsUseCase,
    private val addMealEntry: AddMealEntryUseCase,
    private val addCustomFood: AddCustomFoodUseCase
) : ViewModel() {

    private val mealType = savedStateHandle
        .get<String>(Destination.AddFood.MEAL_TYPE_ARGUMENT)
        ?.let(MealType::valueOf)
        ?: error("Thiếu loại bữa ăn")

    private val selectedDate = savedStateHandle
        .get<Long>(Destination.AddFood.DATE_ARGUMENT)
        ?.let(LocalDate::ofEpochDay)
        ?: error("Thiếu ngày thêm món")

    private val query = MutableStateFlow("")

    private val _uiState = MutableStateFlow(
        AddFoodUiState(
            mealType = mealType,
            selectedDate = selectedDate
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<AddFoodEffect>()
    val effects = _effects.receiveAsFlow()

    init {
        observeFoods()
    }

    fun onEvent(event: AddFoodUiEvent) {
        when (event) {
            is AddFoodUiEvent.QueryChanged -> {
                query.value = event.value
                update { copy(query = event.value, errorMessageRes = null) }
            }

            is AddFoodUiEvent.FoodSelected -> update {
                copy(
                    selectedFood = event.food,
                    quantity = formatQuantity(event.food.servingSize),
                    errorMessageRes = null
                )
            }

            is AddFoodUiEvent.QuantityChanged -> update {
                copy(quantity = event.value, errorMessageRes = null)
            }

            AddFoodUiEvent.CustomFoodClicked -> update {
                copy(showCustomFoodDialog = true, errorMessageRes = null)
            }

            AddFoodUiEvent.CustomFoodDismissed -> clearCustomFoodForm()

            is AddFoodUiEvent.CustomFoodNameChanged -> update {
                copy(customFoodName = event.value)
            }

            is AddFoodUiEvent.CustomServingSizeChanged -> update {
                copy(customServingSize = event.value)
            }

            is AddFoodUiEvent.CustomServingUnitChanged -> update {
                copy(customServingUnit = event.value)
            }

            is AddFoodUiEvent.CustomCaloriesChanged -> update {
                copy(customCalories = event.value)
            }

            AddFoodUiEvent.SaveCustomFoodClicked -> saveCustomFood()
            AddFoodUiEvent.AddClicked -> saveMealEntry()
        }
    }

    private fun observeFoods() {
        viewModelScope.launch {
            query
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest(searchFoods::invoke)
                .catch {
                    update {
                        copy(errorMessageRes = R.string.error_load_foods)
                    }
                }
                .collect { foods ->
                    update { copy(foods = foods) }
                }
        }
    }

    private fun saveMealEntry() {
        val state = _uiState.value
        val food = state.selectedFood
        val quantityValue = state.quantity.toDoubleOrNull()

        if (food == null) {
            update { copy(errorMessageRes = R.string.error_select_food) }
            return
        }

        if (quantityValue == null || quantityValue <= 0) {
            update { copy(errorMessageRes = R.string.error_invalid_quantity) }
            return
        }

        viewModelScope.launch {
            update { copy(isSaving = true, errorMessageRes = null) }

            runCatching {
                addMealEntry(
                    food = food,
                    date = selectedDate,
                    mealType = mealType,
                    quantity = quantityValue
                )
            }.onSuccess {
                update { copy(isSaving = false) }
                _effects.send(AddFoodEffect.FoodAdded)
            }.onFailure {
                update {
                    copy(
                        isSaving = false,
                        errorMessageRes = R.string.error_add_food
                    )
                }
            }
        }
    }

    private fun saveCustomFood() {
        val state = _uiState.value
        val servingSize = state.customServingSize.toDoubleOrNull()
        val calories = state.customCalories.toDoubleOrNull()

        if (
            state.customFoodName.isBlank() ||
            servingSize == null || servingSize <= 0 ||
            state.customServingUnit.isBlank() ||
            calories == null || calories < 0
        ) {
            update {
                copy(errorMessageRes = R.string.error_invalid_custom_food)
            }
            return
        }

        viewModelScope.launch {
            update { copy(isSaving = true, errorMessageRes = null) }

            runCatching {
                val id = addCustomFood(
                    name = state.customFoodName,
                    servingSize = servingSize,
                    servingUnit = state.customServingUnit,
                    caloriesPerServing = calories
                )

                Food(
                    id = id.toInt(),
                    name = state.customFoodName.trim(),
                    servingSize = servingSize,
                    servingUnit = state.customServingUnit.trim(),
                    caloriesPerServing = calories,
                    isBuiltIn = false
                )
            }.onSuccess { food ->
                update {
                    copy(
                        selectedFood = food,
                        quantity = formatQuantity(food.servingSize),
                        showCustomFoodDialog = false,
                        customFoodName = "",
                        customServingSize = "",
                        customServingUnit = "",
                        customCalories = "",
                        isSaving = false
                    )
                }
            }.onFailure {
                update {
                    copy(
                        isSaving = false,
                        errorMessageRes = R.string.error_save_custom_food
                    )
                }
            }
        }
    }

    private fun clearCustomFoodForm() {
        update {
            copy(
                showCustomFoodDialog = false,
                customFoodName = "",
                customServingSize = "",
                customServingUnit = "",
                customCalories = "",
                errorMessageRes = null
            )
        }
    }

    private fun update(
        block: AddFoodUiState.() -> AddFoodUiState
    ) {
        _uiState.update(block)
    }
}
