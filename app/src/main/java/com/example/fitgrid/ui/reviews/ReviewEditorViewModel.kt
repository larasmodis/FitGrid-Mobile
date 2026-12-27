
package com.example.fitgrid.ui.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.ReviewRepository
import com.example.fitgrid.data.remote.ApiErrorMapper
import com.example.fitgrid.data.remote.ReviewDto
import com.example.fitgrid.data.remote.UserDto
import com.example.fitgrid.ui.bookings.MyBookingItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant


// ==============================
// STANJE UREJEVALNIKA OCENE
// ==============================

data class ReviewEditorUiState(

    val serviceId: Int? = null,

    val serviceTitle: String = "",

    val bookingId: Int? = null,

    val userId: Int? = null,

    val rating: Int = 0,

    val comment: String = "",

    val submitting: Boolean = false,

    val error: String? = null,

    val submittedReview: ReviewDto? = null,

    val submissionUncertain: Boolean = false

) {


    // ==============================
    // VELJAVNOST OCENE
    // ==============================

    val ratingValid: Boolean
        get() = rating in 1..5


    // ==============================
    // VELJAVNOST KOMENTARJA
    // ==============================

    val commentValid: Boolean
        get() = comment.length <= 2000


    // ==============================
    // PREOSTALO ŠTEVILO ZNAKOV
    // ==============================

    val remainingCharacters: Int
        get() = 2000 - comment.length


    // ==============================
    // OPIS IZBRANE OCENE
    // ==============================

    val ratingLabel: String
        get() = when (rating) {

            1 -> "Zelo slabo"

            2 -> "Slabo"

            3 -> "Povprečno"

            4 -> "Dobro"

            5 -> "Odlično"

            else -> "Izberite oceno"
        }


    // ==============================
    // USPEŠNA ODDAJA
    // ==============================

    val submitted: Boolean
        get() = submittedReview != null


    // ==============================
    // MOŽNOST ODDAJE OCENE
    // ==============================

    val canSubmit: Boolean
        get() =

            serviceId != null &&

                    userId != null &&

                    bookingId != null &&

                    ratingValid &&

                    commentValid &&

                    !submitting &&

                    !submitted &&

                    !submissionUncertain
}


// ==============================
// VIEW MODEL
// ==============================

