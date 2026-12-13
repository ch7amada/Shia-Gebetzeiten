package de.gebetszeiten.hamburg

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.calculation.PrayerLocation
import de.gebetszeiten.hamburg.calculation.resolveNextObligatoryPrayer
import de.gebetszeiten.hamburg.ui.components.NextPrayerCard
import de.gebetszeiten.hamburg.ui.theme.GebetszeitenTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class PrayerComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun nextPrayerCardDisplaysCalculatedTimeAndCountdown() {
        val calc = HamburgPrayerCalculator()
        val zone = ZoneId.of("Europe/Berlin")
        val loc = PrayerLocation(51.5136, 7.4653, zone)
        val date = LocalDate.of(2026, 12, 13)
        val y = calc.day(date.minusDays(1), loc)
        val t = calc.day(date, loc)
        val tm = calc.day(date.plusDays(1), loc)
        val now = ZonedDateTime.of(date, LocalTime.of(16, 54, 0), zone).toInstant()
        val snap = resolveNextObligatoryPrayer(now, y, t, tm)

        composeRule.setContent {
            GebetszeitenTheme {
                NextPrayerCard(
                    snapshot = snap,
                    referenceDate = date,
                    isViewingToday = true,
                    hasInvalidOffsets = false,
                    use24HourFormat = true,
                    locale = Locale.GERMAN
                )
            }
        }

        composeRule.onNodeWithText("18:05").assertIsDisplayed()
        composeRule.onNodeWithText("01:11:00").assertIsDisplayed()
    }
}
