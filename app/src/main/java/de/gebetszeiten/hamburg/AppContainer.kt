package de.gebetszeiten.hamburg

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.data.LocalPrayerRepository
import de.gebetszeiten.hamburg.data.LocationRepository
import de.gebetszeiten.hamburg.data.SettingsRepository
import de.gebetszeiten.hamburg.location.LocationProvider
import de.gebetszeiten.hamburg.ui.calendar.CalendarViewModel
import de.gebetszeiten.hamburg.ui.location.LocationViewModel
import de.gebetszeiten.hamburg.ui.qibla.QiblaViewModel
import de.gebetszeiten.hamburg.ui.settings.SettingsViewModel
import de.gebetszeiten.hamburg.ui.today.TodayViewModel

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val settingsRepository = SettingsRepository(appContext)
    val locationRepository = LocationRepository(appContext)
    val prayerRepository = LocalPrayerRepository(calculator = HamburgPrayerCalculator())
    val locationProvider = LocationProvider(appContext)

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
            TodayViewModel::class.java -> TodayViewModel(
                locationStore = locationRepository,
                settingsStore = settingsRepository,
                prayerRepository = prayerRepository
            ) as T
            CalendarViewModel::class.java -> CalendarViewModel(
                locationStore = locationRepository,
                settingsStore = settingsRepository,
                prayerRepository = prayerRepository
            ) as T
            QiblaViewModel::class.java -> QiblaViewModel(
                locationStore = locationRepository
            ) as T
            LocationViewModel::class.java -> LocationViewModel(
                locationStore = locationRepository,
                locationProvider = locationProvider
            ) as T
            SettingsViewModel::class.java -> SettingsViewModel(
                settingsStore = settingsRepository,
                locationStore = locationRepository,
                prayerRepository = prayerRepository
            ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
