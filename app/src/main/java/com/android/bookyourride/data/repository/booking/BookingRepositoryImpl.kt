package com.android.bookyourride.data.repository.booking

import com.android.bookyourride.data.models.Booking
import com.android.bookyourride.data.models.BookingRequest
import com.android.bookyourride.data.models.LocationData
import com.android.bookyourride.data.remote.booking.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [BookingRepository] that handles ride booking and data caching.
 *
 * @param apiService The Retrofit service for making API calls.
 */
@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : BookingRepository {

    //using bookings temp  variable for storage option as DB is not mentioned in the assignment requirement
    private val bookings = mutableListOf<Booking>()

    override suspend fun book(pointA: LocationData, pointB: LocationData): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val request = BookingRequest(pointA, pointB)
            val response = apiService.book(request)
            val booking = Booking(
                id = response.bookingId,
                pointA = pointA,
                pointB = pointB,
                price = response.price
            )
            bookings.add(booking)
            Result.success(booking)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getBookingById(id: String): Booking? {
        return bookings.find { it.id == id }
    }

    override fun getAllBookings(): List<Booking> {
        return bookings.toList()
    }

    override fun getTotalPrice(): Double {
        return bookings.sumOf { it.price }
    }
}
