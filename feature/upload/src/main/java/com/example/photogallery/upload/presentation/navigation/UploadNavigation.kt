package com.example.photogallery.upload.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.photogallery.upload.presentation.UploadScreen
import com.example.photogallery.upload.presentation.detail.UploadedPhotoDetailScreen
import kotlinx.serialization.Serializable

@Serializable
object UploadRoute

@Serializable
data class UploadedPhotoDetailRoute(val uploadId: Long)

fun NavGraphBuilder.uploadGraph(navController: NavController) {
    composable<UploadRoute> {
        UploadScreen(onBack = { navController.popBackStack() })
    }

    composable<UploadedPhotoDetailRoute> {
        UploadedPhotoDetailScreen(onBack = { navController.popBackStack() })
    }
}
