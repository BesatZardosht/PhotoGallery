package com.example.photogallery.data.mapper

import com.example.photogallery.data.local.entity.PhotoEntity
import com.example.photogallery.data.remote.dto.PhotoDto
import com.example.photogallery.domain.model.Photo

fun PhotoDto.toEntity() = PhotoEntity(
    id = id.toInt(),
    albumId = 0,
    title = author,
    // Medium resolution for the detail view (capped at 1080 wide)
    url = "https://picsum.photos/id/$id/1080/720",
    // Square crop for the 3-column grid thumbnails
    thumbnailUrl = "https://picsum.photos/id/$id/400/400",
)

fun PhotoEntity.toDomain() = Photo(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)
