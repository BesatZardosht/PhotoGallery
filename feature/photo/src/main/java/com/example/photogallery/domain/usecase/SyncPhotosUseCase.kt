package com.example.photogallery.domain.usecase

import com.example.photogallery.domain.repository.PhotoRepository
import javax.inject.Inject

class SyncPhotosUseCase @Inject constructor(
    private val repository: PhotoRepository,
) {
    suspend operator fun invoke() = repository.syncPhotos()
}
