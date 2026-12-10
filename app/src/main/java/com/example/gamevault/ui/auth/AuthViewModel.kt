package com.example.gamevault.ui.auth

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.local.SessionManager
import com.example.gamevault.data.remote.UserDto
import com.example.gamevault.data.repository.AuthRepository
import com.example.gamevault.data.repository.AuthResult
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
        when {
            identifier.isBlank() || password.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_login_empty))
                }
                return
            }
            password.length < 8 -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_password_min8))
                }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.login(identifier, password)) {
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
        when {
            fullName.isBlank() || username.isBlank() || email.isBlank() || password.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_register_empty))
                }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_email_invalid))
                }
                return
            }
            password.length < 8 -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_password_min8))
                }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.register(fullName, username, email, password)) {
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