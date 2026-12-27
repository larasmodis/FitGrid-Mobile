
package com.example.fitgrid.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.BookingRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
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
import java.time.LocalTime
import java.time.ZoneId


// ==============================
// STANJE ZASLONA
// ==============================

data class ManageTimeSlotsUiState(

    val service: ServiceDto? = null,

    val timeSlots: List<TimeSlotDto> = emptyList(),

    val loading: Boolean = false,

    val creating: Boolean = false,

    val deletingSlotId: Int? = null,

    val showCreateForm: Boolean = false,

    val selectedDate: LocalDate =
        LocalDate.now().plusDays(1),

    val startTime: LocalTime =
        LocalTime.of(9, 0),

    val endTime: LocalTime =
        LocalTime.of(10, 0),

    val error: String? = null,

    val actionError: String? = null,

    val successMessage: String? = null,

    val requiresRefresh: Boolean = false

) {

    val busy: Boolean
        get() = creating || deletingSlotId != null

    val upcomingSlots: List<TimeSlotDto>
        get() = timeSlots
            .filter { slot ->

                BookingDateUtils
                    .parseInstant(slot.endTime)
                    ?.isAfter(Instant.now()) == true
            }
            .sortedBy {
                BookingDateUtils.parseInstant(it.startTime)
            }

    val pastSlots: List<TimeSlotDto>
        get() = timeSlots
            .filter { slot ->

                BookingDateUtils
                    .parseInstant(slot.endTime)
                    ?.let {
                        !it.isAfter(Instant.now())
                    } == true
            }
            .sortedByDescending {
                BookingDateUtils.parseInstant(it.startTime)
            }

    val canCreate: Boolean
        get() = service != null &&
                !loading &&
                !busy &&
                !requiresRefresh &&
                error == null &&
                showCreateForm
}


// ==============================
// VIEW MODEL
// ==============================

