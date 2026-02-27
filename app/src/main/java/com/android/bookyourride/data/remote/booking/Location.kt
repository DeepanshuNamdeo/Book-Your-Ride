package com.android.bookyourride.data.remote.booking

data class Location(
    val latitude: Double,
    val longitude: Double,
    val aqi: Int?,
    val name: String
)
