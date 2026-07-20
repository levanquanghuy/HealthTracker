package com.fpt.healthtracker.feature.profile.data.repository

import com.fpt.healthtracker.feature.profile.data.local.dao.UserProfileDao
import com.fpt.healthtracker.feature.profile.data.mapper.toDomain
import com.fpt.healthtracker.feature.profile.data.mapper.toEntity
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserProfileRepositoryImpl @Inject constructor(
    private val dao: UserProfileDao
) : UserProfileRepository {
    override fun observeProfile(): Flow<UserProfile> =
        dao.observeProfile().map { entity -> entity.toDomain() }

    override fun observeProfileExists(): Flow<Boolean> =
        dao.observeProfileExists()

    override suspend fun saveProfile(profile: UserProfile) =
        dao.save(profile.toEntity())
}
