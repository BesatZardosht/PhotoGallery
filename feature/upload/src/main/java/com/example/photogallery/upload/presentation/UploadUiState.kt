package com.example.photogallery.upload.presentation

import android.app.PendingIntent
import android.net.Uri
import com.example.photogallery.upload.domain.model.UploadedPhoto

data class UploadUiState(
    val selectedPhotoUri: Uri? = null,
    val isUploading: Boolean = false,
    val uploadedPhotos: List<UploadedPhoto> = emptyList(),
    val note: String = "",
    val time: Long = System.currentTimeMillis(),
)

sealed class UploadEvent {
    /** Emitted when Drive needs the user to grant permissions via a system dialog. */
    data class RequestDriveAuth(val pendingIntent: PendingIntent) : UploadEvent()
    data class ShowError(val message: String) : UploadEvent()
    data class UploadSuccess(val driveUrl: String) : UploadEvent()
}
