package com.example.gamevault.ui.users

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.remote.UserDto
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserListUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val selectedUser: UserDto? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = UserRepository(appContext)

    private val _uiState = MutableStateFlow(UserListUiState())
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()

    fun loadUsers(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = search, errorMessage = null) }
            when (val result = repository.getUsers(search)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, users = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadUserDetail(userId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getUserById(userId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedUser = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun createUser(
        fullName: String,
        username: String,
        email: String,
        password: String,
        role: String,
        onSuccess: () -> Unit
    ) {
        when {
            fullName.isBlank() || username.isBlank() || email.isBlank() -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_user_form_empty)) }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_email_invalid)) }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_user_password_required)) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.createUser(fullName, username, email, password, role)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadUsers()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun updateUser(
        userId: Int,
        fullName: String,
        username: String,
        email: String,
        role: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        when {
            fullName.isBlank() || username.isBlank() || email.isBlank() -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_user_form_empty)) }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_email_invalid)) }
                return
            }
            password.isNotBlank() && password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_new_password_min8)) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.updateUser(userId, fullName, username, email, role, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedUser = result.data,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadUsers()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteUser(userId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.deleteUser(userId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadUsers()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
    }
}