package com.example.gamevault.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GameApiService {
    @GET("games")
    suspend fun getGames(
        @Query("search") search: String? = null,
        @Query("genre_id") genreId: Int? = null
    ): Response<ApiResponse<List<GameDto>>>

    @GET("games/{id}")
    suspend fun getGameById(@Path("id") id: Int): Response<ApiResponse<GameDto>>

    @POST("games")
    suspend fun createGame(@Body request: GameRequest): Response<ApiResponse<GameDto>>

    @PUT("games/{id}")
    suspend fun updateGame(
        @Path("id") id: Int,
        @Body request: GameRequest
    ): Response<ApiResponse<GameDto>>

    @DELETE("games/{id}")
    suspend fun deleteGame(@Path("id") id: Int): Response<ApiResponse<Any?>>
}