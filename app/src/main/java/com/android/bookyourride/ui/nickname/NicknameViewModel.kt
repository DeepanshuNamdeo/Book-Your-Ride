package com.android.bookyourride.ui.nickname

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.bookyourride.data.repository.location.LocationRepository
import com.android.bookyourride.ui.home.LabelType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NicknameViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val locationId: Long = checkNotNull(savedStateHandle["locationId"])
    private val labelType: LabelType = checkNotNull(savedStateHandle["labelType"])

    private val _uiState = MutableStateFlow(NicknameUiState())
    val uiState: StateFlow<NicknameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val locationEntity = locationRepository.getLocationEntity(locationId)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    location = locationEntity?.toNicknameScreenUiModel()
                )
            }
        }
    }

    fun getLabelType(): LabelType {
        return labelType
    }

    fun onConfirmClicked(nickname: String) {
        viewModelScope.launch {
            locationRepository.updateNickname(locationId, nickname)
        }
    }
}
