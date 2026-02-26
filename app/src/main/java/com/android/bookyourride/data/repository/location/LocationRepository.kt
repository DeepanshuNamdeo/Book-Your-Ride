package com.android.bookyourride.data.repository.location

import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getCurrentLocation(): Flow<LatLng?>
    suspend fun reverseGeocode(latLng: LatLng): String?
}
