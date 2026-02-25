package com.android.bookyourride.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.location.LocationRepository
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.round

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    // Debounced flow for camera position
    private val cameraPositionFlow = MutableSharedFlow<LatLng>(replay = 1)

    init {
        cameraPositionFlow
            .debounce(500)
            .distinctUntilChanged { old, new ->
                // Round to 3 decimal places for comparison
                (round(old.latitude * 1000) == round(new.latitude * 1000) &&
                        round(old.longitude * 1000) == round(new.longitude * 1000))
            }
            .onEach { latLng ->
                _uiState.update { it.copy(currentLatLng = latLng) }
                // In a real app, you would fetch AQI or other data here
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
        viewModelScope.launch {
            cameraPositionFlow.emit(latLng)
        }
    }

    fun onButtonClicked() {
        if (_uiState.value.isLoading) return // Prevent spam

        when (_uiState.value.stage) {
            SelectionStage.SelectingA -> {
                val location = LocationData(
                    latLng = _uiState.value.currentLatLng,
                    displayName = "Point A"
                )
                _uiState.update { it.copy(stage = SelectionStage.SelectingB, locationA = location) }
            }
            SelectionStage.SelectingB -> {
                val location = LocationData(
                    latLng = _uiState.value.currentLatLng,
                    displayName = "Point B"
                )
                _uiState.update { it.copy(stage = SelectionStage.ReadyToBook, locationB = location) }
            }
            SelectionStage.ReadyToBook -> {
                // Simulate booking
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }
                    kotlinx.coroutines.delay(1000) // Simulate network call
                    _uiState.update { it.copy(isLoading = false, stage = SelectionStage.SelectingA, locationA = null, locationB = null) }
                }
            }
        }
    }

    fun onLabelClicked(labelType: LabelType) {
        viewModelScope.launch {
            _navigationEvent.emit(NavigationEvent.ToNicknameScreen(labelType))
        }
    }
}
