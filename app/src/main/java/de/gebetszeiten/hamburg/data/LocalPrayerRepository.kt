package de.gebetszeiten.hamburg.data

import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.calculation.HamburgSettings
import de.gebetszeiten.hamburg.calculation.PrayerDay
import de.gebetszeiten.hamburg.calculation.PrayerLocation
import de.gebetszeiten.hamburg.calculation.PrayerTimesApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.util.Collections

data class ThreeDayWindow(
    val yesterday: PrayerDay,
    val today: PrayerDay,
    val tomorrow: PrayerDay
)

/**
 * Fully local prayer-time repository backed by [PrayerTimesApi] with an in-memory LRU cache
 * keyed by date, coordinates, zone, settings, and algorithm version.
 */
class LocalPrayerRepository(
    private val calculator: PrayerTimesApi = HamburgPrayerCalculator(),
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    maxCacheEntries: Int = 180
) {
    private data class CacheKey(
        val date: LocalDate,
        val latitude: Double,
        val longitude: Double,
        val zoneId: String,
        val settings: HamburgSettings,
        val algorithmVersion: String
    )

    private val cache: MutableMap<CacheKey, PrayerDay> = Collections.synchronizedMap(
        object : LinkedHashMap<CacheKey, PrayerDay>(maxCacheEntries, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<CacheKey, PrayerDay>?): Boolean {
                return size > maxCacheEntries
            }
        }
    )

    suspend fun getDay(
        date: LocalDate,
        location: PrayerLocation,
        settings: HamburgSettings
    ): PrayerDay = withContext(computeDispatcher) {
        computeDayCached(date, location, settings.copySafe())
    }

    suspend fun getThreeDayWindow(
        centerDate: LocalDate,
        location: PrayerLocation,
        settings: HamburgSettings
    ): ThreeDayWindow = withContext(computeDispatcher) {
        val safeSettings = settings.copySafe()
        ThreeDayWindow(
            yesterday = computeDayCached(centerDate.minusDays(1), location, safeSettings),
            today = computeDayCached(centerDate, location, safeSettings),
            tomorrow = computeDayCached(centerDate.plusDays(1), location, safeSettings)
        )
    }

    suspend fun getMonth(
        month: YearMonth,
        location: PrayerLocation,
        settings: HamburgSettings
    ): List<PrayerDay> = withContext(computeDispatcher) {
        val safeSettings = settings.copySafe()
        (1..month.lengthOfMonth()).map { dayOfMonth ->
            computeDayCached(month.atDay(dayOfMonth), location, safeSettings)
        }
    }

    private fun computeDayCached(
        date: LocalDate,
        location: PrayerLocation,
        settings: HamburgSettings
    ): PrayerDay {
        val key = CacheKey(
            date = date,
            latitude = location.latitude,
            longitude = location.longitude,
            zoneId = location.zone.id,
            settings = settings,
            algorithmVersion = HamburgPrayerCalculator.VERSION
        )
        cache[key]?.let { return it }
        val computed = calculator.day(date, location, settings)
        cache[key] = computed
        return computed
    }
}
