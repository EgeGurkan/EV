package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.data.Station
import com.example.ui.theme.AppTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders station cards with the İşgaliye indicator and saves screenshots for review. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class StationCardScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val stations = listOf(
        Station("tesla", "Tesla (Kendi Aracı)", acPrice = null, dcPrice = "10,40", hpcPrice = "10,40", parkingFee = true),
        Station("wat", "WAT", acPrice = "9,99 - 10,99", dcPrice = "11,99 - 14,49", hpcPrice = null, parkingFee = false),
        Station("lumicle", "Lumicle", acPrice = "9,99", dcPrice = "13,49", hpcPrice = null, parkingFee = null),
    )

    private fun render(themeMode: Int) {
        compose.setContent {
            AppTheme(themeMode = themeMode) {
                Column(
                    modifier = Modifier
                        .width(411.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    stations.forEach { StationCard(it) { _, _ -> } }
                }
            }
        }
    }

    @Test
    fun light() {
        render(themeMode = 1)
        compose.onNodeWithText("Var").assertExists()
        compose.onNodeWithText("Yok").assertExists()
        // The station without a flag shows no indicator: exactly two "İşgaliye" labels.
        assertEquals(2, compose.onAllNodesWithText("İşgaliye").fetchSemanticsNodes().size)
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/station_cards_light.png")
    }

    @Test
    fun dark() {
        render(themeMode = 2)
        compose.onNodeWithText("Var").assertExists()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/station_cards_dark.png")
    }
}
