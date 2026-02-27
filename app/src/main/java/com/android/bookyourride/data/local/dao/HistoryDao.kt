package com.android.bookyourride.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.android.bookyourride.data.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(history: List<HistoryEntity>)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    @Transaction
    suspend fun clearAndInsert(history: List<HistoryEntity>) {
        clearHistory()
        insertAll(history)
    }
}
