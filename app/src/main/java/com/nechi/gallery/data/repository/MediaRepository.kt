package com.nechi.gallery.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.nechi.gallery.data.model.Album
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

class MediaRepository(private val contentResolver: ContentResolver) {

    fun observeAllMedia(): Flow<List<MediaItem>> = callbackFlow {
        suspend fun load() { trySend(queryAllMedia()) }
        load()

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { kotlinx.coroutines.runBlocking { load() } }
        }
        contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
        contentResolver.registerContentObserver(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, observer)

        awaitClose {
            contentResolver.unregisterContentObserver(observer)
        }
    }.conflate()

    fun observeAlbums(): Flow<List<Album>> = callbackFlow {
        suspend fun load() { trySend(queryAlbums()) }
        load()

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { kotlinx.coroutines.runBlocking { load() } }
        }
        contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
        contentResolver.registerContentObserver(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, observer)

        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }.conflate()

    fun observeAlbumMedia(bucketId: Long): Flow<List<MediaItem>> = callbackFlow {
        suspend fun load() { trySend(queryMediaForBucket(bucketId)) }
        load()

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { kotlinx.coroutines.runBlocking { load() } }
        }
        contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
        contentResolver.registerContentObserver(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, observer)
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }.conflate()

    private fun queryAllMedia(): List<MediaItem> {
        val items = mutableListOf<MediaItem>()
        items += queryMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaType.IMAGE)
        items += queryMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaType.VIDEO)
        return items.sortedByDescending { it.dateAdded }
    }

    private fun queryMedia(
        collectionUri: Uri,
        type: MediaType,
        bucketId: Long? = null,
    ): List<MediaItem> {
        val projection = buildList {
            add(MediaStore.MediaColumns._ID)
            add(MediaStore.MediaColumns.DISPLAY_NAME)
            add(MediaStore.MediaColumns.DATE_ADDED)
            add(MediaStore.MediaColumns.MIME_TYPE)
            add(MediaStore.MediaColumns.BUCKET_ID)
            add(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
            add(MediaStore.MediaColumns.WIDTH)
            add(MediaStore.MediaColumns.HEIGHT)
            if (type == MediaType.VIDEO) add(MediaStore.Video.Media.DURATION)
        }.toTypedArray()

        val selection = if (bucketId != null) "${MediaStore.MediaColumns.BUCKET_ID} = ?" else null
        val selectionArgs = if (bucketId != null) arrayOf(bucketId.toString()) else null
        val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        val result = mutableListOf<MediaItem>()
        contentResolver.query(collectionUri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val bucketIdCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_ID)
            val bucketNameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
            val durationCol = if (type == MediaType.VIDEO)
                cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION) else -1

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = ContentUris.withAppendedId(collectionUri, id)
                result += MediaItem(
                    id = id,
                    uri = uri,
                    displayName = cursor.getString(nameCol) ?: "",
                    dateAdded = cursor.getLong(dateCol),
                    mimeType = cursor.getString(mimeCol) ?: "",
                    type = type,
                    durationMs = if (durationCol >= 0) cursor.getLong(durationCol) else 0L,
                    bucketId = cursor.getLong(bucketIdCol),
                    bucketName = cursor.getString(bucketNameCol) ?: "Unknown",
                    width = cursor.getInt(widthCol),
                    height = cursor.getInt(heightCol),
                )
            }
        }
        return result
    }

    private fun queryMediaForBucket(bucketId: Long): List<MediaItem> {
        val items = mutableListOf<MediaItem>()
        items += queryMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaType.IMAGE, bucketId)
        items += queryMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaType.VIDEO, bucketId)
        return items.sortedByDescending { it.dateAdded }
    }

    private fun queryAlbums(): List<Album> {
        val allMedia = queryAllMedia()
        return allMedia
            .groupBy { it.bucketId }
            .map { (bId, items) ->
                Album(
                    bucketId = bId,
                    name = items.first().bucketName,
                    coverUri = items.first().uri,
                    count = items.size,
                )
            }
            .sortedByDescending { it.count }
    }
}
