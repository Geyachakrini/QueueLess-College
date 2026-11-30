package com.queueless.college.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.model.UserRole
import com.queueless.college.data.repository.AuthOutcome
import com.queueless.college.data.repository.RegistrationRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Authenticated(val profile: UserProfile) : AuthUiState
    data class ResetEmailSent(val email: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel : ViewModel() {

    private val authRepository = ServiceLocator.authRepository
    private val preferences = ServiceLocator.preferences

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    val isFirebaseConnected: Boolean
        get() = authRepository.isFirebaseConnected

    val hasCompletedOnboarding: Boolean
        get() = preferences.hasCompletedOnboarding

    fun markOnboardingCompleted() {
        preferences.hasCompletedOnboarding = true
    }

    fun checkExistingSession(onUnauthenticated: () -> Unit) {
        viewModelScope.launch {
            val profile = authRepository.getCurrentUserProfile()
            if (profile != null) {
                _currentUser.value = profile
                _uiState.value = AuthUiState.Authenticated(profile)
            } else {
                onUnauthenticated()
            }
        }
    }

    fun signIn(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val result = authRepository.signIn(email, password)) {
                is AuthOutcome.Success -> {
                    _currentUser.value = result.data
                    _uiState.value = AuthUiState.Authenticated(result.data)
                }
                is AuthOutcome.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun registerStudent(request: RegistrationRequest) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val result = authRepository.registerStudent(request)) {
                is AuthOutcome.Success -> {
                    _currentUser.value = result.data
                    _uiState.value = AuthUiState.Authenticated(result.data)
                }
                is AuthOutcome.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val result = authRepository.sendPasswordReset(email)) {
                is AuthOutcome.Success -> {
                    _uiState.value = AuthUiState.ResetEmailSent(email.trim())
                }
                is AuthOutcome.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun signInDemo(role: UserRole) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val result = authRepository.signInDemoRole(role)) {
                is AuthOutcome.Success -> {
                    _currentUser.value = result.data
                    _uiState.value = AuthUiState.Authenticated(result.data)
                }
                is AuthOutcome.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _currentUser.value = null
        _uiState.value = AuthUiState.Idle
    }

    fun clearTransientState() {
        if (_uiState.value is AuthUiState.Error || _uiState.value is AuthUiState.ResetEmailSent) {
            _uiState.value = AuthUiState.Idle
        }
    }
}
