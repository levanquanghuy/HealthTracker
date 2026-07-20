package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.R

@Composable
fun OnboardingScreenRoute(
    viewModel: OnboardingViewModel = hiltViewModel(),
    onProfileSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.ProfileSaved -> onProfileSaved()
            }
        }
    }

    OnboardingScreen(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingUiEvent) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(28.dp),
                ),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(stringResource(R.string.onboarding_title), fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(20.dp))
                Text(stringResource(R.string.onboarding_description))
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.fullName,
                    onValueChange = {
                        onEvent(OnboardingUiEvent.FullNameChanged(it))
                    },
                    label = {
                        Text(stringResource(R.string.full_name))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF006B5F)
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.birthDate,
                    onValueChange = {
                        onEvent(OnboardingUiEvent.BirthDateChanged(it))
                    },
                    label = {
                        Text(stringResource(R.string.birth_date))
                    },
                    placeholder = {
                        Text(stringResource(R.string.birth_date_hint))
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(stringResource(R.string.gender))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    GenderOption(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.gender_male),
                        icon = Icons.Default.Male,
                        selected = state.gender == Gender.MALE,
                        onClick = {
                            onEvent(OnboardingUiEvent.GenderChanged(Gender.MALE))
                        }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    GenderOption(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.gender_female),
                        icon = Icons.Default.Female,
                        selected = state.gender == Gender.FEMALE,
                        onClick = {
                            onEvent(OnboardingUiEvent.GenderChanged(Gender.FEMALE))
                        }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row() {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        value = state.height,
                        onValueChange = {
                            onEvent(OnboardingUiEvent.HeightChanged(it))
                        },
                        label = {
                            Text(stringResource(R.string.height), fontSize = 15.sp)
                        },
                        trailingIcon = { Text(stringResource(R.string.unit_centimeter), fontWeight = FontWeight.Bold) }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        value = state.weight,
                        onValueChange = {
                            onEvent(OnboardingUiEvent.WeightChanged(it))
                        },
                        label = {
                            Text(stringResource(R.string.weight), fontSize = 15.sp)
                        },
                        trailingIcon = { Text(stringResource(R.string.unit_kilogram), fontWeight = FontWeight.Bold) }
                    )

                }

                state.errorMessageRes?.let { messageRes ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(messageRes),
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                ElevatedButton(
                    onClick = {
                        onEvent(OnboardingUiEvent.SaveClicked)
                    },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.save_profile))
                    Spacer(modifier = Modifier.width(7.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GenderOption(
    modifier: Modifier,
    text: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        Color(0xFF006B5F)
    } else {
        Color.Black
    }

    val contentColor = if (selected) {
        Color(0xFF006B5F)
    } else {
        Color.Black
    }

    Row(
        modifier = modifier
            .height(50.dp)
            .border(1.dp, borderColor, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = contentColor
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text, color = contentColor)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingScreenPreview() {
    OnboardingScreen(
        state = OnboardingUiState(),
        onEvent = {}
    )
}
