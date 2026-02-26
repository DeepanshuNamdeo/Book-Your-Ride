package com.android.bookyourride.data.remote.booking

/**
 * Data class for the booking response from the API.
 *
 * @param bookingId The unique identifier for the booking.
 * @param price The calculated price for the ride.
 */
data class BookingDto(
    val bookingId: String,
    val price: Double
)