package com.android.bookyourride.ui.home

data class HomeUiModel(
    val id: Long,
    val displayName: String,
    val aqi: Int?,
    val hasNickname: Boolean
)