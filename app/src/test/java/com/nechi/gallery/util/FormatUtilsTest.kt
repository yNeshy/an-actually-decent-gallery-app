package com.nechi.gallery.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `zero milliseconds returns 0_00`() {
        assertEquals("0:00", formatDurationMs(0L))
    }

    @Test
    fun `negative milliseconds returns 0_00`() {
        assertEquals("0:00", formatDurationMs(-500L))
    }

    @Test
    fun `59 seconds formats as 0_59`() {
        assertEquals("0:59", formatDurationMs(59_000L))
    }

    @Test
    fun `60 seconds formats as 1_00`() {
        assertEquals("1:00", formatDurationMs(60_000L))
    }

    @Test
    fun `90 seconds formats as 1_30`() {
        assertEquals("1:30", formatDurationMs(90_000L))
    }

    @Test
    fun `3661 seconds formats as 1_01_01`() {
        assertEquals("1:01:01", formatDurationMs(3_661_000L))
    }

    @Test
    fun `exactly one hour formats as 1_00_00`() {
        assertEquals("1:00:00", formatDurationMs(3_600_000L))
    }

    @Test
    fun `sub-second ms rounds down`() {
        assertEquals("0:01", formatDurationMs(1_999L))
    }
}
