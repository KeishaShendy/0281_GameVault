package com.example.gamevault.data.remote

import com.google.gson.annotations.SerializedName

data class JournalDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("author_username") val authorUsername: String? = null,
    @SerializedName("author_name") val authorName: String? = null,
    @SerializedName("game_id") val gameId: Int,
    @SerializedName("game_title") val gameTitle: String,
    @SerializedName("game_platform") val gamePlatform: String? = null,
    @SerializedName("entry_title") val entryTitle: String,
    @SerializedName("review_content") val reviewContent: String,
    val rating: Int,
    @SerializedName("play_status") val playStatus: String,
    @SerializedName("play_hours") val playHours: Double,
    @SerializedName("played_date") val playedDate: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class JournalRequest(
    @SerializedName("game_id") val gameId: Int,
    @SerializedName("entry_title") val entryTitle: String,
    @SerializedName("review_content") val reviewContent: String,
    val rating: Int,
    @SerializedName("play_status") val playStatus: String,
    @SerializedName("play_hours") val playHours: Double,
    @SerializedName("played_date") val playedDate: String
)