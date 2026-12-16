package com.example.gamevault.data.remote

import com.google.gson.annotations.SerializedName

// === CRUDS 1: Manajemen Pengguna Admin ===
data class AdminCreateUserRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val role: String
)

data class AdminUpdateUserRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val email: String,
    val role: String,
    val password: String? = null
)

// === CRUDS 2: Master Genre ===
data class GenreDto(
    val id: Int,
    val name: String,
    val description: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class GenreRequest(
    val name: String,
    val description: String? = null
)

// === CRUDS 3: Katalog Judul Game ===
data class GameDto(
    val id: Int,
    @SerializedName("genre_id") val genreId: Int,
    @SerializedName("genre_name") val genreName: String,
    val title: String,
    val platform: String,
    @SerializedName("release_year") val releaseYear: Int,
    val developer: String,
    val synopsis: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class GameRequest(
    @SerializedName("genre_id") val genreId: Int,
    val title: String,
    val platform: String,
    @SerializedName("release_year") val releaseYear: Int,
    val developer: String,
    val synopsis: String? = null
)