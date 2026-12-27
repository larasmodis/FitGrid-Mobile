package com.example.fitgrid.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.ServiceRepository
import com.example.fitgrid.data.BookingRepository
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.ui.bookings.BookingDateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Duration
import java.time.Instant

sealed interface ServiceDetailUiState {
    data object Loading : ServiceDetailUiState
    data class Success(
        val service: ServiceDto,
        val offline: Boolean = false,
        val durationLabel: String = "Ni podatka"
    ) : ServiceDetailUiState
    data class Error(val message: String) : ServiceDetailUiState
}

class ServiceDetailViewModel : ViewModel() {
    private val repository = ServiceRepository()
    private val bookingRepository = BookingRepository()
    private val _state = MutableStateFlow<ServiceDetailUiState>(ServiceDetailUiState.Loading)
    val state = _state.asStateFlow()
    private var loadJob: Job? = null

    fun loadService(id: Int) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = ServiceDetailUiState.Loading
            try {
                val service = repository.getService(id)
                val loaded = ServiceDetailUiState.Success(service, durationLabel = "Nalagam ...")
                _state.value = loaded
                val duration = loadDuration(id)
                _state.value = loaded.copy(durationLabel = duration)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                loadCachedService(id)
            } catch (e: HttpException) {
                _state.value = ServiceDetailUiState.Error(
                    if (e.code() == 404) "Storitev ne obstaja več."
                    else "Napaka strežnika (${e.code()})."
                )
            } catch (e: Exception) {
                _state.value = ServiceDetailUiState.Error("Prišlo je do nepričakovane napake.")
            }
        }
    }

    private suspend fun loadDuration(id: Int): String {
        return try {
            val slots = bookingRepository.getServiceTimeSlots(serviceId = id)
            val now = Instant.now()
            val parsed = slots.mapNotNull { slot ->
                val start = BookingDateUtils.parseInstant(slot.startTime) ?: return@mapNotNull null
                val end = BookingDateUtils.parseInstant(slot.endTime) ?: return@mapNotNull null
                if (!end.isAfter(start)) return@mapNotNull null
                start to end
            }
            val upcoming = parsed.filter { (start, _) -> !start.isBefore(now) }
            val minutes = upcoming.map { (start, end) ->
                val seconds = Duration.between(start, end).seconds
                seconds / 60 + if (seconds % 60 != 0L) 1 else 0
            }.filter { it > 0 }
            if (parsed.size != slots.size) "Ni podatka"
            else if (minutes.isEmpty()) "Ni določeno"
            else {
                val min = minutes.minOrNull()!!
                val max = minutes.maxOrNull()!!
                if (min == max) "$min min" else "$min–$max min"
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "Ni podatka"
        }
    }

    private suspend fun loadCachedService(id: Int) {
        try {
            val service = repository.getCachedServices()?.firstOrNull { it.id == id }
            _state.value = if (service != null) {
                ServiceDetailUiState.Success(service = service, offline = true)
            } else {
                ServiceDetailUiState.Error("Ni internetne povezave. Podrobnosti niso shranjene lokalno.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.value = ServiceDetailUiState.Error("Predpomnjenih podatkov ni bilo mogoče prebrati.")
        }
    }
}
