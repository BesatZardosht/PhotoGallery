package com.example.photogallery.data.remote.api

import com.example.photogallery.data.remote.dto.PhotoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface PhotoApiService {

    @GET("photos")
    suspend fun getPhotos(
        @Query("_limit") limit: Int = 30,
    ): List<PhotoDto>
}
