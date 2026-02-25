package com.android.bookyourride.data.remote

import com.android.bookyourride.data.models.AqiResponse
import com.android.bookyourride.data.models.BookingRequest
import com.android.bookyourride.data.models.BookingResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit service interface for the Ride Booking API.
 */
interface ApiService {

    /**
     * Creates a new booking.
     *
     * @param bookingRequest The details of the booking.
     * @return A [BookingResponse] containing the booking ID and price.
     */
    @POST("book")
    suspend fun book(@Body bookingRequest: BookingRequest): BookingResponse

    /**
     * Fetches the Air Quality Index (AQI) for a given location.
     *
     * @param lat The latitude of the location.
     * @param lng The longitude of the location.
     * @return An [AqiResponse] containing the AQI data.
     */
    @GET("aqi")
    suspend fun getAqi(@Query("lat") lat: Double, @Query("lng") lng: Double): AqiResponse
}
