package com.android.bookyourride.ui.bookingsummary

import com.android.bookyourride.data.local.entity.LocationEntity

fun LocationEntity.toBookingSummaryLocationUiModel(): BookingSummaryLocationUiModel {
    return BookingSummaryLocationUiModel(
        displayName = this.name,
        aqi = this.aqi,
        nickname = this.nickname
    )
}
