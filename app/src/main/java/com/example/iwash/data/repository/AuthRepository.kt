package com.example.iwash.data.repository

import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.LoginRequest
import com.example.iwash.data.remote.model.RegisterRequest

class AuthRepository {

    private val apiService = ApiClient.apiService

    suspend fun login(username: String, password: String): Result<Map<String, Any>> {
        return try {
            val response = apiService.login(LoginRequest(username, password))

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (!body.error) {
                    val data = mapOf(
                        "user_id" to (body.user_id ?: 0),
                        "username" to (body.username ?: ""),
                        "full_name" to (body.full_name ?: ""),
                        "user_type" to (body.user_type ?: "")
                    )
                    Result.success(data)
                } else {
                    Result.failure(Exception(body.message))
                }
            } else {
                Result.failure(Exception("เข้าสู่ระบบล้มเหลว"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        username: String,
        password: String,
        fullName: String,
        phone: String,
        email: String,
        userType: String
    ): Result<Int> {
        return try {
            val request = RegisterRequest(username, password, fullName, phone, email, userType)
            val response = apiService.register(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (!body.error) {
                    Result.success(body.user_id ?: 0)
                } else {
                    Result.failure(Exception(body.message))
                }
            } else {
                Result.failure(Exception("ลงทะเบียนล้มเหลว"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}