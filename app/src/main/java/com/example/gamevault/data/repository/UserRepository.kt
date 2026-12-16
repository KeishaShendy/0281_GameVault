package com.example.gamevault.data.repository

import android.content.Context
import com.example.gamevault.data.remote.AdminCreateUserRequest
import com.example.gamevault.data.remote.AdminUpdateUserRequest
import com.example.gamevault.data.remote.ApiClient
import com.example.gamevault.data.remote.UserDto

class UserRepository(private val context: Context) {
    private val api get() = ApiClient.userService

    suspend fun getUsers(search: String? = null): ApiResult<List<UserDto>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return RepositoryHelper.safeCall(context) { api.getUsers(query) }
    }

    suspend fun getUserById(id: Int): ApiResult<UserDto> {
        return RepositoryHelper.safeCall(context) { api.getUserById(id) }
    }

    suspend fun createUser(
        fullName: String,
        username: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<UserDto> {
        return RepositoryHelper.safeCall(context) {
            api.createUser(
                AdminCreateUserRequest(
                    fullName = fullName.trim(),
                    username = username.trim(),
                    email = email.trim(),
                    password = password,
                    role = role
                )
            )
        }
    }

    suspend fun updateUser(
        id: Int,
        fullName: String,
        username: String,
        email: String,
        role: String,
        password: String?
    ): ApiResult<UserDto> {
        return RepositoryHelper.safeCall(context) {
            api.updateUser(
                id,
                AdminUpdateUserRequest(
                    fullName = fullName.trim(),
                    username = username.trim(),
                    email = email.trim(),
                    role = role,
                    password = password?.takeIf { it.isNotBlank() }
                )
            )
        }
    }

    suspend fun deleteUser(id: Int): ApiResult<String> {
        return RepositoryHelper.safeUnitCall(context) { api.deleteUser(id) }
    }
}