package com.android.bookyourride.data.repository.booking

import com.android.bookyourride.data.local.dao.BookingDao
import com.android.bookyourride.data.local.dao.HistoryDao
import com.android.bookyourride.data.local.entity.BookingEntity
import com.android.bookyourride.data.local.entity.HistoryEntity
import com.android.bookyourride.data.remote.booking.BookingApiService
import com.android.bookyourride.data.remote.booking.BookingRequest
import com.android.bookyourride.data.remote.booking.LocationPoint
import com.android.bookyourride.data.repository.location.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookingRepositoryImpl @Inject constructor(
    private val bookingApiService: BookingApiService,
    private val bookingDao: BookingDao,
    private val historyDao: HistoryDao,
    private val locationRepository: LocationRepository
) : BookingRepository {
    override suspend fun book(fromId: Long, toId: Long): Result<Long> {
        return try {
            val fromLocation = locationRepository.getLocationEntity(fromId)
            val toLocation = locationRepository.getLocationEntity(toId)

            if (fromLocation == null || toLocation == null) {
                return Result.failure(Exception("Could not find locations for booking"))
            }

            val bookingRequest = BookingRequest(
                a = LocationPoint(
                    latitude = fromLocation.lat,
                    longitude = fromLocation.lng,
                    aqi = fromLocation.aqi,
                    name = fromLocation.name
                ),
                b = LocationPoint(
                    latitude = toLocation.lat,
                    longitude = toLocation.lng,
                    aqi = toLocation.aqi,
                    name = toLocation.name
                )
            )
            val bookingResponse = bookingApiService.book(bookingRequest)
            val bookingEntity = BookingEntity(
                bookingId = bookingResponse.bookingId,
                locationAId = fromId,
                locationBId = toId,
                price = bookingResponse.price,
                timestamp = System.currentTimeMillis()
            )
            bookingDao.insertBooking(bookingEntity)
            Result.success(bookingResponse.bookingId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBookingDetails(bookingId: Long): BookingEntity? {
        return bookingDao.getBookingById(bookingId)
    }

    override fun getHistory(): Flow<List<HistoryEntity>> {
        return historyDao.getAllHistory()
    }

    override suspend fun fetchHistory(year: Int, month: Int) {
        try {
            val historyDtos = bookingApiService.getHistory(year, month)
            val historyEntities = historyDtos.map {
                HistoryEntity(
                    locationAName = it.a.name,
                    locationBName = it.b.name,
                    price = it.price,
                    timestamp = System.currentTimeMillis()
                )
            }
            historyDao.clearAndInsert(historyEntities)
        } catch (e: Exception) {
            // Handle error
        }
    }
}
