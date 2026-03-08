package com.example.photogallery.upload.domain.usecase

import com.example.photogallery.upload.domain.repository.UploadRepository
import javax.inject.Inject

class RenameUploadedPhotoUseCase @Inject constructor(
    private val repository: UploadRepository,
) {
    suspend operator fun invoke(id: Long, fileName: String) =
        repository.renamePhoto(id, fileName)
}
