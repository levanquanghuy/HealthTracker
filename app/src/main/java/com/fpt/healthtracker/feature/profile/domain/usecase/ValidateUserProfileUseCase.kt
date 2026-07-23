package com.fpt.healthtracker.feature.profile.domain.usecase

import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import java.time.LocalDate
import java.time.Period
import javax.inject.Inject

enum class ProfileValidationError {
    INVALID_NAME,
    INVALID_BIRTH_DATE,
    INVALID_HEIGHT,
    INVALID_WEIGHT
}

class ValidateUserProfileUseCase @Inject constructor() {

    operator fun invoke(
        profile: UserProfile,
        currentDate: LocalDate = LocalDate.now()
    ): ProfileValidationError? {
        if (profile.fullName.trim().length < MIN_NAME_LENGTH) {
            return ProfileValidationError.INVALID_NAME
        }

        val age = Period.between(profile.birthDate, currentDate).years
        if (profile.birthDate.isAfter(currentDate) || age > MAX_AGE) {
            return ProfileValidationError.INVALID_BIRTH_DATE
        }

        if (profile.heightCm !in MIN_HEIGHT_CM..MAX_HEIGHT_CM) {
            return ProfileValidationError.INVALID_HEIGHT
        }

        if (profile.weightKg !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) {
            return ProfileValidationError.INVALID_WEIGHT
        }

        return null
    }

    companion object {
        const val MIN_NAME_LENGTH = 2
        const val MAX_AGE = 120
        const val MIN_HEIGHT_CM = 50.0
        const val MAX_HEIGHT_CM = 250.0
        const val MIN_WEIGHT_KG = 10.0
        const val MAX_WEIGHT_KG = 500.0
    }
}
