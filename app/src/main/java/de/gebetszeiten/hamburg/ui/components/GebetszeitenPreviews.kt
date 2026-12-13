package de.gebetszeiten.hamburg.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.calculation.PrayerLocation
import de.gebetszeiten.hamburg.calculation.resolveNextObligatoryPrayer
import de.gebetszeiten.hamburg.data.ThemeMode
import de.gebetszeiten.hamburg.ui.theme.GebetszeitenTheme
import de.gebetszeiten.hamburg.ui.theme.SegmentedListShapes
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

@Composable
private fun PreviewTodaySample(
    themeMode: ThemeMode,
    locale: Locale
) {
    val calc = HamburgPrayerCalculator()
    val zone = ZoneId.of("Europe/Berlin")
    val loc = PrayerLocation(51.5136, 7.4653, zone)
    val date = LocalDate.of(2026, 12, 13)
    val yesterday = calc.day(date.minusDays(1), loc)
    val today = calc.day(date, loc)
    val tomorrow = calc.day(date.plusDays(1), loc)
    val now = ZonedDateTime.of(date, LocalTime.of(16, 54), zone).toInstant()
    val snapshot = resolveNextObligatoryPrayer(now, yesterday, today, tomorrow)

    GebetszeitenTheme(themeMode = themeMode) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateSelector(
                    selectedDate = date,
                    isToday = true,
                    locale = locale,
                    onPreviousDay = {},
                    onToday = {},
                    onNextDay = {}
                )
                NextPrayerCard(
                    snapshot = snapshot,
                    referenceDate = date,
                    isViewingToday = true,
                    hasInvalidOffsets = false,
                    use24HourFormat = true,
                    locale = locale
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    today.times.forEachIndexed { idx, pt ->
                        PrayerRow(
                            prayerTime = pt,
                            referenceDate = date,
                            isHighlighted = snapshot?.nextPrayer?.prayer == pt.prayer,
                            use24HourFormat = true,
                            locale = locale,
                            shape = SegmentedListShapes.forIndex(idx, today.times.size)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Light German", locale = "de", showBackground = true)
@Composable
private fun PreviewTodayLightDe() {
    PreviewTodaySample(themeMode = ThemeMode.LIGHT, locale = Locale.GERMAN)
}

@Preview(
    name = "Dark German Large Font",
    locale = "de",
    fontScale = 1.35f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun PreviewTodayDarkLargeFont() {
    PreviewTodaySample(themeMode = ThemeMode.DARK, locale = Locale.GERMAN)
}

@Preview(name = "Arabic RTL", locale = "ar", showBackground = true)
@Composable
private fun PreviewTodayArabicRtl() {
    PreviewTodaySample(themeMode = ThemeMode.LIGHT, locale = Locale.forLanguageTag("ar"))
}
