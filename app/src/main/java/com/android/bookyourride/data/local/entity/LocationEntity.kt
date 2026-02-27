package com.android.bookyourride.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.bookyourride.ui.home.HomeUiModel

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val lat: Double,
    val lng: Double,
    val aqi: Int?,
    val name: String,
    val nickname: String?
)
