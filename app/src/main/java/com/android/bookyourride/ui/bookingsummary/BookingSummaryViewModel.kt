package com.android.bookyourride.ui.bookingsummary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.repository.booking.BookingRepository
import com.android.bookyourride.data.repository.location.LocationRepository
import com.android.bookyourride.ui.home.toHomeUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingSummaryViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val locationRepository: LocationRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val bookingId: Long = checkNotNull(savedStateHandle["bookingId"]).toString().toLong()

    private val _uiState = MutableStateFlow(BookingSummaryUiState())
    val uiState: StateFlow<BookingSummaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val bookingEntity = bookingRepository.getBookingDetails(bookingId)
            if (bookingEntity != null) {
                val locationA = locationRepository.getLocationEntity(bookingEntity.locationAId)
                val locationB = locationRepository.getLocationEntity(bookingEntity.locationBId)

                val summary = BookingSummaryUiModel(
                    locationA = locationA?.toHomeUiModel(),
                    locationB = locationB?.toHomeUiModel(),
                    price = bookingEntity.price
                )
                _uiState.update {
                    it.copy(isLoading = false, bookingSummary = summary)
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
