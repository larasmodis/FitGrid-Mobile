
package com.example.fitgrid.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.BookingRepository
import com.example.fitgrid.data.ServiceRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.BookingDto
import com.example.fitgrid.data.remote.ServiceDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Duration
import java.time.Instant


// ==============================
// ZAVIHKI
// ==============================

enum class BookingTab {
    UPCOMING,
    PAST,
    CANCELLED
}


// ==============================
// REZERVACIJA S PODATKI STORITVE
// ==============================

data class MyBookingItem(

    val booking: BookingDto,

    val service: ServiceDto? = null

) {

    val startTime: Instant?
        get() = booking.timeSlot?.startTime?.let {
            BookingDateUtils.parseInstant(it)
        }

    val endTime: Instant?
        get() = booking.timeSlot?.endTime?.let {
            BookingDateUtils.parseInstant(it)
        }

    val isCancelled: Boolean
        get() = booking.bookingStatus == "cancelled"

    val isPast: Boolean
        get() = endTime?.let {
            !it.isAfter(Instant.now())
        } ?: false

    val canCancel: Boolean
        get() {

            val start = startTime ?: return false

            return !isCancelled &&
                    Duration.between(
                        Instant.now(),
                        start
                    ) >= Duration.ofHours(24)
        }

    val canReview: Boolean
        get() = !isCancelled && isPast

    val invoiceDeadline: Instant?
        get() {

            if (
                booking.paymentMethod != "invoice" ||
                booking.bookingStatus != "pending_payment" ||
                booking.paymentStatus != "pending"
            ) {
                return null
            }

            val invoiceReceivedAt =
                booking.invoiceReceivedAt

            return if (invoiceReceivedAt != null) {

                BookingDateUtils
                    .parseInstant(invoiceReceivedAt)
                    ?.plus(Duration.ofHours(24))

            } else {

                BookingDateUtils
                    .parseInstant(booking.bookedAt)
                    ?.plus(Duration.ofHours(48))
            }
        }
}


// ==============================
// STANJE ZASLONA
// ==============================

data class MyBookingsUiState(

    val bookings: List<MyBookingItem> = emptyList(),

    val selectedTab: BookingTab = BookingTab.UPCOMING,

    val loading: Boolean = true,

    val cancellingBookingId: Int? = null,

    val error: String? = null,

    val actionError: String? = null,

    val successMessage: String? = null

) {

    val upcomingBookings: List<MyBookingItem>
        get() = bookings
            .filter {
                !it.isCancelled && !it.isPast
            }
            .sortedBy {
                it.startTime ?: Instant.MAX
            }

    val pastBookings: List<MyBookingItem>
        get() = bookings
            .filter {
                !it.isCancelled && it.isPast
            }
            .sortedByDescending {
                it.startTime ?: Instant.MIN
            }

    val cancelledBookings: List<MyBookingItem>
        get() = bookings
            .filter {
                it.isCancelled
            }
            .sortedByDescending {
                it.startTime ?: Instant.MIN
            }

    val visibleBookings: List<MyBookingItem>
        get() = when (selectedTab) {

            BookingTab.UPCOMING ->
                upcomingBookings

            BookingTab.PAST ->
                pastBookings

            BookingTab.CANCELLED ->
                cancelledBookings
        }
}


// ==============================
// VIEW MODEL
// ==============================

