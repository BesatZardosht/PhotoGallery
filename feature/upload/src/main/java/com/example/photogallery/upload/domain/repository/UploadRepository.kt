package com.example.photogallery.upload.domain.repository

import android.net.Uri
import com.example.photogallery.upload.domain.model.UploadedPhoto
import kotlinx.coroutines.flow.Flow

interface UploadRepository {
    fun getUploadedPhotos(): Flow<List<UploadedPhoto>>
    fun getUploadedPhotoById(id: Long): Flow<UploadedPhoto?>
    suspend fun uploadToDrive(uri: Uri, fileName: String, accessToken: String, note: String?, time: Long): UploadedPhoto
    suspend fun updateNote(id: Long, note: String?)
    suspend fun updateTime(id: Long, time: Long)
    suspend fun replacePhoto(id: Long, fileId: String, uri: Uri, accessToken: String)
    suspend fun deletePhoto(id: Long, fileId: String, accessToken: String)
}
