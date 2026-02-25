package com.android.bookyourride.ui.home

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
 * Holds data for a selected location.
 *
 * @param latLng The geographical coordinates.
 * @param displayName A user-friendly name for the location.
 */
data class LocationData(
    val latLng: LatLng,
    val displayName: String
)

/**
 * Represents the complete UI state for the Home/Map screen.
 */
data class MapUiState(
    val stage: SelectionStage = SelectionStage.SelectingA,
    val locationA: LocationData? = null,
    val locationB: LocationData? = null,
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
}
