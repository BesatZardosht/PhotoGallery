package com.example.photogallery.upload.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.photogallery.upload.domain.model.UploadedPhoto
import com.example.photogallery.upload.domain.usecase.GetUploadedPhotoByIdUseCase
import com.example.photogallery.upload.domain.usecase.UpdateNoteUseCase
import com.example.photogallery.upload.domain.usecase.UpdateTimeUseCase
import com.example.photogallery.upload.presentation.navigation.UploadedPhotoDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UploadedPhotoDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getUploadedPhotoByIdUseCase: GetUploadedPhotoByIdUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val updateTimeUseCase: UpdateTimeUseCase,
) : ViewModel() {

    private val uploadId: Long = savedStateHandle.toRoute<UploadedPhotoDetailRoute>().uploadId

    val photo: StateFlow<UploadedPhoto?> = getUploadedPhotoByIdUseCase(uploadId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun saveNote(note: String) {
        viewModelScope.launch {
            updateNoteUseCase(uploadId, note.trimEnd().ifBlank { null })
        }
    }

    fun deleteNote() {
        viewModelScope.launch { updateNoteUseCase(uploadId, null) }
    }

    fun updateTime(time: Long) {
        viewModelScope.launch { updateTimeUseCase(uploadId, time) }
    }
}
