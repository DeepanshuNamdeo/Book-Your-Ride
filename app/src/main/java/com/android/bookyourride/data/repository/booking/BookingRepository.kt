package com.android.bookyourride.data.repository.booking

import com.android.bookyourride.data.local.entity.BookingEntity

/**
 * Interface for the booking repository, defining the contract for data operations.
 */
interface BookingRepository {

    /**
     * Books a ride from point A to point B using their IDs.
     *
     * @param fromId The ID of the starting location.
     * @param toId The ID of the destination location.
     * @return A [Result] containing the new booking's ID on success, or an exception on failure.
     */
    suspend fun book(fromId: Long, toId: Long): Result<Long>

    /**
     * Retrieves a booking by its unique ID.
     *
     * @param bookingId The ID of the booking to retrieve.
     * @return The [BookingEntity] if found, otherwise null.
     */
    suspend fun getBookingDetails(bookingId: Long): BookingEntity?
}
