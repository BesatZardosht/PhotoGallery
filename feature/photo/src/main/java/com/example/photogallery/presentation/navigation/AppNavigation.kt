package com.example.photogallery.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.presentation.detail.DetailScreen
import com.example.photogallery.presentation.gallery.GalleryScreen
import kotlinx.serialization.Serializable

@Serializable
object GalleryRoute

@Serializable
data class DetailRoute(
    val photoId: Int,
    val title: String,
    val url: String,
    val thumbnailUrl: String,
)

fun NavGraphBuilder.photoGraph(
    navController: NavController,
    onSignOut: () -> Unit,
    onNavigateToUpload: () -> Unit,
    uploadedPhotos: List<Photo> = emptyList(),
    onToggleTheme: () -> Unit = {},
    isDarkTheme: Boolean = false,
    userName: String? = null,
    userEmail: String? = null,
    userPhotoUrl: String? = null,
    onPhotoClick: (Photo) -> Unit = { photo ->
        navController.navigate(
            DetailRoute(
                photoId = photo.id,
                title = photo.title,
                url = photo.url,
                thumbnailUrl = photo.thumbnailUrl,
            )
        )
    },
) {
    composable<GalleryRoute> {
        GalleryScreen(
            onPhotoClick = onPhotoClick,
            onSignOut = onSignOut,
            onNavigateToUpload = onNavigateToUpload,
            uploadedPhotos = uploadedPhotos,
            onToggleTheme = onToggleTheme,
            isDarkTheme = isDarkTheme,
            userName = userName,
            userEmail = userEmail,
            userPhotoUrl = userPhotoUrl,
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
