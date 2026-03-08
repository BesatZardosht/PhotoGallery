package com.example.photogallery.upload.domain.usecase

import com.example.photogallery.upload.domain.repository.UploadRepository
import javax.inject.Inject

class DeleteUploadedPhotoUseCase @Inject constructor(
    private val repository: UploadRepository,
) {
    suspend operator fun invoke(id: Long, fileId: String, accessToken: String) =
        repository.deletePhoto(id, fileId, accessToken)
}
