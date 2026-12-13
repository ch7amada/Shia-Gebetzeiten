package de.gebetszeiten.hamburg.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.gebetszeiten.hamburg.data.LocationStore
import de.gebetszeiten.hamburg.data.SavedLocation
import de.gebetszeiten.hamburg.location.LocationFetchResult
import de.gebetszeiten.hamburg.location.LocationProvider
import de.gebetszeiten.hamburg.location.OfflineCity
import de.gebetszeiten.hamburg.location.OfflineCityCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.util.Locale

enum class LocationInputMode { CATALOG, MANUAL }

enum class GpsStatus {
    IDLE,
    LOADING,
    SUCCESS_CONFIRM_TIMEZONE,
    PERMISSION_DENIED,
    PROVIDERS_DISABLED,
    TIMEOUT
}

data class LocationUiState(
    val currentLocation: SavedLocation? = null,
    val mode: LocationInputMode = LocationInputMode.CATALOG,
    val searchQuery: String = "",
    val filteredCities: List<OfflineCity> = OfflineCityCatalog.cities,
    val manualName: String = "",
    val manualLat: String = "",
    val manualLon: String = "",
    val manualZoneId: String = ZoneId.systemDefault().id,
    val zoneSearchQuery: String = "",
    val filteredZoneIds: List<String> = emptyList(),
    val manualError: String? = null,
    val gpsStatus: GpsStatus = GpsStatus.IDLE
)

class LocationViewModel(
    private val locationStore: LocationStore,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val allZoneIds: List<String> = ZoneId.getAvailableZoneIds()
        .filterNot { it.startsWith("Etc/") || it.startsWith("SystemV/") }
        .sorted()

    private val modeFlow = MutableStateFlow(LocationInputMode.CATALOG)
    private val searchQueryFlow = MutableStateFlow("")
    private val manualNameFlow = MutableStateFlow("")
    private val manualLatFlow = MutableStateFlow("")
    private val manualLonFlow = MutableStateFlow("")
    private val manualZoneFlow = MutableStateFlow(ZoneId.systemDefault().id)
    private val zoneSearchFlow = MutableStateFlow("")
    private val manualErrorFlow = MutableStateFlow<String?>(null)
    private val gpsStatusFlow = MutableStateFlow(GpsStatus.IDLE)

    private val manualFormFlow = combine(
        manualNameFlow,
        manualLatFlow,
        manualLonFlow,
        manualZoneFlow,
        zoneSearchFlow
    ) { name, lat, lon, zone, zoneQuery ->
        ManualFormState(name, lat, lon, zone, zoneQuery)
    }

    private data class ManualFormState(
        val name: String,
        val lat: String,
        val lon: String,
        val zone: String,
        val zoneQuery: String
    )

    val uiState: StateFlow<LocationUiState> = combine(
        locationStore.locationFlow,
        modeFlow,
        searchQueryFlow,
        manualFormFlow,
        combine(manualErrorFlow, gpsStatusFlow) { err, gps -> err to gps }
    ) { saved, mode, query, form, (err, gps) ->
        val zones = if (form.zoneQuery.isBlank()) {
            allZoneIds.take(40)
        } else {
            val q = form.zoneQuery.trim().lowercase()
            allZoneIds.filter { it.lowercase().contains(q) }.take(40)
        }
        LocationUiState(
            currentLocation = saved,
            mode = mode,
            searchQuery = query,
            filteredCities = OfflineCityCatalog.search(query),
            manualName = form.name,
            manualLat = form.lat,
            manualLon = form.lon,
            manualZoneId = form.zone,
            zoneSearchQuery = form.zoneQuery,
            filteredZoneIds = zones,
            manualError = err,
            gpsStatus = gps
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LocationUiState(filteredZoneIds = allZoneIds.take(40))
    )

    fun setMode(mode: LocationInputMode) {
        modeFlow.value = mode
        manualErrorFlow.value = null
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun onManualNameChange(value: String) {
        manualNameFlow.value = value
        manualErrorFlow.value = null
    }

    fun onManualLatChange(value: String) {
        manualLatFlow.value = value
        manualErrorFlow.value = null
    }

    fun onManualLonChange(value: String) {
        manualLonFlow.value = value
        manualErrorFlow.value = null
    }

    fun onZoneSearchChange(value: String) {
        zoneSearchFlow.value = value
    }

    fun onManualZoneSelected(zoneId: String) {
        manualZoneFlow.value = zoneId
        manualErrorFlow.value = null
    }

    fun selectCatalogCity(city: OfflineCity, onSaved: () -> Unit) {
        viewModelScope.launch {
            locationStore.saveLocation(
                SavedLocation(
                    name = city.name,
                    country = city.country,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    zoneId = city.zoneId,
                    isCustom = false
                )
            )
            onSaved()
        }
    }

    fun saveManualLocation(defaultCustomLabel: String, onSaved: () -> Unit) {
        val lat = manualLatFlow.value.trim().replace(',', '.').toDoubleOrNull()
        val lon = manualLonFlow.value.trim().replace(',', '.').toDoubleOrNull()
        val zone = manualZoneFlow.value.trim()

        if (lat == null || !lat.isFinite() || lat !in -90.0..90.0) {
            manualErrorFlow.value = "LAT"
            return
        }
        if (lon == null || !lon.isFinite() || lon !in -180.0..180.0) {
            manualErrorFlow.value = "LON"
            return
        }
        if (runCatching { ZoneId.of(zone) }.isFailure) {
            manualErrorFlow.value = "ZONE"
            return
        }

        val name = manualNameFlow.value.trim().ifEmpty { defaultCustomLabel }
        viewModelScope.launch {
            locationStore.saveLocation(
                SavedLocation(
                    name = name,
                    country = "",
                    latitude = lat,
                    longitude = lon,
                    zoneId = zone,
                    isCustom = true
                )
            )
            onSaved()
        }
    }

    fun hasLocationPermission(): Boolean = locationProvider.hasLocationPermission()

    fun onLocationPermissionDenied() {
        gpsStatusFlow.value = GpsStatus.PERMISSION_DENIED
    }

    fun fetchDeviceLocation() {
        viewModelScope.launch {
            gpsStatusFlow.value = GpsStatus.LOADING
            when (val result = locationProvider.fetchCurrentCoordinates()) {
                is LocationFetchResult.Success -> {
                    val coords = result.coordinates
                    val nearest = OfflineCityCatalog.findNearest(coords.latitude, coords.longitude)
                    manualLatFlow.value = String.format(Locale.US, "%.4f", coords.latitude)
                    manualLonFlow.value = String.format(Locale.US, "%.4f", coords.longitude)
                    if (nearest != null) {
                        manualNameFlow.value = nearest.name
                        manualZoneFlow.value = nearest.zoneId
                    } else {
                        manualNameFlow.value = ""
                        manualZoneFlow.value = ZoneId.systemDefault().id
                    }
                    modeFlow.value = LocationInputMode.MANUAL
                    gpsStatusFlow.value = GpsStatus.SUCCESS_CONFIRM_TIMEZONE
                }
                LocationFetchResult.PermissionDenied -> {
                    gpsStatusFlow.value = GpsStatus.PERMISSION_DENIED
                }
                LocationFetchResult.ProvidersDisabled -> {
                    gpsStatusFlow.value = GpsStatus.PROVIDERS_DISABLED
                }
                LocationFetchResult.Timeout -> {
                    gpsStatusFlow.value = GpsStatus.TIMEOUT
                }
            }
        }
    }
}
