package com.example.photogallery.upload.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
private const val FOLDER_NAME = "Photo Gallery"
private const val FOLDER_MIME = "application/vnd.google-apps.folder"

@Serializable
private data class DriveFileResponse(val id: String)

@Serializable
private data class DriveFileListResponse(val files: List<DriveFileResponse>)

class DriveUploadService(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
) {
    // Cache the folder ID for the lifetime of the process
    private var cachedFolderId: String? = null

    /**
     * Ensures the "Photo Gallery" folder exists in Drive, then uploads [imageBytes]
     * into that folder. Returns the Drive file ID of the newly created file.
     */
    suspend fun uploadFile(
        imageBytes: ByteArray,
        fileName: String,
        mimeType: String = "image/jpeg",
        accessToken: String,
    ): String = withContext(Dispatchers.IO) {
        val folderId = getOrCreateFolder(accessToken)
        uploadToFolder(imageBytes, fileName, mimeType, folderId, accessToken)
    }

    private fun getOrCreateFolder(accessToken: String): String {
        cachedFolderId?.let { return it }

        // Search for an existing folder with the same name
        val searchUrl = DRIVE_FILES_URL.toHttpUrl().newBuilder()
            .addQueryParameter(
                "q",
                "name='$FOLDER_NAME' and mimeType='$FOLDER_MIME' and trashed=false",
            )
            .addQueryParameter("fields", "files(id)")
            .build()

        val searchRequest = Request.Builder()
            .url(searchUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()

        val searchResponse = okHttpClient.newCall(searchRequest).execute()
        if (!searchResponse.isSuccessful) {
            throw IOException("Drive folder search failed (${searchResponse.code}): ${searchResponse.body?.string()}")
        }

        val searchBody = searchResponse.body?.string()
            ?: throw IOException("Empty response from Drive folder search")
        val existingFiles = json.decodeFromString<DriveFileListResponse>(searchBody).files

        if (existingFiles.isNotEmpty()) {
            return existingFiles.first().id.also { cachedFolderId = it }
        }

        // Folder not found — create it
        val createBody = """{"name":"$FOLDER_NAME","mimeType":"$FOLDER_MIME"}"""
        val createRequest = Request.Builder()
            .url("$DRIVE_FILES_URL?fields=id")
            .addHeader("Authorization", "Bearer $accessToken")
            .post(createBody.toRequestBody("application/json; charset=UTF-8".toMediaType()))
            .build()

        val createResponse = okHttpClient.newCall(createRequest).execute()
        if (!createResponse.isSuccessful) {
            throw IOException("Drive folder creation failed (${createResponse.code}): ${createResponse.body?.string()}")
        }

        val createBody2 = createResponse.body?.string()
            ?: throw IOException("Empty response from Drive folder creation")

        return json.decodeFromString<DriveFileResponse>(createBody2).id.also { cachedFolderId = it }
    }

    private fun uploadToFolder(
        imageBytes: ByteArray,
        fileName: String,
        mimeType: String,
        folderId: String,
        accessToken: String,
    ): String {
        val metadataJson = """{"name":"$fileName","mimeType":"$mimeType","parents":["$folderId"]}"""

        val multipartBody = MultipartBody.Builder("drive_upload_boundary")
            .setType("multipart/related".toMediaType())
            .addPart(metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType()))
            .addPart(imageBytes.toRequestBody(mimeType.toMediaType()))
            .build()

        val uploadUrl = DRIVE_UPLOAD_URL.toHttpUrl().newBuilder()
            .addQueryParameter("uploadType", "multipart")
            .addQueryParameter("fields", "id")
            .build()

        val request = Request.Builder()
            .url(uploadUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .post(multipartBody)
            .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IOException("Drive upload failed (${response.code}): ${response.body?.string()}")
        }

        val responseBody = response.body?.string()
            ?: throw IOException("Empty response from Drive upload")

        return json.decodeFromString<DriveFileResponse>(responseBody).id
    }

    suspend fun replaceFile(
        fileId: String,
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg",
        accessToken: String,
    ) = withContext(Dispatchers.IO) {
        val metadataJson = "{}"
        val multipartBody = MultipartBody.Builder("drive_upload_boundary")
            .setType("multipart/related".toMediaType())
            .addPart(metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType()))
            .addPart(imageBytes.toRequestBody(mimeType.toMediaType()))
            .build()

        val uploadUrl = "$DRIVE_UPLOAD_URL/$fileId".toHttpUrl().newBuilder()
            .addQueryParameter("uploadType", "multipart")
            .build()

        val request = Request.Builder()
            .url(uploadUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .patch(multipartBody)
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Drive replace failed (${response.code}): ${response.body?.string()}")
            }
        }
    }

    suspend fun deleteFile(fileId: String, accessToken: String) = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$DRIVE_FILES_URL/$fileId")
            .addHeader("Authorization", "Bearer $accessToken")
            .delete()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful && response.code != 404) {
                throw IOException("Drive delete failed (${response.code}): ${response.body?.string()}")
            }
        }
    }
}
