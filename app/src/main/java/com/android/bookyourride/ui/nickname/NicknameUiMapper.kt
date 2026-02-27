package com.android.bookyourride.ui.nickname

import com.android.bookyourride.data.local.entity.LocationEntity

fun LocationEntity.toNicknameScreenUiModel(): NicknameScreenUiModel {
    return NicknameScreenUiModel(
        displayName = this.nickname ?: this.name,
        aqi = this.aqi,
    )
}
