
package com.example.fitgrid.data

import com.example.fitgrid.data.remote.ApiClient
import com.example.fitgrid.data.remote.FitGridApi
import com.example.fitgrid.data.remote.ReviewDto
import com.example.fitgrid.data.remote.ReviewInputDto


class ReviewRepository(

    private val api: FitGridApi = ApiClient.api

) {


    // ==============================
    // PRIDOBIVANJE VSEH OCEN STORITVE
    // ==============================

    suspend fun getServiceReviews(

        serviceId: Int

    ): List<ReviewDto> {

        val firstPage =
            api.getServiceReviews(
                serviceId = serviceId,
                page = 1
            )

        val reviews =
            firstPage.items.toMutableList()


        // Pridobimo tudi preostale strani ocen.

        for (page in 2..firstPage.totalPages) {

            val nextPage =
                api.getServiceReviews(
                    serviceId = serviceId,
                    page = page
                )

            reviews.addAll(
                nextPage.items
            )
        }


        // Odstranimo morebitne podvojene zapise.

        return reviews.distinctBy {
            it.id
        }
    }


    // ==============================
    // ODDAJA NOVE OCENE
    // ==============================

    suspend fun createReview(

        serviceId: Int,

        rating: Int,

        comment: String? = null

    ): ReviewDto {


        // Preverjanje veljavnosti ocene.

        require(rating in 1..5) {

            "Ocena mora biti med 1 in 5."
        }


        // Odstranimo nepotrebne presledke.

        val cleanComment =
            comment
                ?.trim()
                ?.takeIf {
                    it.isNotEmpty()
                }


        // Preverjanje dolžine komentarja.

        require(
            cleanComment == null ||
                    cleanComment.length <= 2000
        ) {

            "Komentar lahko vsebuje največ 2000 znakov."
        }


        // Pripravimo podatke za API.

        val review =
            ReviewInputDto(
                rating = rating,
                comment = cleanComment
            )


        // Pošljemo oceno strežniku.

        return api.createReview(
            serviceId = serviceId,
            review = review
        )
    }
}
