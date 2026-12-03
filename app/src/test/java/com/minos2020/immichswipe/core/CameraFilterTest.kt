package com.minos2020.immichswipe.core

import com.minos2020.immichswipe.domain.model.Asset
import com.minos2020.immichswipe.domain.model.ExifInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraFilterTest {

    private fun asset(id: String, make: String?, model: String?) = Asset(
        id = id, ownerId = "o", fileCreatedAt = "2020-01-01", type = "IMAGE",
        exifInfo = if (make == null && model == null) null else ExifInfo(make = make, model = model)
    )

    @Test
    fun `summarize groups cameras case-insensitively, most used first, and ignores assets without EXIF`() {
        val cameras = CameraFilter.summarize(listOf(
            asset("1", "Canon", "Canon EOS 80D"),
            asset("2", "samsung", "SM-S928U"),
            asset("3", "Samsung ", "sm-s928u"),
            asset("4", null, null),
            asset("5", "", "")
        ))

        assertEquals(2, cameras.size)
        assertEquals("samsung SM-S928U", cameras[0].label)
        assertEquals(2, cameras[0].count)
        assertEquals("Canon EOS 80D", cameras[1].label)
        assertEquals(CameraFilter.key("canon", "canon eos 80d"), cameras[1].key)
    }
}
