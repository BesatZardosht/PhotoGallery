package com.example.photogallery.upload.domain.usecase

import com.example.photogallery.upload.domain.model.UploadedPhoto
import com.example.photogallery.upload.domain.repository.UploadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUploadedPhotoByIdUseCase @Inject constructor(
    private val uploadRepository: UploadRepository,
) {
    operator fun invoke(id: Long): Flow<UploadedPhoto?> =
        uploadRepository.getUploadedPhotoById(id)
}
