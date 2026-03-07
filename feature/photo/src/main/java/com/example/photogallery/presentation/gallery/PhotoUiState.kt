package com.example.photogallery.presentation.gallery

import com.example.photogallery.domain.model.Photo

sealed interface PhotoUiState {
    data object Loading : PhotoUiState
    data class Success(val photos: List<Photo>) : PhotoUiState
    data class Error(val message: String) : PhotoUiState
}
