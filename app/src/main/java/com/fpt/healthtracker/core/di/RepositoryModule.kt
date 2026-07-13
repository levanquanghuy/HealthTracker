package com.fpt.healthtracker.core.di

import com.fpt.healthtracker.feature.profile.data.repository.UserProfileRepositoryImpl
import com.fpt.healthtracker.feature.profile.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUserProfileRepository(
        implementation: UserProfileRepositoryImpl
    ): UserProfileRepository
}

