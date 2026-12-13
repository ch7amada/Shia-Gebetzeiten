package de.gebetszeiten.hamburg.ui.today

import de.gebetszeiten.hamburg.calculation.HighLatitudeRule
import de.gebetszeiten.hamburg.calculation.NextPrayerSnapshot
import de.gebetszeiten.hamburg.calculation.PrayerTime
import de.gebetszeiten.hamburg.data.SavedLocation
import java.time.LocalDate

data class TodayUiState(
    val isLoading: Boolean = true,
    val location: SavedLocation? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val locationToday: LocalDate = LocalDate.now(),
    val times: List<PrayerTime> = emptyList(),
    val nextPrayer: NextPrayerSnapshot? = null,
    val hasAdjustedTimes: Boolean = false,
    val hasUnavailableTimes: Boolean = false,
    val hasInvalidOffsets: Boolean = false,
    val activeHighLatitudeRule: HighLatitudeRule = HighLatitudeRule.NIGHT_MIDDLE,
    val use24HourFormat: Boolean = true,
    val hasManualOffsets: Boolean = false
) {
    val isViewingToday: Boolean
        get() = selectedDate == locationToday
}
