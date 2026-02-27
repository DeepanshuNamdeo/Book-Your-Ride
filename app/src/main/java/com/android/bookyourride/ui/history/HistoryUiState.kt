package com.android.bookyourride.ui.history

data class HistoryUiState(
    val bookings: List<HistoryItemUiModel> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Int = 0,
    val isLoading: Boolean = true
)
