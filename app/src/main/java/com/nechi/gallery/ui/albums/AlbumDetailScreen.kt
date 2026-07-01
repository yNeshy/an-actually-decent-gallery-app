package com.nechi.gallery.ui.albums

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import com.nechi.gallery.ui.gallery.GalleryListItem
import com.nechi.gallery.ui.common.MediaGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    albumName: String,
    mediaItems: List<MediaItem>,
    onMediaClick: (index: Int, item: MediaItem) -> Unit,
    onBack: () -> Unit,
) {
    val grouped = remember(mediaItems) {
        buildList<GalleryListItem> {
            mediaItems.forEach { add(GalleryListItem.Media(it)) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = albumName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        MediaGrid(
            items = grouped,
            onMediaClick = { index ->
                val item = mediaItems.getOrNull(index)
                if (item != null) onMediaClick(index, item)
            },
            modifier = Modifier.padding(padding),
        )
    }
}
