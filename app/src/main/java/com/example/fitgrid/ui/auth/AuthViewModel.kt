
package com.example.fitgrid.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgrid.data.AuthRepository
import com.example.fitgrid.data.remote.UserDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface AuthUiState {

    data object Checking : AuthUiState

    data class SignedOut(
        val isLoading: Boolean = false,
        val error: String? = null
    ) : AuthUiState

    data class SignedIn(
        val user: UserDto
    ) : AuthUiState

    data class SessionError(
        val message: String
    ) : AuthUiState
}

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _state =
        MutableStateFlow<AuthUiState>(
            AuthUiState.Checking
        )

    val state = _state.asStateFlow()

    private var sessionJob: Job? = null

    init {
        observeSession()
    }

    fun observeSession() {

        sessionJob?.cancel()

        sessionJob = viewModelScope.launch {

            _state.value = AuthUiState.Checking

            try {

                repository.hasToken
                    .distinctUntilChanged()
                    .collectLatest { hasToken ->

                        if (!hasToken) {

                            _state.value =
                                AuthUiState.SignedOut()

                        } else {

                            _state.value =
                                AuthUiState.Checking

                            try {

                                val user =
                                    repository.getCurrentUser()

                                _state.value =
                                    AuthUiState.SignedIn(user)

                            } catch (e: CancellationException) {
                                throw e

                            } catch (e: HttpException) {

                                if (e.code() == 401) {
                                    _state.value =
                                        AuthUiState.SignedOut(
                                            error =
                                                "Seja je potekla. Prijavite se znova."
                                        )
                                } else {
                                    _state.value =
                                        AuthUiState.SessionError(
                                            "Napaka strežnika (${e.code()})."
                                        )
                                }

                            } catch (e: IOException) {

                                _state.value =
                                    AuthUiState.SessionError(
                                        "Preverite internetno povezavo."
                                    )

                            } catch (e: Exception) {

                                _state.value =
                                    AuthUiState.SessionError(
                                        "Preverjanje seje ni uspelo."
                                    )
                            }
                        }
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _state.value =
                    AuthUiState.SessionError(
                        "Varne shrambe ni bilo mogoče prebrati."
                    )
            }
        }
    }

    fun login(email: String, password: String) {

        val current =
            _state.value as? AuthUiState.SignedOut
                ?: return

        if (current.isLoading) return

        val cleanEmail = email.trim()

        if (
            cleanEmail.length !in 3..254 ||
            password.isBlank() ||
            password.length > 128
        ) {
            _state.value = AuthUiState.SignedOut(
                error = "Vnesite veljaven e-poštni naslov in geslo."
            )
            return
        }

        _state.value =
            AuthUiState.SignedOut(isLoading = true)

        viewModelScope.launch {

            try {

                repository.login(
                    email = cleanEmail,
                    password = password
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {

                val message = when (e.code()) {
                    401 -> "Napačen e-poštni naslov ali geslo."
                    422 -> "Preverite vnesene podatke."
                    429 -> "Preveč poskusov. Poskusite pozneje."
                    else -> "Napaka strežnika (${e.code()})."
                }

                _state.value =
                    AuthUiState.SignedOut(error = message)

            } catch (e: IOException) {

                _state.value =
                    AuthUiState.SignedOut(
                        error = "Povezava s strežnikom ni uspela."
                    )

            } catch (e: Exception) {

                _state.value =
                    AuthUiState.SignedOut(
                        error = "Prijava ali varno shranjevanje seje ni uspelo."
                    )
            }
        }
    }

    fun logout() {

        sessionJob?.cancel()

        _state.value = AuthUiState.Checking

        viewModelScope.launch {

            try {

                repository.logout()
                observeSession()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _state.value =
                    AuthUiState.SessionError(
                        "Odjava ni uspela. Poskusite znova."
                    )
            }
        }
    }
}
