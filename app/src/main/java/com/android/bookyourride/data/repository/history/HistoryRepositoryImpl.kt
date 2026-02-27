package com.android.bookyourride.data.repository.history

import com.android.bookyourride.data.local.dao.HistoryDao
import com.android.bookyourride.data.local.entity.HistoryEntity
import com.android.bookyourride.data.remote.booking.BookingApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
    private val bookingApiService: BookingApiService
) : HistoryRepository {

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
                    timestamp = System.currentTimeMillis() // Or use a timestamp from the API if available
                )
            }
            historyDao.clearAndInsert(historyEntities)
        } catch (e: Exception) {
            // Handle exceptions, e.g., log them or emit an error state
        }
    }
}
