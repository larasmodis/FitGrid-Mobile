
package com.example.fitgrid.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


interface FitGridApi {


    // ==============================
    // AVTENTIKACIJA
    // ==============================

    @POST("api/auth/register")
    suspend fun register(
        @Body registration: RegisterDto
    ): UserDto

    @POST("api/auth/login")
    suspend fun login(
        @Body credentials: LoginDto
    ): AuthTokenDto

    @GET("api/users/me")
    suspend fun getCurrentUser(): UserDto


    // ==============================
    // ŠPORTNE STORITVE
    // ==============================

    @GET("api/services")
    suspend fun getServices(
        @Query("page") page: Int = 1
    ): ServicePageDto

    @GET("api/services/{id}")
    suspend fun getService(
        @Path("id") id: Int
    ): ServiceDto

    @POST("api/services")
    suspend fun createService(
        @Body service: ServiceInputDto
    ): ServiceDto

    @PUT("api/services/{id}")
    suspend fun updateService(
        @Path("id") id: Int,
        @Body service: ServiceInputDto
    ): ServiceDto


    // ==============================
    // ŠPORTNI OBJEKTI
    // ==============================

    @GET("api/venues")
    suspend fun getMyVenues(
        @Query("mine") mine: Boolean = true
    ): List<VenueDto>


    // ==============================
    // TERMINI
    // ==============================

    @GET("api/services/{serviceId}/time-slots")
    suspend fun getServiceTimeSlots(
        @Path("serviceId") serviceId: Int,
        @Query("page") page: Int = 1,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): TimeSlotPageDto

    @POST("api/services/{serviceId}/time-slots")
    suspend fun createTimeSlot(
        @Path("serviceId") serviceId: Int,
        @Body timeSlot: TimeSlotInputDto
    ): TimeSlotDto

    @DELETE("api/time-slots/{id}")
    suspend fun deleteTimeSlot(
        @Path("id") id: Int
    ): Unit


    // ==============================
    // REZERVACIJE
    // ==============================

    @GET("api/bookings")
    suspend fun getMyBookings(
        @Query("page") page: Int = 1
    ): BookingPageDto

    @GET("api/services/{serviceId}/bookings")
    suspend fun getServiceBookings(
        @Path("serviceId") serviceId: Int,
        @Query("page") page: Int = 1
    ): BookingPageDto

    @GET("api/bookings/{id}")
    suspend fun getBooking(
        @Path("id") id: Int
    ): BookingDto

    @POST("api/bookings")
    suspend fun createBooking(
        @Body booking: BookingInputDto
    ): BookingDto

    @POST("api/bookings/{id}/cancellation")
    suspend fun cancelBooking(
        @Path("id") id: Int,
        @Body cancellation: CancellationInputDto
    ): BookingDto


    // ==============================
    // PLAČILA IN VRAČILA
    // ==============================

    @PATCH("api/bookings/{id}")
    suspend fun updateBookingPayment(
        @Path("id") id: Int,
        @Body payment: BookingPaymentUpdateDto
    ): BookingDto


    // ==============================
    // OCENE IN KOMENTARJI
    // ==============================

    @GET("api/services/{serviceId}/reviews")
    suspend fun getServiceReviews(
        @Path("serviceId") serviceId: Int,
        @Query("page") page: Int = 1
    ): ReviewPageDto

    @POST("api/services/{serviceId}/reviews")
    suspend fun createReview(
        @Path("serviceId") serviceId: Int,
        @Body review: ReviewInputDto
    ): ReviewDto
}
