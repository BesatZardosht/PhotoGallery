package com.example.photogallery.presentation.gallery

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.usecase.GetPhotosUseCase
import com.example.photogallery.domain.usecase.SyncPhotosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PREFS_NAME = "gallery_prefs"
private const val KEY_VIEW_MODE = "view_mode_grid"

@HiltViewModel
class GalleryViewModel @Inject constructor(
    getPhotosUseCase: GetPhotosUseCase,
    private val syncPhotosUseCase: SyncPhotosUseCase,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isGridView = MutableStateFlow(prefs.getBoolean(KEY_VIEW_MODE, true))
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    fun setGridView(grid: Boolean) {
        _isGridView.value = grid
        prefs.edit().putBoolean(KEY_VIEW_MODE, grid).apply()
    }

    val uiState: StateFlow<PhotoUiState> = getPhotosUseCase()
        .map<List<Photo>, PhotoUiState> { PhotoUiState.Success(it) }
        .catch { emit(PhotoUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PhotoUiState.Loading,
        )

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            runCatching { syncPhotosUseCase() }
            _isRefreshing.value = false
        }
    }

}

