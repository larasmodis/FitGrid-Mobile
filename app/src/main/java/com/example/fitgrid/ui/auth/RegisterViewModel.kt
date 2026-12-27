package com.example.fitgrid.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.AuthRepository
import com.example.fitgrid.data.remote.UserDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException


// ==============================
// STANJE REGISTRACIJE
// ==============================

data class RegisterUiState(

    val fullName: String = "",

    val email: String = "",

    val phone: String = "",

    val password: String = "",

    val confirmPassword: String = "",

    val role: String = "athlete",

    val submitting: Boolean = false,

    val error: String? = null,

    val registeredUser: UserDto? = null,

    val submissionUncertain: Boolean = false

) {

    val fullNameValid: Boolean
        get() = fullName.trim().length in 1..120


    val emailValid: Boolean
        get() = email.trim().length <= 254 &&
                Patterns.EMAIL_ADDRESS
                    .matcher(email.trim())
                    .matches()


    val phoneValid: Boolean
        get() = phone.trim().length <= 30


    val passwordValid: Boolean
        get() = password.length in 8..128


    val passwordsMatch: Boolean
        get() = password == confirmPassword


    val roleValid: Boolean
        get() = role in listOf("athlete", "owner")


    val registered: Boolean
        get() = registeredUser != null


    val canSubmit: Boolean
        get() = fullNameValid &&
                emailValid &&
                phoneValid &&
                passwordValid &&
                passwordsMatch &&
                roleValid &&
                !submitting &&
                !registered &&
                !submissionUncertain
}


// ==============================
// VIEW MODEL
// ==============================

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()


    private val _state =
        MutableStateFlow(RegisterUiState())


    val state = _state.asStateFlow()


    // ==============================
    // POSODABLJANJE PODATKOV
    // ==============================

    private fun updateForm(
        transform: (RegisterUiState) -> RegisterUiState
    ) {

        _state.update { current ->

            if (
                current.submitting ||
                current.registered ||
                current.submissionUncertain
            ) {

                current

            } else {

                transform(current).copy(
                    error = null
                )
            }
        }
    }


    fun updateFullName(value: String) {

        updateForm {

            it.copy(fullName = value)
        }
    }


    fun updateEmail(value: String) {

        updateForm {

            it.copy(email = value)
        }
    }


    fun updatePhone(value: String) {

        updateForm {

            it.copy(phone = value)
        }
    }


    fun updatePassword(value: String) {

        updateForm {

            it.copy(password = value)
        }
    }


    fun updateConfirmPassword(value: String) {

        updateForm {

            it.copy(confirmPassword = value)
        }
    }


    // ==============================
    // IZBIRA VLOGE
    // ==============================

    fun selectRole(role: String) {

        if (
            role !in listOf("athlete", "owner")
        ) return


        updateForm {

            it.copy(role = role)
        }
    }


    // ==============================
    // VALIDACIJA OBRAZCA
    // ==============================

    private fun validate(
        current: RegisterUiState
    ): String? {

        return when {

            !current.fullNameValid ->

                "Vnesite ime in priimek " +
                        "(največ 120 znakov)."


            !current.emailValid ->

                "Vnesite veljaven e-poštni naslov."


            !current.phoneValid ->

                "Telefonska številka lahko vsebuje " +
                        "največ 30 znakov."


            !current.passwordValid ->

                "Geslo mora vsebovati " +
                        "od 8 do 128 znakov."


            !current.passwordsMatch ->

                "Gesli se ne ujemata."


            !current.roleValid ->

                "Izberite veljavno uporabniško vlogo."


            else -> null
        }
    }


    // ==============================
    // REGISTRACIJA
    // ==============================

    fun register() {

        val current = _state.value


        if (
            current.submitting ||
            current.registered ||
            current.submissionUncertain
        ) return


        val validationError = validate(current)


        if (validationError != null) {

            _state.update {

                it.copy(error = validationError)
            }

            return
        }


        _state.update {

            it.copy(

                submitting = true,

                error = null,

                registeredUser = null,

                submissionUncertain = false
            )
        }


        viewModelScope.launch {

            try {

                val user = repository.register(

                    fullName = current.fullName,

                    email = current.email,

                    phone = current.phone,

                    password = current.password,

                    role = current.role
                )


                // Registracija je uspela.
                // Gesel ne ohranjamo v stanju.

                _state.update {

                    it.copy(

                        submitting = false,

                        password = "",

                        confirmPassword = "",

                        registeredUser = user,

                        error = null,

                        submissionUncertain = false
                    )
                }


            } catch (e: CancellationException) {

                throw e


            } catch (e: HttpException) {

                val uncertain = e.code() >= 500


                val message = when (e.code()) {

                    400 ->

                        "Preverite vnesene podatke."


                    409 ->

                        "Račun s tem e-poštnim " +
                                "naslovom že obstaja."


                    422 ->

                        "Vneseni podatki niso veljavni. " +
                                "Preverite obrazec."


                    429 ->

                        "Preveč zahtev. " +
                                "Poskusite pozneje."


                    in 500..599 ->

                        "Strežnik ni potrdil registracije. " +
                                "Račun je morda že ustvarjen. " +
                                "Poskusite se prijaviti."


                    else ->

                        "Registracija ni uspela " +
                                "(${e.code()})."
                }


                _state.update {

                    it.copy(

                        submitting = false,

                        error = message,

                        submissionUncertain = uncertain,

                        password = if (uncertain) {
                            ""
                        } else {
                            it.password
                        },

                        confirmPassword = if (uncertain) {
                            ""
                        } else {
                            it.confirmPassword
                        }
                    )
                }


            } catch (e: IOException) {

                markSubmissionUncertain(

                    "Povezava s strežnikom je bila " +
                            "prekinjena ali ni bila vzpostavljena. " +
                            "Račun je morda že ustvarjen. " +
                            "Preverite internetno povezavo " +
                            "in se poskusite prijaviti."
                )


            } catch (e: Exception) {

                markSubmissionUncertain(

                    "Uspeha registracije ni bilo mogoče " +
                            "potrditi. Poskusite se prijaviti."
                )
            }
        }
    }


    // ==============================
    // NEPOTRJENA REGISTRACIJA
    // ==============================

    private fun markSubmissionUncertain(
        message: String
    ) {

        _state.update {

            it.copy(

                submitting = false,

                password = "",

                confirmPassword = "",

                error = message,

                submissionUncertain = true
            )
        }
    }


    // ==============================
    // ČIŠČENJE OBRAZCA
    // ==============================

    fun clear() {

        if (_state.value.submitting) return


        _state.value = RegisterUiState()
    }
}