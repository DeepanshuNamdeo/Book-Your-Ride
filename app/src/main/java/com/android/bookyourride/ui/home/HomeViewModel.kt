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

    private val locationA: StateFlow<HomeUiModel?> = _internalState
        .flatMapLatest { state ->
            state.locationA?.id?.let { locationRepository.getLocationFlow(it) } ?: MutableStateFlow(
                null
            )
        }
        .map { entity -> entity?.toHomeUiModel() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val locationB: StateFlow<HomeUiModel?> = _internalState
        .flatMapLatest { state ->
            state.locationB?.id?.let { locationRepository.getLocationFlow(it) } ?: MutableStateFlow(
                null
            )
        }
        .map { entity -> entity?.toHomeUiModel() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    val uiState: StateFlow<HomeUiState> = combine(
        _internalState,
        locationA,
        locationB
    ) { internalState, locA, locB ->
        HomeUiState(
            startPosition = internalState.startPosition,
            currentLatLng = internalState.currentLatLng,
            isMyLocationEnabled = internalState.isMyLocationEnabled,
            isLoading = internalState.isLoading,
            stage = internalState.stage,
            aqi = internalState.aqi,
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
                _internalState.update { it.copy(currentLatLng = latLng) }
                val aqi = weatherRepository.getAqi(latLng.latitude, latLng.longitude)
                _internalState.update { it.copy(aqi = aqi) }
            }
            .launchIn(viewModelScope)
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
                    val newLocation = locationRepository.getLocationFlow(newId).first()
                    _internalState.update {
                        it.copy(
                            isLoading = false,
                            locationA = newLocation?.toHomeUiModel(),
                            stage = SelectionStage.SelectingB
                        )
                    }
                }

                SelectionStage.SelectingB -> {
                    val newId = locationRepository.addLocationFromLatLng(
                        currentLatLng,
                        _internalState.value.aqi
                    )
                    val newLocation = locationRepository.getLocationFlow(newId).first()
                    _internalState.update {
                        it.copy(
                            isLoading = false,
                            locationB = newLocation?.toHomeUiModel(),
                            stage = SelectionStage.ReadyToBook
                        )
                    }
                }

                SelectionStage.ReadyToBook -> {
                    val locationAId = _internalState.value.locationA?.id
                    val locationBId = _internalState.value.locationB?.id
                    if (locationAId != null && locationBId != null) {
                        val locationAEntity = locationRepository.getLocationEntity(locationAId)
                        val locationBEntity = locationRepository.getLocationEntity(locationBId)
                        if (locationAEntity != null && locationBEntity != null) {
                        /*    bookingRepository.book(locationAEntity, locationBEntity).getOrNull()
                                ?.let {
                                    _navigationEvent.emit(NavigationEvent.ToBookingSummaryScreen(it.id))
                                }
                        */}
                    }
                    _internalState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun resetState() {
        _internalState.value = HomeUiState()
        fetchInitialLocation()
    }

    fun onLabelClicked(labelType: LabelType) {
        val location = if (labelType == LabelType.A) uiState.value.locationA else uiState.value.locationB
        if (location?.hasNickname == false) {
            location.let {
                viewModelScope.launch {
                    _navigationEvent.emit(NavigationEvent.ToNicknameScreen(labelType, it.id))
                }
            }
        }
    }
}
