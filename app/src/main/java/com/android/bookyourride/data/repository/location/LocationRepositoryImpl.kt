package com.android.bookyourride.data.repository.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import android.util.Log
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
    private val geocodingApiService: GeocodingApiService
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

    override suspend fun reverseGeocode(latLng: LatLng): String? {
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
            Log.e("GeocodingApiError", "Error fetching reverse geocode", e)
            null
        }
    }
}
