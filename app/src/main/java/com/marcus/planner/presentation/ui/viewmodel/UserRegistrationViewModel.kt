package com.marcus.planner.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcus.planner.data.datasource.AuthenticationLocalDataSource
import com.marcus.planner.data.datasource.UserRegistrationLocalDataSource
import com.marcus.planner.data.di.MainServiceLocator
import com.marcus.planner.domain.model.Profile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val mockTOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFt" +
        "ZSI6IkpvaG4gRG9lIiwiYWRtaW4iOnRydWUsImlhdCI6MTUxNjIzOTAyMn0.KMUFsIDTnFmyG3nMiGM6H9FNFUROf3w" +
        "h7SmqJp-QV30".trimIndent()


class UserRegistrationViewModel : ViewModel() {
    private val userRegistrationLocalDataSource: UserRegistrationLocalDataSource by lazy {
        MainServiceLocator.userRegistrationLocalDataSource
    }

    private val authenticationLocalDataSource: AuthenticationLocalDataSource by lazy {
        MainServiceLocator.authenticationLocalDataSource
    }

    private val _profile: MutableStateFlow<Profile> = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    private val _isProfileValid: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isProfileValid: StateFlow<Boolean> = _isProfileValid.asStateFlow()

    private val _isTokenValid: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val isTokenValid: StateFlow<Boolean?> = _isTokenValid.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                userRegistrationLocalDataSource.profile.collect { profile ->
                    _profile.value = profile
                }
            }

            launch {
                while (true) {
                    val tokenExpiration =
                        authenticationLocalDataSource.expirationDatetime.firstOrNull()
                    tokenExpiration?.let { tokenExpiration ->
                        _isTokenValid.value = tokenExpiration >= System.currentTimeMillis()
                    }
                    delay(5000)
                }
            }
        }

    }

    fun getIsUserRegistered(): Boolean {
        return userRegistrationLocalDataSource.getIsUserRegistered()
    }

    fun updateProfile(
        name: String? = null,
        email: String? = null,
        phone: String? = null,
        image: String? = null
    ) {
        if (name == null && email == null && phone == null && image == null) return

        _profile.update { currentProfile ->
            val updatedProfile = currentProfile.copy(
                name = name ?: currentProfile.name,
                email = email ?: currentProfile.email,
                phone = phone ?: currentProfile.phone,
                image = image ?: currentProfile.image
            )
            _isProfileValid.update { updatedProfile.isValid() }
            updatedProfile
        }

    }

    fun saveProfile(onCompleted: () -> Unit) {
        viewModelScope.launch {
            userRegistrationLocalDataSource.saveProfile(profile = profile.value)
            userRegistrationLocalDataSource.saveIsUserRegistered(true)
            authenticationLocalDataSource.insertToken(token = mockTOKEN)
            _isTokenValid.value = true

            onCompleted()

        }
    }

    fun getNewToken(){
        viewModelScope.launch {
            authenticationLocalDataSource.insertToken(mockTOKEN)
            _isTokenValid.value = true
        }
    }
}
