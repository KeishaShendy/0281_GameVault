package com.example.gamevault.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApiService {
    @GET("users/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMe(@Body request: UpdateProfileRequest): Response<ApiResponse<UpdateProfileData>>

    @GET("users")
    suspend fun getUsers(@Query("search") search: String? = null): Response<ApiResponse<List<UserDto>>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    @POST("users")
    suspend fun createUser(@Body request: AdminCreateUserRequest): Response<ApiResponse<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: AdminUpdateUserRequest
    ): Response<ApiResponse<UserDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse<Any?>>
}