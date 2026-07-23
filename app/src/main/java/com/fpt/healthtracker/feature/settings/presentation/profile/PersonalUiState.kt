package com.fpt.healthtracker.feature.settings.presentation.profile

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

data class PersonalUiState(
    val currentProfile: UserProfile? = null,
    val currentBmi: Double? = null,
    val fullName: String = "",
    val birthDate: String = "",
    val gender: Gender? = null,
    val weight: String = "",
    val height: String = "",
    val activityLevel: ActivityLevel? = null,
    val weightGoal: WeightGoal? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val wasSaved: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
)
