package com.example.gamevault.data.remote

import android.content.Context
import com.example.gamevault.data.local.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/"
    private const val TIMEOUT_SECONDS = 15L

    @Volatile
    private var isInitialized = false

    private lateinit var sessionManager: SessionManager
    private lateinit var retrofit: Retrofit
    private lateinit var refreshRetrofit: Retrofit

    fun init(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return

            sessionManager = SessionManager(context.applicationContext)

            val safeLogger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val refreshClient = OkHttpClient.Builder()
                .addInterceptor(safeLogger)
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()

            refreshRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(refreshClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val refreshAuthService = refreshRetrofit.create(AuthApiService::class.java)

            val mainClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(sessionManager))
                .authenticator(TokenAuthenticator(sessionManager, refreshAuthService))
                .addInterceptor(safeLogger)
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(mainClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            isInitialized = true
        }
    }

    val authService: AuthApiService
        get() {
            check(isInitialized) { "ApiClient.init(context) must be called first." }
            return retrofit.create(AuthApiService::class.java)
        }

    val userService: UserApiService
        get() {
            check(isInitialized) { "ApiClient.init(context) must be called first." }
            return retrofit.create(UserApiService::class.java)
        }

    val genreService: GenreApiService
        get() {
            check(isInitialized) { "ApiClient.init(context) must be called first." }
            return retrofit.create(GenreApiService::class.java)
        }

    val gameService: GameApiService
        get() {
            check(isInitialized) { "ApiClient.init(context) must be called first." }
            return retrofit.create(GameApiService::class.java)
        }

    val journalService: JournalApiService
        get() {
            check(isInitialized) { "ApiClient.init(context) must be called first." }
            return retrofit.create(JournalApiService::class.java)
        }
}