package com.example.gamevault.data.repository

import com.example.gamevault.data.local.SessionManager
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.LoginRequest
import com.example.gamevault.data.remote.RefreshRequest
import com.example.gamevault.data.remote.RegisterRequest
import com.example.gamevault.data.remote.UserDto
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
}

class AuthRepository(private val sessionManager: SessionManager) {

    private val api = ApiClient.authService
    private val gson = Gson()

    private fun <T> parseError(response: Response<T>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                val json = gson.fromJson(raw, JsonObject::class.java)
                json.get("message")?.asString ?: fallback
            } else {
                fallback
            }
        } catch (e: Exception) {
            fallback
        }
    }

    suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): AuthResult<String> {
        return try {
            val response = api.register(
                RegisterRequest(fullName.trim(), username.trim(), email.trim(), password)
            )
            if (response.isSuccessful) {
                AuthResult.Success(response.body()?.message ?: "Registrasi berhasil.")
            } else {
                AuthResult.Error(parseError(response, "Registrasi gagal (${response.code()})."))
            }
        } catch (e: Exception) {
            AuthResult.Error("Gagal terhubung ke server. Pastikan XAMPP dan API aktif.")
        }
    }

    suspend fun login(identifier: String, password: String): AuthResult<UserDto> {
        return try {
            val response = api.login(LoginRequest(identifier.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveTokens(body.accessToken, body.refreshToken)
                AuthResult.Success(body.user)
            } else {
                AuthResult.Error(parseError(response, "Login gagal. Periksa kredensial Anda."))
            }
        } catch (e: Exception) {
            AuthResult.Error("Gagal terhubung ke server. Pastikan XAMPP dan API aktif.")
        }
    }

    suspend fun verifyActiveSession(): AuthResult<UserDto?> {
        val accessToken = sessionManager.getAccessToken()
        val refreshToken = sessionManager.getRefreshToken()
        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
            return AuthResult.Success(null)
        }

        return try {
            val meResponse = api.getMe("Bearer $accessToken")
            when {
                meResponse.isSuccessful && meResponse.body() != null -> {
                    AuthResult.Success(meResponse.body()!!.user)
                }
                meResponse.code() == 401 -> {
                    refreshSession(refreshToken)
                }
                else -> {
                    AuthResult.Error("Gagal memverifikasi sesi (${meResponse.code()}).")
                }
            }
        } catch (e: Exception) {
            AuthResult.Error("Tidak dapat terhubung ke server untuk memverifikasi sesi.")
        }
    }

    private suspend fun refreshSession(refreshToken: String): AuthResult<UserDto?> {
        return try {
            val refreshResponse = api.refresh(RefreshRequest(refreshToken))
            if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
                val body = refreshResponse.body()!!
                sessionManager.saveTokens(body.accessToken, body.refreshToken)
                AuthResult.Success(body.user)
            } else {
                sessionManager.clearSession()
                AuthResult.Success(null)
            }
        } catch (e: Exception) {
            AuthResult.Error("Gagal memperbarui sesi. Periksa koneksi server.")
        }
    }

    suspend fun logout(): AuthResult<String> {
        val accessToken = sessionManager.getAccessToken()
        try {
            if (!accessToken.isNullOrBlank()) {
                api.logout("Bearer $accessToken")
            }
        } catch (_: Exception) {
        } finally {
            sessionManager.clearSession()
        }
        return AuthResult.Success("Logout berhasil.")
    }
}