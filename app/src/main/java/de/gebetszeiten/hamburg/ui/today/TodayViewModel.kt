package de.gebetszeiten.hamburg.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.gebetszeiten.hamburg.calculation.TimeQuality
import de.gebetszeiten.hamburg.calculation.resolveNextObligatoryPrayer
import de.gebetszeiten.hamburg.calculation.validatePrayerOrder
import de.gebetszeiten.hamburg.data.AppSettings
import de.gebetszeiten.hamburg.data.LocalPrayerRepository
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import de.gebetszeiten.hamburg.data.SettingsStore
import de.gebetszeiten.hamburg.data.ThreeDayWindow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    locationStore: LocationStore,
    settingsStore: SettingsStore,
    private val prayerRepository: LocalPrayerRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val customSelectedDate = MutableStateFlow<LocalDate?>(null)
    private val tickerActive = MutableStateFlow(false)
    private val manualRefreshTrigger = MutableStateFlow(0L)

    private val nowFlow: Flow<Instant> = combine(tickerActive, manualRefreshTrigger) { active, _ ->
        active
    }.flatMapLatest { active ->
        if (active) {
            flow {
                while (true) {
                    val now = clock.instant()
                    emit(now)
                    // Align next tick neatly to the next whole second
                    val delayMs = (1000L - (now.toEpochMilli() % 1000L)).coerceIn(200L, 1000L)
                    delay(delayMs)
                }
            }
        } else {
            flowOf(clock.instant())
        }
    }

    private data class CalculationInput(
        val location: SavedLocation,
        val settings: AppSettings,
        val selectedDate: LocalDate,
        val locationToday: LocalDate
    )

    private data class ComputedSchedule(
        val input: CalculationInput,
        val displayDayWindow: ThreeDayWindow,
        val todayWindow: ThreeDayWindow
    )

    private val scheduleFlow: Flow<ComputedSchedule?> = combine(
        locationStore.locationFlow,
        settingsStore.settingsFlow,
        customSelectedDate,
        nowFlow.mapLatest { now -> now }.distinctUntilChanged { old, new ->
            // Re-evaluate date key only when UTC day could have changed or on first emission;
            // below we compute exact locationToday from Instant.
            old.epochSecond / 60L == new.epochSecond / 60L
        }
    ) { location, settings, selected, now ->
        if (location == null) {
            null
        } else {
            val zone = location.toPrayerLocation().zone
            val locToday = now.atZone(zone).toLocalDate()
            val displayDate = selected ?: locToday
            CalculationInput(
                location = location,
                settings = settings,
                selectedDate = displayDate,
                locationToday = locToday
            )
        }
    }.distinctUntilChanged().mapLatest { input ->
        if (input == null) {
            null
        } else {
            val prayerLoc = input.location.toPrayerLocation()
            val todayWindow = prayerRepository.getThreeDayWindow(
                centerDate = input.locationToday,
                location = prayerLoc,
                settings = input.settings.calculation
            )
            val displayWindow = if (input.selectedDate == input.locationToday) {
                todayWindow
            } else {
                prayerRepository.getThreeDayWindow(
                    centerDate = input.selectedDate,
                    location = prayerLoc,
                    settings = input.settings.calculation
                )
            }
            ComputedSchedule(
                input = input,
                displayDayWindow = displayWindow,
                todayWindow = todayWindow
            )
        }
    }

    val uiState: StateFlow<TodayUiState> = combine(scheduleFlow, nowFlow) { schedule, now ->
        if (schedule == null) {
            TodayUiState(isLoading = false, location = null)
        } else {
            val input = schedule.input
            val displayDay = schedule.displayDayWindow.today
            val validation = validatePrayerOrder(displayDay)
            val isViewingToday = input.selectedDate == input.locationToday

            val nextPrayer = if (isViewingToday && validation.isValid) {
                resolveNextObligatoryPrayer(
                    now = now,
                    yesterday = schedule.todayWindow.yesterday,
                    today = schedule.todayWindow.today,
                    tomorrow = schedule.todayWindow.tomorrow
                )
            } else {
                null
            }

            TodayUiState(
                isLoading = false,
                location = input.location,
                selectedDate = input.selectedDate,
                locationToday = input.locationToday,
                times = displayDay.times,
                nextPrayer = nextPrayer,
                hasAdjustedTimes = displayDay.times.any { it.quality == TimeQuality.ADJUSTED },
                hasUnavailableTimes = displayDay.times.any { it.quality == TimeQuality.UNAVAILABLE },
                hasInvalidOffsets = !validation.isValid,
                activeHighLatitudeRule = input.settings.calculation.highLatitudeRule,
                use24HourFormat = input.settings.use24HourFormat,
                hasManualOffsets = input.settings.calculation.offsets.values.any { it != 0 }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = TodayUiState(isLoading = true)
    )

    fun setTickerActive(active: Boolean) {
        tickerActive.value = active
        if (active) {
            refreshNow()
        }
    }

    fun refreshNow() {
        manualRefreshTrigger.value += 1L
    }

    fun selectDate(date: LocalDate) {
        val locToday = uiState.value.locationToday
        customSelectedDate.value = if (date == locToday) null else date
    }

    fun previousDay() {
        val current = uiState.value.selectedDate
        selectDate(current.minusDays(1))
    }

    fun nextDay() {
        val current = uiState.value.selectedDate
        selectDate(current.plusDays(1))
    }

    fun resetToToday() {
        customSelectedDate.value = null
        refreshNow()
    }
}
