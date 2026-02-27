package com.android.bookyourride.data.remote.booking

data class BookingDto(
    val bookingId: Long,
    val a: Location,
    val b: Location,
    val price: Int
)