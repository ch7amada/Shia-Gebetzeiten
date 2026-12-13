package de.gebetszeiten.hamburg.calculation

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

val OBLIGATORY_PRAYERS: Set<Prayer> = setOf(
    Prayer.FAJR,
    Prayer.DHUHR,
    Prayer.ASR,
    Prayer.MAGHRIB,
    Prayer.ISHA
)

data class PrayerValidationResult(
    val isValid: Boolean,
    val violations: List<Pair<Prayer, Prayer>> = emptyList()
)

data class NextPrayerSnapshot(
    val nextPrayer: PrayerTime,
    val sourceDayDate: LocalDate,
    val previousObligatoryTime: Instant?,
    val remaining: Duration,
    val progress: Float
)

/**
 * Validates that available prayer times follow a plausible chronological order.
 * Detects cases where strong manual offsets invert adjacent events (e.g. Fajr after Sunrise).
 * Midnight is intentionally excluded from the strict linear chain because high-latitude Isha
 * under NightMiddle can fall after astronomical midnight.
 */
fun validatePrayerOrder(day: PrayerDay): PrayerValidationResult {
    val byPrayer = day.times.associateBy { it.prayer }
    val pairs = listOf(
        Prayer.IMSAK to Prayer.FAJR,
        Prayer.FAJR to Prayer.SUNRISE,
        Prayer.SUNRISE to Prayer.DHUHR,
        Prayer.DHUHR to Prayer.ASR,
        Prayer.ASR to Prayer.SUNSET,
        Prayer.SUNSET to Prayer.MAGHRIB,
        Prayer.MAGHRIB to Prayer.ISHA
    )
    val violations = buildList {
        for ((earlier, later) in pairs) {
            val t1 = byPrayer[earlier]?.time?.toInstant()
            val t2 = byPrayer[later]?.time?.toInstant()
            if (t1 != null && t2 != null && t1.isAfter(t2)) {
                add(earlier to later)
            }
        }
    }
    return PrayerValidationResult(isValid = violations.isEmpty(), violations = violations)
}

/**
 * Resolves the next upcoming obligatory prayer (Fajr, Dhuhr, Asr, Maghrib, Isha) using Instants
 * across yesterday, today, and tomorrow.
 *
 * Returns null if any considered day has implausible offset ordering or no future prayer exists.
 */
fun resolveNextObligatoryPrayer(
    now: Instant,
    yesterday: PrayerDay,
    today: PrayerDay,
    tomorrow: PrayerDay
): NextPrayerSnapshot? {
    if (!validatePrayerOrder(today).isValid) return null

    data class TimedEvent(
        val prayerTime: PrayerTime,
        val sourceDayDate: LocalDate,
        val instant: Instant
    )

    val allEvents = listOf(yesterday, today, tomorrow)
        .flatMap { day ->
            day.times.mapNotNull { pt ->
                val instant = pt.time?.toInstant()
                if (pt.prayer in OBLIGATORY_PRAYERS && instant != null) {
                    TimedEvent(pt, day.date, instant)
                } else {
                    null
                }
            }
        }
        // Deduplicate by (prayer, instant) to protect against any edge-case duplicate entries
        .distinctBy { it.prayerTime.prayer to it.instant }
        .sortedBy { it.instant }

    val nextIndex = allEvents.indexOfFirst { it.instant.isAfter(now) }
    if (nextIndex < 0) return null

    val next = allEvents[nextIndex]
    val prev = allEvents.getOrNull(nextIndex - 1)
    val remaining = Duration.between(now, next.instant).coerceAtLeast(Duration.ZERO)

    val progress = if (prev != null) {
        val totalMillis = Duration.between(prev.instant, next.instant).toMillis()
        if (totalMillis > 0L) {
            val elapsedMillis = Duration.between(prev.instant, now).toMillis()
            (elapsedMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    } else {
        0f
    }

    return NextPrayerSnapshot(
        nextPrayer = next.prayerTime,
        sourceDayDate = next.sourceDayDate,
        previousObligatoryTime = prev?.instant,
        remaining = remaining,
        progress = progress
    )
}
