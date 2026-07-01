package com.nechi.gallery.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface GalleryListItem {
    data class Header(val label: String) : GalleryListItem
    data class Media(val item: MediaItem) : GalleryListItem
}

class GalleryViewModel(repository: MediaRepository) : ViewModel() {

    val allMedia: StateFlow<List<MediaItem>> = repository
        .observeAllMedia()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun groupedItems(media: List<MediaItem>): List<GalleryListItem> {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val yearFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault())
        val noYearFormatter = DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())

        return buildList {
            var lastDate: LocalDate? = null
            for (item in media) {
                val date = Instant.ofEpochSecond(item.dateAdded)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                if (date != lastDate) {
                    val label = when (date) {
                        today -> "Today"
                        yesterday -> "Yesterday"
                        else -> if (date.year == today.year)
                            date.format(noYearFormatter)
                        else
                            date.format(yearFormatter)
                    }
                    add(GalleryListItem.Header(label))
                    lastDate = date
                }
                add(GalleryListItem.Media(item))
            }
        }
    }

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GalleryViewModel(repository) as T
    }
}
