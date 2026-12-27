package com.example.fitgrid.data.remote

data class LoginDto(
    val email: String,
    val password: String
)

data class AuthTokenDto(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Int
)

data class UserDto(
    val id: Int,
    val fullName: String,
    val email: String,
    val phone: String?,
    val role: String,
    val isActive: Boolean,
    val createdAt: String
)
