package com.android.bookyourride.ui.history

import androidx.lifecycle.ViewModel
import com.android.bookyourride.data.models.Booking
import com.android.bookyourride.data.models.LocationPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class HistoryUiState(
    val bookings: List<Booking> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Int = 0
)

@HiltViewModel
class HistoryViewModel @Inject constructor() : ViewModel() { // Will inject repository later

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        // Load mock data for now
        val mockBookings = listOf(
            Booking(
                id = "1",
                a = LocationPoint(37.5665, 126.9780, 50, "Seoul City Hall"),
                b = LocationPoint(37.5512, 126.9882, 55, "Namsan Tower"),
                price = 12000
            ),
            Booking(
                id = "2",
                a = LocationPoint(37.5796, 126.9770, 45, "Gyeongbokgung Palace"),
                b = LocationPoint(37.5701, 126.9918, 48, "Changdeokgung Palace"),
                price = 8000
            ),
            Booking(
                id = "3",
                a = LocationPoint(37.5665, 126.9780, 50, "Seoul City Hall"),
                b = LocationPoint(37.5512, 126.9882, 55, "Namsan Tower"),
                price = 12000
            ),
            Booking(
                id = "4",
                a = LocationPoint(37.5796, 126.9770, 45, "Gyeongbokgung Palace"),
                b = LocationPoint(37.5701, 126.9918, 48, "Changdeokgung Palace"),
                price = 8000
            ),
             Booking(
                id = "5",
                a = LocationPoint(37.5665, 126.9780, 50, "Seoul City Hall"),
                b = LocationPoint(37.5512, 126.9882, 55, "Namsan Tower"),
                price = 12000
            ),
            Booking(
                id = "6",
                a = LocationPoint(37.5796, 126.9770, 45, "Gyeongbokgung Palace"),
                b = LocationPoint(37.5701, 126.9918, 48, "Changdeokgung Palace"),
                price = 8000
            )
        )
        _uiState.value = HistoryUiState(
            bookings = mockBookings,
            totalCount = mockBookings.size,
            totalPrice = mockBookings.sumOf { it.price }
        )
    }
}
