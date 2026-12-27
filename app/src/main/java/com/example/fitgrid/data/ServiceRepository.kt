
package com.example.fitgrid.data

import android.database.sqlite.SQLiteException
import com.example.fitgrid.data.local.ServiceCache
import com.example.fitgrid.data.remote.ApiClient
import com.example.fitgrid.data.remote.FitGridApi
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.data.remote.ServiceInputDto
import com.example.fitgrid.data.remote.VenueDto

class ServiceRepository(
    private val api: FitGridApi = ApiClient.api
) {

    suspend fun getServices(): List<ServiceDto> {

        val firstPage = api.getServices(page = 1)

        val services = firstPage.items.toMutableList()

        for (page in 2..firstPage.totalPages) {

            services.addAll(
                api.getServices(page = page).items
            )
        }

        val result = services.distinctBy { it.id }

        try {
            ServiceCache.save(result)
        } catch (e: SQLiteException) {
            // Napaka predpomnilnika ne prepreči
            // prikaza svežih podatkov iz API-ja.
        }

        return result
    }

    suspend fun getCachedServices(): List<ServiceDto>? {
        return ServiceCache.read()
    }

    suspend fun getService(id: Int): ServiceDto {
        return api.getService(id)
    }

    suspend fun getMyVenues(): List<VenueDto> {
        return api.getMyVenues()
    }

    suspend fun createService(
        service: ServiceInputDto
    ): ServiceDto {
        return api.createService(service)
    }

    suspend fun updateService(
        id: Int,
        service: ServiceInputDto
    ): ServiceDto {
        return api.updateService(id, service)
    }
}
