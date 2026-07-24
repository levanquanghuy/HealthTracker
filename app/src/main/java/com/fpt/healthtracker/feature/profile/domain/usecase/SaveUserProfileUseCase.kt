package com.fpt.healthtracker.feature.profile.domain.usecase

import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.repository.UserProfileRepository
import javax.inject.Inject

class SaveUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
    private val validateUserProfile: ValidateUserProfileUseCase
){
    suspend fun invoke(profile: UserProfile){
        require(validateUserProfile(profile) == null) {
            "Invalid user profile"
        }
        repository.saveProfile(profile)
    }
}
