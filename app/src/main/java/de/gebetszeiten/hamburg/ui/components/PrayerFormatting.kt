package de.gebetszeiten.hamburg.ui.components

import androidx.annotation.StringRes
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.HighLatitudeRule
import de.gebetszeiten.hamburg.calculation.Prayer
import de.gebetszeiten.hamburg.calculation.TimeQuality
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@StringRes
fun prayerNameRes(prayer: Prayer): Int = when (prayer) {
    Prayer.IMSAK -> R.string.prayer_imsak
    Prayer.FAJR -> R.string.prayer_fajr
    Prayer.SUNRISE -> R.string.prayer_sunrise
    Prayer.DHUHR -> R.string.prayer_dhuhr
    Prayer.ASR -> R.string.prayer_asr
    Prayer.SUNSET -> R.string.prayer_sunset
    Prayer.MAGHRIB -> R.string.prayer_maghrib
    Prayer.ISHA -> R.string.prayer_isha
    Prayer.MIDNIGHT -> R.string.prayer_midnight
}

@StringRes
fun highLatitudeRuleNameRes(rule: HighLatitudeRule): Int = when (rule) {
    HighLatitudeRule.NIGHT_MIDDLE -> R.string.high_lat_night_middle
    HighLatitudeRule.ANGLE_BASED -> R.string.high_lat_angle_based
    HighLatitudeRule.ONE_SEVENTH -> R.string.high_lat_one_seventh
    HighLatitudeRule.NONE -> R.string.high_lat_none
}

@StringRes
fun highLatitudeRuleDescRes(rule: HighLatitudeRule): Int = when (rule) {
    HighLatitudeRule.NIGHT_MIDDLE -> R.string.high_lat_night_middle_desc
    HighLatitudeRule.ANGLE_BASED -> R.string.high_lat_angle_based_desc
    HighLatitudeRule.ONE_SEVENTH -> R.string.high_lat_one_seventh_desc
    HighLatitudeRule.NONE -> R.string.high_lat_none_desc
}

@StringRes
fun timeQualityLabelRes(quality: TimeQuality): Int = when (quality) {
    TimeQuality.ASTRONOMICAL -> R.string.quality_astronomical
    TimeQuality.ADJUSTED -> R.string.quality_adjusted
    TimeQuality.DERIVED -> R.string.quality_derived
    TimeQuality.UNAVAILABLE -> R.string.quality_unavailable
}

fun formatPrayerTime(
    time: ZonedDateTime?,
    use24HourFormat: Boolean,
    locale: Locale
): String {
    if (time == null) return "—"
    val pattern = if (use24HourFormat) "HH:mm" else "hh:mm a"
    return time.format(DateTimeFormatter.ofPattern(pattern, locale))
}

fun isNextCalendarDay(time: ZonedDateTime?, referenceDate: LocalDate): Boolean {
    if (time == null) return false
    return time.toLocalDate().isAfter(referenceDate)
}

fun formatCountdown(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

fun formatFullDate(date: LocalDate, locale: Locale): String {
    return date.format(DateTimeFormatter.ofPattern("EEE, d. MMMM yyyy", locale))
}

fun formatMonthYear(date: LocalDate, locale: Locale): String {
    return date.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
}
