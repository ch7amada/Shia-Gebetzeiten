package de.gebetszeiten.hamburg.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

class HamburgPrayerCalculatorTest {

    private val api: PrayerTimesApi = HamburgPrayerCalculator()
    private val dortmund = PrayerLocation(51.5136, 7.4653, ZoneId.of("Europe/Berlin"))
    private val hamburg = PrayerLocation(53.5511, 9.9937, ZoneId.of("Europe/Berlin"))

    @Test
    fun dortmundWinter2026MatchesVerifiedReferenceTable() {
        val date = LocalDate.of(2026, 12, 13)
        val day = api.day(date, dortmund)
        val expected = listOf(
            "06:21", "06:26", "08:27", "12:24", "14:05",
            "16:21", "16:50", "18:05", "23:23"
        )
        assertEquals(expected, day.times.map { it.time?.toLocalTime().toString() })
        assertTrue(day.times.all { it.time?.toLocalDate() == date })
        assertEquals(TimeQuality.DERIVED, day.times.first { it.prayer == Prayer.IMSAK }.quality)
        assertEquals(TimeQuality.DERIVED, day.times.first { it.prayer == Prayer.MIDNIGHT }.quality)
        assertEquals(TimeQuality.ASTRONOMICAL, day.times.first { it.prayer == Prayer.FAJR }.quality)
    }

    @Test
    fun dortmundWinter2026SameForNightMiddleAndAngleBased() {
        val date = LocalDate.of(2026, 12, 13)
        val nm = api.day(date, dortmund, HamburgSettings(highLatitudeRule = HighLatitudeRule.NIGHT_MIDDLE))
        val ab = api.day(date, dortmund, HamburgSettings(highLatitudeRule = HighLatitudeRule.ANGLE_BASED))
        assertEquals(nm.times.map { it.time }, ab.times.map { it.time })
    }

    @Test
    fun dortmundSummer2027NightMiddleMatchesVerifiedTable() {
        val date = LocalDate.of(2027, 6, 21)
        val day = api.day(date, dortmund, HamburgSettings(highLatitudeRule = HighLatitudeRule.NIGHT_MIDDLE))
        val expectedTimes = listOf(
            "01:27", "01:32", "05:13", "13:32", "17:55",
            "21:51", "22:24", "01:19", "23:42"
        )
        assertEquals(expectedTimes, day.times.map { it.time?.toLocalTime().toString() })

        // Isha is after midnight -> must keep the next calendar day!
        // At 51.51°N on June 21, min solar altitude is ~-15.05°, so 15° Isha is reached astronomically
        // while 17.7° Fajr is not reached and is adjusted by NightMiddle.
        val isha = day.times.first { it.prayer == Prayer.ISHA }
        assertEquals(date.plusDays(1), isha.time?.toLocalDate())
        assertEquals(TimeQuality.ASTRONOMICAL, isha.quality)

        val fajr = day.times.first { it.prayer == Prayer.FAJR }
        assertEquals(TimeQuality.ADJUSTED, fajr.quality)
    }

    @Test
    fun dortmundSummer2027AngleBasedMatchesVerifiedTable() {
        val date = LocalDate.of(2027, 6, 21)
        val day = api.day(date, dortmund, HamburgSettings(highLatitudeRule = HighLatitudeRule.ANGLE_BASED))
        val expectedTimes = listOf(
            "02:57", "03:02", "05:13", "13:32", "17:55",
            "21:51", "22:24", "23:42", "00:27"
        )
        assertEquals(expectedTimes, day.times.map { it.time?.toLocalTime().toString() })

        // Midnight is after 00:00 -> must keep next calendar day!
        val midnight = day.times.first { it.prayer == Prayer.MIDNIGHT }
        assertEquals(date.plusDays(1), midnight.time?.toLocalDate())
    }

    @Test
    fun leapYearMonthReturns29DaysAndNonLeapReturns28() {
        assertEquals(29, api.month(YearMonth.of(2028, 2), dortmund).size)
        assertEquals(28, api.month(YearMonth.of(2027, 2), dortmund).size)
    }

    @Test
    fun polarSummerProducesUnavailableTimesWithoutFabrication() {
        val polar = PrayerLocation(89.0, 0.0, ZoneId.of("UTC"))
        val day = api.day(LocalDate.of(2027, 6, 21), polar)
        assertTrue(day.times.any { it.time == null && it.quality == TimeQuality.UNAVAILABLE })
        assertNull(day.times.first { it.prayer == Prayer.SUNRISE }.time)
        assertNull(day.times.first { it.prayer == Prayer.SUNSET }.time)
    }

