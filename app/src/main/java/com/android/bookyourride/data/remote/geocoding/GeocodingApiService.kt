package com.android.bookyourride.data.remote.geocoding

import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {

    @GET("reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") localityLanguage: String = "en"
    ): GeocodingResponseDto
}
