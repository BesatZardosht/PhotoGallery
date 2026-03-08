package com.example.photogallery.upload.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.net.toUri
import com.example.photogallery.upload.data.local.dao.UploadedPhotoDao
import com.example.photogallery.upload.data.local.entity.UploadedPhotoEntity
import com.example.photogallery.upload.data.local.entity.toDomain
import com.example.photogallery.upload.data.remote.DriveUploadService
import com.example.photogallery.upload.domain.model.UploadedPhoto
import com.example.photogallery.upload.domain.repository.UploadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

class UploadRepositoryImpl(
    private val dao: UploadedPhotoDao,
    private val driveUploadService: DriveUploadService,
    private val context: Context,
) : UploadRepository {

    override fun getUploadedPhotos(): Flow<List<UploadedPhoto>> =
        dao.getAllUploadedPhotos().map { entities -> entities.map { it.toDomain() } }

    override fun getUploadedPhotoById(id: Long): Flow<UploadedPhoto?> =
        dao.getById(id).map { it?.toDomain() }

    override suspend fun updateNote(id: Long, note: String?) = dao.updateNote(id, note)
    override suspend fun updateTime(id: Long, time: Long) = dao.updateTime(id, time)
    override suspend fun replacePhoto(id: Long, fileId: String, uri: Uri, accessToken: String) =
        withContext(Dispatchers.IO) {
            val imageBytes = compressImage(uri)
            driveUploadService.replaceFile(fileId, imageBytes, accessToken = accessToken)
            // Delete old local file so stale data doesn't accumulate
            val oldLocalUri = dao.getByIdOnce(id)?.localUri
            oldLocalUri?.let { File(Uri.parse(it).path ?: return@let).delete() }
            // Use a unique filename so the URI changes and Coil doesn't serve a cached version
            val localUri = saveToInternalStorage(imageBytes, "${fileId}_${System.currentTimeMillis()}.jpg")
            dao.updateLocalUri(id, localUri.toString())
        }

    override suspend fun deletePhoto(id: Long, fileId: String, accessToken: String) =
        withContext(Dispatchers.IO) {
            driveUploadService.deleteFile(fileId, accessToken)
            val localUri = dao.getByIdOnce(id)?.localUri
            dao.deleteById(id)
            localUri?.let { File(it.toUri().path ?: return@let).delete() }
            Unit
        }

    override suspend fun uploadToDrive(
        uri: Uri,
        fileName: String,
        accessToken: String,
        note: String?,
        time: Long,
    ): UploadedPhoto = withContext(Dispatchers.IO) {
        val imageBytes = compressImage(uri)

        val fileId = driveUploadService.uploadFile(
            imageBytes = imageBytes,
            fileName = fileName,
            accessToken = accessToken,
        )

        val driveUrl = "https://drive.google.com/file/d/$fileId/view"
        val localUri = saveToInternalStorage(imageBytes, "$fileId.jpg")

        val entity = UploadedPhotoEntity(
            fileId = fileId,
            fileName = fileName,
            driveUrl = driveUrl,
            localUri = localUri.toString(),
            note = note?.takeIf { it.isNotBlank() },
            time = time,
        )
        val insertedId = dao.insert(entity)
        entity.copy(id = insertedId).toDomain()
    }

    private fun compressImage(uri: Uri): ByteArray {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Cannot open URI: $uri")
        val original = inputStream.use { BitmapFactory.decodeStream(it) }
            ?: throw IOException("Cannot decode image from URI: $uri")

        val bitmap = if (original.width > MAX_IMAGE_DIMENSION || original.height > MAX_IMAGE_DIMENSION) {
            val scale = MAX_IMAGE_DIMENSION.toFloat() / maxOf(original.width, original.height)
            val scaled = Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt(),
                (original.height * scale).toInt(),
                true,
            )
            original.recycle()
            scaled
        } else {
            original
        }

        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            bitmap.recycle()
            out.toByteArray()
        }
    }

    companion object {
        private const val MAX_IMAGE_DIMENSION = 1920
    }

    private fun photosDir(): File = File(context.filesDir, "photos").also { it.mkdirs() }

    private fun saveToInternalStorage(imageBytes: ByteArray, fileName: String): Uri {
        val file = File(photosDir(), fileName)
        file.writeBytes(imageBytes)
        return file.toUri()
    }
}
