package com.fpt.healthtracker.feature.profile.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerSelectionRow
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerTextField
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.presentation.descriptionRes
import com.fpt.healthtracker.feature.profile.presentation.titleRes

@Composable
fun ProfilePersonalInformationFields(
    fullName: String,
    birthDate: String,
    gender: Gender?,
    height: String,
    weight: String,
    onFullNameChanged: (String) -> Unit,
    onBirthDateChanged: (String) -> Unit,
    onGenderChanged: (Gender) -> Unit,
    onHeightChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            HealthTrackerDimens.spacingMedium
        )
    ) {
        HealthTrackerTextField(
            value = fullName,
            onValueChange = onFullNameChanged,
            label = stringResource(R.string.full_name),
            modifier = Modifier.fillMaxWidth()
        )
        HealthTrackerTextField(
            value = birthDate,
            onValueChange = onBirthDateChanged,
            label = stringResource(R.string.birth_date),
            placeholder = stringResource(R.string.birth_date_hint),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.gender),
            fontWeight = FontWeight.Medium
        )
        GenderSelector(
            selectedGender = gender,
            onGenderSelected = onGenderChanged
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingMedium
            )
        ) {
            HealthTrackerTextField(
                value = height,
                onValueChange = onHeightChanged,
                label = stringResource(R.string.height),
                suffix = stringResource(R.string.unit_centimeter),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            HealthTrackerTextField(
                value = weight,
                onValueChange = onWeightChanged,
                label = stringResource(R.string.weight),
                suffix = stringResource(R.string.unit_kilogram),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ProfileActivityAndGoalFields(
    activityLevel: ActivityLevel?,
    weightGoal: WeightGoal?,
    onActivityLevelChanged: (ActivityLevel) -> Unit,
    onWeightGoalChanged: (WeightGoal) -> Unit,
    modifier: Modifier = Modifier,
    showActivityLevelNumber: Boolean = false
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.activity_level),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(
            modifier = Modifier.height(
                HealthTrackerDimens.spacingSmall
            )
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingSmall
            )
        ) {
            ActivityLevel.entries.forEachIndexed { index, level ->
                val title = stringResource(level.titleRes())
                HealthTrackerSelectionRow(
                    title = if (showActivityLevelNumber) {
                        stringResource(
                            R.string.settings_activity_level_number,
                            index + 1,
                            title
                        )
                    } else {
                        title
                    },
                    subtitle = stringResource(level.descriptionRes()),
                    selected = activityLevel == level,
                    onClick = { onActivityLevelChanged(level) }
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                HealthTrackerDimens.spacingLarge
            )
        )
        Text(
            text = stringResource(R.string.weight_goal),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(
            modifier = Modifier.height(
                HealthTrackerDimens.spacingSmall
            )
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingSmall
            )
        ) {
            WeightGoal.entries.forEach { goal ->
                HealthTrackerSelectionRow(
                    title = stringResource(goal.titleRes()),
                    selected = weightGoal == goal,
                    onClick = { onWeightGoalChanged(goal) }
                )
            }
        }
    }
}

@Composable
private fun GenderSelector(
    selectedGender: Gender?,
    onGenderSelected: (Gender) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            HealthTrackerDimens.spacingMedium
        )
    ) {
        FilterChip(
            selected = selectedGender == Gender.MALE,
            onClick = { onGenderSelected(Gender.MALE) },
            label = { Text(stringResource(R.string.gender_male)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Male,
                    contentDescription = null
                )
            },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = selectedGender == Gender.FEMALE,
            onClick = { onGenderSelected(Gender.FEMALE) },
            label = { Text(stringResource(R.string.gender_female)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Female,
                    contentDescription = null
                )
            },
            modifier = Modifier.weight(1f)
        )
    }
}
