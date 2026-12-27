package com.example.fitgrid.data

import com.example.fitgrid.data.local.SecureTokenStore
import com.example.fitgrid.data.remote.ApiClient
import com.example.fitgrid.data.remote.FitGridApi
import com.example.fitgrid.data.remote.LoginDto
import com.example.fitgrid.data.remote.RegisterDto
import com.example.fitgrid.data.remote.UserDto

class AuthRepository(
    private val api: FitGridApi = ApiClient.api,
    private val tokenStore: SecureTokenStore =
        ApiClient.tokenStore
) {

    val hasToken = tokenStore.hasToken


    // ==============================
    // REGISTRACIJA
    // ==============================

    suspend fun register(
        fullName: String,
        email: String,
        phone: String?,
        password: String,
        role: String
    ): UserDto {

        require(role in listOf("athlete", "owner")) {
            "Neveljavna uporabniška vloga."
        }

        return api.register(

            RegisterDto(

                fullName = fullName.trim(),

                email = email.trim(),

                phone = phone
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                password = password,

                role = role
            )
        )
    }


    // ==============================
    // PRIJAVA
    // ==============================

    suspend fun login(
        email: String,
        password: String
    ) {

        val response = api.login(

            LoginDto(
                email = email,
                password = password
            )
        )

        tokenStore.saveToken(response.accessToken)
    }


    // ==============================
    // TRENUTNI UPORABNIK
    // ==============================

    suspend fun getCurrentUser(): UserDto {

        return api.getCurrentUser()
    }


    // ==============================
    // ODJAVA
    // ==============================

    suspend fun logout() {

        tokenStore.clearToken()
    }
}