class MyBookingsViewModel(

    private val bookingRepository: BookingRepository =
        BookingRepository(),

    private val serviceRepository: ServiceRepository =
        ServiceRepository()

) : ViewModel() {

    private val _state =
        MutableStateFlow(MyBookingsUiState())

    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    private var cancellationJob: Job? = null


    // ==============================
    // NALAGANJE REZERVACIJ
    // ==============================

    fun refresh() {

        if (
            _state.value.cancellingBookingId != null
        ) return

        loadJob?.cancel()

        loadJob = viewModelScope.launch {

            _state.update {

                it.copy(
                    loading = true,
                    error = null,
                    actionError = null
                )
            }

            try {

                val bookings =
                    bookingRepository.getMyBookings()

                val serviceIds = bookings
                    .mapNotNull {
                        it.timeSlot?.serviceId
                    }
                    .distinct()

                val services =
                    mutableMapOf<Int, ServiceDto>()

                for (serviceId in serviceIds) {

                    try {

                        services[serviceId] =
                            serviceRepository.getService(
                                serviceId
                            )

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: HttpException) {

                        if (e.code() == 401) {
                            throw e
                        }

                        // Storitev morda ni več dostopna.
                        // Rezervacijo vseeno prikažemo.

                    } catch (e: IOException) {

                        // Podatki rezervacije so že naloženi.
                        // Dodatni podatki storitve niso dostopni.
                    }
                }

                val items = bookings.map { booking ->

                    MyBookingItem(

                        booking = booking,

                        service = booking.timeSlot
                            ?.serviceId
                            ?.let { services[it] }
                    )
                }

                _state.update {

                    it.copy(
                        bookings = items,
                        loading = false,
                        error = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                _state.update {

                    it.copy(
                        bookings = emptyList(),
                        loading = false,
                        error =
                            "Ni internetne povezave ali strežnik ni dosegljiv."
                    )
                }

            } catch (e: HttpException) {

                _state.update {

                    it.copy(
                        bookings = emptyList(),
                        loading = false,
                        error = ApiErrorMapper.message(e)
                    )
                }

            } catch (e: Exception) {

                _state.update {

                    it.copy(
                        bookings = emptyList(),
                        loading = false,
                        error =
                            "Rezervacij ni bilo mogoče naložiti."
                    )
                }
            }
        }
    }


    // ==============================
    // IZBIRA ZAVIHKA
    // ==============================

    fun selectTab(tab: BookingTab) {

        if (
            _state.value.cancellingBookingId != null
        ) return

        _state.update {

            it.copy(
                selectedTab = tab,
                actionError = null,
                successMessage = null
            )
        }
    }


    // ==============================
    // PREKLIC REZERVACIJE
    // ==============================

    fun cancelBooking(
        bookingId: Int,
        reason: String? = null
    ) {

        val current = _state.value

        if (
            current.loading ||
            current.error != null ||
            current.cancellingBookingId != null
        ) return

        val item = current.bookings.firstOrNull {

            it.booking.id == bookingId

        } ?: return

        if (!item.canCancel) {

            _state.update {

                it.copy(
                    actionError =
                        "Rezervacijo lahko prekličete najpozneje 24 ur pred začetkom termina."
                )
            }

            return
        }

        val cleanReason = reason
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (
            cleanReason != null &&
            cleanReason.length > 500
        ) {

            _state.update {

                it.copy(
                    actionError =
                        "Razlog za preklic lahko vsebuje največ 500 znakov."
                )
            }

            return
        }

        _state.update {

            it.copy(
                cancellingBookingId = bookingId,
                actionError = null,
                successMessage = null
            )
        }

        cancellationJob = viewModelScope.launch {

            try {

                val updatedBooking =
                    bookingRepository.cancelBooking(
                        bookingId = bookingId,
                        reason = cleanReason
                    )

                _state.update { state ->

                    state.copy(

                        bookings = state.bookings.map {

                            if (
                                it.booking.id == bookingId
                            ) {

                                it.copy(
                                    booking = updatedBooking
                                )

                            } else {

                                it
                            }
                        },

                        cancellingBookingId = null,

                        selectedTab =
                            BookingTab.CANCELLED,

                        successMessage =
                            "Rezervacija je bila uspešno preklicana."
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                markCancellationUncertain()

            } catch (e: HttpException) {

                if (e.code() >= 500) {

                    markCancellationUncertain()

                } else {

                    val message =
                        ApiErrorMapper.message(e)

                    _state.update {

                        it.copy(
                            cancellingBookingId = null,
                            actionError = message
                        )
                    }
                }

            } catch (e: Exception) {

                markCancellationUncertain()
            }
        }
    }


    // ==============================
    // NEGOTOV IZID PREKLICA
    // ==============================

    private fun markCancellationUncertain() {

        _state.update {

            it.copy(
                bookings = emptyList(),
                cancellingBookingId = null,
                error =
                    "Uspešnosti preklica ni mogoče preveriti. Osvežite seznam rezervacij.",
                actionError = null
            )
        }
    }


    // ==============================
    // ČIŠČENJE OBVESTIL
    // ==============================

    fun clearMessages() {

        _state.update {

            it.copy(
                actionError = null,
                successMessage = null
            )
        }
    }


    // ==============================
    // ČIŠČENJE PODATKOV
    // ==============================

    fun clear() {

        loadJob?.cancel()
        cancellationJob?.cancel()

        _state.value = MyBookingsUiState()
    }
}
