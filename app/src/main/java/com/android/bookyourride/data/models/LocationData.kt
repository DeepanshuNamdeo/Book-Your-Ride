package com.android.bookyourride.data.models

import com.google.android.gms.maps.model.LatLng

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
