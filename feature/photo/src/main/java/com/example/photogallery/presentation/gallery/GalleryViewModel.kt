package com.example.photogallery.presentation.gallery

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.usecase.GetPhotosUseCase
import com.example.photogallery.domain.usecase.SyncPhotosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    getPhotosUseCase: GetPhotosUseCase,
    private val syncPhotosUseCase: SyncPhotosUseCase,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val uiState: StateFlow<PhotoUiState> = getPhotosUseCase()
        .map<List<Photo>, PhotoUiState> { PhotoUiState.Success(it) }
        .catch { emit(PhotoUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PhotoUiState.Loading,
        )

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            runCatching { syncPhotosUseCase() }
            _isRefreshing.value = false
        }
    }

    fun downloadPhoto(photo: Photo) {
        val request = DownloadManager.Request(photo.url.toUri())
            .setTitle(photo.title)
            .setDescription("Downloading photo")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_PICTURES,
                "PhotoGallery/${photo.id}.jpg",
            )
            .setAllowedOverMetered(false)
            .setAllowedOverRoaming(false)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    }
}
