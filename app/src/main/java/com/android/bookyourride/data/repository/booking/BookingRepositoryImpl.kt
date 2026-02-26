package com.android.bookyourride.data.repository.booking

import com.android.bookyourride.data.models.Booking
import com.android.bookyourride.data.models.BookingRequest
import com.android.bookyourride.data.models.LocationData
import com.android.bookyourride.data.models.LocationPoint
import com.android.bookyourride.data.remote.booking.BookingApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [BookingRepository] that handles ride booking and data caching.
 *
 * @param bookingApiService The Retrofit service for making API calls.
 */
@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val bookingApiService: BookingApiService
) : BookingRepository {

    //using bookings temp  variable for storage option as DB is not mentioned in the assignment requirement
    private val bookings = mutableListOf<Booking>()

    override suspend fun book(pointA: LocationData, pointB: LocationData, aqiA: Int?, aqiB: Int?): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val request = BookingRequest(
                a = LocationPoint(pointA.latLng.latitude, pointA.latLng.longitude, aqiA, pointA.displayName),
                b = LocationPoint(pointB.latLng.latitude, pointB.latLng.longitude, aqiB, pointB.displayName)
            )
            val response = bookingApiService.book(request)
            response.id = UUID.randomUUID().toString() // Generate a unique ID for the booking
            bookings.add(response)
            Result.success(response)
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
        return bookings.sumOf { it.price.toDouble() }
    }
}
