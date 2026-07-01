package com.nechi.gallery.ui.gallery

import com.nechi.gallery.data.model.MediaItem

sealed interface GalleryListItem {
    data class Header(val label: String) : GalleryListItem
    data class Media(val item: MediaItem) : GalleryListItem
}
