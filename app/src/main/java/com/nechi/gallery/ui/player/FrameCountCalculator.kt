package com.nechi.gallery.ui.player

/**
 * Pure, Android-free helper so frame count logic can be unit-tested on the JVM.
 */
object FrameCountCalculator {
    const val MAX_FRAMES = 60
    const val MIN_FRAMES = 10

    fun frameCount(durationMs: Long): Int {
        val secs = durationMs / 1000
        return when {
            secs <= 30 -> MIN_FRAMES
            secs <= 120 -> 20
            secs <= 300 -> 30
            secs <= 600 -> 45
            else -> MAX_FRAMES
        }.coerceAtLeast(MIN_FRAMES)
    }
}
