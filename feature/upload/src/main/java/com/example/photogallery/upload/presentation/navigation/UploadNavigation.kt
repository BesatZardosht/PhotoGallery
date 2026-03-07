package com.example.photogallery.upload.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.photogallery.upload.presentation.UploadScreen
import kotlinx.serialization.Serializable

@Serializable
object UploadRoute

fun NavGraphBuilder.uploadGraph(navController: NavController) {
    composable<UploadRoute> {
        UploadScreen(onBack = { navController.popBackStack() })
    }
}
