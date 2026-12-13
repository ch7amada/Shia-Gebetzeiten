package de.gebetszeiten.hamburg.calculation

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class Prayer { IMSAK, FAJR, SUNRISE, DHUHR, ASR, SUNSET, MAGHRIB, ISHA, MIDNIGHT }

enum class HighLatitudeRule { NIGHT_MIDDLE, ANGLE_BASED, ONE_SEVENTH, NONE }

enum class TimeQuality { ASTRONOMICAL, ADJUSTED, DERIVED, UNAVAILABLE }

data class PrayerLocation(
    val latitude: Double,
    val longitude: Double,
    val zone: ZoneId
) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be finite and in -90..90"
        }
        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be finite and in -180..180"
        }
    }
}

@ConsistentCopyVisibility
data class HamburgSettings private constructor(
    val highLatitudeRule: HighLatitudeRule,
    val asrFactor: Double,
    val imsakMinutes: Int,
    val offsets: Map<Prayer, Int>
) {
    constructor(
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NIGHT_MIDDLE,
        asrFactor: Double = 1.0,
        imsakMinutes: Int = 5,
        offsets: Map<Prayer, Int> = emptyMap(),
        @Suppress("UNUSED_PARAMETER") defensiveCopy: Unit = Unit
    ) : this(
        highLatitudeRule = highLatitudeRule,
        asrFactor = asrFactor,
        imsakMinutes = imsakMinutes,
        offsets = offsets.toMap()
    )

    init {
        require(asrFactor == 1.0 || asrFactor == 2.0) {
            "Asr shadow factor must be 1.0 or 2.0"
        }
        require(imsakMinutes in 0..60) {
            "Imsak minutes must be in 0..60"
        }
        require(offsets.values.all { it in -60..60 }) {
            "Prayer offsets must be in -60..60 minutes"
        }
    }

    fun copySafe(
        highLatitudeRule: HighLatitudeRule = this.highLatitudeRule,
        asrFactor: Double = this.asrFactor,
        imsakMinutes: Int = this.imsakMinutes,
        offsets: Map<Prayer, Int> = this.offsets
    ): HamburgSettings = HamburgSettings(
        highLatitudeRule = highLatitudeRule,
        asrFactor = asrFactor,
        imsakMinutes = imsakMinutes,
        offsets = offsets.toMap()
    )
}

data class PrayerTime(
    val prayer: Prayer,
    val time: ZonedDateTime?,
    val quality: TimeQuality
)

data class PrayerDay(
    val date: LocalDate,
    val location: PrayerLocation,
    val times: List<PrayerTime>
)

// Lokale API: keine Android-Abhängigkeit, kein HTTP.
interface PrayerTimesApi {
    fun day(
        date: LocalDate,
        location: PrayerLocation,
        settings: HamburgSettings = HamburgSettings()
    ): PrayerDay

    fun month(
        month: YearMonth,
        location: PrayerLocation,
        settings: HamburgSettings = HamburgSettings()
    ): List<PrayerDay> =
        (1..month.lengthOfMonth()).map { day(month.atDay(it), location, settings) }
}

class HamburgPrayerCalculator : PrayerTimesApi {
    companion object {
        const val VERSION = "hamburg-compat-v1"
        const val FAJR = 17.7
        const val MAGHRIB = 4.5
        const val ISHA = 15.0
        const val HORIZON = 0.833 // Kompatibilitätsprofil: Höhe = 0 m
    }

    private fun norm(x: Double, period: Double) = x - period * floor(x / period)
    private fun diff(a: Double, b: Double) = norm(b - a, 24.0)
    private fun sinD(x: Double) = sin(Math.toRadians(x))
    private fun cosD(x: Double) = cos(Math.toRadians(x))
    private fun tanD(x: Double) = tan(Math.toRadians(x))
    private fun deg(x: Double) = Math.toDegrees(x)

    private data class Sun(val declination: Double, val equation: Double)

