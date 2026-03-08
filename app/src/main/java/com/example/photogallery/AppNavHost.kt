package com.example.photogallery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.photogallery.auth.presentation.AuthSession
import com.example.photogallery.auth.presentation.AuthViewModel
import com.example.photogallery.auth.presentation.navigation.AuthRoute
import com.example.photogallery.auth.presentation.navigation.authGraph
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.presentation.navigation.GalleryRoute
import com.example.photogallery.presentation.navigation.photoGraph
import com.example.photogallery.upload.presentation.UploadViewModel
import com.example.photogallery.upload.presentation.navigation.UploadRoute
import com.example.photogallery.upload.presentation.navigation.UploadedPhotoDetailRoute
import com.example.photogallery.upload.presentation.navigation.uploadGraph

@Composable
fun AppNavHost(
    onToggleTheme: () -> Unit,
    isDarkTheme: Boolean,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()

    when (session) {
        AuthSession.Loading -> {
            Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }

        AuthSession.SignedOut -> {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = AuthRoute) {
                authGraph()
            }
        }

        is AuthSession.SignedIn -> {
            val user = (session as AuthSession.SignedIn).user
            val navController = rememberNavController()
            val uploadViewModel: UploadViewModel = hiltViewModel()
            val uploadUiState by uploadViewModel.uiState.collectAsStateWithLifecycle()
            val uploadedAsPhotos = uploadUiState.uploadedPhotos.map { u ->
                Photo(
                    id = -u.id.toInt(),
                    albumId = -1,
                    title = u.fileName,
                    url = u.driveUrl,
                    thumbnailUrl = u.localUri,
                    time = u.time,
                    note = u.note,
                )
            }
            NavHost(navController = navController, startDestination = GalleryRoute) {
                photoGraph(
                    navController = navController,
                    onSignOut = authViewModel::signOut,
                    onNavigateToUpload = { navController.navigate(UploadRoute) },
                    uploadedPhotos = uploadedAsPhotos,
                    onPhotoClick = { photo ->
                        navController.navigate(UploadedPhotoDetailRoute(uploadId = -photo.id.toLong()))
                    },
                    onToggleTheme = onToggleTheme,
                    isDarkTheme = isDarkTheme,
                    userName = user.displayName,
                    userEmail = user.email,
                    userPhotoUrl = user.photoUrl,
                )
                uploadGraph(navController)
            }
        }
    }
}
