
package com.example.fitgrid.data.local

import android.content.Context
import androidx.room.Room
import com.example.fitgrid.data.remote.ServiceDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ServiceCache {

    private lateinit var database: FitGridDatabase

    private val gson = Gson()

    @Synchronized
    fun initialize(context: Context) {

        if (!::database.isInitialized) {

            database = Room.databaseBuilder(
                context.applicationContext,
                FitGridDatabase::class.java,
                "fitgrid_cache.db"
            ).build()
        }
    }

    suspend fun save(services: List<ServiceDto>) =
        withContext(Dispatchers.IO) {

            database.serviceCacheDao().saveCache(
                ServiceCacheEntity(
                    servicesJson = gson.toJson(services),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun read(): List<ServiceDto>? =
        withContext(Dispatchers.IO) {

            val cache = database
                .serviceCacheDao()
                .getCache()
                ?: return@withContext null

            val type = object :
                TypeToken<List<ServiceDto>>() {}.type

            gson.fromJson<List<ServiceDto>>(
                cache.servicesJson,
                type
            )
        }
}
