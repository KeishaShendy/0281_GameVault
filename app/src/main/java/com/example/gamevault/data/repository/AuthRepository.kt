package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.R
import com.example.gamevault.data.local.SessionManager
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.LoginRequest
import com.example.gamevault.data.remote.LogoutRequest
import com.example.gamevault.data.remote.RefreshRequest
import com.example.gamevault.data.remote.RegisterRequest
import com.example.gamevault.data.remote.UpdateProfileData
import com.example.gamevault.data.remote.UpdateProfileRequest
import com.example.gamevault.data.remote.UserDto
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

sealed class AuthResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : AuthResult<T>()
    data class Error(
        val message: String,
        val isNetworkError: Boolean = false,
        val isUnauthorized: Boolean = false
    ) : AuthResult<Nothing>()
}

class AuthRepository(
    private val context: Context,
    private val sessionManager: SessionManager
) {
    private val authApi get() = ApiClient.authService
    private val userApi get() = ApiClient.userService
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
            val response = authApi.register(
                RegisterRequest(fullName.trim(), username.trim(), email.trim(), password)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                AuthResult.Success(
                    response.body()?.message ?: context.getString(R.string.msg_register_success)
                )
            } else {
                AuthResult.Error(
                    parseError(
                        response,
                        context.getString(R.string.err_register_failed_code, response.code())
                    )
                )
            }
        } catch (e: IOException) {
            AuthResult.Error(
                context.getString(R.string.err_network_server),
                isNetworkError = true
            )
        } catch (e: Exception) {
            AuthResult.Error(context.getString(R.string.err_register_generic))
        }
    }

    suspend fun login(identifier: String, password: String): AuthResult<UserDto> {
        return try {
            val response = authApi.login(LoginRequest(identifier.trim(), password))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                sessionManager.saveTokens(body.data.accessToken, body.data.refreshToken)
                AuthResult.Success(body.data.user, body.message)
            } else {
                AuthResult.Error(
                    parseError(response, context.getString(R.string.err_login_failed))
                )
            }
        } catch (e: IOException) {
            AuthResult.Error(
                context.getString(R.string.err_network_server),
                isNetworkError = true
            )
        } catch (e: Exception) {
            AuthResult.Error(context.getString(R.string.err_login_generic))
        }
    }

    suspend fun verifyActiveSession(): AuthResult<UserDto?> {
        val accessToken = sessionManager.getAccessToken()
        val refreshToken = sessionManager.getRefreshToken()
        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
            return AuthResult.Success(null)
        }

        return try {
            val meResponse = userApi.getMe()
            val body = meResponse.body()
            when {
                meResponse.isSuccessful && body?.success == true && body.data != null -> {
                    AuthResult.Success(body.data)
                }
                meResponse.code() == 401 -> {
                    sessionManager.clearSession()
                    AuthResult.Success(null)
                }
                else -> {
                    AuthResult.Error(
                        parseError(
                            meResponse,
                            context.getString(R.string.err_verify_session_code, meResponse.code())
                        )
                    )
                }
            }
        } catch (e: IOException) {
            AuthResult.Error(
                context.getString(R.string.err_network_verify_session),
                isNetworkError = true
            )
        } catch (e: Exception) {
            AuthResult.Error(context.getString(R.string.err_verify_session_generic))
        }
    }

    suspend fun updateProfile(
        fullName: String,
        username: String,
        newPassword: String?
    ): AuthResult<UpdateProfileData> {
        return try {
            val passwordToSend = newPassword?.takeIf { it.isNotBlank() }
            val response = userApi.updateMe(
                UpdateProfileRequest(
                    fullName = fullName.trim(),
                    username = username.trim(),
                    password = passwordToSend
                )
            )
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true && body.data != null -> {
                    if (body.data.relogin) {
                        sessionManager.clearSession()
                    }
                    AuthResult.Success(body.data, body.message)
                }
                response.code() == 401 -> {
                    sessionManager.clearSession()
                    AuthResult.Error(
                        context.getString(R.string.err_session_expired),
                        isUnauthorized = true
                    )
                }
                else -> {
                    AuthResult.Error(
                        parseError(
                            response,
                            context.getString(R.string.err_update_profile_code, response.code())
                        )
                    )
                }
            }
        } catch (e: IOException) {
            AuthResult.Error(
                context.getString(R.string.err_network_update_profile),
                isNetworkError = true
            )
        } catch (e: Exception) {
            AuthResult.Error(context.getString(R.string.err_update_profile_generic))
        }
    }

    suspend fun logout(): AuthResult<String> {
        val refreshToken = sessionManager.getRefreshToken()
        var serverConfirmed = false
        try {
            if (!refreshToken.isNullOrBlank()) {
                val res = authApi.logout(LogoutRequest(refreshToken))
                if (res.isSuccessful) {
                    serverConfirmed = true
                } else if (res.code() == 401) {
                    val refreshRes = withContext(Dispatchers.IO) {
                        authApi.refreshSync(RefreshRequest(refreshToken)).execute()
                    }
                    val rotated = refreshRes.body()?.data
                    if (refreshRes.isSuccessful && refreshRes.body()?.success == true && rotated != null) {
                        sessionManager.saveTokens(rotated.accessToken, rotated.refreshToken)
                        val retryLogout = authApi.logout(LogoutRequest(rotated.refreshToken))
                        serverConfirmed = retryLogout.isSuccessful
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            sessionManager.clearSession()
        }
        val msg = if (serverConfirmed) {
            context.getString(R.string.msg_logout_success)
        } else {
            context.getString(R.string.msg_logout_offline)
        }
        return AuthResult.Success(msg)
    }
}