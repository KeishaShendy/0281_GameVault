package com.example.gamevault.ui.localfiles

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.local.LocalFileResult
import com.example.gamevault.data.local.LocalJournalFileRepository
import com.example.gamevault.data.local.LocalRecapDetail
import com.example.gamevault.data.local.LocalRecapFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalFileUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val files: List<LocalRecapFile> = emptyList(),
    val selectedFile: LocalRecapDetail? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class LocalFileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalJournalFileRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(LocalFileUiState())
    val uiState: StateFlow<LocalFileUiState> = _uiState.asStateFlow()

    fun loadFiles(userId: Int, search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = search, errorMessage = null) }
            when (val result = repository.listFiles(userId, search)) {
                is LocalFileResult.Success -> _uiState.update {
                    it.copy(isLoading = false, files = result.data, errorMessage = null)
                }
                is LocalFileResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadFileDetail(userId: Int, fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.readFile(userId, fileName)) {
                is LocalFileResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedFile = result.data, errorMessage = null)
                }
                is LocalFileResult.Error -> _uiState.update {
                    it.copy(isLoading = false, selectedFile = null, errorMessage = result.message)
                }
            }
        }
    }

    fun updateFile(
        userId: Int,
        originalFileName: String,
        newFileName: String,
        newContent: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.updateFile(userId, originalFileName, newFileName, newContent)) {
                is LocalFileResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedFile = result.data,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadFiles(userId)
                    onSuccess(result.data.fileName)
                }
                is LocalFileResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteFile(userId: Int, fileName: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.deleteFile(userId, fileName)) {
                is LocalFileResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedFile = null,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadFiles(userId)
                    onSuccess()
                }
                is LocalFileResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
    }
}