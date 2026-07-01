package com.nechi.gallery.ui.player

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.*

data class ThumbnailFrame(val positionMs: Long, val bitmap: Bitmap)

class ThumbnailStripState(
    private val context: Context,
    private val uri: Uri,
    private val durationMs: Long,
) {
    companion object {
        private const val MAX_FRAMES = 60
        private const val MIN_FRAMES = 10
        private const val THUMB_WIDTH = 80
        private const val THUMB_HEIGHT = 60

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

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _frames = mutableListOf<ThumbnailFrame>()
    val frames: List<ThumbnailFrame> get() = _frames.toList()

    var onFramesUpdated: (() -> Unit)? = null

    fun startExtraction() {
        scope.launch {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val count = frameCount(durationMs)
                val interval = if (count > 1) durationMs / (count - 1) else 0L

                for (i in 0 until count) {
                    val posMs = (interval * i).coerceIn(0L, durationMs)
                    val posUs = posMs * 1000L
                    val bmp = retriever.getFrameAtTime(posUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (bmp != null) {
                        val scaled = Bitmap.createScaledBitmap(bmp, THUMB_WIDTH, THUMB_HEIGHT, true)
                        if (scaled !== bmp) bmp.recycle()
                        _frames += ThumbnailFrame(posMs, scaled)
                        withContext(Dispatchers.Main) { onFramesUpdated?.invoke() }
                    }
                }
            } catch (_: Exception) {
            } finally {
                try { retriever.release() } catch (_: Exception) {}
            }
        }
    }

    fun cancel() {
        scope.cancel()
        _frames.forEach { it.bitmap.recycle() }
        _frames.clear()
    }
}
