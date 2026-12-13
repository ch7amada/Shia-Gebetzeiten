package de.gebetszeiten.hamburg.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.NextPrayerSnapshot
import de.gebetszeiten.hamburg.calculation.TimeQuality
import de.gebetszeiten.hamburg.ui.theme.HeroShape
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
        isViewingToday && snapshot != null -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        hasInvalidOffsets -> MaterialTheme.colorScheme.onErrorContainer
        isViewingToday && snapshot != null -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = HeroShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isViewingToday && snapshot != null && !hasInvalidOffsets) {
                Icon(
                    imageVector = prayerIcon(snapshot.nextPrayer.prayer),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 18.dp, end = 18.dp)
                        .size(148.dp)
                        .alpha(0.08f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.Start
            ) {
                when {
                    hasInvalidOffsets -> {
                        Text(
                            text = stringResource(R.string.offsets_invalid_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.offsets_invalid_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor.copy(alpha = 0.82f)
                        )
                    }

                    !isViewingToday -> {
                        Text(
                            text = stringResource(R.string.non_today_banner_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.non_today_banner_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor.copy(alpha = 0.82f)
                        )
                    }

                    snapshot == null -> {
                        Text(
                            text = stringResource(R.string.next_prayer_unavailable_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.next_prayer_unavailable_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor.copy(alpha = 0.82f)
                        )
                    }

                    else -> {
                        val prayerLabel = stringResource(prayerNameRes(snapshot.nextPrayer.prayer))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = contentColor.copy(alpha = 0.14f),
                                contentColor = contentColor
                            ) {
                                Icon(
                                    imageVector = prayerIcon(snapshot.nextPrayer.prayer),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(12.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.next_prayer_label, prayerLabel),
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        val formattedTime = formatPrayerTime(snapshot.nextPrayer.time, use24HourFormat, locale)
                        val nextDaySuffix = isNextCalendarDay(snapshot.nextPrayer.time, referenceDate)

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = formattedTime,
                                    style = if (use24HourFormat && !nextDaySuffix) {
                                        MaterialTheme.typography.displayLarge
                                    } else {
                                        MaterialTheme.typography.displayMedium
                                    }
                                )
                            }
                            if (nextDaySuffix) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = contentColor.copy(alpha = 0.14f),
                                    contentColor = contentColor,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.next_day_tag),
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = contentColor.copy(alpha = 0.14f),
                            contentColor = contentColor
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.countdown_prefix),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = contentColor.copy(alpha = 0.82f)
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = formatCountdown(snapshot.remaining),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        PrayerProgress(
                            progress = snapshot.progress,
                            color = contentColor,
                            trackColor = contentColor.copy(alpha = 0.24f)
                        )
                    }
                }
            }
        }
    }
}
