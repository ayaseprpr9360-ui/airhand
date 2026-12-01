package app.airhand.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QualityTest {
    @Test
    fun fpsOptionsInclude120() {
        assertTrue(120 in Quality.FPS_OPTIONS)
        assertEquals(listOf(15, 24, 30, 60, 90, 120), Quality.FPS_OPTIONS)
    }

    @Test
    fun bitrateSliderAndFormatting() {
        assertEquals(Quality.MIN_KBPS, Quality.bitrateFromSlider(0f))
        assertEquals(Quality.MAX_KBPS, Quality.bitrateFromSlider(1f))
        assertEquals("500 kbps", Quality.formatBitrate(500))
        assertEquals("1.2 Mbps", Quality.formatBitrate(1200))
        assertEquals("8.0 Mbps", Quality.formatBitrate(8000))
        assertEquals("30 Mbps", Quality.formatBitrate(30_000))
        assertEquals("100 Mbps", Quality.formatBitrate(100_000))
    }
}
