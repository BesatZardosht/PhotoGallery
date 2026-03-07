package com.example.photogallery.domain.repository

import com.example.photogallery.domain.model.Photo
import kotlinx.coroutines.flow.Flow

interface PhotoRepository {
    /** Emits the locally cached list. Room drives updates automatically. */
    fun getPhotos(): Flow<List<Photo>>

    /** Fetches remote data and writes it to the local cache. */
    suspend fun syncPhotos()
}
