package com.example.gamevault.ui.users

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.remote.UserDto
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.UserRepository
import com.example.gamevault.utils.InputValidator
import com.example.gamevault.utils.ValidationResult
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
        val cleanSearch = search.take(100)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = cleanSearch, errorMessage = null) }
            when (val result = repository.getUsers(cleanSearch)) {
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
        if (_uiState.value.isSubmitting) return
        val validated = when (
            val res = InputValidator.validateAdminUser(
                appContext, fullName, username, email, role, password, isCreate = true
            )
        ) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(errorMessage = res.message) }
                return
            }
            is ValidationResult.Valid -> res.data
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (
                val result = repository.createUser(
                    validated.fullName,
                    validated.username,
                    validated.email,
                    validated.password.orEmpty(),
                    validated.role
                )
            ) {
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
        if (_uiState.value.isSubmitting) return
        val validated = when (
            val res = InputValidator.validateAdminUser(
                appContext, fullName, username, email, role, password, isCreate = false
            )
        ) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(errorMessage = res.message) }
                return
            }
            is ValidationResult.Valid -> res.data
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (
                val result = repository.updateUser(
                    userId,
                    validated.fullName,
                    validated.username,
                    validated.email,
                    validated.role,
                    validated.password.orEmpty()
                )
            ) {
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
        if (_uiState.value.isSubmitting) return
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