
package com.example.fitgrid.data.remote

data class ServiceDto(
    val id: Int,
    val ownerId: Int,
    val title: String,
    val serviceType: String,
    val sport: String,
    val venueId: Int,
    val venueName: String,
    val location: String,
    val pricePerSlot: Double,
    val maxCapacity: Int,
    val description: String?,
    val averageRating: Double?,
    val reviewCount: Int
)

data class ServicePageDto(
    val page: Int,
    val pageSize: Int,
    val totalItems: Int,
    val totalPages: Int,
    val items: List<ServiceDto>
)
