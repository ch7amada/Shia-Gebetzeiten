package de.gebetszeiten.hamburg.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class DeviceCoordinates(
    val latitude: Double,
    val longitude: Double
)

sealed interface LocationFetchResult {
    data class Success(val coordinates: DeviceCoordinates) : LocationFetchResult
    data object PermissionDenied : LocationFetchResult
    data object ProvidersDisabled : LocationFetchResult
    data object Timeout : LocationFetchResult
}

/**
 * Pure Android LocationManager provider (no Play Services, works offline with GNSS).
 * Never requests background location and only runs on explicit user action.
 */
class LocationProvider(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentCoordinates(timeoutMs: Long = 15_000L): LocationFetchResult {
        if (!hasLocationPermission()) return LocationFetchResult.PermissionDenied

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationFetchResult.ProvidersDisabled

        val enabledProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                manager.isProviderEnabled(LocationManager.FUSED_PROVIDER)
            ) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }

        if (enabledProviders.isEmpty()) {
            return LocationFetchResult.ProvidersDisabled
        }

        val fresh = withTimeoutOrNull(timeoutMs) {
            requestSingleFix(manager, enabledProviders.first())
        }
        if (fresh != null) {
            return LocationFetchResult.Success(
                DeviceCoordinates(latitude = fresh.latitude, longitude = fresh.longitude)
            )
        }

        // Fall back to most recent last known location if a fresh GNSS fix timed out indoors
        val lastKnown = enabledProviders
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }

        return if (lastKnown != null) {
            LocationFetchResult.Success(
                DeviceCoordinates(latitude = lastKnown.latitude, longitude = lastKnown.longitude)
            )
        } else {
            LocationFetchResult.Timeout
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }

                override fun onProviderDisabled(provider: String) = Unit
                override fun onProviderEnabled(provider: String) = Unit
            }
            cont.invokeOnCancellation { manager.removeUpdates(listener) }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                manager.removeUpdates(listener)
                if (cont.isActive) cont.resume(null)
            }
        }
    }
}
