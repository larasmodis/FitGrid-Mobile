
package com.example.fitgrid.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.BookingRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.BookingDto
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.data.remote.TimeSlotDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BookingUiState(

    val service: ServiceDto? = null,

    val selectedDate: LocalDate = LocalDate.now(),

    val timeSlots: List<TimeSlotDto> = emptyList(),

    val selectedSlotId: Int? = null,

    val participantCount: Int = 1,

    val paymentMethod: String = "on_site_cash",

    val loading: Boolean = false,

    val submitting: Boolean = false,

    val error: String? = null,

    val bookingResult: BookingDto? = null,

    val submissionUncertain: Boolean = false

) {

    val selectedSlot: TimeSlotDto?
        get() = timeSlots.firstOrNull {
            it.id == selectedSlotId
        }

    val maxParticipants: Int
        get() {

            val currentService = service ?: return 0
            val slot = selectedSlot ?: return 0
            val available = slot.availableSpots ?: return 0

            return if (
                currentService.serviceType == "group_training"
            ) {
                minOf(
                    available,
                    currentService.maxCapacity
                ).coerceAtLeast(0)
            } else {
                if (available > 0) 1 else 0
            }
        }

    val canSubmit: Boolean
        get() =
            service != null &&
                    selectedSlot != null &&
                    participantCount in 1..maxParticipants &&
                    selectedSlot?.let {
                        BookingDateUtils.isFuture(it.startTime)
                    } == true &&
                    !loading &&
                    !submitting &&
                    !submissionUncertain &&
                    bookingResult == null
}

