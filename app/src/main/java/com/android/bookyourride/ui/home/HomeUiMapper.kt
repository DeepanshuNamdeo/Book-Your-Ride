package com.android.bookyourride.ui.home

import com.android.bookyourride.data.local.entity.LocationEntity

fun LocationEntity.toHomeUiModel(): HomeUiModel {
    return HomeUiModel(
        id = id,
        displayName = nickname ?: name,
        aqi = aqi,
                hasNickname = this.nickname != null
    )
}