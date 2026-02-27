package com.android.bookyourride.data.repository.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.android.bookyourride.data.local.dao.LocationDao
import com.android.bookyourride.data.local.entity.LocationEntity
import com.android.bookyourride.data.remote.geocoding.GeocodingApiService
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val geocodingApiService: GeocodingApiService,
    private val locationDao: LocationDao,
) : LocationRepository {

    @SuppressLint("MissingPermission")
    override fun getCurrentLocation(): Flow<LatLng?> {
        return callbackFlow {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    trySend(result.lastLocation?.let { LatLng(it.latitude, it.longitude) })
                    fusedLocationClient.removeLocationUpdates(this)
                }
            }

            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .build()

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )

            awaitClose {
                fusedLocationClient.removeLocationUpdates(locationCallback)
            }
        }
    }

    private suspend fun reverseGeocode(latLng: LatLng): String? {
        return try {
            val response = geocodingApiService.reverseGeocode(latLng.latitude, latLng.longitude)
            val administrative = response.localityInfo?.administrative
            if (administrative != null && administrative.size >= 2) {
                administrative.sortedByDescending { it.order }
                    .take(2).joinToString(", ") { it.name }
            } else {
                administrative?.firstOrNull()?.name
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun addLocationFromLatLng(latLng: LatLng, aqi: Int?): Long {
        val name = reverseGeocode(latLng) ?: "${latLng.latitude}, ${latLng.longitude}"
        val locationEntity = LocationEntity(
            lat = latLng.latitude,
            lng = latLng.longitude,
            aqi = aqi,
            name = name,
            nickname = null
        )
        return locationDao.insertLocation(locationEntity)
    }

    override fun getLocationFlow(id: Long): Flow<LocationEntity?> {
        return locationDao.getLocationFlow(id)
    }

    override suspend fun updateNickname(id: Long, nickname: String) {
        locationDao.updateNickname(id, nickname)
    }

    override suspend fun getLocationEntity(id: Long): LocationEntity? {
        return locationDao.getLocation(id)
    }
}
