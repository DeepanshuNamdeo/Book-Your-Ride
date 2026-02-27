package com.android.bookyourride.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.android.bookyourride.data.local.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity): Long

    @Query("SELECT * FROM locations WHERE id = :id")
    fun getLocationFlow(id: Long): Flow<LocationEntity?>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocation(id: Long): LocationEntity?

    @Query("UPDATE locations SET nickname = :nickname WHERE id = :id")
    suspend fun updateNickname(id: Long, nickname: String)
}
