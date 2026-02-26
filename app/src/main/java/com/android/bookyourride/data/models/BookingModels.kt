package com.android.bookyourride.data.models

import com.google.gson.annotations.SerializedName

// Request
data class BookingRequest(
    @SerializedName("a") val a: LocationPoint,
    @SerializedName("b") val b: LocationPoint
)

// Response / Main Model
data class Booking(
    @SerializedName("a") val a: LocationPoint,
    @SerializedName("b") val b: LocationPoint,
    @SerializedName("price") val price: Int,
    var id: String = "" // Local ID for caching
)

// Shared sub-model
data class LocationPoint(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("aqi") val aqi: Int?,
    @SerializedName("name") val name: String
)
