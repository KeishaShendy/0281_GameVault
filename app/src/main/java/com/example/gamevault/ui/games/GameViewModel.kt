package com.example.gamevault.ui.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.data.remote.GenreDto
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.GameRepository
import com.example.gamevault.data.repository.GenreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class GameUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val games: List<GameDto> = emptyList(),
    val genres: List<GenreDto> = emptyList(),
    val selectedGame: GameDto? = null,
    val searchQuery: String = "",
    val selectedGenreFilterId: Int? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val gameRepository = GameRepository(appContext)
    private val genreRepository = GenreRepository(appContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun loadInitialData() {
        loadGenresList()
        loadGames()
    }

    fun loadGenresList() {
        viewModelScope.launch {
            val result = genreRepository.getGenres()
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(genres = result.data) }
            }
        }
    }

    fun loadGames(
        search: String = _uiState.value.searchQuery,
        genreId: Int? = _uiState.value.selectedGenreFilterId
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    searchQuery = search,
                    selectedGenreFilterId = genreId,
                    errorMessage = null
                )
            }
            when (val result = gameRepository.getGames(search, genreId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, games = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadGameDetail(gameId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = gameRepository.getGameById(gameId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedGame = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun saveGame(
        editGameId: Int?,
        genreId: Int?,
        title: String,
        platform: String,
        releaseYearText: String,
        developer: String,
        synopsis: String,
        onSuccess: () -> Unit
    ) {
        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1
        val parsedYear = releaseYearText.trim().toIntOrNull()

        if (genreId == null || title.isBlank() || platform.isBlank() || developer.isBlank() || releaseYearText.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = appContext.getString(R.string.err_game_fields_empty))
            }
            return
        }

        if (parsedYear == null || parsedYear < 1970 || parsedYear > maxYear) {
            _uiState.update {
                it.copy(errorMessage = appContext.getString(R.string.err_game_year_range, maxYear))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (editGameId != null) {
                gameRepository.updateGame(
                    id = editGameId,
                    genreId = genreId,
                    title = title,
                    platform = platform,
                    releaseYear = parsedYear,
                    developer = developer,
                    synopsis = synopsis
                )
            } else {
                gameRepository.createGame(
                    genreId = genreId,
                    title = title,
                    platform = platform,
                    releaseYear = parsedYear,
                    developer = developer,
                    synopsis = synopsis
                )
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedGame = result.data,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadGames()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteGame(gameId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = gameRepository.deleteGame(gameId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadGames()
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