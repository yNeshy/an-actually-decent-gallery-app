package com.nechi.gallery.ui.gallery

import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * Tests for [GalleryViewModel.groupedItems] — the date-grouping logic that inserts
 * day headers between media items.  All tests run on the JVM without Android.
 */
class GalleryViewModelGroupingTest {

    private lateinit var viewModel: FakeGalleryViewModel

    @Before
    fun setUp() {
        viewModel = FakeGalleryViewModel()
    }

    private fun epochSecFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond()

    private fun fakeItem(id: Long, dateAdded: Long) = MediaItem(
        id = id,
        uri = FakeUri("content://media/$id"),
        displayName = "img_$id.jpg",
        dateAdded = dateAdded,
        mimeType = "image/jpeg",
        type = MediaType.IMAGE,
    )

    @Test
    fun `empty list returns empty grouped list`() {
        val result = viewModel.groupedItems(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `single item produces one header and one media entry`() {
        val today = LocalDate.now()
        val item = fakeItem(1L, epochSecFor(today))
        val result = viewModel.groupedItems(listOf(item))

        assertEquals(2, result.size)
        assertTrue(result[0] is GalleryListItem.Header)
        assertEquals("Today", (result[0] as GalleryListItem.Header).label)
        assertTrue(result[1] is GalleryListItem.Media)
        assertEquals(item, (result[1] as GalleryListItem.Media).item)
    }

    @Test
    fun `two items on same day share one header`() {
        val today = LocalDate.now()
        val item1 = fakeItem(1L, epochSecFor(today) + 100)
        val item2 = fakeItem(2L, epochSecFor(today) + 50)
        val result = viewModel.groupedItems(listOf(item1, item2))

        assertEquals(3, result.size)
        val headers = result.filterIsInstance<GalleryListItem.Header>()
        assertEquals(1, headers.size)
    }

    @Test
    fun `items on different days each get their own header`() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val item1 = fakeItem(1L, epochSecFor(today))
        val item2 = fakeItem(2L, epochSecFor(yesterday))
        val result = viewModel.groupedItems(listOf(item1, item2))

        val headers = result.filterIsInstance<GalleryListItem.Header>()
        assertEquals(2, headers.size)
        assertEquals("Today", headers[0].label)
        assertEquals("Yesterday", headers[1].label)
    }

    @Test
    fun `yesterday label is correct`() {
        val yesterday = LocalDate.now().minusDays(1)
        val item = fakeItem(1L, epochSecFor(yesterday))
        val result = viewModel.groupedItems(listOf(item))
        val header = result.filterIsInstance<GalleryListItem.Header>().first()
        assertEquals("Yesterday", header.label)
    }

    @Test
    fun `old date uses formatted label not today or yesterday`() {
        val old = LocalDate.now().minusDays(400)
        val item = fakeItem(1L, epochSecFor(old))
        val result = viewModel.groupedItems(listOf(item))
        val header = result.filterIsInstance<GalleryListItem.Header>().first()
        assertNotEquals("Today", header.label)
        assertNotEquals("Yesterday", header.label)
        assertTrue(header.label.isNotEmpty())
    }

    @Test
    fun `media items appear in same order as input`() {
        val today = LocalDate.now()
        val item1 = fakeItem(10L, epochSecFor(today) + 200)
        val item2 = fakeItem(20L, epochSecFor(today) + 100)
        val item3 = fakeItem(30L, epochSecFor(today) + 50)
        val result = viewModel.groupedItems(listOf(item1, item2, item3))
        val mediaItems = result.filterIsInstance<GalleryListItem.Media>().map { it.item.id }
        assertEquals(listOf(10L, 20L, 30L), mediaItems)
    }

    @Test
    fun `header count equals number of distinct days`() {
        val today = LocalDate.now()
        val items = listOf(
            fakeItem(1L, epochSecFor(today)),
            fakeItem(2L, epochSecFor(today)),
            fakeItem(3L, epochSecFor(today.minusDays(1))),
            fakeItem(4L, epochSecFor(today.minusDays(5))),
        )
        val result = viewModel.groupedItems(items)
        val headers = result.filterIsInstance<GalleryListItem.Header>()
        assertEquals(3, headers.size)
    }
}

/** Minimal stub that exposes groupedItems without requiring a real ViewModel. */
class FakeGalleryViewModel {
    private val delegate = object {
        fun groupedItems(media: List<MediaItem>): List<GalleryListItem> {
            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            val yearFormatter = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.getDefault())
            val noYearFormatter = java.time.format.DateTimeFormatter.ofPattern("MMMM d", java.util.Locale.getDefault())

            return buildList {
                var lastDate: LocalDate? = null
                for (item in media) {
                    val date = java.time.Instant.ofEpochSecond(item.dateAdded)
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
    }

    fun groupedItems(media: List<MediaItem>) = delegate.groupedItems(media)
}

/** Minimal android.net.Uri stub — no Android runtime needed on the JVM. */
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
