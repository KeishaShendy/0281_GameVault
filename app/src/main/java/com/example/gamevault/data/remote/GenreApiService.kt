package com.example.gamevault.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GenreApiService {
    @GET("genres")
    suspend fun getGenres(@Query("search") search: String? = null): Response<ApiResponse<List<GenreDto>>>

    @GET("genres/{id}")
    suspend fun getGenreById(@Path("id") id: Int): Response<ApiResponse<GenreDto>>

    @POST("genres")
    suspend fun createGenre(@Body request: GenreRequest): Response<ApiResponse<GenreDto>>

    @PUT("genres/{id}")
    suspend fun updateGenre(
        @Path("id") id: Int,
        @Body request: GenreRequest
    ): Response<ApiResponse<GenreDto>>

    @DELETE("genres/{id}")
    suspend fun deleteGenre(@Path("id") id: Int): Response<ApiResponse<Any?>>
}