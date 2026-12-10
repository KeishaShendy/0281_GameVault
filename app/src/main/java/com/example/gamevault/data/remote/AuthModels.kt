package com.example.gamevault.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errors: List<String>? = null
)

data class UserDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val email: String,
    val role: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class LogoutRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: UserDto
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val password: String? = null
)

data class UpdateProfileData(
    val user: UserDto,
    val relogin: Boolean
)