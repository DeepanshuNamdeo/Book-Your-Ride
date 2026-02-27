package com.android.bookyourride.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.repository.booking.BookingRepository
import com.android.bookyourride.data.repository.location.LocationRepository
import com.android.bookyourride.data.repository.weather.WeatherRepository
import com.android.bookyourride.navigation.NavigationEvent
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.round

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _internalState = MutableStateFlow(HomeUiState())

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    private val cameraPositionFlow = MutableStateFlow<LatLng?>(null)

    // Using separate StateFlows for IDs to avoid circular dependency and crashes
    private val locationAId = MutableStateFlow<Long?>(null)
    private val locationBId = MutableStateFlow<Long?>(null)

    private val locationA: StateFlow<HomeUiModel?> = locationAId
        .flatMapLatest { id ->
            id?.let { locationRepository.getLocationFlow(it) } ?: MutableStateFlow(null)
        }
        .map { entity -> entity?.toHomeUiModel() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val locationB: StateFlow<HomeUiModel?> = locationBId
        .flatMapLatest { id ->
            id?.let { locationRepository.getLocationFlow(it) } ?: MutableStateFlow(null)
        }
        .map { entity -> entity?.toHomeUiModel() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    val uiState: StateFlow<HomeUiState> = combine(
        _internalState,
        locationA,
        locationB
    ) { internalState, locA, locB ->
        internalState.copy(
            locationA = locA,
            locationB = locB,
        )
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )

    init {
        cameraPositionFlow
            .filterNotNull()
            .debounce(500)
            .distinctUntilChanged { old, new ->
                (round(old.latitude * 1000) == round(new.latitude * 1000) &&
                        round(old.longitude * 1000) == round(new.longitude * 1000))
            }
            .onEach { latLng ->
                fetchAqi(latLng)
            }
            .launchIn(viewModelScope)
    }

    private suspend fun fetchAqi(latLng: LatLng) {
        _internalState.update { it.copy(currentLatLng = latLng) }
        val aqi = weatherRepository.getAqi(latLng.latitude, latLng.longitude)
        _internalState.update { it.copy(aqi = aqi) }
    }

    fun onPermissionResult(isGranted: Boolean) {
        _internalState.update { it.copy(isMyLocationEnabled = isGranted) }
        if (isGranted && _internalState.value.startPosition == null) {
            fetchInitialLocation()
        }
    }

    private fun fetchInitialLocation() {
        viewModelScope.launch {
            val location = locationRepository.getCurrentLocation().first()
            location?.let {
                _internalState.update { uiState ->
                    uiState.copy(
                        startPosition = it,
                        currentLatLng = it
                    )
                }
                fetchAqi(it)
            }
        }
    }

    fun onCameraIdle(latLng: LatLng) {
        cameraPositionFlow.update { latLng }
    }

    fun onButtonClicked() {
        if (_internalState.value.isLoading) return

        val stage = _internalState.value.stage
        val currentLatLng = _internalState.value.currentLatLng

        viewModelScope.launch {
            _internalState.update { it.copy(isLoading = true) }
            when (stage) {
                SelectionStage.SelectingA -> {
                    val newId = locationRepository.addLocationFromLatLng(
                        currentLatLng,
                        _internalState.value.aqi
                    )
                    locationAId.value = newId
                    _internalState.update {
                        it.copy(
                            isLoading = false,
                            stage = SelectionStage.SelectingB
                        )
                    }
                }

                SelectionStage.SelectingB -> {
                    val newId = locationRepository.addLocationFromLatLng(
                        currentLatLng,
                        _internalState.value.aqi
                    )
                    locationBId.value = newId
                    _internalState.update {
                        it.copy(
                            isLoading = false,
                            stage = SelectionStage.ReadyToBook
                        )
                    }
                }

                SelectionStage.ReadyToBook -> {
                    val locAId = locationAId.value
                    val locBId = locationBId.value
                    if (locAId != null && locBId != null) {
                        bookingRepository.book(fromId = locAId, toId = locBId).getOrNull()
                            ?.let {
                                _navigationEvent.emit(NavigationEvent.ToBookingSummaryScreen(it.toString()))
                            }
                    }
                    _internalState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun resetState() {
        _internalState.value = HomeUiState()
        locationAId.value = null
        locationBId.value = null
        fetchInitialLocation()
    }

    fun onLabelClicked(labelType: LabelType) {
        val location =
            if (labelType == LabelType.A) uiState.value.locationA else uiState.value.locationB
        if (location?.hasNickname == false) {
            location.let {
                viewModelScope.launch {
                    _navigationEvent.emit(NavigationEvent.ToNicknameScreen(labelType, it.id))
                }
            }
        }
    }
}
