package de.gebetszeiten.hamburg.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.NextPrayerSnapshot
import de.gebetszeiten.hamburg.calculation.TimeQuality
import java.time.LocalDate
import java.util.Locale

@Composable
fun NextPrayerCard(
    snapshot: NextPrayerSnapshot?,
    referenceDate: LocalDate,
    isViewingToday: Boolean,
    hasInvalidOffsets: Boolean,
    use24HourFormat: Boolean,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        hasInvalidOffsets -> MaterialTheme.colorScheme.errorContainer
        isViewingToday && snapshot != null -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        hasInvalidOffsets -> MaterialTheme.colorScheme.onErrorContainer
        isViewingToday && snapshot != null -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                hasInvalidOffsets -> {
                    Text(
                        text = stringResource(R.string.offsets_invalid_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.offsets_invalid_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                !isViewingToday -> {
                    Text(
                        text = stringResource(R.string.non_today_banner_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.non_today_banner_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }

                snapshot == null -> {
                    Text(
                        text = stringResource(R.string.next_prayer_unavailable_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.next_prayer_unavailable_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }

                else -> {
                    val prayerLabel = stringResource(prayerNameRes(snapshot.nextPrayer.prayer))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.next_prayer_label, prayerLabel),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (snapshot.nextPrayer.quality == TimeQuality.ADJUSTED) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.quality_adjusted_short),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val formattedTime = formatPrayerTime(snapshot.nextPrayer.time, use24HourFormat, locale)
                    val nextDaySuffix = isNextCalendarDay(snapshot.nextPrayer.time, referenceDate)

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.displayLarge
                            )
                        }
                        if (nextDaySuffix) {
                            Text(
                                text = stringResource(R.string.next_day_tag),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val countdownText = formatCountdown(snapshot.remaining)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.countdown_prefix),
                            style = MaterialTheme.typography.titleMedium,
                            color = contentColor.copy(alpha = 0.85f)
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = countdownText,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PrayerProgress(
                        progress = snapshot.progress,
                        color = contentColor,
                        trackColor = contentColor.copy(alpha = 0.22f)
                    )
                }
            }
        }
    }
}
