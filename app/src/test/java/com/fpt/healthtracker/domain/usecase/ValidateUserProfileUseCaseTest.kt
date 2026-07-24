package com.fpt.healthtracker.domain.usecase

import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.domain.usecase.ProfileValidationError
import com.fpt.healthtracker.feature.profile.domain.usecase.ValidateUserProfileUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ValidateUserProfileUseCaseTest {

    private val validate = ValidateUserProfileUseCase()
    private val today = LocalDate.of(2026, 7, 23)

    @Test
    fun invoke_acceptsValidProfile() {
        assertNull(validate(validProfile(), today))
    }

    @Test
    fun invoke_rejectsFutureBirthDate() {
        val profile = validProfile().copy(
            birthDate = today.plusDays(1)
        )

        assertEquals(
            ProfileValidationError.INVALID_BIRTH_DATE,
            validate(profile, today)
        )
    }

    @Test
    fun invoke_rejectsMeasurementsOutsideSupportedRanges() {
        assertEquals(
            ProfileValidationError.INVALID_HEIGHT,
            validate(validProfile().copy(heightCm = 49.9), today)
        )
        assertEquals(
            ProfileValidationError.INVALID_HEIGHT,
            validate(validProfile().copy(heightCm = 250.1), today)
        )
        assertEquals(
            ProfileValidationError.INVALID_WEIGHT,
            validate(validProfile().copy(weightKg = 9.9), today)
        )
        assertEquals(
            ProfileValidationError.INVALID_WEIGHT,
            validate(validProfile().copy(weightKg = 500.1), today)
        )
    }

    @Test
    fun invoke_acceptsMeasurementBoundaryValues() {
        assertNull(
            validate(
                validProfile().copy(
                    heightCm = 50.0,
                    weightKg = 10.0
                ),
                today
            )
        )
        assertNull(
            validate(
                validProfile().copy(
                    heightCm = 250.0,
                    weightKg = 500.0
                ),
                today
            )
        )
    }

    private fun validProfile() = UserProfile(
        fullName = "Nguyen Van An",
        birthDate = LocalDate.of(1995, 5, 20),
        gender = Gender.MALE,
        heightCm = 172.0,
        weightKg = 68.0,
        activityLevel = ActivityLevel.MODERATELY_ACTIVE,
        weightGoal = WeightGoal.MAINTAIN_WEIGHT
    )
}
