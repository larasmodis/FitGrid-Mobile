
package com.example.fitgrid.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.ServiceRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.data.remote.ServiceInputDto
import com.example.fitgrid.data.remote.VenueDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ServiceEditorUiState(
    val target: Int? = null,
    val service: ServiceDto? = null,
    val venues: List<VenueDto> = emptyList(),
    val loading: Boolean = false,
    val ready: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class ServiceEditorViewModel : ViewModel() {

    private val repository = ServiceRepository()

    private val _state =
        MutableStateFlow(ServiceEditorUiState())

    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    fun open(target: Int) {

        if (_state.value.saving) return

        loadJob?.cancel()

        _state.value = ServiceEditorUiState(
            target = target,
            loading = true
        )

        loadJob = viewModelScope.launch {

            try {

                val venues = repository.getMyVenues()

                val service = if (target == 0) {
                    null
                } else {
                    repository.getService(target)
                }

                _state.value = ServiceEditorUiState(
                    target = target,
                    service = service,
                    venues = venues,
                    ready = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {

                _state.value = ServiceEditorUiState(
                    target = target,
                    error = ApiErrorMapper.message(e)
                )

            } catch (e: IOException) {

                _state.value = ServiceEditorUiState(
                    target = target,
                    error = "Povezava s strežnikom ni uspela."
                )

            } catch (e: Exception) {

                _state.value = ServiceEditorUiState(
                    target = target,
                    error = "Nalaganje obrazca ni uspelo."
                )
            }
        }
    }

    fun close() {

        if (_state.value.saving) return

        loadJob?.cancel()

        _state.value = ServiceEditorUiState()
    }

    fun save(
        title: String,
        serviceType: String,
        sport: String,
        venueId: Int?,
        price: String,
        capacity: String,
        description: String
    ) {

        val current = _state.value

        if (
            !current.ready ||
            current.saving ||
            current.saved
        ) return

        fun validationError(message: String) {
            _state.value = current.copy(error = message)
        }

        val cleanTitle = title.trim()
        val cleanSport = sport.trim()
        val cleanDescription = description.trim()

        val normalizedPrice =
            price.trim().replace(',', '.')

        val priceValue =
            normalizedPrice.toBigDecimalOrNull()

        val capacityValue =
            capacity.trim().toIntOrNull()

        if (cleanTitle.length !in 1..120) {
            validationError(
                "Naziv mora vsebovati od 1 do 120 znakov."
            )
            return
        }

        if (cleanSport.length !in 1..60) {
            validationError(
                "Šport mora vsebovati od 1 do 60 znakov."
            )
            return
        }

        if (
            serviceType !in listOf(
                "court",
                "group_training",
                "individual"
            )
        ) {
            validationError("Izberite tip storitve.")
            return
        }

        if (
            venueId == null ||
            current.venues.none { it.id == venueId }
        ) {
            validationError("Izberite svoj športni objekt.")
            return
        }

        if (
            priceValue == null ||
            !normalizedPrice.matches(
                Regex("""\d{1,8}(\.\d{1,2})?""")
            )
        ) {
            validationError(
                "Vnesite nenegativno ceno " +
                        "z največ dvema decimalnima mestoma."
            )
            return
        }

        if (capacityValue == null || capacityValue < 1) {
            validationError(
                "Kapaciteta mora biti celo število vsaj 1."
            )
            return
        }

        if (cleanDescription.length > 2000) {
            validationError(
                "Opis lahko vsebuje največ 2000 znakov."
            )
            return
        }

        val input = ServiceInputDto(
            title = cleanTitle,
            serviceType = serviceType,
            sport = cleanSport,
            venueId = venueId,
            pricePerSlot = priceValue,
            maxCapacity = capacityValue,
            description = cleanDescription.ifBlank { null }
        )

        val target = current.target ?: return

        _state.value = current.copy(
            saving = true,
            error = null
        )

        viewModelScope.launch {

            try {

                if (target == 0) {
                    repository.createService(input)
                } else {
                    repository.updateService(target, input)
                }

                _state.value = current.copy(
                    saving = false,
                    saved = true,
                    error = null
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {

                _state.value = current.copy(
                    saving = false,
                    error = ApiErrorMapper.message(e)
                )

            } catch (e: IOException) {

                _state.value = current.copy(
                    saving = false,
                    error = "Povezava je bila prekinjena. " +
                            "Pred ponovnim shranjevanjem preverite seznam."
                )

            } catch (e: Exception) {

                _state.value = current.copy(
                    saving = false,
                    error = "Shranjevanje storitve ni uspelo."
                )
            }
        }
    }
}
