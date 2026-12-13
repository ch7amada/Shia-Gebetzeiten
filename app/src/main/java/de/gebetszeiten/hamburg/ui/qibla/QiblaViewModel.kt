package de.gebetszeiten.hamburg.ui.qibla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.gebetszeiten.hamburg.calculation.QiblaCalculator
import de.gebetszeiten.hamburg.calculation.QiblaResult
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class QiblaUiState(
    val isLoading: Boolean = true,
    val location: SavedLocation? = null,
    val result: QiblaResult? = null
)

class QiblaViewModel(
    locationStore: LocationStore
) : ViewModel() {

    val uiState: StateFlow<QiblaUiState> = locationStore.locationFlow
        .map { location ->
            if (location == null) {
                QiblaUiState(isLoading = false, location = null, result = null)
            } else {
                QiblaUiState(
                    isLoading = false,
                    location = location,
                    result = QiblaCalculator.calculate(location.latitude, location.longitude)
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = QiblaUiState(isLoading = true)
        )
}
