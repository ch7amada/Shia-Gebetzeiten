package de.gebetszeiten.hamburg.calculation

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

const val KAABA_LATITUDE = 21.4225
const val KAABA_LONGITUDE = 39.8262
private const val ANTIPODE_LATITUDE = -KAABA_LATITUDE
private const val ANTIPODE_LONGITUDE = KAABA_LONGITUDE - 180.0
private const val EARTH_RADIUS_KM = 6371.0088
private const val AMBIGUITY_RADIUS_KM = 1.0

enum class QiblaStatus {
    VALID,
    AT_KAABA,
    AT_ANTIPODE
}

data class QiblaResult(
    val bearingDegrees: Double?,
    val distanceKm: Double,
    val status: QiblaStatus
)

/**
 * Initial great-circle azimuth from the given geographic coordinates toward the Kaaba
 * (Geographic North = 0°, clockwise).
 */
fun qiblaBearing(latitude: Double, longitude: Double): Double {
    require(latitude.isFinite() && latitude in -90.0..90.0) {
        "Latitude must be finite and in -90..90"
    }
    require(longitude.isFinite() && longitude in -180.0..180.0) {
        "Longitude must be finite and in -180..180"
    }
    val a = Math.toRadians(latitude)
    val b = Math.toRadians(KAABA_LATITUDE)
    val dl = Math.toRadians(KAABA_LONGITUDE - longitude)
    val angle = Math.toDegrees(atan2(sin(dl), cos(a) * tan(b) - sin(a) * cos(dl)))
    return (angle + 360.0) % 360.0
}

object QiblaCalculator {
    fun calculate(latitude: Double, longitude: Double): QiblaResult {
        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be finite and in -90..90"
        }
        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be finite and in -180..180"
        }
        val distToKaaba = haversineDistanceKm(latitude, longitude, KAABA_LATITUDE, KAABA_LONGITUDE)
        if (distToKaaba < AMBIGUITY_RADIUS_KM) {
            return QiblaResult(
                bearingDegrees = null,
                distanceKm = distToKaaba,
                status = QiblaStatus.AT_KAABA
            )
        }
        val distToAntipode = haversineDistanceKm(latitude, longitude, ANTIPODE_LATITUDE, ANTIPODE_LONGITUDE)
        if (distToAntipode < AMBIGUITY_RADIUS_KM) {
            return QiblaResult(
                bearingDegrees = null,
                distanceKm = distToKaaba,
                status = QiblaStatus.AT_ANTIPODE
            )
        }
        return QiblaResult(
            bearingDegrees = qiblaBearing(latitude, longitude),
            distanceKm = distToKaaba,
            status = QiblaStatus.VALID
        )
    }

    private fun haversineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return EARTH_RADIUS_KM * c
    }
}
