package com.example.photogallery.upload.domain.usecase

import com.example.photogallery.upload.domain.repository.UploadRepository
import javax.inject.Inject

class UpdateTimeUseCase @Inject constructor(
    private val uploadRepository: UploadRepository,
) {
    suspend operator fun invoke(id: Long, time: Long) =
        uploadRepository.updateTime(id, time)
}
