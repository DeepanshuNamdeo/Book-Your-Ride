package com.android.bookyourride.di.network

import com.android.bookyourride.data.remote.booking.BookingDto
import com.android.bookyourride.data.remote.booking.BookingRequest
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
            path.endsWith("/books") && request.method == "POST" -> handleBookingRequest(request)
            else -> chain.proceed(request) // Allow other requests to proceed (if any)
        }
    }

    /**
     * Handles the mock response for a POST /book request.
     *
     * It calculates a dynamic price based on a random distance.
     */
    private fun handleBookingRequest(request: Request): Response {
        val requestBody = request.body?.let { body ->
            val buffer = okio.Buffer()
            body.writeTo(buffer)
            gson.fromJson(buffer.readUtf8(), BookingRequest::class.java)
        }

        val price = (1000..5000).random()

        val response = if (requestBody != null) {
            BookingDto(
                bookingId = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE,
                a = requestBody.a,
                b = requestBody.b,
                price = price,
            )
        } else {
            // Return an error or default response if the request body is missing
            return Response.Builder()
                .code(400)
                .message("Bad Request")
                .protocol(Protocol.HTTP_1_1)
                .request(request)
                .body("{\"error\": \"Missing request body\"}".toResponseBody("application/json".toMediaType()))
                .build()
        }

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
