package com.marcus.planner.data.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey


private const val AUTHENTICATION_FILE_NAME: String = "authentication"

private val TOKEN_PREFERENCES_KEY = stringPreferencesKey("token")

private const val EXPIRATION_KEY = "expiration_key"

private val EXPIRATION_PREFERENCES_KEY = longPreferencesKey(EXPIRATION_KEY)


class AuthenticationLocalDataSourceImpl (private val applicationContext: Context): AuthenticationLocalDataSource {
    val Context.authenticationPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
        name = AUTHENTICATION_FILE_NAME
    )

    override val token: Flow<String>
        get() = applicationContext.authenticationPreferencesDataStore.data.map{ settings ->
            settings[TOKEN_PREFERENCES_KEY].orEmpty() }

    override val expirationDatetime: Flow<Long>
        get() = applicationContext.authenticationPreferencesDataStore.data.map { settings ->
            settings[EXPIRATION_PREFERENCES_KEY] ?: 0
        }

    override suspend fun insertToken(token: String) {
        applicationContext.authenticationPreferencesDataStore.edit { settings ->
            settings[TOKEN_PREFERENCES_KEY] = token
            settings[EXPIRATION_PREFERENCES_KEY] = System.currentTimeMillis() + 10000
        }
    }
}