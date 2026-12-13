package de.gebetszeiten.hamburg.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.gebetszeiten.hamburg.calculation.PrayerLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.ZoneId

private val Context.locationDataStore: DataStore<Preferences> by preferencesDataStore(name = "gebetszeiten_location")

data class SavedLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String,
    val isCustom: Boolean = false
) {
    val displayTitle: String
        get() = if (country.isNotBlank()) "$name, $country" else name

    fun toPrayerLocation(): PrayerLocation =
        PrayerLocation(latitude = latitude, longitude = longitude, zone = ZoneId.of(zoneId))
}

interface LocationStore {
    val locationFlow: Flow<SavedLocation?>
    suspend fun saveLocation(location: SavedLocation)
}

class LocationRepository(private val context: Context) : LocationStore {

    private object Keys {
        val NAME = stringPreferencesKey("location_name")
        val COUNTRY = stringPreferencesKey("location_country")
        val LATITUDE = doublePreferencesKey("location_lat")
        val LONGITUDE = doublePreferencesKey("location_lon")
        val ZONE_ID = stringPreferencesKey("location_zone")
        val IS_CUSTOM = booleanPreferencesKey("location_custom")
    }

    override val locationFlow: Flow<SavedLocation?> = context.locationDataStore.data.map { prefs ->
        val lat = prefs[Keys.LATITUDE] ?: return@map null
        val lon = prefs[Keys.LONGITUDE] ?: return@map null
        val zone = prefs[Keys.ZONE_ID] ?: return@map null
        val name = prefs[Keys.NAME] ?: return@map null
        val validZone = runCatching { ZoneId.of(zone) }.isSuccess
        if (!validZone || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
            return@map null
        }
        SavedLocation(
            name = name,
            country = prefs[Keys.COUNTRY].orEmpty(),
            latitude = lat,
            longitude = lon,
            zoneId = zone,
            isCustom = prefs[Keys.IS_CUSTOM] ?: false
        )
    }

    override suspend fun saveLocation(location: SavedLocation) {
        // Validate via PrayerLocation constructor before persisting
        location.toPrayerLocation()
        context.locationDataStore.edit { prefs ->
            prefs[Keys.NAME] = location.name.trim()
            prefs[Keys.COUNTRY] = location.country.trim()
            prefs[Keys.LATITUDE] = location.latitude
            prefs[Keys.LONGITUDE] = location.longitude
            prefs[Keys.ZONE_ID] = location.zoneId
            prefs[Keys.IS_CUSTOM] = location.isCustom
        }
    }
}
