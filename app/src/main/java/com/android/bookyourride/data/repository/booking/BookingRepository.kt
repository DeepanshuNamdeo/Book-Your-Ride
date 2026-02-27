package com.android.bookyourride.data.repository.booking

import com.android.bookyourride.data.local.entity.BookingEntity
import com.android.bookyourride.data.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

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

    /**
     * Retrieves the booking history from the local database.
     *
     * @return A [Flow] containing the list of [HistoryEntity] objects.
     */
    fun getHistory(): Flow<List<HistoryEntity>>

    /**
     * Fetches the booking history from the remote API and updates the local database.
     *
     * @param year The year of the history to fetch.
     * @param month The month of the history to fetch.
     */
    suspend fun fetchHistory(year: Int, month: Int)
}
