package com.android.bookyourride.ui.home

import com.android.bookyourride.data.models.LocationData
import com.google.android.gms.maps.model.LatLng

/**
 * Represents the current stage of the location selection process.
 */
enum class SelectionStage {
    SelectingA,
    SelectingB,
    ReadyToBook
}

/**
 * Distinguishes between the starting point label (A) and the destination label (B).
 */
enum class LabelType {
    A, B
}

/**
 * Represents the complete UI state for the Home/Map screen.
 */
data class MapUiState(
    val stage: SelectionStage = SelectionStage.SelectingA,
    val locationA: LocationData? = null,
    val nicknameA: String? = null,
    val locationB: LocationData? = null,
    val nicknameB: String? = null,
    val currentLatLng: LatLng = LatLng(1.35, 103.87), // Default to Singapore
    val startPosition: LatLng? = null,
    val aqi: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMyLocationEnabled: Boolean = false
)

/**
 * Represents one-time navigation events triggered from the ViewModel.
 */
sealed class NavigationEvent {
    data class ToNicknameScreen(val labelType: LabelType) : NavigationEvent()
    data class ToBookingSummaryScreen(val bookingId: String) : NavigationEvent()
}