    @Test
    fun dstTransitionsInEuropeBerlinProduceValidTimesAndNoDuplicateCountdownEvents() {
        // Spring forward: 2027-03-28 (02:00 -> 03:00)
        val springDay = api.day(LocalDate.of(2027, 3, 28), dortmund)
        assertTrue(validatePrayerOrder(springDay).isValid)
        assertNotNull(springDay.times.first { it.prayer == Prayer.DHUHR }.time)
        assertEquals(
            7200,
            springDay.times.first { it.prayer == Prayer.DHUHR }.time?.offset?.totalSeconds
        )

        // Fall back: 2027-10-31 (03:00 -> 02:00)
        val fallDate = LocalDate.of(2027, 10, 31)
        val y = api.day(fallDate.minusDays(1), dortmund)
        val t = api.day(fallDate, dortmund)
        val tm = api.day(fallDate.plusDays(1), dortmund)
        assertTrue(validatePrayerOrder(t).isValid)

        // Check countdown during repeated hour 02:30 CEST and 02:30 CET
        val first230 = ZonedDateTime.of(fallDate, LocalTime.of(2, 30), ZoneId.of("Europe/Berlin"))
            .withEarlierOffsetAtOverlap()
        val second230 = first230.withLaterOffsetAtOverlap()

        val snap1 = resolveNextObligatoryPrayer(first230.toInstant(), y, t, tm)
        val snap2 = resolveNextObligatoryPrayer(second230.toInstant(), y, t, tm)
        assertNotNull(snap1)
        assertNotNull(snap2)
        assertEquals(Prayer.FAJR, snap1!!.nextPrayer.prayer)
        assertEquals(Prayer.FAJR, snap2!!.nextPrayer.prayer)
        assertEquals(Duration.ofHours(1), snap1.remaining.minus(snap2.remaining))
    }

    @Test
    fun fractionalTimezonesAndSouthernHemisphereComputeValidSchedules() {
        val kolkata = PrayerLocation(22.5726, 88.3639, ZoneId.of("Asia/Kolkata")) // UTC+05:30
        val kathmandu = PrayerLocation(27.7172, 85.3240, ZoneId.of("Asia/Kathmandu")) // UTC+05:45
        val sydney = PrayerLocation(-33.8688, 151.2093, ZoneId.of("Australia/Sydney"))

        for (loc in listOf(kolkata, kathmandu, sydney, hamburg)) {
            for (date in listOf(
                LocalDate.of(2027, 3, 21),
                LocalDate.of(2027, 6, 21),
                LocalDate.of(2027, 9, 21),
                LocalDate.of(2027, 12, 21)
            )) {
                val day = api.day(date, loc)
                assertTrue("Expected valid order for $loc on $date", validatePrayerOrder(day).isValid)
                assertEquals(loc.zone, day.times.first { it.prayer == Prayer.DHUHR }.time?.zone)
            }
        }
    }

    @Test
    fun postMidnightIshaIsResolvedBeforeTodaysFajrInCountdown() {
        // Dortmund June 21, 2027 NightMiddle: Isha of June 20 is at 01:19 on June 21!
        val june21 = LocalDate.of(2027, 6, 21)
        val settings = HamburgSettings(highLatitudeRule = HighLatitudeRule.NIGHT_MIDDLE)
        val y = api.day(june21.minusDays(1), dortmund, settings)
        val t = api.day(june21, dortmund, settings)
        val tm = api.day(june21.plusDays(1), dortmund, settings)

        // At 00:30 on June 21, the next obligatory prayer must be June 20's Isha (01:19 on June 21),
        // NOT June 21's Fajr (01:32 on June 21)!
        val now = ZonedDateTime.of(june21, LocalTime.of(0, 30), dortmund.zone).toInstant()
        val snap = resolveNextObligatoryPrayer(now, y, t, tm)
        assertNotNull(snap)
        assertEquals(Prayer.ISHA, snap!!.nextPrayer.prayer)
        assertEquals(june21.minusDays(1), snap.sourceDayDate)
        assertEquals(june21, snap.nextPrayer.time?.toLocalDate())
    }

    @Test
    fun offsetsAreAppliedOnceAndImplausibleOrderIsDetected() {
        val date = LocalDate.of(2026, 12, 13)
        val mutableOffsets = mutableMapOf(Prayer.DHUHR to 3, Prayer.IMSAK to -2)
        val settings = HamburgSettings(imsakMinutes = 10, offsets = mutableOffsets)
        // Mutating original map must not affect HamburgSettings
        mutableOffsets[Prayer.DHUHR] = 50

        val base = api.day(date, dortmund)
        val adjusted = api.day(date, dortmund, settings)
        val baseDhuhr = base.times.first { it.prayer == Prayer.DHUHR }.time!!
        val adjDhuhr = adjusted.times.first { it.prayer == Prayer.DHUHR }.time!!
        assertEquals(Duration.ofMinutes(3), Duration.between(baseDhuhr, adjDhuhr))

        // Imsak = Fajr - 10 min (imsakMinutes) + (-2 min offset) = Fajr - 12 min
        val adjFajr = adjusted.times.first { it.prayer == Prayer.FAJR }.time!!
        val adjImsak = adjusted.times.first { it.prayer == Prayer.IMSAK }.time!!
        assertEquals(Duration.ofMinutes(12), Duration.between(adjImsak, adjFajr))

        // Extreme offset inverting Sunset > Maghrib (Sunset 16:21, Maghrib 16:50 -> shift Maghrib -40 min)
        val broken = api.day(
            date,
            dortmund,
            HamburgSettings(offsets = mapOf(Prayer.MAGHRIB to -40))
        )
        val validation = validatePrayerOrder(broken)
        assertFalse(validation.isValid)
        assertTrue(validation.violations.contains(Prayer.SUNSET to Prayer.MAGHRIB))

        // Invalid day must not produce a misleading countdown
        val now = ZonedDateTime.of(date, LocalTime.of(12, 0), dortmund.zone).toInstant()
        assertNull(resolveNextObligatoryPrayer(now, broken, broken, broken))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLatitudeThrows() {
        PrayerLocation(95.0, 7.0, ZoneId.of("UTC"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidOffsetThrows() {
        HamburgSettings(offsets = mapOf(Prayer.FAJR to 90))
    }
}
