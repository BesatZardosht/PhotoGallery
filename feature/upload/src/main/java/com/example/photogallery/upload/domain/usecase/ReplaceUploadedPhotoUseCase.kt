package com.example.photogallery.upload.domain.usecase

import android.net.Uri
import com.example.photogallery.upload.domain.repository.UploadRepository
import javax.inject.Inject

class ReplaceUploadedPhotoUseCase @Inject constructor(
    private val repository: UploadRepository,
) {
    suspend operator fun invoke(id: Long, fileId: String, uri: Uri, accessToken: String) =
        repository.replacePhoto(id, fileId, uri, accessToken)
}
