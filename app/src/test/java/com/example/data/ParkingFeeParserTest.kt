package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Checks that the "İşgaliye Bedeli Var/Yok" lines in EVChargePriceTags.txt are read as the
 * parking-fee flag of the station above them, not as new company names.
 */
class ParkingFeeParserTest {

    private val api = MockChargingStationApi()

    /** The real price file sits in the repository root (one level above the app module). */
    private fun realPriceFile(): String? =
        listOf(File("../EVChargePriceTags.txt"), File("EVChargePriceTags.txt"))
            .firstOrNull { it.exists() }?.readText()

    @Test
    fun `parking fee lines are attached to the station above`() {
        val text = """
            Tesla
            DC: 10,40
            HPC: 10,40
            İşgaliye Bedeli Var

            WAT
            AC: 9,99 - 10,99
            DC: 11,99 - 14,49
            İşgaliye Bedeli Yok

            Lumicle
            AC: 9,99
        """.trimIndent()

        val stations = api.parseTxtToStations(text)

        assertEquals(listOf("tesla", "wat", "lumicle"), stations.map { it.id })
        assertEquals(true, stations[0].parkingFee)
        assertEquals("10,40", stations[0].dcPrice)
        assertEquals(false, stations[1].parkingFee)
        assertEquals("11,99 - 14,49", stations[1].dcPrice)
        assertNull("no line means unknown", stations[2].parkingFee)
    }

    @Test
    fun `alternative spellings are accepted`() {
        val text = "ZES\nAC: 10,99\nİŞGALİYE: VAR\n\nAstor\nAC: 8,99\nisgaliye bedeli yok"
        val stations = api.parseTxtToStations(text)
        assertEquals(true, stations[0].parkingFee)
        assertEquals(false, stations[1].parkingFee)
    }

    @Test
    fun `real price file has no fake companies and every station has a flag`() {
        val text = realPriceFile() ?: return // file not available in this checkout
        val stations = api.parseTxtToStations(text)

        assertEquals(15, stations.size)
        assertFalse(stations.any { it.name.contains("galiye", ignoreCase = true) })
        assertTrue(stations.all { it.parkingFee != null })
        assertEquals(true, stations.first { it.id == "tesla" }.parkingFee)
        assertEquals(false, stations.first { it.id == "wat" }.parkingFee)
        assertEquals(false, stations.first { it.id == "lumicle" }.parkingFee)
    }
}
