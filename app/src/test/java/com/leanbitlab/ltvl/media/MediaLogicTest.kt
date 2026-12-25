package com.leanbitlab.ltvl.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaLogicTest {
    @Test fun formatByApiLevel() {
        assertEquals(IconFormat.PNG, iconFormat(21, banner = false, hasAlpha = true))
        assertEquals(IconFormat.WEBP, iconFormat(21, banner = true, hasAlpha = false))
        assertEquals(IconFormat.WEBP, iconFormat(22, banner = false, hasAlpha = true))
        assertEquals(IconFormat.WEBP, iconFormat(29, banner = true, hasAlpha = false))
        assertEquals(IconFormat.WEBP_LOSSY, iconFormat(30, banner = true, hasAlpha = false))
        assertEquals(IconFormat.WEBP_LOSSLESS, iconFormat(30, banner = false, hasAlpha = true))
    }

    @Test fun sampleSizeStaysWithinCap() {
        assertEquals(1, sampleSize(1920, 1080))
        assertEquals(2, sampleSize(1921, 1080))
        assertEquals(2, sampleSize(3840, 2160))
        assertEquals(8, sampleSize(8000, 100))
    }

    @Test fun sampleSizeSupports4K() {
        assertEquals(1, sampleSize(3840, 2160, 3840, 2160))
        assertEquals(2, sampleSize(5120, 2880, 3840, 2160))
        assertEquals(2, sampleSize(3841, 2160, 3840, 2160))
    }

    @Test fun dayNightChoice() {
        assertEquals("wallpaper_night", wallpaperName(true, 5) { true })
        assertEquals("wallpaper_day", wallpaperName(true, 6) { true })
        assertEquals("wallpaper_day", wallpaperName(true, 17) { true })
        assertEquals("wallpaper_night", wallpaperName(true, 18) { true })
        assertEquals("wallpaper", wallpaperName(true, 12) { false })
        assertEquals("wallpaper", wallpaperName(false, 12) { true })
    }

    @Test fun entryMatchDoesNotHitOtherPackages() {
        assertTrue(isEntryOf("com.a_12", "com.a"))
        assertTrue(isEntryOf("com.a_12_banner", "com.a"))
        assertFalse(isEntryOf("com.a_b_12", "com.a"))
    }
}
