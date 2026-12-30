package com.example.gamevault.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.local.SessionManager
import com.example.gamevault.data.remote.UserDto
import com.example.gamevault.data.repository.AuthRepository
import com.example.gamevault.data.repository.AuthResult
import com.example.gamevault.utils.InputValidator
import com.example.gamevault.utils.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSessionChecked: Boolean = false,
    val isStartupNetworkError: Boolean = false,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = AuthRepository(appContext, SessionManager(appContext))

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun checkSession() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isSessionChecked = false,
                    isStartupNetworkError = false,
                    errorMessage = null
                )
            }
            when (val result = repository.verifyActiveSession()) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSessionChecked = true,
                        isStartupNetworkError = false,
                        currentUser = result.data
                    )
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSessionChecked = !result.isNetworkError,
                        isStartupNetworkError = result.isNetworkError,
                        currentUser = null,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return
        val validated = when (val res = InputValidator.validateLogin(appContext, identifier, password)) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(errorMessage = res.message) }
                return
            }
            is ValidationResult.Valid -> res.data
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.login(validated.identifier, validated.password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, currentUser = result.data, errorMessage = null)
                    }
                    onSuccess()
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun register(
        fullName: String,
        username: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isLoading) return
        val validated = when (
            val res = InputValidator.validateRegister(appContext, fullName, username, email, password)
        ) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(errorMessage = res.message) }
                return
            }
            is ValidationResult.Valid -> res.data
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (
                val result = repository.register(
                    validated.fullName,
                    validated.username,
                    validated.email,
                    validated.password
                )
            ) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = appContext.getString(R.string.msg_register_success),
                            errorMessage = null
                        )
                    }
                    onSuccess()
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun updateCurrentUser(user: UserDto) {
        _uiState.update { it.copy(currentUser = user) }
    }

    fun forceLogoutState(message: String) {
        _uiState.update {
            AuthUiState(
                isSessionChecked = true,
                currentUser = null,
                successMessage = message
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.logout()
            val message = if (result is AuthResult.Success) result.data else null
            _uiState.update {
                AuthUiState(
                    isSessionChecked = true,
                    currentUser = null,
                    successMessage = message
                )
            }
            onLoggedOut()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}