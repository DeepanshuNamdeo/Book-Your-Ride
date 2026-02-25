package com.android.bookyourride.data.repository.weather

import com.android.bookyourride.data.remote.aqi.AqiApiService
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val aqiApiService: AqiApiService
) : WeatherRepository {
    override suspend fun getAqi(lat: Double, lng: Double): Int? {
        return try {
            val response = aqiApiService.getAqiForLocation(lat, lng, "b141256b6541b17620d108446ff83899ef2412e4")
            if (response.status == "ok") {
                response.data.aqi
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
