
package com.example.fitgrid.data.remote

data class BookingDto(
    val id: Int,
    val userId: Int,
    val timeSlotId: Int,
    val participantCount: Int,
    val paymentMethod: String,
    val paymentStatus: String,
    val bookingStatus: String,
    val bookedAt: String,
    val cancelledBy: String? = null,
    val cancellationReason: String? = null,
    val invoiceReceivedAt: String? = null,
    val timeSlot: TimeSlotDto? = null
)

data class BookingPageDto(
    val page: Int,
    val pageSize: Int,
    val totalItems: Int,
    val totalPages: Int,
    val items: List<BookingDto>
)

data class BookingInputDto(
    val timeSlotId: Int,
    val participantCount: Int,
    val paymentMethod: String
)

data class BookingPaymentUpdateDto(
    val invoiceReceivedAt: String? = null,
    val paymentStatus: String? = null
)

data class CancellationInputDto(
    val reason: String? = null
)
