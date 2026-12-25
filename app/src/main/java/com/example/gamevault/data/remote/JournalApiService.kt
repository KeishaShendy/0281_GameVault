package com.example.gamevault.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface JournalApiService {
    @GET("journals")
    suspend fun getJournals(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<JournalDto>>>

    @GET("journals/{id}")
    suspend fun getJournalById(@Path("id") id: Int): Response<ApiResponse<JournalDto>>

    @POST("journals")
    suspend fun createJournal(@Body request: JournalRequest): Response<ApiResponse<JournalDto>>

    @PUT("journals/{id}")
    suspend fun updateJournal(
        @Path("id") id: Int,
        @Body request: JournalRequest
    ): Response<ApiResponse<JournalDto>>

    @DELETE("journals/{id}")
    suspend fun deleteJournal(@Path("id") id: Int): Response<ApiResponse<Any?>>
}