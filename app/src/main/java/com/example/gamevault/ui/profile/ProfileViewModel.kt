package com.example.gamevault.ui.profile

import android.app.Application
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

data class ProfileUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = AuthRepository(appContext, SessionManager(appContext))

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun saveProfile(
        fullName: String,
        username: String,
        newPassword: String,
        onUpdated: (UserDto) -> Unit,
        onRequireRelogin: (String) -> Unit
    ) {
        when {
            fullName.isBlank() || username.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_profile_empty))
                }
                return
            }
            newPassword.isNotBlank() && newPassword.length < 8 -> {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.err_new_password_min8))
                }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.updateProfile(fullName, username, newPassword)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = result.message, errorMessage = null)
                    }
                    if (result.data.relogin) {
                        onRequireRelogin(result.message)
                    } else {
                        onUpdated(result.data.user)
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    if (result.isUnauthorized) {
                        onRequireRelogin(result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}