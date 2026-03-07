package com.example.photogallery.data.repository

import com.example.photogallery.data.local.dao.PhotoDao
import com.example.photogallery.data.mapper.toDomain
import com.example.photogallery.data.mapper.toEntity
import com.example.photogallery.data.remote.api.PhotoApiService
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PhotoRepositoryImpl @Inject constructor(
    private val api: PhotoApiService,
    private val dao: PhotoDao,
) : PhotoRepository {

    /**
     * Room is the Single Source of Truth. The UI always reads from the local
     * database; the remote sync writes to it and Room emits the update.
     */
    override fun getPhotos(): Flow<List<Photo>> =
        dao.getAllPhotos().map { entities -> entities.map { it.toDomain() } }

    override suspend fun syncPhotos() {
        val remotePhotos = api.getPhotos()
        dao.upsertPhotos(remotePhotos.map { it.toEntity() })
    }
}
