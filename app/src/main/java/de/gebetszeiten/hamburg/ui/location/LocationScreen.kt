package de.gebetszeiten.hamburg.ui.location

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.ui.theme.SegmentedListShapes
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(
    viewModel: LocationViewModel,
    isInitialSetup: Boolean,
    onNavigateBack: () -> Unit,
    onLocationSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val customDefaultLabel = stringResource(R.string.location_custom_default_name)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            viewModel.fetchDeviceLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (isInitialSetup) R.string.location_setup_title else R.string.location_title
                        )
                    )
                },
                navigationIcon = {
                    if (!isInitialSetup) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_navigate_back)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isInitialSetup) {
                    Text(
                        text = stringResource(R.string.location_setup_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Optional device GPS action (only triggered on explicit user tap)
                FilledTonalButton(
                    onClick = {
                        if (viewModel.hasLocationPermission()) {
                            viewModel.fetchDeviceLocation()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = state.gpsStatus != GpsStatus.LOADING,
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 48.dp)
                ) {
                    if (state.gpsStatus == GpsStatus.LOADING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = stringResource(R.string.action_use_current_location))
                }

                when (state.gpsStatus) {
                    GpsStatus.SUCCESS_CONFIRM_TIMEZONE -> {
                        GpsStatusBanner(
                            text = stringResource(R.string.gps_confirm_timezone_hint),
                            isError = false
                        )
                    }
                    GpsStatus.PERMISSION_DENIED -> {
                        GpsStatusBanner(
                            text = stringResource(R.string.gps_permission_denied),
                            isError = true
                        )
                    }
                    GpsStatus.PROVIDERS_DISABLED -> {
                        GpsStatusBanner(
                            text = stringResource(R.string.gps_providers_disabled),
                            isError = true
                        )
                    }
                    GpsStatus.TIMEOUT -> {
                        GpsStatusBanner(
                            text = stringResource(R.string.gps_timeout),
                            isError = true
                        )
                    }
                    else -> Unit
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.mode == LocationInputMode.CATALOG,
                        onClick = { viewModel.setMode(LocationInputMode.CATALOG) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text(text = stringResource(R.string.location_tab_cities))
                    }
                    SegmentedButton(
                        selected = state.mode == LocationInputMode.MANUAL,
                        onClick = { viewModel.setMode(LocationInputMode.MANUAL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text(text = stringResource(R.string.location_tab_manual))
                    }
                }

                if (state.mode == LocationInputMode.CATALOG) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                        },
                        label = { Text(text = stringResource(R.string.location_search_hint)) },
                        shape = RoundedCornerShape(16.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        itemsIndexed(
                            items = state.filteredCities,
                            key = { _, city -> city.id }
                        ) { index, city ->
                            val isSelected = state.currentLocation?.let {
                                it.name == city.name && it.zoneId == city.zoneId && !it.isCustom
                            } == true

                            Surface(
                                onClick = { viewModel.selectCatalogCity(city, onLocationSaved) },
                                shape = SegmentedListShapes.forIndex(index, state.filteredCities.size),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                contentColor = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .sizeIn(minHeight = 56.dp)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${city.name}, ${city.country}",
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "%.2f°, %.2f° · %s",
                                                city.latitude,
                                                city.longitude,
                                                city.zoneId
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.manualName,
                            onValueChange = viewModel::onManualNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(text = stringResource(R.string.location_field_name)) },
                            shape = RoundedCornerShape(16.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = state.manualLat,
                                onValueChange = viewModel::onManualLatChange,
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text(text = stringResource(R.string.location_field_lat)) },
                                placeholder = { Text("51.5136") },
                                isError = state.manualError == "LAT",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp)
                            )
                            OutlinedTextField(
                                value = state.manualLon,
                                onValueChange = viewModel::onManualLonChange,
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text(text = stringResource(R.string.location_field_lon)) },
                                placeholder = { Text("7.4653") },
                                isError = state.manualError == "LON",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        if (state.manualError != null) {
                            val errorRes = when (state.manualError) {
                                "LAT" -> R.string.location_error_lat
                                "LON" -> R.string.location_error_lon
                                else -> R.string.location_error_zone
                            }
                            Text(
                                text = stringResource(errorRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Text(
                            text = stringResource(R.string.location_selected_zone, state.manualZoneId),
                            style = MaterialTheme.typography.titleSmall
                        )

                        OutlinedTextField(
                            value = state.zoneSearchQuery,
                            onValueChange = viewModel::onZoneSearchChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                            },
                            label = { Text(text = stringResource(R.string.location_zone_search_hint)) },
                            shape = RoundedCornerShape(16.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            state.filteredZoneIds.take(12).forEachIndexed { idx, zoneId ->
                                val selected = zoneId == state.manualZoneId
                                Surface(
                                    onClick = { viewModel.onManualZoneSelected(zoneId) },
                                    shape = SegmentedListShapes.forIndex(
                                        idx,
                                        state.filteredZoneIds.take(12).size
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .sizeIn(minHeight = 48.dp)
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = zoneId, style = MaterialTheme.typography.bodyMedium)
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                viewModel.saveManualLocation(customDefaultLabel, onLocationSaved)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                        ) {
                            Text(text = stringResource(R.string.action_save_location))
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsStatusBanner(text: String, isError: Boolean) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        },
        contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onTertiaryContainer
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(12.dp)
        )
    }
}
