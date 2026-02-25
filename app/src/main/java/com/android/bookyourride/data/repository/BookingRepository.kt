package com.android.bookyourride.data.repository

import com.android.bookyourride.data.models.AqiResponse
import com.android.bookyourride.data.models.Booking
import com.android.bookyourride.data.models.LocationData

/**
 * Interface for the booking repository, defining the contract for data operations.
 */
interface BookingRepository {

    /**
     * Books a ride from point A to point B.
     *
     * @param pointA The starting location.
     * @param pointB The destination location.
     * @return A [Result] containing the [Booking] on success, or an exception on failure.
     */
    suspend fun book(pointA: LocationData, pointB: LocationData): Result<Booking>

    /**
     * Fetches the Air Quality Index (AQI) for a given latitude and longitude.
     *
     * @param lat The latitude.
     * @param lng The longitude.
     * @return A [Result] containing the [AqiResponse] on success, or an exception on failure.
     */
    suspend fun getAqi(lat: Double, lng: Double): Result<AqiResponse>

    /**
     * Retrieves a booking by its unique ID.
     *
     * @param id The ID of the booking to retrieve.
     * @return The [Booking] if found, otherwise null.
     */
    fun getBookingById(id: String): Booking?

    /**
     * Retrieves all stored bookings.
     *
     * @return A list of all [Booking]s.
     */
    fun getAllBookings(): List<Booking>

    /**
     * Calculates the total price of all bookings.
     *
     * @return The sum of all booking prices.
     */
    fun getTotalPrice(): Double
}
