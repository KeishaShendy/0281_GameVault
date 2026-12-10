package com.example.gamevault.data.remote

import com.example.gamevault.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    private val publicPaths = listOf(
        "auth/login",
        "auth/register",
        "auth/refresh"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublic = publicPaths.any { path.endsWith(it) }
        if (isPublic) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking { sessionManager.getAccessToken() }
        if (accessToken.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}