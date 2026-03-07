package com.example.photogallery.auth.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.photogallery.auth.presentation.AuthScreen
import kotlinx.serialization.Serializable

@Serializable
object AuthRoute

fun NavGraphBuilder.authGraph() {
    composable<AuthRoute> {
        AuthScreen()
    }
}
