
package com.example.fitgrid.data.remote

data class ProblemDetailsDto(
    val type: String?,
    val title: String?,
    val status: Int?,
    val detail: String?,
    val instance: String?,
    val errors: Map<String, List<String>>?
)
