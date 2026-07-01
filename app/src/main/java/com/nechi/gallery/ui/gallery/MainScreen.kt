package com.nechi.gallery.ui.gallery

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import com.nechi.gallery.ui.albums.AlbumsScreen
import com.nechi.gallery.ui.albums.AlbumsViewModel
import com.nechi.gallery.data.model.Album

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    galleryViewModel: GalleryViewModel,
    albumsViewModel: AlbumsViewModel,
    onMediaClick: (item: MediaItem, allItems: List<MediaItem>, index: Int) -> Unit,
    onAlbumClick: (Album) -> Unit,
) {
    val tabs = listOf("Pictures", "Albums")
    var selectedTab by remember { mutableIntStateOf(0) }

    val mediaItems by galleryViewModel.allMedia.collectAsStateWithLifecycle()
    val albums by albumsViewModel.albums.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Gallery") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        when (selectedTab) {
            0 -> PicturesScreen(
                mediaItems = mediaItems,
                viewModel = galleryViewModel,
                onMediaClick = { index, item -> onMediaClick(item, mediaItems, index) },
                modifier = Modifier.padding(padding),
            )
            1 -> AlbumsScreen(
                albums = albums,
                onAlbumClick = onAlbumClick,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
