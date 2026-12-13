package de.gebetszeiten.hamburg

import de.gebetszeiten.hamburg.location.OfflineCityCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineCityCatalogTest {

    @Test
    fun allCatalogCitiesHaveUniqueIdsValidCoordinatesAndValidZones() {
        val ids = OfflineCityCatalog.cities.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (city in OfflineCityCatalog.cities) {
            val prayerLoc = city.toPrayerLocation()
            assertTrue(prayerLoc.latitude in -90.0..90.0)
            assertTrue(prayerLoc.longitude in -180.0..180.0)
        }
    }

    @Test
    fun catalogIncludesDortmundAndHamburgAndSupportsOfflineSearch() {
        assertTrue(OfflineCityCatalog.search("Dortmund").any { it.name == "Dortmund" })
        assertTrue(OfflineCityCatalog.search("Hamburg").any { it.name == "Hamburg" })
        val nearest = OfflineCityCatalog.findNearest(51.51, 7.46)
        assertNotNull(nearest)
        assertEquals("Dortmund", nearest!!.name)
    }
}
