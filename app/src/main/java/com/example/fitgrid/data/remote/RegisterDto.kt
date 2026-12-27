package com.example.fitgrid.data.remote

data class RegisterDto(

    val fullName: String,

    val email: String,

    val phone: String? = null,

    val password: String,

    val role: String
)