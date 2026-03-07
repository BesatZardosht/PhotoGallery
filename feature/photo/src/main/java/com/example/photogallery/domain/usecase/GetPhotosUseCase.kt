package com.example.photogallery.domain.usecase

import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPhotosUseCase @Inject constructor(
    private val repository: PhotoRepository,
) {
    operator fun invoke(): Flow<List<Photo>> = repository.getPhotos()
}
