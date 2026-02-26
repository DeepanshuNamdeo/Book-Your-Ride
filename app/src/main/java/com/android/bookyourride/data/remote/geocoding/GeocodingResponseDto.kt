package com.android.bookyourride.data.remote.geocoding

import com.google.gson.annotations.SerializedName

data class GeocodingResponseDto(
    @SerializedName("localityInfo")
    val localityInfo: LocalityInfo?
)

data class LocalityInfo(
    @SerializedName("administrative")
    val administrative: List<Administrative>?
)

data class Administrative(
    @SerializedName("order")
    val order: Int,
    @SerializedName("adminLevel")
    val adminLevel: Int,
    @SerializedName("name")
    val name: String,
)
