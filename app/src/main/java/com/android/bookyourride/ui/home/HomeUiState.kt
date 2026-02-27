package com.android.bookyourride.ui.home

import com.google.android.gms.maps.model.LatLng

data class HomeUiState(
    val startPosition: LatLng? = null,
    val currentLatLng: LatLng = LatLng(1.35, 103.87), // Default to Singapore
    val isMyLocationEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val stage: SelectionStage = SelectionStage.SelectingA,
    val aqi: Int? = null,
    val locationA: HomeUiModel? = null,
    val locationB: HomeUiModel? = null
)