package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.GenreDto
import com.example.gamevault.data.remote.GenreRequest

class GenreRepository(private val context: Context) {
    private val api get() = ApiClient.genreService

    suspend fun getGenres(search: String? = null): ApiResult<List<GenreDto>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return RepositoryHelper.safeCall(context) { api.getGenres(query) }
    }

    suspend fun getGenreById(id: Int): ApiResult<GenreDto> {
        return RepositoryHelper.safeCall(context) { api.getGenreById(id) }
    }

    suspend fun createGenre(name: String, description: String?): ApiResult<GenreDto> {
        return RepositoryHelper.safeCall(context) {
            api.createGenre(
                GenreRequest(
                    name = name.trim(),
                    description = description?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun updateGenre(id: Int, name: String, description: String?): ApiResult<GenreDto> {
        return RepositoryHelper.safeCall(context) {
            api.updateGenre(
                id,
                GenreRequest(
                    name = name.trim(),
                    description = description?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun deleteGenre(id: Int): ApiResult<String> {
        return RepositoryHelper.safeUnitCall(context) { api.deleteGenre(id) }
    }
}