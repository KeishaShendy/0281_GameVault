package com.example.gamevault.ui.genres

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.remote.GenreDto
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.GenreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GenreUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val genres: List<GenreDto> = emptyList(),
    val selectedGenre: GenreDto? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class GenreViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = GenreRepository(appContext)

    private val _uiState = MutableStateFlow(GenreUiState())
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    fun loadGenres(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = search, errorMessage = null) }
            when (val result = repository.getGenres(search)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, genres = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadGenreDetail(genreId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getGenreById(genreId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedGenre = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun createGenre(name: String, description: String, onSuccess: () -> Unit) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_genre_name_empty)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.createGenre(name, description)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadGenres()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun updateGenre(genreId: Int, name: String, description: String, onSuccess: () -> Unit) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_genre_name_empty)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.updateGenre(genreId, name, description)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedGenre = result.data,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadGenres()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteGenre(genreId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.deleteGenre(genreId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadGenres()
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