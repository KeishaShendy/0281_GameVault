package com.example.gamevault.ui.journals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.local.LocalFileResult
import com.example.gamevault.data.local.LocalJournalFileRepository
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.data.remote.JournalDto
import com.example.gamevault.data.remote.JournalRequest
import com.example.gamevault.data.repository.ApiResult
import com.example.gamevault.data.repository.GameRepository
import com.example.gamevault.data.repository.JournalRepository
import com.example.gamevault.utils.JournalValidationResult
import com.example.gamevault.utils.JournalValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JournalUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val journals: List<JournalDto> = emptyList(),
    val games: List<GameDto> = emptyList(),
    val selectedJournal: JournalDto? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: String? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class JournalViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val journalRepository = JournalRepository(appContext)
    private val gameRepository = GameRepository(appContext)
    private val localFileRepository = LocalJournalFileRepository(appContext)

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    fun loadGamesForForm() {
        viewModelScope.launch {
            val result = gameRepository.getGames()
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(games = result.data) }
            }
        }
    }

    fun loadJournals(
        search: String = _uiState.value.searchQuery,
        status: String? = _uiState.value.selectedStatusFilter
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    searchQuery = search,
                    selectedStatusFilter = status,
                    errorMessage = null
                )
            }
            when (val result = journalRepository.getJournals(search, status)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, journals = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadJournalDetail(journalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = journalRepository.getJournalById(journalId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedJournal = result.data, errorMessage = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun saveJournal(
        editJournalId: Int?,
        gameId: Int?,
        entryTitle: String,
        reviewContent: String,
        rating: Int,
        playStatus: String,
        playHoursText: String,
        playedDate: String,
        onSuccess: () -> Unit
    ) {
        val validated = when (
            val v = JournalValidator.validate(
                context = appContext,
                gameId = gameId,
                entryTitleRaw = entryTitle,
                reviewContentRaw = reviewContent,
                rating = rating,
                playStatusRaw = playStatus,
                playHoursText = playHoursText,
                playedDateRaw = playedDate
            )
        ) {
            is JournalValidationResult.Invalid -> {
                _uiState.update { it.copy(errorMessage = v.message) }
                return
            }
            is JournalValidationResult.Valid -> v.data
        }

        val request = JournalRequest(
            gameId = validated.gameId,
            entryTitle = validated.entryTitle,
            reviewContent = validated.reviewContent,
            rating = validated.rating,
            playStatus = validated.playStatus,
            playHours = validated.playHours,
            playedDate = validated.playedDate
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (editJournalId != null) {
                journalRepository.updateJournal(editJournalId, request)
            } else {
                journalRepository.createJournal(request)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedJournal = result.data,
                            actionMessage = result.message,
                            errorMessage = null
                        )
                    }
                    loadJournals()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteJournal(journalId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = journalRepository.deleteJournal(journalId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, actionMessage = result.message, errorMessage = null)
                    }
                    loadJournals()
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    // Ekspor seluruh jurnal milik Gamer aktif ke file lokal .txt (CRUDS 5 Create)
    fun exportCurrentJournalsToLocalFile(
        userId: Int,
        gamerDisplayName: String,
        rawFileName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            // Ambil seluruh jurnal milik Gamer tanpa filter agar rekap lengkap
            val sourceJournals = when (val allResult = journalRepository.getJournals(null, null)) {
                is ApiResult.Success -> allResult.data
                is ApiResult.Error -> _uiState.value.journals
            }

            when (
                val exportResult = localFileRepository.exportJournals(
                    userId = userId,
                    gamerDisplayName = gamerDisplayName,
                    rawFileName = rawFileName,
                    journals = sourceJournals
                )
            ) {
                is LocalFileResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            actionMessage = exportResult.message,
                            errorMessage = null
                        )
                    }
                    onSuccess()
                }
                is LocalFileResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = exportResult.message)
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
    }
}