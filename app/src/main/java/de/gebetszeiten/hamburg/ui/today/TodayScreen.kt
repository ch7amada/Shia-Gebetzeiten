package de.gebetszeiten.hamburg.ui.today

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.ui.components.DateSelector
import de.gebetszeiten.hamburg.ui.components.NextPrayerCard
import de.gebetszeiten.hamburg.ui.components.PrayerRow
import de.gebetszeiten.hamburg.ui.components.highLatitudeRuleNameRes
import de.gebetszeiten.hamburg.ui.theme.SegmentedListShapes
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Keep the 1-second countdown ticker active ONLY while the screen is started/visible.
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setTickerActive(true)
                Lifecycle.Event.ON_RESUME -> viewModel.refreshNow()
                Lifecycle.Event.ON_STOP -> viewModel.setTickerActive(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            viewModel.setTickerActive(true)
        }
        onDispose {
            viewModel.setTickerActive(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val locale: Locale = LocalLocale.current.platformLocale

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.location == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_location_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_location_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(onClick = onOpenLocation) {
                        Text(text = stringResource(R.string.action_choose_location))
                    }
                }
            }

            else -> {
                val location = state.location!!
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Surface(
                                    onClick = onOpenLocation,
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.sizeIn(minHeight = 48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = location.displayTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDropDown,
                                            contentDescription = stringResource(R.string.cd_change_location),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "hero_card") {
                        NextPrayerCard(
                            snapshot = state.nextPrayer,
                            referenceDate = state.selectedDate,
                            isViewingToday = state.isViewingToday,
                            hasInvalidOffsets = state.hasInvalidOffsets,
                            use24HourFormat = state.use24HourFormat,
                            locale = locale
                        )
                    }

                    item(key = "date_selector") {
                        DateSelector(
                            selectedDate = state.selectedDate,
                            isToday = state.isViewingToday,
                            locale = locale,
                            onPreviousDay = viewModel::previousDay,
                            onToday = viewModel::resetToToday,
                            onNextDay = viewModel::nextDay
                        )
                    }

                    item(key = "method_subtitle") {
                        val ruleLabel = stringResource(highLatitudeRuleNameRes(state.activeHighLatitudeRule))
                        Text(
                            text = stringResource(
                                R.string.today_method_status,
                                ruleLabel,
                                location.zoneId
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    item(key = "prayer_list") {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            state.times.forEachIndexed { index, prayerTime ->
                                val isHighlighted = state.isViewingToday &&
                                    state.nextPrayer?.nextPrayer?.prayer == prayerTime.prayer &&
                                    state.nextPrayer?.sourceDayDate == state.selectedDate
                                val shape = if (isHighlighted) {
                                    SegmentedListShapes.Active
                                } else {
                                    SegmentedListShapes.forIndex(index, state.times.size)
                                }

                                PrayerRow(
                                    prayerTime = prayerTime,
                                    referenceDate = state.selectedDate,
                                    isHighlighted = isHighlighted,
                                    use24HourFormat = state.use24HourFormat,
                                    locale = locale,
                                    shape = shape
                                )
                            }
                        }
                    }

                    if (state.hasAdjustedTimes || state.hasUnavailableTimes || state.hasManualOffsets) {
                        item(key = "quality_notes") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (state.hasAdjustedTimes) {
                                            Text(
                                                text = stringResource(R.string.legend_adjusted),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (state.hasUnavailableTimes) {
                                            Text(
                                                text = stringResource(R.string.legend_unavailable),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (state.hasManualOffsets) {
                                            Text(
                                                text = stringResource(R.string.legend_manual_offsets),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "bottom_pad") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
