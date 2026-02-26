package com.marcus.planner.data.datasource

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.marcus.planner.domain.model.Profile
import com.marcus.planner.domain.model.ProfileSerializer
import kotlinx.coroutines.flow.Flow

private const val USER_REGISTRATION_FILE_NAME = "user_registration"
private const val IS_USER_REGISTERED = "is_user_registered"
private const val PROFILE_FILE_NAME = "profile.db"

class UserRegistrationLocalDatasourceImpl(private val applicationContext: Context) : UserRegistrationLocalDataSource {

    val Context.userRegistrationProtoDataStore: DataStore<Profile> by dataStore(
        fileName = PROFILE_FILE_NAME,
        serializer = ProfileSerializer
    )

    val userRegistrationSharedPreference: SharedPreferences = applicationContext.
    getSharedPreferences(USER_REGISTRATION_FILE_NAME, Context.MODE_PRIVATE)

    override fun getIsUserRegistered(): Boolean {
        return userRegistrationSharedPreference.getBoolean(IS_USER_REGISTERED, false)
    }

    override fun saveIsUserRegistered(isUserRegistered: Boolean) {
        with(userRegistrationSharedPreference.edit()){
            putBoolean(IS_USER_REGISTERED, isUserRegistered)
            apply()
        }
    }

    override val profile: Flow<Profile>
        get() = applicationContext.userRegistrationProtoDataStore.data


    override suspend fun saveProfile(profile: Profile) {
        applicationContext.userRegistrationProtoDataStore.updateData { profile }
    }

}