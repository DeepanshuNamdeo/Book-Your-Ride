package com.android.bookyourride.di.network

import com.android.bookyourride.data.models.AqiResponse
import com.android.bookyourride.data.models.BookingResponse
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.UUID

/**
 * An OkHttp interceptor that mocks backend responses for the Ride Booking API.
 *
 * This is a crucial component for development and testing, allowing the app to function
 * without a live backend.
 */
class MockInterceptor : Interceptor {

    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        // Simulate network delay
        Thread.sleep((300..500).random().toLong())

        return when {
            path.endsWith("/book") && request.method == "POST" -> handleBookingRequest(request)
            path.endsWith("/aqi") && request.method == "GET" -> handleAqiRequest(request)
            else -> chain.proceed(request) // Allow other requests to proceed (if any)
        }
    }

    /**
     * Handles the mock response for a POST /book request.
     *
     * It calculates a dynamic price based on a random distance.
     */
    private fun handleBookingRequest(request: Request): Response {
        val distance = (10..99).random().toDouble()
        val price = distance * 2.5

        val response = BookingResponse(
            bookingId = UUID.randomUUID().toString(),
            price = price
        )

        val responseJson = gson.toJson(response)
        return Response.Builder()
            .code(200)
            .message("OK")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(responseJson.toResponseBody("application/json".toMediaType()))
            .build()
    }

    /**
     * Handles the mock response for a GET /aqi request.
     *
     * It generates a mock AQI value based on the latitude.
     */
    private fun handleAqiRequest(request: Request): Response {
        val lat = request.url.queryParameter("lat")?.toDoubleOrNull() ?: 0.0

        val aqi = (lat.toInt() % 100) + 20

        val response = AqiResponse(aqi)
        val responseJson = gson.toJson(response)

        return Response.Builder()
            .code(200)
            .message("OK")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(responseJson.toResponseBody("application/json".toMediaType()))
            .build()
    }
}
