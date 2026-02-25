package com.android.bookyourride.data.remote.booking

import com.android.bookyourride.data.models.BookingRequest
import com.android.bookyourride.data.models.BookingResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit service interface for the Ride Booking API.
 */
interface ApiService {

    /**
     * Creates a new booking.
     *
     * @param bookingRequest The details of the booking.
     * @return A [com.android.bookyourride.data.models.BookingResponse] containing the booking ID and price.
     */
    @POST("book")
    suspend fun book(@Body bookingRequest: BookingRequest): BookingResponse
}
