
package com.example.fitgrid.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.ServiceRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.ServiceDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.Normalizer
import java.util.Locale

sealed interface ServicesUiState {

    data object Loading : ServicesUiState

    data class Success(
        val services: List<ServiceDto>,
        val offline: Boolean = false
    ) : ServicesUiState

    data class Error(
        val message: String
    ) : ServicesUiState
}

data class ServiceFilters(
    val searchQuery: String = "",
    val sport: String? = null,
    val location: String? = null,
    val serviceType: String? = null,
    val minPrice: String = "",
    val maxPrice: String = ""
) {

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
                sport != null ||
                location != null ||
                serviceType != null ||
                minPrice.isNotBlank() ||
                maxPrice.isNotBlank()

    val priceError: String?
        get() {

            val min = minPrice
                .replace(',', '.')
                .toDoubleOrNull()

            val max = maxPrice
                .replace(',', '.')
                .toDoubleOrNull()

            if (
                minPrice.isNotBlank() &&
                (min == null || !min.isFinite() || min < 0)
            ) {
                return "Vnesite veljavno najnižjo ceno."
            }

            if (
                maxPrice.isNotBlank() &&
                (max == null || !max.isFinite() || max < 0)
            ) {
                return "Vnesite veljavno najvišjo ceno."
            }

            if (min != null && max != null && min > max) {
                return "Najnižja cena ne sme presegati najvišje."
            }

            return null
        }
}

class ServicesViewModel(
    private val repository: ServiceRepository =
        ServiceRepository()
) : ViewModel() {

    private val _state =
        MutableStateFlow<ServicesUiState>(
            ServicesUiState.Loading
        )

    val state = _state.asStateFlow()

    private val _filters =
        MutableStateFlow(ServiceFilters())

    val filters = _filters.asStateFlow()

    private val _availableSports =
        MutableStateFlow<List<String>>(emptyList())

    val availableSports = _availableSports.asStateFlow()

    private val _availableLocations =
        MutableStateFlow<List<String>>(emptyList())

    val availableLocations =
        _availableLocations.asStateFlow()

    private var allServices: List<ServiceDto> =
        emptyList()

    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {

        refreshJob?.cancel()

        refreshJob = viewModelScope.launch {

            _state.value = ServicesUiState.Loading

            try {

                val services = repository.getServices()

                allServices = services

                _availableSports.value = services
                    .map { it.sport }
                    .distinct()
                    .sorted()

                _availableLocations.value = services
                    .map { it.location }
                    .distinct()
                    .sorted()

                _state.value = ServicesUiState.Success(
                    services = services,
                    offline = false
                )

                applyFilters()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                showCachedServices()

            } catch (e: HttpException) {

                _state.value = ServicesUiState.Error(
                    ApiErrorMapper.message(e)
                )

            } catch (e: Exception) {

                _state.value = ServicesUiState.Error(
                    "Prišlo je do nepričakovane napake."
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {

        _filters.update {
            it.copy(searchQuery = query)
        }

        applyFilters()
    }

    fun updateSport(sport: String?) {

        _filters.update {
            it.copy(sport = sport)
        }

        applyFilters()
    }

    fun updateLocation(location: String?) {

        _filters.update {
            it.copy(location = location)
        }

        applyFilters()
    }

    fun updateServiceType(serviceType: String?) {

        _filters.update {
            it.copy(serviceType = serviceType)
        }

        applyFilters()
    }

    fun updateMinPrice(price: String) {

        _filters.update {
            it.copy(minPrice = price)
        }

        applyFilters()
    }

    fun updateMaxPrice(price: String) {

        _filters.update {
            it.copy(maxPrice = price)
        }

        applyFilters()
    }

    fun clearFilters() {

        _filters.value = ServiceFilters()

        applyFilters()
    }

    private fun normalize(value: String): String {

        return Normalizer.normalize(
            value,
            Normalizer.Form.NFD
        )
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
            .trim()
    }

    private fun applyFilters() {

        val currentState =
            _state.value as? ServicesUiState.Success
                ?: return

        if (currentState.offline) {
            return
        }

        val currentFilters = _filters.value

        if (currentFilters.priceError != null) {
            return
        }

        val query = normalize(
            currentFilters.searchQuery
        )

        val minPrice = currentFilters.minPrice
            .replace(',', '.')
            .toDoubleOrNull()

        val maxPrice = currentFilters.maxPrice
            .replace(',', '.')
            .toDoubleOrNull()

        val filteredServices = allServices.filter { service ->

            val matchesSearch =
                query.isBlank() ||
                        normalize(service.title).contains(query) ||
                        normalize(service.sport).contains(query) ||
                        normalize(service.location).contains(query) ||
                        normalize(service.venueName).contains(query)

            val matchesSport =
                currentFilters.sport == null ||
                        service.sport == currentFilters.sport

            val matchesLocation =
                currentFilters.location == null ||
                        service.location == currentFilters.location

            val matchesServiceType =
                currentFilters.serviceType == null ||
                        service.serviceType ==
                        currentFilters.serviceType

            val matchesMinPrice =
                minPrice == null ||
                        service.pricePerSlot >= minPrice

            val matchesMaxPrice =
                maxPrice == null ||
                        service.pricePerSlot <= maxPrice

            matchesSearch &&
                    matchesSport &&
                    matchesLocation &&
                    matchesServiceType &&
                    matchesMinPrice &&
                    matchesMaxPrice
        }

        _state.value = ServicesUiState.Success(
            services = filteredServices,
            offline = false
        )
    }

    private suspend fun showCachedServices() {

        try {

            val cached = repository.getCachedServices()

            _filters.value = ServiceFilters()

            _availableSports.value = emptyList()

            _availableLocations.value = emptyList()

            allServices = cached.orEmpty()

            if (cached != null) {

                _state.value = ServicesUiState.Success(
                    services = cached,
                    offline = true
                )

            } else {

                _state.value = ServicesUiState.Error(
                    "Ni internetne povezave. " +
                            "Lokalno še ni shranjenih storitev."
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            _state.value = ServicesUiState.Error(
                "Predpomnjenih podatkov ni bilo mogoče prebrati."
            )
        }
    }
}
