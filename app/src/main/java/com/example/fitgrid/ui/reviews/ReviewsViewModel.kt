
package com.example.fitgrid.ui.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.ReviewRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.ReviewDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException


// ==============================
// STANJE OCEN IN KOMENTARJEV
// ==============================

data class ReviewsUiState(

    val serviceId: Int? = null,

    val userId: Int? = null,

    val reviews: List<ReviewDto> = emptyList(),

    val loading: Boolean = false,

    val error: String? = null

) {


    // ==============================
    // ŠTEVILO OCEN
    // ==============================

    val reviewCount: Int
        get() = reviews.size


    // ==============================
    // POVPREČNA OCENA
    // ==============================

    val averageRating: Double?
        get() {

            if (reviews.isEmpty()) {
                return null
            }

            return reviews
                .map { it.rating }
                .average()
        }


    // ==============================
    // PORAZDELITEV ZVEZDIC
    // ==============================

    val ratingDistribution: Map<Int, Int>
        get() {

            return (5 downTo 1).associateWith { rating ->

                reviews.count {
                    it.rating == rating
                }
            }
        }


    // ==============================
    // DELEŽ POSAMEZNE OCENE
    // ==============================

    fun ratingFraction(rating: Int): Float {

        if (reviewCount == 0) {
            return 0f
        }

        val count =
            ratingDistribution[rating] ?: 0

        return count.toFloat() /
                reviewCount.toFloat()
    }
}


// ==============================
// VIEW MODEL
// ==============================

class ReviewsViewModel(

    private val repository: ReviewRepository =
        ReviewRepository()

) : ViewModel() {


    // ==============================
    // STANJE
    // ==============================

    private val _state =
        MutableStateFlow(
            ReviewsUiState()
        )

    val state: StateFlow<ReviewsUiState> =
        _state.asStateFlow()


    // Aktivna zahteva za nalaganje ocen.

    private var loadJob: Job? = null


    // ==============================
    // ODPIRANJE OCEN STORITVE
    // ==============================

    fun open(

        serviceId: Int,

        userId: Int?

    ) {


        // Prekinemo morebitno prejšnjo zahtevo.

        loadJob?.cancel()


        // Gost ne sme pridobivati ocen.

        if (userId == null) {

            clear()

            return
        }


        // Ponastavimo podatke prejšnje storitve.

        _state.value =
            ReviewsUiState(
                serviceId = serviceId,
                userId = userId,
                loading = true
            )


        // Naložimo ocene izbrane storitve.

        refresh()
    }


    // ==============================
    // NALAGANJE IN OSVEŽEVANJE
    // ==============================

    fun refresh() {

        val serviceId =
            _state.value.serviceId ?: return

        val userId =
            _state.value.userId ?: return


        // Prekinemo prejšnje nalaganje.

        loadJob?.cancel()


        // Nastavimo stanje nalaganja.

        _state.value =
            _state.value.copy(
                loading = true,
                error = null
            )


        loadJob = viewModelScope.launch {

            try {


                // Pridobimo vse ocene storitve.

                val reviews =
                    repository.getServiceReviews(
                        serviceId = serviceId
                    )


                // Preverimo, ali še vedno prikazujemo
                // isto storitev in istega uporabnika.

                if (
                    _state.value.serviceId != serviceId ||
                    _state.value.userId != userId
                ) {

                    return@launch
                }


                // Uspešno nalaganje.

                _state.value =
                    _state.value.copy(
                        reviews = reviews,
                        loading = false,
                        error = null
                    )


            } catch (e: CancellationException) {


                // Prekinitev zahteve ni napaka.

                throw e


            } catch (e: IOException) {


                // Ni internetne povezave oziroma
                // strežnik ni dosegljiv.

                showError(
                    serviceId = serviceId,
                    userId = userId,
                    message =
                        "Ni povezave s strežnikom. " +
                                "Preverite internetno povezavo."
                )


            } catch (e: HttpException) {


                // Napaka, ki jo vrne API.

                showError(
                    serviceId = serviceId,
                    userId = userId,
                    message = ApiErrorMapper.message(e)
                )


            } catch (e: Exception) {


                // Nepričakovana napaka.

                showError(
                    serviceId = serviceId,
                    userId = userId,
                    message =
                        "Ocen trenutno ni mogoče naložiti."
                )
            }
        }
    }


    // ==============================
    // PRIKAZ NAPAKE
    // ==============================

    private fun showError(

        serviceId: Int,

        userId: Int,

        message: String

    ) {


        // Ne spreminjamo stanja druge storitve
        // ali drugega uporabnika.

        if (
            _state.value.serviceId != serviceId ||
            _state.value.userId != userId
        ) {

            return
        }


        _state.value =
            _state.value.copy(
                reviews = emptyList(),
                loading = false,
                error = message
            )
    }


    // ==============================
    // ČIŠČENJE PODATKOV
    // ==============================

    fun clear() {

        loadJob?.cancel()

        loadJob = null

        _state.value =
            ReviewsUiState()
    }
}
