package com.android.bookyourride.data.repository.location

import com.android.bookyourride.data.local.entity.LocationEntity
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.Flow

interface LocationRepository {

    fun getCurrentLocation(): Flow<LatLng?>

    suspend fun addLocationFromLatLng(latLng: LatLng, aqi: Int?): Long

    fun getLocationFlow(id: Long): Flow<LocationEntity?>

    suspend fun updateNickname(id: Long, nickname: String)

    suspend fun getLocationEntity(id: Long): LocationEntity?
}
