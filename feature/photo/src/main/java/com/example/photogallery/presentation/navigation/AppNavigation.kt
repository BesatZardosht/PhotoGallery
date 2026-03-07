package com.example.photogallery.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.presentation.detail.DetailScreen
import com.example.photogallery.presentation.gallery.GalleryScreen
import kotlinx.serialization.Serializable

// ---------- Type-safe route definitions ----------

@Serializable
object GalleryRoute

@Serializable
data class DetailRoute(
    val photoId: Int,
    val title: String,
    val url: String,
    val thumbnailUrl: String,
)

// ---------- NavHost ----------

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = GalleryRoute,
    ) {
        composable<GalleryRoute> {
            GalleryScreen(
                onPhotoClick = { photo ->
                    navController.navigate(
                        DetailRoute(
                            photoId = photo.id,
                            title = photo.title,
                            url = photo.url,
                            thumbnailUrl = photo.thumbnailUrl,
                        )
                    )
                }
            )
        }

        composable<DetailRoute> { backStackEntry ->
            val route: DetailRoute = backStackEntry.toRoute()
            DetailScreen(
                photo = Photo(
                    id = route.photoId,
                    albumId = 0,
                    title = route.title,
                    url = route.url,
                    thumbnailUrl = route.thumbnailUrl,
                ),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
