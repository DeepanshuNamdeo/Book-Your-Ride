package com.android.bookyourride.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.android.bookyourride.data.local.entity.LocationEntity

@Dao
interface LocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity): Long

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Long): LocationEntity?

    @Query("UPDATE locations SET lat = :lat, lng = :lng, name = :name WHERE id = :id")
    suspend fun updateLocation(id: Long, lat: Double, lng: Double, name: String)

    @Query("UPDATE locations SET aqi = :aqi WHERE id = :id")
    suspend fun updateAqi(id: Long, aqi: Int?)

    @Query("UPDATE locations SET nickname = :nickname WHERE id = :id")
    suspend fun updateNickname(id: Long, nickname: String?)
}
