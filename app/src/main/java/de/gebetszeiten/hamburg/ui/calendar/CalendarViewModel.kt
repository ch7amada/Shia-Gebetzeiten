package de.gebetszeiten.hamburg.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.gebetszeiten.hamburg.calculation.PrayerDay
import de.gebetszeiten.hamburg.data.LocalPrayerRepository
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import de.gebetszeiten.hamburg.data.SettingsStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val isLoading: Boolean = true,
    val location: SavedLocation? = null,
    val selectedMonth: YearMonth = YearMonth.now(),
    val locationToday: LocalDate = LocalDate.now(),
    val days: List<PrayerDay> = emptyList(),
    val use24HourFormat: Boolean = true
) {
    val isCurrentMonth: Boolean
        get() = selectedMonth == YearMonth.from(locationToday)
}

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    locationStore: LocationStore,
    settingsStore: SettingsStore,
    private val prayerRepository: LocalPrayerRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val customMonth = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        locationStore.locationFlow,
        settingsStore.settingsFlow,
        customMonth
    ) { location, settings, monthOverride ->
        Triple(location, settings, monthOverride)
    }.mapLatest { (location, settings, monthOverride) ->
        if (location == null) {
            CalendarUiState(isLoading = false, location = null)
        } else {
            val prayerLoc = location.toPrayerLocation()
            val locToday = clock.instant().atZone(prayerLoc.zone).toLocalDate()
            val targetMonth = monthOverride ?: YearMonth.from(locToday)
            val days = prayerRepository.getMonth(targetMonth, prayerLoc, settings.calculation)
            CalendarUiState(
                isLoading = false,
                location = location,
                selectedMonth = targetMonth,
                locationToday = locToday,
                days = days,
                use24HourFormat = settings.use24HourFormat
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarUiState(isLoading = true)
    )

    fun previousMonth() {
        val current = uiState.value.selectedMonth
        customMonth.value = current.minusMonths(1)
    }

    fun nextMonth() {
        val current = uiState.value.selectedMonth
        customMonth.value = current.plusMonths(1)
    }

    fun resetToCurrentMonth() {
        customMonth.value = null
    }
}
