package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.data.remote.GameRequest

class GameRepository(private val context: Context) {
    private val api get() = ApiClient.gameService

    suspend fun getGames(search: String? = null, genreId: Int? = null): ApiResult<List<GameDto>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return RepositoryHelper.safeCall(context) { api.getGames(query, genreId) }
    }

    suspend fun getGameById(id: Int): ApiResult<GameDto> {
        return RepositoryHelper.safeCall(context) { api.getGameById(id) }
    }

    suspend fun createGame(
        genreId: Int,
        title: String,
        platform: String,
        releaseYear: Int,
        developer: String,
        synopsis: String?
    ): ApiResult<GameDto> {
        return RepositoryHelper.safeCall(context) {
            api.createGame(
                GameRequest(
                    genreId = genreId,
                    title = title.trim(),
                    platform = platform.trim(),
                    releaseYear = releaseYear,
                    developer = developer.trim(),
                    synopsis = synopsis?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun updateGame(
        id: Int,
        genreId: Int,
        title: String,
        platform: String,
        releaseYear: Int,
        developer: String,
        synopsis: String?
    ): ApiResult<GameDto> {
        return RepositoryHelper.safeCall(context) {
            api.updateGame(
                id,
                GameRequest(
                    genreId = genreId,
                    title = title.trim(),
                    platform = platform.trim(),
                    releaseYear = releaseYear,
                    developer = developer.trim(),
                    synopsis = synopsis?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun deleteGame(id: Int): ApiResult<String> {
        return RepositoryHelper.safeUnitCall(context) { api.deleteGame(id) }
    }
}