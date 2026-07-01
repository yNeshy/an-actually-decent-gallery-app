package com.nechi.gallery.ui.player

import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for [FrameCountCalculator.frameCount] — the adaptive frame-count calculation
 * that determines how many thumbnails are extracted per video duration.
 * Pure JVM logic, no Android dependencies.
 */
class ThumbnailStripStateTest {

    @Test
    fun `very short video uses minimum frame count`() {
        val count = FrameCountCalculator.frameCount(10_000L)
        assertEquals(10, count)
    }

    @Test
    fun `30 second video uses minimum frame count`() {
        val count = FrameCountCalculator.frameCount(30_000L)
        assertEquals(10, count)
    }

    @Test
    fun `60 second video uses 20 frames`() {
        val count = FrameCountCalculator.frameCount(60_000L)
        assertEquals(20, count)
    }

    @Test
    fun `120 second video uses 20 frames`() {
        val count = FrameCountCalculator.frameCount(120_000L)
        assertEquals(20, count)
    }

    @Test
    fun `5 minute video uses 30 frames`() {
        val count = FrameCountCalculator.frameCount(300_000L)
        assertEquals(30, count)
    }

    @Test
    fun `10 minute video uses 45 frames`() {
        val count = FrameCountCalculator.frameCount(600_000L)
        assertEquals(45, count)
    }

    @Test
    fun `very long video uses max 60 frames`() {
        val count = FrameCountCalculator.frameCount(3_600_000L)
        assertEquals(60, count)
    }

    @Test
    fun `frame count is never below minimum`() {
        for (durationMs in listOf(0L, 1L, 100L, 1_000L, 30_000L)) {
            val count = FrameCountCalculator.frameCount(durationMs)
            assertTrue("frameCount($durationMs) = $count should be >= 10", count >= 10)
        }
    }

    @Test
    fun `frame count is never above maximum`() {
        for (durationMs in listOf(600_001L, 3_600_000L, 7_200_000L)) {
            val count = FrameCountCalculator.frameCount(durationMs)
            assertTrue("frameCount($durationMs) = $count should be <= 60", count <= 60)
        }
    }

    @Test
    fun `frame count increases monotonically with duration across thresholds`() {
        val durations = listOf(30_000L, 120_000L, 300_000L, 600_000L, 7_200_000L)
        val counts = durations.map { FrameCountCalculator.frameCount(it) }
        for (i in 0 until counts.size - 1) {
            assertTrue(
                "frameCount should be non-decreasing: ${counts[i]} at ${durations[i]}ms, ${counts[i+1]} at ${durations[i+1]}ms",
                counts[i] <= counts[i + 1]
            )
        }
    }
}
