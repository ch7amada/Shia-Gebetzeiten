package de.gebetszeiten.hamburg.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaCalculatorTest {

    @Test
    fun dortmundAndHamburgBearingsAreSoutheast() {
        val dortmund = QiblaCalculator.calculate(51.5136, 7.4653)
        assertEquals(QiblaStatus.VALID, dortmund.status)
        assertNotNull(dortmund.bearingDegrees)
        assertEquals(128.4, dortmund.bearingDegrees!!, 0.5)
        assertTrue(dortmund.distanceKm in 4200.0..4500.0)

        val hamburg = QiblaCalculator.calculate(53.5511, 9.9937)
        assertEquals(QiblaStatus.VALID, hamburg.status)
        assertEquals(133.0, hamburg.bearingDegrees!!, 0.5)
    }

    @Test
    fun northAmericaAndAustraliaBearingsAreInExpectedQuadrants() {
        val newYork = QiblaCalculator.calculate(40.7128, -74.0060)
        assertEquals(QiblaStatus.VALID, newYork.status)
        assertEquals(58.5, newYork.bearingDegrees!!, 0.5)

        val sydney = QiblaCalculator.calculate(-33.8688, 151.2093)
        assertEquals(QiblaStatus.VALID, sydney.status)
        assertEquals(277.5, sydney.bearingDegrees!!, 0.5)
    }

    @Test
    fun nearKaabaReportsAmbiguousStatus() {
        val atKaaba = QiblaCalculator.calculate(KAABA_LATITUDE, KAABA_LONGITUDE)
        assertEquals(QiblaStatus.AT_KAABA, atKaaba.status)
        assertNull(atKaaba.bearingDegrees)
    }

    @Test
    fun nearAntipodeReportsAmbiguousStatus() {
        val antipode = QiblaCalculator.calculate(-KAABA_LATITUDE, KAABA_LONGITUDE - 180.0)
        assertEquals(QiblaStatus.AT_ANTIPODE, antipode.status)
        assertNull(antipode.bearingDegrees)
    }

    @Test(expected = IllegalArgumentException::class)
    fun nanCoordinatesAreRejected() {
        QiblaCalculator.calculate(Double.NaN, 0.0)
    }
}
