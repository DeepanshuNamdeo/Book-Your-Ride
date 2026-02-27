package com.android.bookyourride.data.remote.booking

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * A Retrofit service interface for the booking API.
 */
interface BookingApiService {

    /**
     * Books a ride by sending the booking details to the server.
     *
     * @param bookingRequest The request body containing the booking details.
     * @return The [BookingDto] object with price information.
     */
    @POST("books")
    suspend fun book(@Body bookingRequest: BookingRequest): BookingDto

    /**
     * Retrieves the booking history for a given year and month.
     *
     * @param year The year of the history to retrieve.
     * @param month The month of the history to retrieve.
     * @return A list of [HistoryItemDto] objects.
     */
    @GET("books")
    suspend fun getHistory(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): List<HistoryItemDto>
}
