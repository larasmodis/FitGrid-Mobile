
package com.example.fitgrid.data.remote

import com.google.gson.Gson
import retrofit2.HttpException

object ApiErrorMapper {

    fun message(exception: HttpException): String {

        val fallback = when (exception.code()) {
            400 -> "Zahteva ni veljavna."
            401 -> "Seja je potekla. Prijavite se znova."
            403 -> "Za to dejanje nimate dovoljenja."
            404 -> "Zahtevani vir ne obstaja."
            409 -> "Sprememba ni mogoča zaradi konflikta."
            422 -> "Preverite vnesene podatke."
            429 -> "Preveč zahtev. Poskusite pozneje."
            else -> "Napaka strežnika (${exception.code()})."
        }

        return try {

            val body = exception.response()
                ?.errorBody()
                ?.use { it.string() }
                ?: return fallback

            val problem = Gson().fromJson(
                body,
                ProblemDetailsDto::class.java
            ) ?: return fallback

            val messages = mutableListOf<String>()

            problem.detail
                ?.takeIf { it.isNotBlank() }
                ?.let { messages.add(it) }

            problem.errors?.forEach { (field, errors) ->

                val label = when (field) {
                    "title" -> "Naziv"
                    "serviceType" -> "Tip storitve"
                    "sport" -> "Šport"
                    "venueId" -> "Športni objekt"
                    "pricePerSlot" -> "Cena"
                    "maxCapacity" -> "Kapaciteta"
                    "description" -> "Opis"
                    else -> field
                }

                errors.forEach { error ->
                    messages.add("$label: $error")
                }
            }

            if (messages.isEmpty()) {
                fallback
            } else {
                messages.joinToString("\n")
            }

        } catch (e: Exception) {
            fallback
        }
    }
}
