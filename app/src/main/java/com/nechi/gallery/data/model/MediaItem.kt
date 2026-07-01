package com.nechi.gallery.data.model

import android.net.Uri

enum class MediaType { IMAGE, VIDEO }

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val dateAdded: Long,
    val mimeType: String,
    val type: MediaType,
    val durationMs: Long = 0L,
    val bucketId: Long = 0L,
    val bucketName: String = "",
    val width: Int = 0,
    val height: Int = 0,
)

data class Album(
    val bucketId: Long,
    val name: String,
    val coverUri: Uri,
    val count: Int,
)
