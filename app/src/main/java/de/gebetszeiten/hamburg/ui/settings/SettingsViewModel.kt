package de.gebetszeiten.hamburg.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.gebetszeiten.hamburg.calculation.HighLatitudeRule
import de.gebetszeiten.hamburg.calculation.Prayer
import de.gebetszeiten.hamburg.calculation.validatePrayerOrder
import de.gebetszeiten.hamburg.data.AppLanguage
import de.gebetszeiten.hamburg.data.AppSettings
import de.gebetszeiten.hamburg.data.LocalPrayerRepository
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import de.gebetszeiten.hamburg.data.SettingsStore
import de.gebetszeiten.hamburg.data.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val location: SavedLocation? = null,
    val hasOffsetOrderViolation: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModel(
    private val settingsStore: SettingsStore,
    locationStore: LocationStore,
    private val prayerRepository: LocalPrayerRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsStore.settingsFlow,
        locationStore.locationFlow
    ) { settings, location ->
        settings to location
    }.mapLatest { (settings, location) ->
        val hasViolation = if (location != null) {
            val prayerLoc = location.toPrayerLocation()
            val today = clock.instant().atZone(prayerLoc.zone).toLocalDate()
            val day = prayerRepository.getDay(today, prayerLoc, settings.calculation)
            !validatePrayerOrder(day).isValid
        } else {
            false
        }
        SettingsUiState(
            settings = settings,
            location = location,
            hasOffsetOrderViolation = hasViolation
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun setHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch { settingsStore.updateHighLatitudeRule(rule) }
    }

    fun setAsrFactor(factor: Double) {
        viewModelScope.launch { settingsStore.updateAsrFactor(factor) }
    }

    fun setImsakMinutes(minutes: Int) {
        viewModelScope.launch { settingsStore.updateImsakMinutes(minutes) }
    }

    fun adjustPrayerOffset(prayer: Prayer, delta: Int) {
        val current = uiState.value.settings.calculation.offsets[prayer] ?: 0
        val updated = (current + delta).coerceIn(-60, 60)
        viewModelScope.launch { settingsStore.updatePrayerOffset(prayer, updated) }
    }

    fun resetAllOffsets() {
        viewModelScope.launch { settingsStore.resetAllOffsets() }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.updateThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateDynamicColor(enabled) }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch { settingsStore.updateUse24HourFormat(use24Hour) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.updateLanguage(language) }
    }
}
