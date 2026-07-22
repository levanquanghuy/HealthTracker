package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

@StringRes
fun ActivityLevel.titleRes(): Int = when (this) {
    ActivityLevel.SEDENTARY ->
        R.string.activity_sedentary

    ActivityLevel.LIGHTLY_ACTIVE ->
        R.string.activity_lightly_active

    ActivityLevel.MODERATELY_ACTIVE ->
        R.string.activity_moderately_active

    ActivityLevel.VERY_ACTIVE ->
        R.string.activity_very_active

    ActivityLevel.EXTRA_ACTIVE ->
        R.string.activity_extra_active
}

@StringRes
fun ActivityLevel.descriptionRes(): Int = when (this) {
    ActivityLevel.SEDENTARY ->
        R.string.activity_sedentary_description

    ActivityLevel.LIGHTLY_ACTIVE ->
        R.string.activity_lightly_active_description

    ActivityLevel.MODERATELY_ACTIVE ->
        R.string.activity_moderately_active_description

    ActivityLevel.VERY_ACTIVE ->
        R.string.activity_very_active_description

    ActivityLevel.EXTRA_ACTIVE ->
        R.string.activity_extra_active_description
}

@StringRes
fun WeightGoal.titleRes(): Int = when (this) {
    WeightGoal.LOSE_WEIGHT ->
        R.string.goal_lose_weight

    WeightGoal.MAINTAIN_WEIGHT ->
        R.string.goal_maintain_weight

    WeightGoal.GAIN_WEIGHT ->
        R.string.goal_gain_weight
}