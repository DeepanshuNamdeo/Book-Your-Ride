package com.android.bookyourride.navigation

import com.android.bookyourride.ui.home.LabelType

sealed class NavigationEvent {
    data class ToNicknameScreen(val labelType: LabelType, val locationId: Long) : NavigationEvent()
    data class ToBookingSummaryScreen(val bookingId: String) : NavigationEvent()
}
