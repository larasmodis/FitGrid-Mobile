
package com.example.fitgrid.data.remote

import com.example.fitgrid.data.local.SecureTokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: SecureTokenStore
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val originalRequest = chain.request()

        val path = originalRequest.url.encodedPath

        if (
            path == "/api/auth/login" ||
            path == "/api/auth/register"
        ) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking {
            tokenStore.readToken()
        }

        val request = if (token != null) {

            originalRequest.newBuilder()
                .header(
                    "Authorization",
                    "Bearer $token"
                )
                .build()

        } else {
            originalRequest
        }

        val response = chain.proceed(request)

        if (response.code == 401 && token != null) {
            try {
                runBlocking {
                    tokenStore.clearIfMatches(token)
                }
            } catch (e: Exception) {
                response.close()
                throw java.io.IOException(
                    "Brisanje seje ni uspelo.",
                    e
                )
            }
        }

        return response
    }
}
