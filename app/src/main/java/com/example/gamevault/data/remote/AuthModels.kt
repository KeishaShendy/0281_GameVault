package com.example.gamevault.data.remote

import com.google.gson.annotations.SerializedName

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

data class AuthResponse(
    val message: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: UserDto
)

data class RegisterResponse(
    val message: String,
    val user: UserDto
)

data class MeResponse(
    val user: UserDto
)

data class MessageResponse(
    val message: String
)