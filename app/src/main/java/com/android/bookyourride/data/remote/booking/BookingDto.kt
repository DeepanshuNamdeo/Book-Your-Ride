package com.android.bookyourride.data.remote.booking

data class BookingDto(
    val bookingId: Long,
    val a: LocationPoint,
    val b: LocationPoint,
    val price: Int
)