    private fun sun(jd: Double): Sun {
        val d = jd - 2451545.0
        val g = norm(357.529 + 0.98560028 * d, 360.0)
        val q = norm(280.459 + 0.98564736 * d, 360.0)
        val l = norm(q + 1.915 * sinD(g) + 0.020 * sinD(2 * g), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = norm(deg(atan2(cosD(e) * sinD(l), cosD(l))) / 15.0, 24.0)
        return Sun(deg(asin(sinD(e) * sinD(l))), q / 15.0 - ra)
    }

    private fun noon(jd: Double, hour: Double) = norm(12.0 - sun(jd + hour / 24).equation, 24.0)

    private fun event(jd: Double, lat: Double, angle: Double, guess: Double, morning: Boolean): Double {
        val decl = sun(jd + guess / 24).declination
        val denominator = cosD(decl) * cosD(lat)
        if (abs(denominator) < 1e-12) return Double.NaN
        val x = (-sinD(angle) - sinD(decl) * sinD(lat)) / denominator
        if (!x.isFinite() || x < -1.0 - 1e-12 || x > 1.0 + 1e-12) return Double.NaN
        val h = deg(acos(x.coerceIn(-1.0, 1.0))) / 15.0
        return noon(jd, guess) + if (morning) -h else h
    }

    private fun asr(jd: Double, lat: Double, factor: Double, guess: Double): Double {
        val decl = sun(jd + guess / 24).declination
        val a = -deg(atan(1.0 / (factor + tanD(abs(lat - decl)))))
        return event(jd, lat, a, guess, false)
    }

    private fun fraction(rule: HighLatitudeRule, angle: Double) = when (rule) {
        HighLatitudeRule.NIGHT_MIDDLE -> 0.5
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
        HighLatitudeRule.ONE_SEVENTH -> 0.14286
        HighLatitudeRule.NONE -> Double.NaN
    }

    override fun day(date: LocalDate, location: PrayerLocation, settings: HamburgSettings): PrayerDay {
        val lat = location.latitude
        val lon = location.longitude
        val jd = date.toEpochDay() + 2440587.5 - lon / 360.0
        val zoneOffset = date.atTime(3, 0).atZone(location.zone).offset.totalSeconds / 3600.0
        val correction = zoneOffset - lon / 15.0
        // Zwei Durchläufe, entsprechend dem untersuchten Kompatibilitätsprofil.
        var f = 5.0
        var rise = 6.0
        var d = 12.0
        var a = 13.0
        var set = 18.0
        var m = 18.0
        var i = 18.0
        repeat(2) {
            // Fehlgeschlagene Schätzung beim zweiten Durchlauf nicht weiterreichen.
            fun seed(x: Double, fallback: Double) = if (x.isFinite()) x else fallback
            f = event(jd, lat, FAJR, seed(f, 5.0), true)
            rise = event(jd, lat, HORIZON, seed(rise, 6.0), true)
            d = noon(jd, seed(d, 12.0))
            a = asr(jd, lat, settings.asrFactor, seed(a, 13.0))
            set = event(jd, lat, HORIZON, seed(set, 18.0), false)
            m = event(jd, lat, MAGHRIB, seed(m, 18.0), false)
            i = event(jd, lat, ISHA, seed(i, 18.0), false)
        }
        f += correction
        rise += correction
        d += correction
        a += correction
        set += correction
        m += correction
        i += correction
        val quality = mutableMapOf<Prayer, TimeQuality>()
        if (rise.isFinite() && set.isFinite() && settings.highLatitudeRule != HighLatitudeRule.NONE) {
            val night = diff(set, rise) // gleiche Kalendertagswerte, modulo 24 (Legacy)
            fun cap(p: Prayer, x: Double, angle: Double, anchor: Double, morning: Boolean): Double {
                val limit = night * fraction(settings.highLatitudeRule, angle)
                val distance = if (morning) diff(x, anchor) else diff(anchor, x)
                if (!x.isFinite() || distance > limit) {
                    quality[p] = TimeQuality.ADJUSTED
                    return anchor + if (morning) -limit else limit
                }
                return x
            }
            f = cap(Prayer.FAJR, f, FAJR, rise, true)
            m = cap(Prayer.MAGHRIB, m, MAGHRIB, set, false)
            i = cap(Prayer.ISHA, i, ISHA, set, false)
        }
        val imsak = f - settings.imsakMinutes / 60.0
        val midnight = if (set.isFinite() && f.isFinite()) set + diff(set, f) / 2.0 else Double.NaN
        val raw = listOf(imsak, f, rise, d, a, set, m, i, midnight)
        // Keine Modulo-24-Rundung: der Kalendertag nach Mitternacht bleibt erhalten.
        // Offset wird wie beim Legacy-Verfahren erst nach Ableitung der Zeiten addiert.
        val times = Prayer.entries.mapIndexed { index, p ->
            val hour = raw[index] + (settings.offsets[p] ?: 0) / 60.0
            if (!hour.isFinite()) {
                PrayerTime(p, null, TimeQuality.UNAVAILABLE)
            } else {
                val minutes = floor(hour * 60.0 + 0.5).toLong()
                val local = date.atStartOfDay().plusMinutes(minutes)
                // Bei DST-Lücke die berechnete Zeit nicht stillschweigend verschieben.
                val validOffsets = location.zone.rules.getValidOffsets(local)
                val chosen = validOffsets.firstOrNull { it.totalSeconds / 3600.0 == zoneOffset }
                    ?: validOffsets.firstOrNull()
                val time = chosen?.let { ZonedDateTime.ofLocal(local, location.zone, it) }
                val q = if (time == null) {
                    TimeQuality.UNAVAILABLE
                } else {
                    quality[p] ?: if (p == Prayer.IMSAK || p == Prayer.MIDNIGHT) {
                        TimeQuality.DERIVED
                    } else {
                        TimeQuality.ASTRONOMICAL
                    }
                }
                PrayerTime(p, time, q)
            }
        }
        return PrayerDay(date, location, times)
    }
}
