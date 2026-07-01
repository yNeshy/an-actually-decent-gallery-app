package com.nechi.gallery.ui.common

import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object ImageViewer : Screen("image_viewer/{mediaIndex}/{bucketId}") {
        fun createRoute(mediaIndex: Int, bucketId: Long = -1L) =
            "image_viewer/$mediaIndex/$bucketId"
        val arguments = listOf(
            navArgument("mediaIndex") { type = NavType.IntType },
            navArgument("bucketId") { type = NavType.LongType; defaultValue = -1L },
        )
    }
    data object VideoPlayer : Screen("video_player/{encodedUri}") {
        fun createRoute(uri: Uri) =
            "video_player/${Uri.encode(uri.toString())}"
        val arguments = listOf(
            navArgument("encodedUri") { type = NavType.StringType },
        )
    }
    data object AlbumDetail : Screen("album/{bucketId}/{albumName}") {
        fun createRoute(bucketId: Long, albumName: String) =
            "album/$bucketId/${Uri.encode(albumName)}"
        val arguments = listOf(
            navArgument("bucketId") { type = NavType.LongType },
            navArgument("albumName") { type = NavType.StringType },
        )
    }
}
