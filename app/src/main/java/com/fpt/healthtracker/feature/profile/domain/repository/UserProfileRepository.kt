package com.fpt.healthtracker.feature.profile.domain.repository

import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
}
