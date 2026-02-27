package com.android.bookyourride.data.repository.history

import com.android.bookyourride.data.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {

    fun getHistory(): Flow<List<HistoryEntity>>

    suspend fun fetchHistory(year: Int, month: Int)
}
