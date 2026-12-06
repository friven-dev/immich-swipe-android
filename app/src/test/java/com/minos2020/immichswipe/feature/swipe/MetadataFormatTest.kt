package com.minos2020.immichswipe.feature.swipe

import com.minos2020.immichswipe.domain.model.ExifInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MetadataFormatTest {

    @Test
    fun `exposure line joins the available settings`() {
        assertEquals(
            "f/1.8 · 1/120 s · ISO 100 · 24 mm",
            formatExposure(ExifInfo(fNumber = 1.8, exposureTime = "1/120", iso = 100, focalLength = 24.0))
        )
        assertEquals("f/8 · ISO 400", formatExposure(ExifInfo(fNumber = 8.0, iso = 400)))
        assertNull(formatExposure(ExifInfo(fNumber = 0.0)))
    }

    @Test
    fun `capture date is shown in the photo's time zone`() {
        val shown = formatCaptureDate("2018-12-22T19:44:11.000Z", "America/New_York")
        // 19:44 UTC = 14:44 à New York ; le format exact dépend de la langue de la JVM
        assert(shown != null && (shown.contains("2:44") || shown.contains("14:44"))) { "got $shown" }
        assertNull(formatCaptureDate(null, null))
        assertNull(formatCaptureDate("not a date", null))
    }
}
