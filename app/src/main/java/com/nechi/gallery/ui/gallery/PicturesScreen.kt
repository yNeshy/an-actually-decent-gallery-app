package com.nechi.gallery.ui.gallery

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import com.nechi.gallery.ui.common.MediaGrid

@Composable
fun PicturesScreen(
    mediaItems: List<MediaItem>,
    viewModel: GalleryViewModel,
    onMediaClick: (index: Int, item: MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val grouped = remember(mediaItems) { viewModel.groupedItems(mediaItems) }

    if (mediaItems.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No photos or videos found",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    } else {
        val mediaOnlyItems = remember(mediaItems) {
            mediaItems
        }
        MediaGrid(
            items = grouped,
            onMediaClick = { index ->
                val mediaItem = mediaOnlyItems.getOrNull(index)
                if (mediaItem != null) onMediaClick(index, mediaItem)
            },
            modifier = modifier,
        )
    }
}
