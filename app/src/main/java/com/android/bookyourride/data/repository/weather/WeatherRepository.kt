package com.android.bookyourride.data.repository.weather

interface WeatherRepository {
    suspend fun getAqi(lat: Double, lng: Double): Int?
}
