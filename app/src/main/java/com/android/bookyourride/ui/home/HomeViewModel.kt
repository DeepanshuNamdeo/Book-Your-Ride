package com.android.bookyourride.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.models.LocationData
import com.android.bookyourride.data.repository.booking.BookingRepository
import com.android.bookyourride.data.repository.location.LocationRepository
import com.android.bookyourride.data.repository.weather.WeatherRepository
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.round

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    private val _editingLabel = MutableStateFlow<LabelType?>(null)

    // Debounced flow for camera position
    private val cameraPositionFlow = MutableStateFlow<LatLng?>(null)

    init {
        cameraPositionFlow
            .filterNotNull()
            .debounce(500)
            .distinctUntilChanged { old, new ->
                // Round to 3 decimal places for comparison
                (round(old.latitude * 1000) == round(new.latitude * 1000) &&
                        round(old.longitude * 1000) == round(new.longitude * 1000))
            }
            .onEach { latLng ->
                _uiState.update { it.copy(currentLatLng = latLng) }
                val aqi = weatherRepository.getAqi(latLng.latitude, latLng.longitude)
                _uiState.update { it.copy(aqi = aqi) }
            }
            .launchIn(viewModelScope)
    }

    fun onPermissionResult(isGranted: Boolean) {
        _uiState.update { it.copy(isMyLocationEnabled = isGranted) }
        if (isGranted && _uiState.value.startPosition == null) {
            fetchInitialLocation()
        }
    }

    private fun fetchInitialLocation() {
        viewModelScope.launch {
            val location = locationRepository.getCurrentLocation().first()
            location?.let {
                _uiState.update { uiState ->
                    uiState.copy(
                        startPosition = it,
                        currentLatLng = it
                    )
                }
            }
        }
    }

    fun onCameraIdle(latLng: LatLng) {
        cameraPositionFlow.update { latLng }
    }

    fun onButtonClicked() {
        if (_uiState.value.isLoading) return // Prevent spam

        val stage = _uiState.value.stage
        val currentLatLng = _uiState.value.currentLatLng

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (stage) {
                SelectionStage.SelectingA -> {
                    val locationADeferred = async { reverseGeocode(currentLatLng) }
                    val locationA = locationADeferred.await()
                    _uiState.update { it.copy(isLoading = false, locationA = locationA, stage = SelectionStage.SelectingB) }
                }

                SelectionStage.SelectingB -> {
                    val locationBDeferred = async { reverseGeocode(currentLatLng) }
                    val locationB = locationBDeferred.await()
                    _uiState.update { it.copy(isLoading = false, locationB = locationB, stage = SelectionStage.ReadyToBook) }
                }

                SelectionStage.ReadyToBook -> {
                    val locationA = _uiState.value.locationA
                    val locationB = _uiState.value.locationB
                    if (locationA != null && locationB != null) {
                        bookingRepository.book(locationA, locationB, _uiState.value.aqi, _uiState.value.aqi).getOrNull()?.let {
                            _navigationEvent.emit(NavigationEvent.ToBookingSummaryScreen(it.id))
                        }
                    }
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun resetState() {
        _uiState.value = MapUiState()
        fetchInitialLocation()
    }

    fun onNicknameResult(nickname: String) {
        _editingLabel.value?.let { labelType ->
            _uiState.update {
                if (labelType == LabelType.A) {
                    it.copy(nicknameA = nickname)
                } else {
                    it.copy(nicknameB = nickname)
                }
            }
        }
        _editingLabel.value = null // Reset after use
    }

    private suspend fun reverseGeocode(latLng: LatLng): LocationData {
        val displayName = locationRepository.reverseGeocode(latLng)
        return LocationData(
            latLng = latLng,
            displayName = displayName ?: "${latLng.latitude.format(4)}, ${latLng.longitude.format(4)}"
        )
    }

    private fun Double.format(digits: Int) = "%.${digits}f".format(this)

    fun onLabelClicked(labelType: LabelType) {
        val location = if (labelType == LabelType.A) _uiState.value.locationA else _uiState.value.locationB
        if (location != null) {
            _editingLabel.value = labelType
            viewModelScope.launch {
                _navigationEvent.emit(NavigationEvent.ToNicknameScreen(labelType))
            }
        }
    }
}
