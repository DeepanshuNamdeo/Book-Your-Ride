package com.android.bookyourride.data.remote.booking

import com.android.bookyourride.data.models.Booking
import com.android.bookyourride.data.models.BookingRequest
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * A Retrofit service interface for the booking API.
 */
interface BookingApiService {

    /**
     * Books a ride by sending the booking details to the server.
     *
     * @param bookingRequest The request body containing the booking details.
     * @return The [Booking] object with price information.
     */
    @POST("books")
    suspend fun book(@Body bookingRequest: BookingRequest): Booking
}
