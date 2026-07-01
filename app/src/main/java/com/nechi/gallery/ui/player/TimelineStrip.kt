package com.nechi.gallery.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TimelineStrip(
    frames: List<ThumbnailFrame>,
    durationMs: Long,
    currentPositionMs: Long,
    onScrubStart: () -> Unit,
    onScrub: (posMs: Long) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
    handleWidth: Dp = 3.dp,
) {
    if (frames.isEmpty() || durationMs <= 0L) return

    var stripWidthPx by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }

    val handleX by remember(currentPositionMs, durationMs) {
        derivedStateOf {
            if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()) * stripWidthPx else 0f
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black),
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { offset ->
                            if (stripWidthPx > 0f) {
                                val posMs = ((offset.x / stripWidthPx) * durationMs).toLong().coerceIn(0L, durationMs)
                                onScrubStart()
                                onScrub(posMs)
                                tryAwaitRelease()
                                onScrubEnd()
                            }
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            onScrubStart()
                            if (stripWidthPx > 0f) {
                                val posMs = ((offset.x / stripWidthPx) * durationMs).toLong().coerceIn(0L, durationMs)
                                onScrub(posMs)
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            if (stripWidthPx > 0f) {
                                val posMs = ((change.position.x / stripWidthPx) * durationMs).toLong().coerceIn(0L, durationMs)
                                onScrub(posMs)
                            }
                        },
                        onDragEnd = {
                            isScrubbing = false
                            onScrubEnd()
                        },
                        onDragCancel = {
                            isScrubbing = false
                            onScrubEnd()
                        },
                    )
                },
        ) {
            stripWidthPx = size.width
            drawThumbnailStrip(frames, size)
            drawHandle(handleX, size, handleWidth.toPx())
        }
    }
}

private fun DrawScope.drawThumbnailStrip(frames: List<ThumbnailFrame>, totalSize: Size) {
    if (frames.isEmpty()) return
    val frameW = totalSize.width / frames.size
    frames.forEachIndexed { i, frame ->
        val left = frameW * i
        val imagePaint = Paint().also { it.isAntiAlias = true }
        val srcRect = android.graphics.Rect(0, 0, frame.bitmap.width, frame.bitmap.height)
        val dstRect = android.graphics.RectF(left, 0f, left + frameW + 1f, totalSize.height)
        drawContext.canvas.nativeCanvas.drawBitmap(frame.bitmap, srcRect, dstRect, null)
    }
}

private fun DrawScope.drawHandle(x: Float, size: Size, handleWidthPx: Float) {
    val halfW = handleWidthPx / 2f
    val clampedX = x.coerceIn(halfW, size.width - halfW)
    drawRect(
        color = Color.White,
        topLeft = Offset(clampedX - halfW, 0f),
        size = Size(handleWidthPx, size.height),
    )
    drawCircle(
        color = Color.White,
        radius = handleWidthPx * 2,
        center = Offset(clampedX, size.height / 2),
    )
}
