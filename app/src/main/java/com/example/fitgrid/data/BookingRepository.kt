
package com.example.fitgrid.data

import com.example.fitgrid.data.remote.ApiClient
import com.example.fitgrid.data.remote.BookingDto
import com.example.fitgrid.data.remote.BookingInputDto
import com.example.fitgrid.data.remote.BookingPaymentUpdateDto
import com.example.fitgrid.data.remote.CancellationInputDto
import com.example.fitgrid.data.remote.FitGridApi
import com.example.fitgrid.data.remote.TimeSlotDto
import com.example.fitgrid.data.remote.TimeSlotInputDto

class BookingRepository(
    private val api: FitGridApi = ApiClient.api
) {

    // ==============================
    // TERMINI
    // ==============================

    suspend fun getServiceTimeSlots(
        serviceId: Int,
        from: String? = null,
        to: String? = null
    ): List<TimeSlotDto> {

        val firstPage = api.getServiceTimeSlots(
            serviceId = serviceId,
            page = 1,
            from = from,
            to = to
        )

        val allSlots = firstPage.items.toMutableList()

        for (page in 2..firstPage.totalPages) {

            val nextPage = api.getServiceTimeSlots(
                serviceId = serviceId,
                page = page,
                from = from,
                to = to
            )

            allSlots.addAll(nextPage.items)
        }

        return allSlots.distinctBy { it.id }
    }

    suspend fun createTimeSlot(
        serviceId: Int,
        startTime: String,
        endTime: String
    ): TimeSlotDto {

        return api.createTimeSlot(
            serviceId = serviceId,
            timeSlot = TimeSlotInputDto(
                startTime = startTime,
                endTime = endTime
            )
        )
    }

    suspend fun deleteTimeSlot(
        timeSlotId: Int
    ) {

        api.deleteTimeSlot(timeSlotId)
    }


    // ==============================
    // USTVARJANJE REZERVACIJE
    // ==============================

    suspend fun createBooking(
        timeSlotId: Int,
        participantCount: Int,
        paymentMethod: String
    ): BookingDto {

        val booking = BookingInputDto(
            timeSlotId = timeSlotId,
            participantCount = participantCount,
            paymentMethod = paymentMethod
        )

        return api.createBooking(booking)
    }


    // ==============================
    // MOJE REZERVACIJE
    // ==============================

    suspend fun getMyBookings(): List<BookingDto> {

        val firstPage = api.getMyBookings(page = 1)

        val allBookings = firstPage.items.toMutableList()

        for (page in 2..firstPage.totalPages) {

            val nextPage = api.getMyBookings(
                page = page
            )

            allBookings.addAll(nextPage.items)
        }

        return allBookings.distinctBy { it.id }
    }


    // ==============================
    // REZERVACIJE POSAMEZNE STORITVE
    // ==============================

    suspend fun getServiceBookings(
        serviceId: Int
    ): List<BookingDto> {

        val firstPage = api.getServiceBookings(
            serviceId = serviceId,
            page = 1
        )

        val allBookings = firstPage.items.toMutableList()

        for (page in 2..firstPage.totalPages) {

            val nextPage = api.getServiceBookings(
                serviceId = serviceId,
                page = page
            )

            allBookings.addAll(nextPage.items)
        }

        return allBookings.distinctBy { it.id }
    }

    suspend fun getBooking(
        bookingId: Int
    ): BookingDto {

        return api.getBooking(bookingId)
    }


    // ==============================
    // PREKLIC REZERVACIJE
    // ==============================

    suspend fun cancelBooking(
        bookingId: Int,
        reason: String? = null
    ): BookingDto {

        return api.cancelBooking(
            id = bookingId,
            cancellation = CancellationInputDto(
                reason = reason
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            )
        )
    }


    // ==============================
    // EVIDENTIRANJE PLAČIL
    // ==============================

    suspend fun recordInvoiceReceipt(
        bookingId: Int,
        invoiceReceivedAt: String
    ): BookingDto {

        return api.updateBookingPayment(
            id = bookingId,
            payment = BookingPaymentUpdateDto(
                invoiceReceivedAt = invoiceReceivedAt
            )
        )
    }

    suspend fun recordPayment(
        bookingId: Int
    ): BookingDto {

        return api.updateBookingPayment(
            id = bookingId,
            payment = BookingPaymentUpdateDto(
                paymentStatus = "paid"
            )
        )
    }

    suspend fun recordRefund(
        bookingId: Int
    ): BookingDto {

        return api.updateBookingPayment(
            id = bookingId,
            payment = BookingPaymentUpdateDto(
                paymentStatus = "refunded"
            )
        )
    }
}
