package com.example.photogallery.upload.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.photogallery.upload.domain.model.UploadedPhoto

@Entity(tableName = "uploaded_photos")
data class UploadedPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileId: String,
    val fileName: String,
    val driveUrl: String,
    val localUri: String,
    val uploadedAt: Long = System.currentTimeMillis(),
    val time: Long = uploadedAt,
    val note: String? = null,
)

fun UploadedPhotoEntity.toDomain() = UploadedPhoto(
    id = id,
    fileId = fileId,
    fileName = fileName,
    driveUrl = driveUrl,
    localUri = localUri,
    uploadedAt = uploadedAt,
    time = time,
    note = note,
)
