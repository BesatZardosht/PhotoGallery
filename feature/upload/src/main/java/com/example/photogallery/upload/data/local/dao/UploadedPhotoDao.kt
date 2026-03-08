package com.example.photogallery.upload.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.photogallery.upload.data.local.entity.UploadedPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadedPhotoDao {

    @Query("SELECT * FROM uploaded_photos ORDER BY uploadedAt DESC")
    fun getAllUploadedPhotos(): Flow<List<UploadedPhotoEntity>>

    @Query("SELECT * FROM uploaded_photos WHERE id = :id")
    fun getById(id: Long): Flow<UploadedPhotoEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: UploadedPhotoEntity): Long

    @Query("UPDATE uploaded_photos SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Long, note: String?)

    @Query("UPDATE uploaded_photos SET time = :time WHERE id = :id")
    suspend fun updateTime(id: Long, time: Long)

    @Query("UPDATE uploaded_photos SET fileName = :fileName WHERE id = :id")
    suspend fun updateFileName(id: Long, fileName: String)

    @Query("DELETE FROM uploaded_photos WHERE id = :id")
    suspend fun deleteById(id: Long)
}
