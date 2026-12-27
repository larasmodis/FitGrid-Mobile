
package com.example.fitgrid.data.remote


// ==============================
// POSAMEZNA OCENA STORITVE
// ==============================

data class ReviewDto(

    val id: Int,

    val userId: Int,

    val serviceId: Int,

    val author: String,

    val rating: Int,

    val comment: String? = null,

    val createdAt: String
)


// ==============================
// STRAN OCEN
// ==============================

data class ReviewPageDto(

    val page: Int,

    val pageSize: Int,

    val totalItems: Int,

    val totalPages: Int,

    val items: List<ReviewDto>
)


// ==============================
// ODDAJA NOVE OCENE
// ==============================

data class ReviewInputDto(

    val rating: Int,

    val comment: String? = null
)
