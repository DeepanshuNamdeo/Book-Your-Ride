package com.android.bookyourride.data.remote.aqi

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AqiApiService {
    @GET("feed/geo:{lat};{lng}/")
    suspend fun getAqiForLocation(
        @Path("lat") lat: Double,
        @Path("lng") lng: Double,
        @Query("token") token: String
    ): AqiResponseDto
}