class ReviewEditorViewModel(

    private val repository: ReviewRepository =
        ReviewRepository()

) : ViewModel() {


    // ==============================
    // STANJE
    // ==============================

    private val _state =
        MutableStateFlow(
            ReviewEditorUiState()
        )

    val state: StateFlow<ReviewEditorUiState> =
        _state.asStateFlow()


    // Aktivna zahteva za oddajo ocene.

    private var submitJob: Job? = null


    // ==============================
    // ODPIRANJE UREJEVALNIKA
    // ==============================

    fun open(

        item: MyBookingItem,

        user: UserDto

    ): Boolean {


        // Med oddajanjem ne odpiramo druge ocene.

        if (_state.value.submitting) {

            return false
        }


        // Počistimo podatke prejšnje ocene.

        clear()


        val booking =
            item.booking

        val timeSlot =
            booking.timeSlot ?: return false

        val endTime =
            item.endTime ?: return false


        // ==============================
        // PREVERJANJE UPRAVIČENOSTI
        // ==============================

        val canReview =

            user.role in listOf(
                "athlete",
                "owner"
            ) &&

                    booking.userId == user.id &&

                    booking.bookingStatus != "cancelled" &&

                    endTime.isBefore(Instant.now())


        if (!canReview) {

            return false
        }


        // ==============================
        // ZAČETNO STANJE UREJEVALNIKA
        // ==============================

        _state.value =
            ReviewEditorUiState(

                serviceId =
                    timeSlot.serviceId,

                serviceTitle =
                    item.service?.title
                        ?: "Športna storitev #${timeSlot.serviceId}",

                bookingId =
                    booking.id,

                userId =
                    user.id
            )

        return true
    }


    // ==============================
    // PREVERJANJE MOŽNOSTI UREJANJA
    // ==============================

    private fun canEdit(): Boolean {

        val current =
            _state.value

        return current.serviceId != null &&

                current.userId != null &&

                !current.submitting &&

                !current.submitted &&

                !current.submissionUncertain
    }


    // ==============================
    // IZBIRA ZVEZDIC
    // ==============================

    fun selectRating(rating: Int) {

        if (!canEdit()) return

        if (rating !in 1..5) return

        _state.value =
            _state.value.copy(

                rating = rating,

                error = null
            )
    }


    // ==============================
    // VNOS KOMENTARJA
    // ==============================

    fun updateComment(comment: String) {

        if (!canEdit()) return

        _state.value =
            _state.value.copy(

                comment = comment,

                error = null
            )
    }


    // ==============================
    // ODDAJA OCENE
    // ==============================

    fun submitReview() {

        val current =
            _state.value


        // Preprečimo večkratno oddajanje.

        if (!canEdit()) return


        // ==============================
        // VALIDACIJA
        // ==============================

        if (!current.ratingValid) {

            _state.value =
                current.copy(

                    error =
                        "Izberite oceno od 1 do 5."
                )

            return
        }

        if (!current.commentValid) {

            _state.value =
                current.copy(

                    error =
                        "Komentar lahko vsebuje " +
                                "največ 2000 znakov."
                )

            return
        }

        if (!current.canSubmit) return


        val serviceId =
            current.serviceId ?: return

        val userId =
            current.userId ?: return


        // ==============================
        // PRIPRAVA KOMENTARJA
        // ==============================

        val cleanComment =
            current.comment
                .trim()
                .takeIf {
                    it.isNotEmpty()
                }


        // ==============================
        // ZAČETEK ODDAJE
        // ==============================

        _state.value =
            current.copy(

                submitting = true,

                error = null,

                submissionUncertain = false
            )


        submitJob = viewModelScope.launch {

            try {


                // Pošljemo oceno strežniku.

                val review =
                    repository.createReview(

                        serviceId = serviceId,

                        rating = current.rating,

                        comment = cleanComment
                    )


                // Preverimo, ali še vedno prikazujemo
                // isto storitev in istega uporabnika.

                if (
                    _state.value.serviceId != serviceId ||
                    _state.value.userId != userId
                ) {

                    return@launch
                }


                // ==============================
                // USPEŠNA ODDAJA
                // ==============================

                _state.value =
                    _state.value.copy(

                        submitting = false,

                        submittedReview = review,

                        error = null,

                        submissionUncertain = false
                    )


            } catch (e: CancellationException) {

                throw e


            } catch (e: IOException) {


                // Zahteva je morda dosegla strežnik,
                // vendar odgovora nismo prejeli.

                showSubmissionError(

                    serviceId = serviceId,

                    userId = userId,

                    message =
                        "Povezava s strežnikom je bila prekinjena. " +
                                "Ocena je morda že oddana. " +
                                "Pred ponovno oddajo preverite " +
                                "ocene storitve.",

                    uncertain = true
                )


            } catch (e: HttpException) {


                // ==============================
                // NAPAKE API-JA
                // ==============================

                val message = when (e.code()) {

                    401 ->

                        "Vaša prijava je potekla. " +
                                "Prijavite se znova."

                    403 ->

                        "Oceno lahko oddate samo za " +
                                "storitev, ki ste jo že obiskali."

                    404 ->

                        "Izbrana storitev ne obstaja več."

                    in 500..599 ->

                        "Prišlo je do napake na strežniku. " +
                                "Ocena je morda že oddana. " +
                                "Pred ponovno oddajo preverite " +
                                "ocene storitve."

                    else ->

                        ApiErrorMapper.message(e)
                }


                showSubmissionError(

                    serviceId = serviceId,

                    userId = userId,

                    message = message,

                    uncertain =
                        e.code() in 500..599
                )


            } catch (e: Exception) {


                // Nepričakovana napaka.
                // Ne ponavljamo zahteve samodejno.

                showSubmissionError(

                    serviceId = serviceId,

                    userId = userId,

                    message =
                        "Oddaje ocene ni bilo mogoče potrditi. " +
                                "Pred ponovno oddajo preverite " +
                                "ocene storitve.",

                    uncertain = true
                )
            }
        }
    }


    // ==============================
    // PRIKAZ NAPAKE PRI ODDAJI
    // ==============================

    private fun showSubmissionError(

        serviceId: Int,

        userId: Int,

        message: String,

        uncertain: Boolean = false

    ) {


        // Ne spreminjamo stanja drugega uporabnika
        // ali druge storitve.

        if (
            _state.value.serviceId != serviceId ||
            _state.value.userId != userId
        ) {

            return
        }


        _state.value =
            _state.value.copy(

                submitting = false,

                error = message,

                submissionUncertain = uncertain
            )
    }


    // ==============================
    // ZAPIRANJE UREJEVALNIKA
    // ==============================

    fun close() {


        // Med oddajanjem preprečimo zapiranje.

        if (_state.value.submitting) {

            return
        }

        clear()
    }


    // ==============================
    // ČIŠČENJE PODATKOV
    // ==============================

    fun clear() {

        submitJob?.cancel()

        submitJob = null

        _state.value =
            ReviewEditorUiState()
    }
}
