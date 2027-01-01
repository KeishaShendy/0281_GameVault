package com.example.gamevault.ui.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.data.remote.GenreDto
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.GameRepository
import com.example.gamevault.data.repository.GenreRepository
import com.example.gamevault.utils.InputValidator
import com.example.gamevault.utils.ValidationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

    private var loadGamesJob: Job? = null

    fun loadInitialData() {
        loadGenresList()
        loadGames()
    }

    fun loadGenresList() {
        viewModelScope.launch {
            when (val result = genreRepository.getGenres()) {
                is ApiResult.Success -> _uiState.update { it.copy(genres = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun loadGames(
        search: String = _uiState.value.searchQuery,
        genreId: Int? = _uiState.value.selectedGenreFilterId
    ) {
        val cleanSearch = search.take(100)
        loadGamesJob?.cancel()
        loadGamesJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    searchQuery = cleanSearch,
                    selectedGenreFilterId = genreId,
                    errorMessage = null
                )
            }
            when (val result = gameRepository.getGames(cleanSearch, genreId)) {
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
            _uiState.update { it.copy(isLoading = true, selectedGame = null, errorMessage = null) }
            when (val result = gameRepository.getGameById(gameId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedGame = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, selectedGame = null, errorMessage = result.message)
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
        if (_uiState.value.isSubmitting) return

        val validated = when (
            val res = InputValidator.validateGame(
                context = appContext,
                genreId = genreId,
                titleRaw = title,
                platformRaw = platform,
                releaseYearRaw = releaseYearText,
                developerRaw = developer,
                synopsisRaw = synopsis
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
            val result = if (editGameId != null) {
                gameRepository.updateGame(
                    id = editGameId,
                    genreId = validated.genreId,
                    title = validated.title,
                    platform = validated.platform,
                    releaseYear = validated.releaseYear,
                    developer = validated.developer,
                    synopsis = validated.synopsis
                )
            } else {
                gameRepository.createGame(
                    genreId = validated.genreId,
                    title = validated.title,
                    platform = validated.platform,
                    releaseYear = validated.releaseYear,
                    developer = validated.developer,
                    synopsis = validated.synopsis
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
        if (_uiState.value.isSubmitting) return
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

    fun resetState() {
        loadGamesJob?.cancel()
        _uiState.value = GameUiState()
    }
}