package de.gebetszeiten.hamburg.location

import de.gebetszeiten.hamburg.calculation.PrayerLocation
import java.time.ZoneId
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class OfflineCity(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String
) {
    fun toPrayerLocation(): PrayerLocation =
        PrayerLocation(latitude = latitude, longitude = longitude, zone = ZoneId.of(zoneId))
}

/**
 * Curated offline city catalog with geographic coordinates and IANA time zones.
 * Enables fully offline location selection without any remote geocoder.
 */
object OfflineCityCatalog {
    val cities: List<OfflineCity> = listOf(
        // Germany
        OfflineCity("de-dortmund", "Dortmund", "Germany", 51.5136, 7.4653, "Europe/Berlin"),
        OfflineCity("de-hamburg", "Hamburg", "Germany", 53.5511, 9.9937, "Europe/Berlin"),
        OfflineCity("de-berlin", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        OfflineCity("de-munich", "München", "Germany", 48.1351, 11.5820, "Europe/Berlin"),
        OfflineCity("de-cologne", "Köln", "Germany", 50.9375, 6.9603, "Europe/Berlin"),
        OfflineCity("de-frankfurt", "Frankfurt am Main", "Germany", 50.1109, 8.6821, "Europe/Berlin"),
        OfflineCity("de-stuttgart", "Stuttgart", "Germany", 48.7758, 9.1829, "Europe/Berlin"),
        OfflineCity("de-dusseldorf", "Düsseldorf", "Germany", 51.2277, 6.7735, "Europe/Berlin"),
        OfflineCity("de-essen", "Essen", "Germany", 51.4556, 7.0116, "Europe/Berlin"),
        OfflineCity("de-bochum", "Bochum", "Germany", 51.4818, 7.2162, "Europe/Berlin"),
        OfflineCity("de-duisburg", "Duisburg", "Germany", 51.4344, 6.7623, "Europe/Berlin"),
        OfflineCity("de-wuppertal", "Wuppertal", "Germany", 51.2562, 7.1508, "Europe/Berlin"),
        OfflineCity("de-bonn", "Bonn", "Germany", 50.7374, 7.0982, "Europe/Berlin"),
        OfflineCity("de-aachen", "Aachen", "Germany", 50.7753, 6.0839, "Europe/Berlin"),
        OfflineCity("de-munster", "Münster", "Germany", 51.9607, 7.6261, "Europe/Berlin"),
        OfflineCity("de-bielefeld", "Bielefeld", "Germany", 52.0302, 8.5325, "Europe/Berlin"),
        OfflineCity("de-hanover", "Hannover", "Germany", 52.3759, 9.7320, "Europe/Berlin"),
        OfflineCity("de-bremen", "Bremen", "Germany", 53.0793, 8.8017, "Europe/Berlin"),
        OfflineCity("de-leipzig", "Leipzig", "Germany", 51.3397, 12.3731, "Europe/Berlin"),
        OfflineCity("de-dresden", "Dresden", "Germany", 51.0504, 13.7373, "Europe/Berlin"),
        OfflineCity("de-nuremberg", "Nürnberg", "Germany", 49.4521, 11.0767, "Europe/Berlin"),
        OfflineCity("de-mannheim", "Mannheim", "Germany", 49.4875, 8.4660, "Europe/Berlin"),
        OfflineCity("de-karlsruhe", "Karlsruhe", "Germany", 49.0069, 8.4037, "Europe/Berlin"),
        OfflineCity("de-freiburg", "Freiburg im Breisgau", "Germany", 47.9990, 7.8421, "Europe/Berlin"),
        OfflineCity("de-kiel", "Kiel", "Germany", 54.3233, 10.1228, "Europe/Berlin"),

        // Austria & Switzerland
        OfflineCity("at-vienna", "Wien", "Austria", 48.2082, 16.3738, "Europe/Vienna"),
        OfflineCity("at-graz", "Graz", "Austria", 47.0707, 15.4395, "Europe/Vienna"),
        OfflineCity("at-linz", "Linz", "Austria", 48.3069, 14.2858, "Europe/Vienna"),
        OfflineCity("ch-zurich", "Zürich", "Switzerland", 47.3769, 8.5417, "Europe/Zurich"),
        OfflineCity("ch-geneva", "Genf", "Switzerland", 46.2044, 6.1432, "Europe/Zurich"),
        OfflineCity("ch-basel", "Basel", "Switzerland", 47.5596, 7.5886, "Europe/Zurich"),
        OfflineCity("ch-bern", "Bern", "Switzerland", 46.9480, 7.4474, "Europe/Zurich"),

        // Rest of Europe
        OfflineCity("nl-amsterdam", "Amsterdam", "Netherlands", 52.3676, 4.9041, "Europe/Amsterdam"),
        OfflineCity("nl-rotterdam", "Rotterdam", "Netherlands", 51.9244, 4.4777, "Europe/Amsterdam"),
        OfflineCity("be-brussels", "Brüssel", "Belgium", 50.8503, 4.3517, "Europe/Brussels"),
        OfflineCity("fr-paris", "Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        OfflineCity("gb-london", "London", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
        OfflineCity("gb-birmingham", "Birmingham", "United Kingdom", 52.4862, -1.8904, "Europe/London"),
        OfflineCity("se-stockholm", "Stockholm", "Sweden", 59.3293, 18.0686, "Europe/Stockholm"),
        OfflineCity("se-malmo", "Malmö", "Sweden", 55.6050, 13.0038, "Europe/Stockholm"),
        OfflineCity("dk-copenhagen", "Kopenhagen", "Denmark", 55.6761, 12.5683, "Europe/Copenhagen"),
        OfflineCity("no-oslo", "Oslo", "Norway", 59.9139, 10.7522, "Europe/Oslo"),
        OfflineCity("it-rome", "Rom", "Italy", 41.9028, 12.4964, "Europe/Rome"),
        OfflineCity("es-madrid", "Madrid", "Spain", 40.4168, -3.7038, "Europe/Madrid"),
        OfflineCity("tr-istanbul", "Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),

        // Middle East & North Africa
        OfflineCity("iq-najaf", "Najaf", "Iraq", 31.9964, 44.3148, "Asia/Baghdad"),
        OfflineCity("iq-karbala", "Karbala", "Iraq", 32.6160, 44.0249, "Asia/Baghdad"),
        OfflineCity("iq-baghdad", "Baghdad", "Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
        OfflineCity("ir-qom", "Qom", "Iran", 34.6416, 50.8746, "Asia/Tehran"),
        OfflineCity("ir-mashhad", "Mashhad", "Iran", 36.2605, 59.6168, "Asia/Tehran"),
        OfflineCity("ir-tehran", "Tehran", "Iran", 35.6892, 51.3890, "Asia/Tehran"),
        OfflineCity("lb-beirut", "Beirut", "Lebanon", 33.8938, 35.5018, "Asia/Beirut"),
        OfflineCity("sa-mecca", "Mecca", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        OfflineCity("sa-medina", "Medina", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        OfflineCity("ae-dubai", "Dubai", "United Arab Emirates", 25.2048, 55.2708, "Asia/Dubai"),
        OfflineCity("eg-cairo", "Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        OfflineCity("ma-casablanca", "Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),

        // Americas, Asia, Oceania
        OfflineCity("us-dearborn", "Dearborn", "United States", 42.3223, -83.1763, "America/Detroit"),
        OfflineCity("us-newyork", "New York", "United States", 40.7128, -74.0060, "America/New_York"),
        OfflineCity("us-losangeles", "Los Angeles", "United States", 34.0522, -118.2437, "America/Los_Angeles"),
        OfflineCity("ca-toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        OfflineCity("pk-karachi", "Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        OfflineCity("in-mumbai", "Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        OfflineCity("my-kualalumpur", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        OfflineCity("id-jakarta", "Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        OfflineCity("au-sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        OfflineCity("jp-tokyo", "Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo")
    )

    fun search(query: String): List<OfflineCity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return cities
        val lower = trimmed.lowercase()
        return cities.filter {
            it.name.lowercase().contains(lower) ||
                it.country.lowercase().contains(lower) ||
                it.zoneId.lowercase().contains(lower)
        }
    }

    /**
     * Finds the nearest catalog city within [maxDistanceKm] to suggest a city name and IANA zone
     * for GPS coordinates without requiring any network geocoder.
     */
    fun findNearest(latitude: Double, longitude: Double, maxDistanceKm: Double = 150.0): OfflineCity? {
        return cities
            .map { it to distanceKm(latitude, longitude, it.latitude, it.longitude) }
            .filter { it.second <= maxDistanceKm }
            .minByOrNull { it.second }
            ?.first
    }

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return 6371.0088 * c
    }
}
