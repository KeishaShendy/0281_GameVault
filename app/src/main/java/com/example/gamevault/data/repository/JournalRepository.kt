package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.JournalDto
import com.example.gamevault.data.remote.JournalRequest

class JournalRepository(private val context: Context) {
    private val api get() = ApiClient.journalService

    suspend fun getJournals(
        search: String? = null,
        status: String? = null
    ): ApiResult<List<JournalDto>> {
        val searchQuery = search?.trim()?.takeIf { it.isNotEmpty() }
        val statusQuery = status?.trim()?.takeIf { it.isNotEmpty() }
        return RepositoryHelper.safeCall(context) { api.getJournals(searchQuery, statusQuery) }
    }

    suspend fun getJournalById(id: Int): ApiResult<JournalDto> {
        return RepositoryHelper.safeCall(context) { api.getJournalById(id) }
    }

    suspend fun createJournal(request: JournalRequest): ApiResult<JournalDto> {
        return RepositoryHelper.safeCall(context) { api.createJournal(request) }
    }

    suspend fun updateJournal(id: Int, request: JournalRequest): ApiResult<JournalDto> {
        return RepositoryHelper.safeCall(context) { api.updateJournal(id, request) }
    }

    suspend fun deleteJournal(id: Int): ApiResult<String> {
        return RepositoryHelper.safeUnitCall(context) { api.deleteJournal(id) }
    }
}