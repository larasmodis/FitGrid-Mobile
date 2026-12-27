
package com.example.fitgrid.data.remote

import android.content.Context
import com.example.fitgrid.BuildConfig
import com.example.fitgrid.data.local.SecureTokenStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    lateinit var tokenStore: SecureTokenStore
        private set

    @Synchronized
    fun initialize(context: Context) {

        if (!::tokenStore.isInitialized) {
            tokenStore = SecureTokenStore(
                context.applicationContext
            )
        }
    }

    private val httpClient by lazy {

        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .addInterceptor(
                AuthInterceptor(tokenStore)
            )
            .build()
    }

    val api: FitGridApi by lazy {

        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(httpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(FitGridApi::class.java)
    }
}
