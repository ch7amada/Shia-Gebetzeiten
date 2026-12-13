package de.gebetszeiten.hamburg

import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.calculation.HamburgSettings
import de.gebetszeiten.hamburg.calculation.HighLatitudeRule
import de.gebetszeiten.hamburg.calculation.Prayer
import de.gebetszeiten.hamburg.data.AppLanguage
import de.gebetszeiten.hamburg.data.AppSettings
import de.gebetszeiten.hamburg.data.LocalPrayerRepository
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import de.gebetszeiten.hamburg.data.SettingsStore
import de.gebetszeiten.hamburg.data.ThemeMode
import de.gebetszeiten.hamburg.ui.today.TodayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeLocationStore(initial: SavedLocation?) : LocationStore {
        private val flow = MutableStateFlow(initial)
        override val locationFlow: Flow<SavedLocation?> = flow
        override suspend fun saveLocation(location: SavedLocation) {
            flow.value = location
        }
    }

    private class FakeSettingsStore(initial: AppSettings = AppSettings()) : SettingsStore {
        private val flow = MutableStateFlow(initial)
        override val settingsFlow: Flow<AppSettings> = flow
        override suspend fun updateHighLatitudeRule(rule: HighLatitudeRule) {
            flow.value = flow.value.copy(calculation = flow.value.calculation.copySafe(highLatitudeRule = rule))
        }
        override suspend fun updateAsrFactor(factor: Double) {
            flow.value = flow.value.copy(calculation = flow.value.calculation.copySafe(asrFactor = factor))
        }
        override suspend fun updateImsakMinutes(minutes: Int) {
            flow.value = flow.value.copy(calculation = flow.value.calculation.copySafe(imsakMinutes = minutes))
        }
        override suspend fun updatePrayerOffset(prayer: Prayer, minutes: Int) {
            val map = flow.value.calculation.offsets.toMutableMap().apply { put(prayer, minutes) }
            flow.value = flow.value.copy(calculation = flow.value.calculation.copySafe(offsets = map))
        }
        override suspend fun resetAllOffsets() {
            flow.value = flow.value.copy(calculation = flow.value.calculation.copySafe(offsets = emptyMap()))
        }
        override suspend fun updateThemeMode(mode: ThemeMode) {
            flow.value = flow.value.copy(themeMode = mode)
        }
        override suspend fun updateDynamicColor(enabled: Boolean) {
            flow.value = flow.value.copy(dynamicColor = enabled)
        }
        override suspend fun updateUse24HourFormat(use24Hour: Boolean) {
            flow.value = flow.value.copy(use24HourFormat = use24Hour)
        }
        override suspend fun updateLanguage(language: AppLanguage) {
            flow.value = flow.value.copy(language = language)
        }
    }

    private val dortmund = SavedLocation(
        name = "Dortmund",
        country = "Germany",
        latitude = 51.5136,
        longitude = 7.4653,
        zoneId = "Europe/Berlin"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun resolvesNextObligatoryPrayerAndExactCountdownForDortmundWinter() = runTest(testDispatcher) {
        val zone = ZoneId.of("Europe/Berlin")
        val now = ZonedDateTime.of(LocalDate.of(2026, 12, 13), LocalTime.of(16, 54, 0), zone)
        val clock = Clock.fixed(now.toInstant(), zone)

        val vm = TodayViewModel(
            locationStore = FakeLocationStore(dortmund),
            settingsStore = FakeSettingsStore(),
            prayerRepository = LocalPrayerRepository(HamburgPrayerCalculator(), testDispatcher),
            clock = clock
        )

        val collectJob = backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isViewingToday)
        assertEquals(9, state.times.size)
        assertNotNull(state.nextPrayer)
        assertEquals(Prayer.ISHA, state.nextPrayer!!.nextPrayer.prayer)
        assertEquals(Duration.ofMinutes(71), state.nextPrayer.remaining)

        // Switching to tomorrow hides misleading live countdown
        vm.nextDay()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.isViewingToday)
        assertNull(vm.uiState.value.nextPrayer)

        // Returning to today restores live countdown
        vm.resetToToday()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isViewingToday)
        assertEquals(Prayer.ISHA, vm.uiState.value.nextPrayer?.nextPrayer?.prayer)

        collectJob.cancel()
    }

    @Test
    fun invalidOffsetsDisableCountdownAndFlagState() = runTest(testDispatcher) {
        val zone = ZoneId.of("Europe/Berlin")
        val now = ZonedDateTime.of(LocalDate.of(2026, 12, 13), LocalTime.of(12, 0, 0), zone)
        val clock = Clock.fixed(now.toInstant(), zone)
        val brokenSettings = AppSettings(
            calculation = HamburgSettings(offsets = mapOf(Prayer.MAGHRIB to -45))
        )

        val vm = TodayViewModel(
            locationStore = FakeLocationStore(dortmund),
            settingsStore = FakeSettingsStore(brokenSettings),
            prayerRepository = LocalPrayerRepository(HamburgPrayerCalculator(), testDispatcher),
            clock = clock
        )

        val collectJob = backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.hasInvalidOffsets)
        assertNull(state.nextPrayer)

        collectJob.cancel()
    }
}
