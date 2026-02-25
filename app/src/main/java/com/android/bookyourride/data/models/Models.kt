
package com.android.bookyourride.data.models

/**
 * Represents a geographical location.
 *
 * @param latitude The latitude of the location.
 * @param longitude The longitude of the location.
 * @param address A human-readable address (optional).
 * @param nickname A user-defined name for the location (optional).
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val nickname: String? = null
)

/**
 * Data class for the booking request body.
 *
 * @param pointA The starting point of the ride.
 * @param pointB The destination of the ride.
 */
data class BookingRequest(
    val pointA: LocationData,
    val pointB: LocationData
)

/**
 * Data class for the booking response from the API.
 *
 * @param bookingId The unique identifier for the booking.
 * @param price The calculated price for the ride.
 */
data class BookingResponse(
    val bookingId: String,
    val price: Double
)

/**
 * Domain model representing a confirmed booking.
 *
 * @param id The unique identifier for the booking.
 * @param pointA The starting point of the ride.
 * @param pointB The destination of the ride.
 * @param price The price of the ride.
 */
data class Booking(
    val id: String,
    val pointA: LocationData,
    val pointB: LocationData,
    val price: Double
)

/**
 * Data class for the Air Quality Index (AQI) response.
 *
 * @param aqi The numerical AQI value.
 */
data class AqiResponse(
    val aqi: Int,
)
