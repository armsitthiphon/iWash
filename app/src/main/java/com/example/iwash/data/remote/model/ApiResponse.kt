package com.example.iwash.data.remote.model

data class ApiResponse<T>(
    val error: Boolean,
    val message: String,
    val data: T? = null
)

// Login Response
data class LoginResponse(
    val error: Boolean,
    val message: String,
    val user_id: Int?,
    val username: String?,
    val full_name: String?,
    val user_type: String?
)

// Register Response
data class RegisterResponse(
    val error: Boolean,
    val message: String,
    val user_id: Int?
)

// Simple Response
data class SimpleResponse(
    val error: Boolean,
    val message: String
)