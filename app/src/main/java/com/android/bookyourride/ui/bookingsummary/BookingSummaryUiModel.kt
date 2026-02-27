package com.android.bookyourride.ui.bookingsummary

data class BookingSummaryUiModel(
    val locationA: BookingSummaryLocationUiModel?,
    val locationB: BookingSummaryLocationUiModel?,
    val price: Int
)
