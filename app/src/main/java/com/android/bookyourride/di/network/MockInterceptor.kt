package com.android.bookyourride.di.network

import com.android.bookyourride.data.remote.booking.BookingDto
import com.android.bookyourride.data.remote.booking.BookingRequest
import com.android.bookyourride.data.remote.booking.HistoryItemDto
import com.android.bookyourride.data.remote.booking.LocationPoint
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.UUID

class MockInterceptor : Interceptor {

    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        Thread.sleep((300..500).random().toLong())

        return when {
            path.endsWith("/books") && request.method == "POST" -> handleBookingRequest(request)
            path.endsWith("/books") && request.method == "GET" -> handleHistoryRequest(request)
            else -> chain.proceed(request)
        }
    }

    private fun handleBookingRequest(request: Request): Response {
        val requestBody = request.body?.let { body ->
            val buffer = okio.Buffer()
            body.writeTo(buffer)
            gson.fromJson(buffer.readUtf8(), BookingRequest::class.java)
        }

        val price = (10000..50000).random()

        val response = if (requestBody != null) {
            BookingDto(
                bookingId = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE,
                a = requestBody.a,
                b = requestBody.b,
                price = price,
            )
        } else {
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

    private fun handleHistoryRequest(request: Request): Response {
        val mockHistory = listOf(
            HistoryItemDto(
                a = LocationPoint(36.564, 127.001, 30, "서울 A 위치"),
                b = LocationPoint(36.567, 127.0, 40, "서울 B 위치"),
                price = 10000
            ),
            HistoryItemDto(
                a = LocationPoint(36.577, 127.033, 50, "서울 C 위치"),
                b = LocationPoint(36.567, 127.0, 60, "서울 D 위치"),
                price = 20000
            )
        )

        val responseJson = gson.toJson(mockHistory)
        return Response.Builder()
            .code(200)
            .message("OK")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(responseJson.toResponseBody("application/json".toMediaType()))
            .build()
    }
}
