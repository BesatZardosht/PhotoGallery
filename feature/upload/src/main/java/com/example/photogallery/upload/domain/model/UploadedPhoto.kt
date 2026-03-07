package com.example.photogallery.upload.domain.model

data class UploadedPhoto(
    val id: Long,
    val fileId: String,
    val fileName: String,
    val driveUrl: String,
    val localUri: String,
    val uploadedAt: Long,
    val time: Long,
    val note: String? = null,
)
