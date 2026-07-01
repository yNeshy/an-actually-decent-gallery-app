package com.nechi.gallery.ui.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nechi.gallery.data.model.Album
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AlbumsViewModel(private val repository: MediaRepository) : ViewModel() {

    val albums: StateFlow<List<Album>> = repository
        .observeAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun observeAlbumMedia(bucketId: Long): StateFlow<List<MediaItem>> =
        repository.observeAlbumMedia(bucketId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AlbumsViewModel(repository) as T
    }
}
