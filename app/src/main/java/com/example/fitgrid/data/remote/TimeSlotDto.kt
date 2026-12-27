
package com.example.fitgrid.data.remote

data class TimeSlotDto(
    val id: Int,
    val serviceId: Int,
    val startTime: String,
    val endTime: String,
    val availableSpots: Int? = null
)

data class TimeSlotPageDto(
    val page: Int,
    val pageSize: Int,
    val totalItems: Int,
    val totalPages: Int,
    val items: List<TimeSlotDto>
)

data class TimeSlotInputDto(
    val startTime: String,
    val endTime: String
)
