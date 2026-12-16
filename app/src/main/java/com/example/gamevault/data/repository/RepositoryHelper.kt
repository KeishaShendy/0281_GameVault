package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.R
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : ApiResult<T>()
    data class Error(val message: String, val isNetworkError: Boolean = false) : ApiResult<Nothing>()
}

object RepositoryHelper {
    private val gson = Gson()

    fun <T> parseError(response: Response<T>, fallback: String): String {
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

    suspend fun <T> safeCall(
        context: Context,
        call: suspend () -> Response<com.example.gamevault.data.remote.ApiResponse<T>>
    ): ApiResult<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message)
            } else {
                ApiResult.Error(
                    parseError(response, context.getString(R.string.err_unknown_generic))
                )
            }
        } catch (e: IOException) {
            ApiResult.Error(
                context.getString(R.string.err_network_generic),
                isNetworkError = true
            )
        } catch (e: Exception) {
            ApiResult.Error(context.getString(R.string.err_unknown_generic))
        }
    }

    suspend fun safeUnitCall(
        context: Context,
        call: suspend () -> Response<com.example.gamevault.data.remote.ApiResponse<Any?>>
    ): ApiResult<String> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(body.message, body.message)
            } else {
                ApiResult.Error(
                    parseError(response, context.getString(R.string.err_unknown_generic))
                )
            }
        } catch (e: IOException) {
            ApiResult.Error(
                context.getString(R.string.err_network_generic),
                isNetworkError = true
            )
        } catch (e: Exception) {
            ApiResult.Error(context.getString(R.string.err_unknown_generic))
        }
    }
}