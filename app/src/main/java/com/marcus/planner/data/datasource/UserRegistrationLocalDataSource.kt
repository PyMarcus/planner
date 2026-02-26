package com.marcus.planner.data.datasource

import com.marcus.planner.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface UserRegistrationLocalDataSource {

    val profile: Flow<Profile>
    fun getIsUserRegistered(): Boolean
    fun saveIsUserRegistered(isUserRegistered: Boolean)

    suspend fun saveProfile(profile: Profile)
}