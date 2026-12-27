
package com.example.fitgrid.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.BookingRepository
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
// ZAVIHKI REZERVACIJ
// ==============================

enum class ManageBookingTab {

    ACTIVE,
    PAST,
    CANCELLED
}


// ==============================
// VRSTE DEJANJ LASTNIKA
// ==============================

enum class ManageBookingAction {

    CANCEL,
    RECORD_INVOICE,
    RECORD_PAYMENT,
    RECORD_REFUND
}


// ==============================
// POSAMEZNA REZERVACIJA
// ==============================

data class ManagedBookingItem(

    val booking: BookingDto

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

    val isPaid: Boolean
        get() = booking.paymentStatus == "paid"

    val isRefunded: Boolean
        get() = booking.paymentStatus == "refunded"

    val isPendingPayment: Boolean
        get() = booking.paymentStatus == "pending"

    val isInvoicePayment: Boolean
        get() = booking.paymentMethod == "invoice"


    // ==============================
    // PREKLIC REZERVACIJE
    // ==============================

    val canCancel: Boolean
        get() = !isCancelled


    // ==============================
    // EVIDENTIRANJE PREJEMA RAČUNA
    // ==============================

    val canRecordInvoice: Boolean
        get() =
            !isCancelled &&
                    isInvoicePayment &&
                    isPendingPayment &&
                    booking.bookingStatus == "pending_payment" &&
                    booking.invoiceReceivedAt == null &&
                    !invoiceDeadlineExpired


    // ==============================
    // EVIDENTIRANJE PLAČILA
    // ==============================

    val canRecordPayment: Boolean
        get() =
            !isCancelled &&
                    isPendingPayment &&
                    !invoiceDeadlineExpired


    // ==============================
    // EVIDENTIRANJE VRAČILA
    // ==============================

    val canRecordRefund: Boolean
        get() =
            isCancelled &&
                    isPaid


    // ==============================
    // ROK ZA PLAČILO PO RAČUNU
    // ==============================

    val invoiceDeadline: Instant?
        get() {

            if (
                !isInvoicePayment ||
                isCancelled ||
                !isPendingPayment ||
                booking.bookingStatus != "pending_payment"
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

    val invoiceDeadlineExpired: Boolean
        get() = invoiceDeadline?.let {

            !it.isAfter(Instant.now())

        } ?: false
}


// ==============================
// STANJE UPORABNIŠKEGA VMESNIKA
// ==============================

data class ManageBookingsUiState(

    val service: ServiceDto? = null,

    val bookings: List<ManagedBookingItem> =
        emptyList(),

    val selectedTab: ManageBookingTab =
        ManageBookingTab.ACTIVE,

    val loading: Boolean = false,

    val actionBookingId: Int? = null,

    val currentAction: ManageBookingAction? = null,

    val error: String? = null,

    val actionError: String? = null,

    val successMessage: String? = null,

    val requiresRefresh: Boolean = false

) {


    // ==============================
    // AKTIVNA ZAHTEVA
    // ==============================

    val busy: Boolean
        get() = actionBookingId != null

    val actionsEnabled: Boolean
        get() =
            service != null &&
                    !loading &&
                    !busy &&
                    !requiresRefresh &&
                    error == null


    // ==============================
    // AKTIVNE REZERVACIJE
    // ==============================

    val activeBookings: List<ManagedBookingItem>
        get() = bookings
            .filter {

                !it.isCancelled &&
                        !it.isPast

            }
            .sortedBy {

                it.startTime ?: Instant.MAX
            }


    // ==============================
    // PRETEKLE REZERVACIJE
    // ==============================

    val pastBookings: List<ManagedBookingItem>
        get() = bookings
            .filter {

                !it.isCancelled &&
                        it.isPast

            }
            .sortedByDescending {

                it.startTime ?: Instant.MIN
            }


    // ==============================
    // PREKLICANE REZERVACIJE
    // ==============================

    val cancelledBookings: List<ManagedBookingItem>
        get() = bookings
            .filter {

                it.isCancelled

            }
            .sortedByDescending {

                it.startTime ?: Instant.MIN
            }


    // ==============================
    // STATISTIKA
    // ==============================

    val totalCount: Int
        get() = bookings.size

    val activeCount: Int
        get() = activeBookings.size

    val pastCount: Int
        get() = pastBookings.size

    val cancelledCount: Int
        get() = cancelledBookings.size

    val pendingPaymentCount: Int
        get() = bookings.count {

            !it.isCancelled &&
                    it.isPendingPayment
        }

    val paidCount: Int
        get() = bookings.count {

            it.isPaid
        }

    val refundedCount: Int
        get() = bookings.count {

            it.isRefunded
        }


    // ==============================
    // REZERVACIJE IZBRANEGA ZAVIHKA
    // ==============================

    val visibleBookings: List<ManagedBookingItem>
        get() = when (selectedTab) {

            ManageBookingTab.ACTIVE ->
                activeBookings

            ManageBookingTab.PAST ->
                pastBookings

            ManageBookingTab.CANCELLED ->
                cancelledBookings
        }
}


// ==============================
// VIEW MODEL
// ==============================

class ManageBookingsViewModel(

    private val repository: BookingRepository =
        BookingRepository()

) : ViewModel() {


    private val _state =
        MutableStateFlow(
            ManageBookingsUiState()
        )

    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    private var actionJob: Job? = null


    // ==============================
    // ODPIRANJE ZASLONA
    // ==============================

    fun open(service: ServiceDto) {

        if (_state.value.busy) return

        loadJob?.cancel()

        _state.value =
            ManageBookingsUiState(
                service = service
            )

        refresh()
    }


    // ==============================
    // PRIDOBIVANJE REZERVACIJ
    // ==============================

    fun refresh() {

        val current = _state.value

        if (current.busy) return

        val service =
            current.service ?: return

        loadJob?.cancel()

        _state.update {

            it.copy(
                loading = true,
                error = null,
                actionError = null
            )
        }

        loadJob = viewModelScope.launch {

            try {

                val bookings =
                    repository.getServiceBookings(
                        serviceId = service.id
                    )

                val items =
                    bookings.map { booking ->

                        ManagedBookingItem(
                            booking = booking
                        )
                    }

                _state.update {

                    it.copy(
                        bookings = items,
                        loading = false,
                        error = null,
                        requiresRefresh = false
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
                        error =
                            ApiErrorMapper.message(e)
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

    fun selectTab(tab: ManageBookingTab) {

        if (_state.value.busy) return

        _state.update {

            it.copy(
                selectedTab = tab
            )
        }
    }


    // ==============================
    // PREKLIC REZERVACIJE
    // ==============================

    fun cancelBooking(

        bookingId: Int,

        reason: String

    ) {

        val item =
            findActionableBooking(bookingId)
                ?: return

        if (!item.canCancel) {

            showActionError(
                "Rezervacija je že preklicana."
            )

            return
        }

        val cleanReason = reason.trim()

        if (cleanReason.isEmpty()) {

            showActionError(
                "Za preklic rezervacije morate navesti razlog."
            )

            return
        }

        if (cleanReason.length > 500) {

            showActionError(
                "Razlog za preklic lahko vsebuje največ 500 znakov."
            )

            return
        }

        performAction(

            bookingId = bookingId,

            action = ManageBookingAction.CANCEL,

            successMessage =
                "Rezervacija je bila uspešno preklicana.",

            targetTab =
                ManageBookingTab.CANCELLED

        ) {

            repository.cancelBooking(

                bookingId = bookingId,

                reason = cleanReason
            )
        }
    }


    // ==============================
    // EVIDENTIRANJE PREJEMA RAČUNA
    // ==============================

    fun recordInvoiceReceipt(bookingId: Int) {

        val item =
            findActionableBooking(bookingId)
                ?: return

        if (!item.canRecordInvoice) {

            showActionError(
                "Prejema računa za to rezervacijo ni mogoče evidentirati."
            )

            return
        }

        val receivedAt =
            Instant.now().toString()

        performAction(

            bookingId = bookingId,

            action =
                ManageBookingAction.RECORD_INVOICE,

            successMessage =
                "Prejem računa je evidentiran. Uporabnik ima 24 ur za plačilo."

        ) {

            repository.recordInvoiceReceipt(

                bookingId = bookingId,

                invoiceReceivedAt = receivedAt
            )
        }
    }


    // ==============================
    // EVIDENTIRANJE PLAČILA
    // ==============================

    fun recordPayment(bookingId: Int) {

        val item =
            findActionableBooking(bookingId)
                ?: return

        if (!item.canRecordPayment) {

            showActionError(
                "Plačila za to rezervacijo ni mogoče evidentirati."
            )

            return
        }

        performAction(

            bookingId = bookingId,

            action =
                ManageBookingAction.RECORD_PAYMENT,

            successMessage =
                "Plačilo je bilo uspešno evidentirano."

        ) {

            repository.recordPayment(
                bookingId = bookingId
            )
        }
    }


    // ==============================
    // EVIDENTIRANJE VRAČILA
    // ==============================

    fun recordRefund(bookingId: Int) {

        val item =
            findActionableBooking(bookingId)
                ?: return

        if (!item.canRecordRefund) {

            showActionError(
                "Vračilo je mogoče evidentirati samo pri plačani in preklicani rezervaciji."
            )

            return
        }

        performAction(

            bookingId = bookingId,

            action =
                ManageBookingAction.RECORD_REFUND,

            successMessage =
                "Vračilo denarja je bilo uspešno evidentirano.",

            targetTab =
                ManageBookingTab.CANCELLED

        ) {

            repository.recordRefund(
                bookingId = bookingId
            )
        }
    }


    // ==============================
    // PREVERJANJE IZBRANE REZERVACIJE
    // ==============================

    private fun findActionableBooking(

        bookingId: Int

    ): ManagedBookingItem? {

        val current = _state.value

        if (!current.actionsEnabled) {

            return null
        }

        val item =
            current.bookings.firstOrNull {

                it.booking.id == bookingId
            }

        if (item == null) {

            showActionError(
                "Izbrana rezervacija ni več na voljo."
            )
        }

        return item
    }


    // ==============================
    // IZVAJANJE ZAHTEV
    // ==============================

    private fun performAction(

        bookingId: Int,

        action: ManageBookingAction,

        successMessage: String,

        targetTab: ManageBookingTab? = null,

        request: suspend () -> BookingDto

    ) {

        if (!_state.value.actionsEnabled) return

        _state.update {

            it.copy(
                actionBookingId = bookingId,
                currentAction = action,
                actionError = null,
                successMessage = null
            )
        }

        actionJob = viewModelScope.launch {

            try {

                val updatedBooking =
                    request()

                _state.update { current ->

                    val updatedItems =
                        current.bookings.map { item ->

                            if (
                                item.booking.id ==
                                updatedBooking.id
                            ) {

                                ManagedBookingItem(
                                    booking =
                                        updatedBooking
                                )

                            } else {

                                item
                            }
                        }

                    current.copy(

                        bookings = updatedItems,

                        actionBookingId = null,

                        currentAction = null,

                        selectedTab =
                            targetTab
                                ?: current.selectedTab,

                        actionError = null,

                        successMessage =
                            successMessage
                    )
                }

                refresh()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                markActionUncertain(
                    "Povezava je bila prekinjena. Pred ponovitvijo dejanja osvežite rezervacije in preverite njihovo stanje."
                )

            } catch (e: HttpException) {

                when {

                    e.code() >= 500 -> {

                        markActionUncertain(
                            "Strežnik ni potrdil rezultata. Pred ponovitvijo dejanja osvežite rezervacije."
                        )
                    }

                    e.code() == 409 ||
                            e.code() == 404 -> {

                        _state.update {

                            it.copy(
                                actionBookingId = null,
                                currentAction = null,
                                requiresRefresh = true,
                                actionError =
                                    "Stanje rezervacije se je morda spremenilo. Osvežite rezervacije."
                            )
                        }
                    }

                    else -> {

                        val message =
                            ApiErrorMapper.message(e)

                        _state.update {

                            it.copy(
                                actionBookingId = null,
                                currentAction = null,
                                actionError = message
                            )
                        }
                    }
                }

            } catch (e: Exception) {

                markActionUncertain(
                    "Rezultata dejanja ni bilo mogoče potrditi. Osvežite rezervacije."
                )
            }
        }
    }


    // ==============================
    // NEPOTRJEN REZULTAT ZAHTEVE
    // ==============================

    private fun markActionUncertain(

        message: String

    ) {

        _state.update {

            it.copy(

                actionBookingId = null,

                currentAction = null,

                requiresRefresh = true,

                actionError = message,

                successMessage = null
            )
        }
    }


    // ==============================
    // PRIKAZ NAPAKE
    // ==============================

    private fun showActionError(

        message: String

    ) {

        _state.update {

            it.copy(

                actionError = message,

                successMessage = null
            )
        }
    }


    // ==============================
    // BRISANJE OBVESTIL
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
    // ZAPIRANJE ZASLONA
    // ==============================

    fun close() {

        if (_state.value.busy) return

        loadJob?.cancel()

        _state.value =
            ManageBookingsUiState()
    }


    // ==============================
    // ČIŠČENJE PODATKOV OB ODJAVI
    // ==============================

    fun clear() {

        loadJob?.cancel()

        actionJob?.cancel()

        _state.value =
            ManageBookingsUiState()
    }
}
