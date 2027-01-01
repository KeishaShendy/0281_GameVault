package com.example.gamevault.data.remote

import com.example.gamevault.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (
            path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")
        ) {
            return null
        }

        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(this) {
            val failedHeader = response.request.header("Authorization")
            val currentAccessToken = runBlocking { sessionManager.getAccessToken() }

            if (!currentAccessToken.isNullOrBlank() && "Bearer $currentAccessToken" != failedHeader) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { sessionManager.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                val hadSession = !currentAccessToken.isNullOrBlank()
                if (hadSession) {
                    runBlocking { sessionManager.clearSession() }
                    SessionManager.notifySessionExpired()
                }
                return null
            }

            return try {
                val refreshResponse = refreshApiService
                    .refreshSync(RefreshRequest(refreshToken))
                    .execute()

                val body = refreshResponse.body()
                val authData = body?.data
                if (refreshResponse.isSuccessful && body?.success == true && authData != null) {
                    runBlocking {
                        sessionManager.saveTokens(authData.accessToken, authData.refreshToken)
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${authData.accessToken}")
                        .build()
                } else if (refreshResponse.code() == 400 || refreshResponse.code() == 401 || refreshResponse.isSuccessful) {
                    runBlocking { sessionManager.clearSession() }
                    SessionManager.notifySessionExpired()
                    null
                } else {
                    null
                }
            } catch (e: IOException) {
                throw e
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}