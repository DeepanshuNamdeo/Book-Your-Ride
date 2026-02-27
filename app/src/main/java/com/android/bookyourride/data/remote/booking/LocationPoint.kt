package com.android.bookyourride.data.remote.booking

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val aqi: Int?,
    val name: String
)
