package com.example.photogallery.upload.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.photogallery.upload.data.local.dao.UploadedPhotoDao
import com.example.photogallery.upload.data.local.entity.UploadedPhotoEntity

@Database(
    entities = [UploadedPhotoEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class UploadDatabase : RoomDatabase() {
    abstract fun uploadedPhotoDao(): UploadedPhotoDao
}
