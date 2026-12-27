
package com.example.fitgrid.data.remote

import java.math.BigDecimal

data class ServiceInputDto(
    val title: String,
    val serviceType: String,
    val sport: String,
    val venueId: Int,
    val pricePerSlot: BigDecimal,
    val maxCapacity: Int,
    val description: String?
)
