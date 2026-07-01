package com.nechi.gallery.data

import com.nechi.gallery.data.model.Album
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for [MediaItem] and [Album] model correctness, plus
 * the album-grouping logic extracted into a pure function for testability.
 */
class MediaItemTest {

    private fun fakeUri(path: String) = FakeUri(path)

    @Test
    fun `MediaItem defaults durationMs to zero for images`() {
        val item = MediaItem(
            id = 1L,
            uri = fakeUri("content://media/1"),
            displayName = "photo.jpg",
            dateAdded = 1_000L,
            mimeType = "image/jpeg",
            type = MediaType.IMAGE,
        )
        assertEquals(0L, item.durationMs)
    }

    @Test
    fun `MediaItem stores video duration correctly`() {
        val item = MediaItem(
            id = 2L,
            uri = fakeUri("content://media/2"),
            displayName = "clip.mp4",
            dateAdded = 2_000L,
            mimeType = "video/mp4",
            type = MediaType.VIDEO,
            durationMs = 90_000L,
        )
        assertEquals(90_000L, item.durationMs)
        assertEquals(MediaType.VIDEO, item.type)
    }

    @Test
    fun `Album stores all fields correctly`() {
        val uri = fakeUri("content://media/3")
        val album = Album(bucketId = 42L, name = "Camera", coverUri = uri, count = 17)
        assertEquals(42L, album.bucketId)
        assertEquals("Camera", album.name)
        assertEquals(uri, album.coverUri)
        assertEquals(17, album.count)
    }

    @Test
    fun `grouping media by bucketId produces correct album list`() {
        val uri1 = fakeUri("content://media/1")
        val uri2 = fakeUri("content://media/2")
        val uri3 = fakeUri("content://media/3")

        val items = listOf(
            MediaItem(1L, uri1, "a.jpg", 300L, "image/jpeg", MediaType.IMAGE, bucketId = 10L, bucketName = "Camera"),
            MediaItem(2L, uri2, "b.jpg", 200L, "image/jpeg", MediaType.IMAGE, bucketId = 10L, bucketName = "Camera"),
            MediaItem(3L, uri3, "c.jpg", 100L, "image/jpeg", MediaType.IMAGE, bucketId = 20L, bucketName = "Screenshots"),
        )

        val albums = groupToAlbums(items)

        assertEquals(2, albums.size)
        val camera = albums.first { it.name == "Camera" }
        assertEquals(2, camera.count)
        val screenshots = albums.first { it.name == "Screenshots" }
        assertEquals(1, screenshots.count)
    }

    @Test
    fun `grouping empty list produces no albums`() {
        assertTrue(groupToAlbums(emptyList()).isEmpty())
    }

    @Test
    fun `album cover is the first item in the group (most recent after sort)`() {
        val uri1 = fakeUri("content://media/1")
        val uri2 = fakeUri("content://media/2")

        val items = listOf(
            MediaItem(1L, uri1, "a.jpg", 500L, "image/jpeg", MediaType.IMAGE, bucketId = 10L, bucketName = "Camera"),
            MediaItem(2L, uri2, "b.jpg", 100L, "image/jpeg", MediaType.IMAGE, bucketId = 10L, bucketName = "Camera"),
        )
        val albums = groupToAlbums(items)
        assertEquals(uri1, albums.first().coverUri)
    }

    /** Simple URI stub — avoids android.net.Uri dependency in JVM tests. */
    class FakeUri(private val path: String) : android.net.Uri() {
        override fun toString() = path
        override fun getScheme() = "content"
        override fun getSchemeSpecificPart() = path
        override fun getAuthority() = ""
        override fun getUserInfo() = null
        override fun getHost() = ""
        override fun getPort() = -1
        override fun getPath() = path
        override fun getEncodedPath() = path
        override fun getQuery() = null
        override fun getFragment() = null
        override fun getEncodedSchemeSpecificPart() = path
        override fun getEncodedAuthority() = ""
        override fun getEncodedUserInfo() = null
        override fun getEncodedQuery() = null
        override fun getEncodedFragment() = null
        override fun getPathSegments() = emptyList<String>()
        override fun getLastPathSegment() = null
    }

    /** Pure helper mirroring MediaRepository.queryAlbums grouping logic. */
    private fun groupToAlbums(items: List<MediaItem>): List<Album> =
        items
            .groupBy { it.bucketId }
            .map { (bId, group) ->
                Album(
                    bucketId = bId,
                    name = group.first().bucketName,
                    coverUri = group.first().uri,
                    count = group.size,
                )
            }
}
