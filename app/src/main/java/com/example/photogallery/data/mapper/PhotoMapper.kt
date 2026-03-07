package com.example.photogallery.data.mapper

import com.example.photogallery.data.local.entity.PhotoEntity
import com.example.photogallery.data.remote.dto.PhotoDto
import com.example.photogallery.domain.model.Photo

fun PhotoDto.toEntity() = PhotoEntity(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

fun PhotoEntity.toDomain() = Photo(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)