class BookingViewModel(
    private val repository: BookingRepository =
        BookingRepository()
) : ViewModel() {

    private val _state =
        MutableStateFlow(BookingUiState())

    val state = _state.asStateFlow()

    private var loadJob: Job? = null


    // ==============================
    // ODPIRANJE REZERVACIJE
    // ==============================

    fun open(service: ServiceDto) {

        if (_state.value.submitting) return

        loadJob?.cancel()

        _state.value = BookingUiState(
            service = service,
            selectedDate = LocalDate.now()
        )

        loadTimeSlots()
    }


    // ==============================
    // IZBIRA DATUMA
    // ==============================

    fun selectDate(date: LocalDate) {

        if (
            _state.value.submitting ||
            _state.value.submissionUncertain ||
            _state.value.bookingResult != null
        ) return

        if (date.isBefore(LocalDate.now())) {

            _state.update {
                it.copy(
                    error = "Izberite današnji ali prihodnji datum."
                )
            }

            return
        }

        _state.update {
            it.copy(
                selectedDate = date,
                selectedSlotId = null,
                participantCount = 1,
                timeSlots = emptyList(),
                error = null
            )
        }

        loadTimeSlots()
    }


    // ==============================
    // NALAGANJE TERMINOV
    // ==============================

    fun loadTimeSlots() {

        val current = _state.value

        if (
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        val service = current.service ?: return
        val date = current.selectedDate

        loadJob?.cancel()

        loadJob = viewModelScope.launch {

            _state.update {
                it.copy(
                    loading = true,
                    error = null,
                    timeSlots = emptyList(),
                    selectedSlotId = null,
                    participantCount = 1
                )
            }

            try {

                val zone = ZoneId.systemDefault()

                val startOfDay = date
                    .atStartOfDay(zone)
                    .toInstant()

                val endOfDay = date
                    .plusDays(1)
                    .atStartOfDay(zone)
                    .toInstant()

                val fromUtc = startOfDay
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()

                val toUtc = endOfDay
                    .minusNanos(1)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()

                val slots =
                    repository.getServiceTimeSlots(
                        serviceId = service.id,
                        from = fromUtc.toString(),
                        to = toUtc.toString()
                    )

                val filteredSlots = slots
                    .filter { slot ->

                        val start =
                            BookingDateUtils.parseInstant(
                                slot.startTime
                            )

                        start != null &&
                                !start.isBefore(startOfDay) &&
                                start.isBefore(endOfDay) &&
                                start.isAfter(Instant.now())
                    }
                    .sortedBy {
                        BookingDateUtils.parseInstant(
                            it.startTime
                        )
                    }

                _state.update {
                    it.copy(
                        loading = false,
                        timeSlots = filteredSlots,
                        error = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                _state.update {
                    it.copy(
                        loading = false,
                        error = "Ni internetne povezave ali strežnik ni dosegljiv."
                    )
                }

            } catch (e: HttpException) {

                _state.update {
                    it.copy(
                        loading = false,
                        error = ApiErrorMapper.message(e)
                    )
                }

            } catch (e: Exception) {

                _state.update {
                    it.copy(
                        loading = false,
                        error = "Terminov ni bilo mogoče naložiti."
                    )
                }
            }
        }
    }


    // ==============================
    // IZBIRA TERMINA
    // ==============================

    fun selectSlot(slotId: Int) {

        val current = _state.value

        if (
            current.loading ||
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        val slot = current.timeSlots.firstOrNull {
            it.id == slotId
        } ?: return

        if (!BookingDateUtils.isFuture(slot.startTime)) {

            _state.update {
                it.copy(
                    error = "Termin se je že začel."
                )
            }

            return
        }

        val available = slot.availableSpots

        if (available == null) {

            _state.update {
                it.copy(
                    error = "Razpoložljivosti termina ni mogoče preveriti."
                )
            }

            return
        }

        if (available <= 0) {

            _state.update {
                it.copy(
                    error = "Izbrani termin je zaseden."
                )
            }

            return
        }

        _state.update {
            it.copy(
                selectedSlotId = slotId,
                participantCount = 1,
                error = null
            )
        }
    }


    // ==============================
    // ŠTEVILO UDELEŽENCEV
    // ==============================

    fun increaseParticipants() {

        val current = _state.value

        if (
            current.loading ||
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        if (
            current.participantCount <
            current.maxParticipants
        ) {

            _state.update {
                it.copy(
                    participantCount =
                        it.participantCount + 1,
                    error = null
                )
            }
        }
    }

    fun decreaseParticipants() {

        val current = _state.value

        if (
            current.loading ||
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        if (current.participantCount > 1) {

            _state.update {
                it.copy(
                    participantCount =
                        it.participantCount - 1,
                    error = null
                )
            }
        }
    }


    // ==============================
    // NAČIN PLAČILA
    // ==============================

    fun selectPaymentMethod(method: String) {

        val current = _state.value

        if (
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        if (
            method !in listOf(
                "invoice",
                "on_site_cash",
                "on_site_card"
            )
        ) return

        _state.update {
            it.copy(
                paymentMethod = method,
                error = null
            )
        }
    }


    // ==============================
    // POTRDITEV REZERVACIJE
    // ==============================

    fun submitBooking() {

        val current = _state.value

        if (
            current.submitting ||
            current.submissionUncertain ||
            current.bookingResult != null
        ) return

        if (!current.canSubmit) {

            _state.update {
                it.copy(
                    error = "Izberite veljaven in razpoložljiv termin."
                )
            }

            return
        }

        val slot = current.selectedSlot ?: return

        _state.update {
            it.copy(
                submitting = true,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                val booking = repository.createBooking(
                    timeSlotId = slot.id,
                    participantCount =
                        current.participantCount,
                    paymentMethod =
                        current.paymentMethod
                )

                _state.update {
                    it.copy(
                        submitting = false,
                        bookingResult = booking,
                        error = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                markSubmissionUncertain()

            } catch (e: HttpException) {

                if (e.code() >= 500) {

                    markSubmissionUncertain()

                } else {

                    val message =
                        ApiErrorMapper.message(e)

                    _state.update {
                        it.copy(
                            submitting = false,
                            selectedSlotId =
                                if (e.code() == 409)
                                    null
                                else
                                    it.selectedSlotId,
                            participantCount =
                                if (e.code() == 409)
                                    1
                                else
                                    it.participantCount,
                            error = message
                        )
                    }
                }

            } catch (e: Exception) {

                markSubmissionUncertain()
            }
        }
    }

    private fun markSubmissionUncertain() {

        _state.update {
            it.copy(
                submitting = false,
                submissionUncertain = true,
                error = "Uspešnosti rezervacije ni mogoče preveriti. Pred ponovnim poskusom preverite svoje rezervacije."
            )
        }
    }


    // ==============================
    // ZAPIRANJE ZASLONA
    // ==============================

    fun close() {

        if (_state.value.submitting) return

        loadJob?.cancel()

        _state.value = BookingUiState()
    }
}


// ==============================
// DATUMI IN URE
// ==============================

object BookingDateUtils {

    private val locale =
        Locale.forLanguageTag("sl-SI")

    private val dateFormatter =
        DateTimeFormatter.ofPattern(
            "dd. MM. yyyy",
            locale
        )

    private val timeFormatter =
        DateTimeFormatter.ofPattern(
            "HH:mm",
            locale
        )

    fun parseInstant(value: String): Instant? {

        return runCatching {
            Instant.parse(value)
        }.getOrElse {

            runCatching {
                OffsetDateTime.parse(value).toInstant()
            }.getOrNull()
        }
    }

    fun isFuture(value: String): Boolean {

        return parseInstant(value)
            ?.isAfter(Instant.now()) == true
    }

    fun formatDate(date: LocalDate): String {

        return date.format(dateFormatter)
    }

    fun formatDateTime(value: String): String {

        val instant = parseInstant(value)
            ?: return value

        return instant
            .atZone(ZoneId.systemDefault())
            .format(
                DateTimeFormatter.ofPattern(
                    "dd. MM. yyyy HH:mm",
                    locale
                )
            )
    }

    fun formatTime(value: String): String {

        val instant = parseInstant(value)
            ?: return value

        return instant
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    }

    fun formatTimeRange(
        startTime: String,
        endTime: String
    ): String {

        val zone = ZoneId.systemDefault()

        val start = parseInstant(startTime)
            ?.atZone(zone)

        val end = parseInstant(endTime)
            ?.atZone(zone)

        if (start == null || end == null) {

            return "$startTime – $endTime"
        }

        return if (
            start.toLocalDate() == end.toLocalDate()
        ) {

            "${formatTime(startTime)} – ${formatTime(endTime)}"

        } else {

            "${formatDateTime(startTime)} – ${formatDateTime(endTime)}"
        }
    }
}
