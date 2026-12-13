package de.gebetszeiten.hamburg.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.OBLIGATORY_PRAYERS
import de.gebetszeiten.hamburg.calculation.Prayer
import de.gebetszeiten.hamburg.calculation.PrayerTime
import de.gebetszeiten.hamburg.calculation.TimeQuality
import java.time.LocalDate
import java.util.Locale

@Composable
fun PrayerRow(
    prayerTime: PrayerTime,
    referenceDate: LocalDate,
    isHighlighted: Boolean,
    use24HourFormat: Boolean,
    locale: Locale,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val isObligatory = prayerTime.prayer in OBLIGATORY_PRAYERS
    val containerColor = when {
        isHighlighted -> MaterialTheme.colorScheme.secondaryContainer
        isObligatory -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val contentColor = when {
        isHighlighted -> MaterialTheme.colorScheme.onSecondaryContainer
        isObligatory -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val formattedTime = formatPrayerTime(prayerTime.time, use24HourFormat, locale)
    val nextDay = isNextCalendarDay(prayerTime.time, referenceDate)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = shape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isHighlighted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (isHighlighted) {
                    MaterialTheme.colorScheme.onPrimary
                } else if (isObligatory) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            ) {
                Icon(
                    imageVector = prayerIcon(prayerTime.prayer),
                    contentDescription = null,
                    modifier = Modifier
                        .size(44.dp)
                        .padding(11.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(prayerNameRes(prayerTime.prayer)),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isHighlighted || isObligatory) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                    if (isHighlighted) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = stringResource(R.string.badge_next),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (prayerTime.quality == TimeQuality.ADJUSTED) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.quality_adjusted_short),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (prayerTime.quality == TimeQuality.UNAVAILABLE) {
                    Text(
                        text = stringResource(R.string.time_unavailable_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (nextDay) {
                    Text(
                        text = stringResource(R.string.next_day_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formattedTime,
                        style = if (isHighlighted) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isObligatory) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }
    }
}

fun prayerIcon(prayer: Prayer): ImageVector = when (prayer) {
    Prayer.IMSAK -> Icons.Rounded.Bedtime
    Prayer.FAJR -> Icons.Rounded.NightsStay
    Prayer.SUNRISE -> Icons.Rounded.WbTwilight
    Prayer.DHUHR -> Icons.Rounded.WbSunny
    Prayer.ASR -> Icons.Rounded.LightMode
    Prayer.SUNSET -> Icons.Rounded.WbTwilight
    Prayer.MAGHRIB -> Icons.Rounded.Brightness3
    Prayer.ISHA -> Icons.Rounded.DarkMode
    Prayer.MIDNIGHT -> Icons.Rounded.Bedtime
}
