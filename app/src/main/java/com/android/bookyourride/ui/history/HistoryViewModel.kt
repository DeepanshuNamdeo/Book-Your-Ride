package com.android.bookyourride.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.repository.booking.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val currentYear = calendar.get(Calendar.YEAR)
            val currentMonth = calendar.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-indexed
            bookingRepository.fetchHistory(currentYear, currentMonth)
        }
    }

    val uiState: StateFlow<HistoryUiState> = bookingRepository.getHistory()
        .map { historyEntities ->
            val historyItems = historyEntities.map { entity ->
                HistoryItemUiModel(
                    locationAName = entity.locationAName,
                    locationBName = entity.locationBName,
                    price = entity.price,
                    timestamp = entity.timestamp
                )
            }
            HistoryUiState(
                bookings = historyItems,
                totalCount = historyItems.size,
                totalPrice = historyItems.sumOf { it.price },
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState(isLoading = true)
        )
}
