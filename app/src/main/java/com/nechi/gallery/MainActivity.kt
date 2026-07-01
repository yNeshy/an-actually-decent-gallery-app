package com.nechi.gallery

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.nechi.gallery.data.model.MediaItem
import com.nechi.gallery.data.model.MediaType
import com.nechi.gallery.data.repository.MediaRepository
import com.nechi.gallery.ui.albums.AlbumDetailScreen
import com.nechi.gallery.ui.albums.AlbumsViewModel
import com.nechi.gallery.ui.common.GalleryTheme
import com.nechi.gallery.ui.common.PermissionScreen
import com.nechi.gallery.ui.common.Screen
import com.nechi.gallery.ui.gallery.GalleryViewModel
import com.nechi.gallery.ui.gallery.MainScreen
import com.nechi.gallery.ui.player.VideoPlayerScreen
import com.nechi.gallery.ui.viewer.ImageViewerScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GalleryTheme {
                GalleryApp(requiredPermissions)
            }
        }
    }
}

@Composable
private fun GalleryApp(requiredPermissions: Array<String>) {
    val context = LocalContext.current

    var permissionsGranted by remember {
        mutableStateOf(requiredPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        })
    }
    var permissionDeniedPermanently by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
        if (!permissionsGranted) {
            permissionDeniedPermanently = results.any { (_, granted) -> !granted }
        }
    }

    if (!permissionsGranted) {
        PermissionScreen(
            onRequestPermission = { permissionLauncher.launch(requiredPermissions) },
            permissionDeniedPermanently = permissionDeniedPermanently,
        )
        return
    }

    val repository = remember { MediaRepository(context.contentResolver) }

    val galleryViewModel: GalleryViewModel = viewModel(
        factory = GalleryViewModel.Factory(repository)
    )
    val albumsViewModel: AlbumsViewModel = viewModel(
        factory = AlbumsViewModel.Factory(repository)
    )

    val navController = rememberNavController()
    val allMedia by galleryViewModel.allMedia.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Screen.Main.route) {

        composable(Screen.Main.route) {
            MainScreen(
                galleryViewModel = galleryViewModel,
                albumsViewModel = albumsViewModel,
                onMediaClick = { item, items, index ->
                    if (item.type == MediaType.VIDEO) {
                        navController.navigate(Screen.VideoPlayer.createRoute(item.uri))
                    } else {
                        navController.navigate(Screen.ImageViewer.createRoute(index, -1L))
                    }
                },
                onAlbumClick = { album ->
                    navController.navigate(Screen.AlbumDetail.createRoute(album.bucketId, album.name))
                },
            )
        }

        composable(
            route = Screen.ImageViewer.route,
            arguments = Screen.ImageViewer.arguments,
        ) { backStack ->
            val mediaIndex = backStack.arguments?.getInt("mediaIndex") ?: 0
            val bucketId = backStack.arguments?.getLong("bucketId") ?: -1L
            ImageViewerScreen(
                mediaItems = allMedia,
                initialIndex = mediaIndex,
                onBack = { navController.popBackStack() },
                onPlayVideo = { item ->
                    navController.navigate(Screen.VideoPlayer.createRoute(item.uri))
                },
            )
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments = Screen.VideoPlayer.arguments,
        ) { backStack ->
            val encodedUri = backStack.arguments?.getString("encodedUri") ?: ""
            val uri = Uri.parse(Uri.decode(encodedUri))
            VideoPlayerScreen(
                videoUri = uri,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.AlbumDetail.route,
            arguments = Screen.AlbumDetail.arguments,
        ) { backStack ->
            val bucketId = backStack.arguments?.getLong("bucketId") ?: -1L
            val albumName = Uri.decode(backStack.arguments?.getString("albumName") ?: "")
            val albumMedia by albumsViewModel.observeAlbumMedia(bucketId).collectAsStateWithLifecycle()

            AlbumDetailScreen(
                albumName = albumName,
                mediaItems = albumMedia,
                onMediaClick = { index, item ->
                    if (item.type == MediaType.VIDEO) {
                        navController.navigate(Screen.VideoPlayer.createRoute(item.uri))
                    } else {
                        navController.navigate(Screen.ImageViewer.createRoute(index, bucketId))
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
