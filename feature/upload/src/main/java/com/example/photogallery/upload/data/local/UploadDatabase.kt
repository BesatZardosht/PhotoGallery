package com.example.photogallery.upload.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.photogallery.upload.data.local.dao.UploadedPhotoDao
import com.example.photogallery.upload.data.local.entity.UploadedPhotoEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE uploaded_photos ADD COLUMN note TEXT")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE uploaded_photos ADD COLUMN time INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE uploaded_photos SET time = uploadedAt WHERE time = 0")
    }
}

@Database(
    entities = [UploadedPhotoEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class UploadDatabase : RoomDatabase() {
    abstract fun uploadedPhotoDao(): UploadedPhotoDao
}
