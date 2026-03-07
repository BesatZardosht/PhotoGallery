package com.example.photogallery.upload.domain.repository

import android.net.Uri
import com.example.photogallery.upload.domain.model.UploadedPhoto
import kotlinx.coroutines.flow.Flow

interface UploadRepository {
    /** Emits the list of photos previously uploaded to Drive, newest first. */
    fun getUploadedPhotos(): Flow<List<UploadedPhoto>>

    /**
     * Compresses [uri], uploads it to Google Drive using [accessToken],
     * persists the resulting Drive URL in the local DB, and returns the saved record.
     */
    suspend fun uploadToDrive(uri: Uri, fileName: String, accessToken: String): UploadedPhoto
}
