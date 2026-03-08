package com.example.photogallery.upload.domain.usecase

import android.net.Uri
import com.example.photogallery.upload.domain.model.UploadedPhoto
import com.example.photogallery.upload.domain.repository.UploadRepository
import javax.inject.Inject

class UploadPhotoUseCase @Inject constructor(
    private val uploadRepository: UploadRepository,
) {
    suspend operator fun invoke(
        uri: Uri,
        fileName: String,
        accessToken: String,
        note: String?,
        time: Long,
    ): UploadedPhoto = uploadRepository.uploadToDrive(uri, fileName, accessToken, note, time)
}
