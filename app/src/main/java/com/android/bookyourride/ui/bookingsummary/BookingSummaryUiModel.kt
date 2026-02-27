package com.android.bookyourride.ui.bookingsummary

import com.android.bookyourride.ui.home.HomeUiModel

data class BookingSummaryUiModel(
    val locationA: HomeUiModel?,
    val locationB: HomeUiModel?,
    val price: Int
)