class ManageTimeSlotsViewModel(

    private val repository: BookingRepository =
        BookingRepository()

) : ViewModel() {

    private val _state =
        MutableStateFlow(ManageTimeSlotsUiState())

    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    private var actionJob: Job? = null


    // ==============================
    // ODPIRANJE ZASLONA
    // ==============================

    fun open(service: ServiceDto) {

        if (_state.value.busy) return

        loadJob?.cancel()

        _state.value = ManageTimeSlotsUiState(
            service = service
        )

        refresh()
    }


    // ==============================
    // NALAGANJE TERMINOV
    // ==============================

    fun refresh() {

        val current = _state.value

        if (current.busy) return

        val service = current.service ?: return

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

                val slots =
                    repository.getServiceTimeSlots(
                        serviceId = service.id
                    )

                _state.update {

                    it.copy(
                        timeSlots = slots.sortedBy { slot ->
                            BookingDateUtils.parseInstant(
                                slot.startTime
                            )
                        },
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
                        loading = false,
                        error =
                            "Ni internetne povezave ali strežnik ni dosegljiv."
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
                        error =
                            "Terminov ni bilo mogoče naložiti."
                    )
                }
            }
        }
    }


    // ==============================
    // ODPIRANJE OBRAZCA
    // ==============================

    fun showCreateForm() {

        val current = _state.value

        if (
            current.busy ||
            current.loading ||
            current.requiresRefresh ||
            current.error != null ||
            current.service == null
        ) return

        _state.update {

            it.copy(
                showCreateForm = true,
                selectedDate =
                    LocalDate.now().plusDays(1),
                startTime =
                    LocalTime.of(9, 0),
                endTime =
                    LocalTime.of(10, 0),
                actionError = null,
                successMessage = null
            )
        }
    }


    // ==============================
    // ZAPIRANJE OBRAZCA
    // ==============================

    fun hideCreateForm() {

        if (_state.value.busy) return

        _state.update {

            it.copy(
                showCreateForm = false,
                actionError = null
            )
        }
    }


    // ==============================
    // IZBIRA DATUMA
    // ==============================

    fun selectDate(date: LocalDate) {

        if (_state.value.busy) return

        if (date.isBefore(LocalDate.now())) {

            _state.update {

                it.copy(
                    actionError =
                        "Izberite današnji ali prihodnji datum."
                )
            }

            return
        }

        _state.update {

            it.copy(
                selectedDate = date,
                actionError = null
            )
        }
    }


    // ==============================
    // IZBIRA ZAČETNE URE
    // ==============================

    fun selectStartTime(time: LocalTime) {

        if (_state.value.busy) return

        _state.update {

            it.copy(
                startTime = time,
                actionError = null
            )
        }
    }


    // ==============================
    // IZBIRA KONČNE URE
    // ==============================

    fun selectEndTime(time: LocalTime) {

        if (_state.value.busy) return

        _state.update {

            it.copy(
                endTime = time,
                actionError = null
            )
        }
    }


    // ==============================
    // USTVARJANJE TERMINA
    // ==============================

    fun createTimeSlot() {

        val current = _state.value

        if (!current.canCreate) return

        val service = current.service ?: return

        val zone = ZoneId.systemDefault()

        val startLocal =
            current.selectedDate.atTime(
                current.startTime
            )

        val endLocal =
            current.selectedDate.atTime(
                current.endTime
            )


        // Preverjanje vrstnega reda ur.

        if (!endLocal.isAfter(startLocal)) {

            showActionError(
                "Končna ura mora biti poznejša od začetne."
            )

            return
        }


        // Preverjanje prehoda na poletni
        // oziroma zimski čas.

        val startOffsets =
            zone.rules.getValidOffsets(startLocal)

        val endOffsets =
            zone.rules.getValidOffsets(endLocal)

        if (
            startOffsets.size != 1 ||
            endOffsets.size != 1
        ) {

            showActionError(
                "Izbrana ura zaradi premika ure ni enolična ali ne obstaja. Izberite drugo uro."
            )

            return
        }


        // Pretvorba lokalnega časa v UTC.

        val startInstant =
            startLocal.toInstant(
                startOffsets.first()
            )

        val endInstant =
            endLocal.toInstant(
                endOffsets.first()
            )


        // Termin mora biti v prihodnosti.

        if (!startInstant.isAfter(Instant.now())) {

            showActionError(
                "Začetek termina mora biti v prihodnosti."
            )

            return
        }

        if (!endInstant.isAfter(startInstant)) {

            showActionError(
                "Konec termina mora biti po začetku."
            )

            return
        }


        // Preverjanje prekrivanja z obstoječimi
        // termini trenutne storitve.

        val overlaps = current.timeSlots.any { slot ->

            val existingStart =
                BookingDateUtils.parseInstant(
                    slot.startTime
                )

            val existingEnd =
                BookingDateUtils.parseInstant(
                    slot.endTime
                )

            existingStart != null &&
                    existingEnd != null &&
                    startInstant.isBefore(existingEnd) &&
                    endInstant.isAfter(existingStart)
        }

        if (overlaps) {

            showActionError(
                "Izbrani termin se prekriva z obstoječim terminom."
            )

            return
        }


        // Pošiljanje zahteve na API.

        _state.update {

            it.copy(
                creating = true,
                actionError = null,
                successMessage = null
            )
        }

        actionJob = viewModelScope.launch {

            try {

                repository.createTimeSlot(
                    serviceId = service.id,
                    startTime = startInstant.toString(),
                    endTime = endInstant.toString()
                )

                _state.update {

                    it.copy(
                        creating = false,
                        showCreateForm = false,
                        successMessage =
                            "Termin je bil uspešno ustvarjen."
                    )
                }

                refresh()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                markActionUncertain(
                    "Uspešnosti ustvarjanja termina ni mogoče preveriti. Osvežite seznam terminov."
                )

            } catch (e: HttpException) {

                when {

                    e.code() >= 500 -> {

                        markActionUncertain(
                            "Uspešnosti ustvarjanja termina ni mogoče preveriti. Osvežite seznam terminov."
                        )
                    }

                    e.code() == 409 -> {

                        _state.update {

                            it.copy(
                                creating = false,
                                actionError =
                                    "Termin je v konfliktu z obstoječim terminom na objektu."
                            )
                        }
                    }

                    else -> {

                        _state.update {

                            it.copy(
                                creating = false,
                                actionError =
                                    ApiErrorMapper.message(e)
                            )
                        }
                    }
                }

            } catch (e: Exception) {

                markActionUncertain(
                    "Uspešnosti ustvarjanja termina ni mogoče preveriti. Osvežite seznam terminov."
                )
            }
        }
    }


    // ==============================
    // BRISANJE TERMINA
    // ==============================

    fun deleteTimeSlot(slotId: Int) {

        val current = _state.value

        if (
            current.busy ||
            current.loading ||
            current.requiresRefresh ||
            current.error != null
        ) return

        val service = current.service ?: return

        val slot = current.timeSlots.firstOrNull {

            it.id == slotId

        } ?: return


        // Če je število prostih mest manjše
        // od kapacitete, obstajajo aktivne rezervacije.

        val availableSpots = slot.availableSpots

        if (
            availableSpots != null &&
            availableSpots < service.maxCapacity
        ) {

            showActionError(
                "Termina z aktivnimi rezervacijami ni mogoče izbrisati."
            )

            return
        }


        // Backend dodatno preveri tudi
        // morebitne preklicane rezervacije.

        _state.update {

            it.copy(
                deletingSlotId = slotId,
                actionError = null,
                successMessage = null
            )
        }

        actionJob = viewModelScope.launch {

            try {

                repository.deleteTimeSlot(slotId)

                _state.update {

                    it.copy(
                        deletingSlotId = null,
                        timeSlots = it.timeSlots.filter { slot ->
                            slot.id != slotId
                        },
                        successMessage =
                            "Termin je bil uspešno izbrisan."
                    )
                }

                refresh()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                markActionUncertain(
                    "Uspešnosti brisanja termina ni mogoče preveriti. Osvežite seznam terminov."
                )

            } catch (e: HttpException) {

                when {

                    e.code() >= 500 -> {

                        markActionUncertain(
                            "Uspešnosti brisanja termina ni mogoče preveriti. Osvežite seznam terminov."
                        )
                    }

                    e.code() == 409 -> {

                        _state.update {

                            it.copy(
                                deletingSlotId = null,
                                actionError =
                                    "Termina ni mogoče izbrisati, ker vsebuje aktivne ali preklicane rezervacije."
                            )
                        }
                    }

                    else -> {

                        _state.update {

                            it.copy(
                                deletingSlotId = null,
                                actionError =
                                    ApiErrorMapper.message(e)
                            )
                        }
                    }
                }

            } catch (e: Exception) {

                markActionUncertain(
                    "Uspešnosti brisanja termina ni mogoče preveriti. Osvežite seznam terminov."
                )
            }
        }
    }


    // ==============================
    // NEGOTOV IZID ZAHTEVE
    // ==============================

    private fun markActionUncertain(
        message: String
    ) {

        _state.update {

            it.copy(
                creating = false,
                deletingSlotId = null,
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
    // ZAPIRANJE ZASLONA
    // ==============================

    fun close() {

        if (_state.value.busy) return

        loadJob?.cancel()

        _state.value =
            ManageTimeSlotsUiState()
    }


    // ==============================
    // ČIŠČENJE OB ODJAVI
    // ==============================

    fun clear() {

        loadJob?.cancel()
        actionJob?.cancel()

        _state.value =
            ManageTimeSlotsUiState()
    }
}
