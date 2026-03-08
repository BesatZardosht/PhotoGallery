package com.example.photogallery.domain.model

data class Photo(
    val id: Int,
    val albumId: Int,
    val title: String,
    val url: String,
    val thumbnailUrl: String,
    val time: Long = 0L,
    val note: String? = null,
)
