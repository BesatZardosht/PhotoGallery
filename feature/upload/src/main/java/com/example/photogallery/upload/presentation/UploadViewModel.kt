package com.example.photogallery.upload.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.photogallery.upload.domain.usecase.GetUploadedPhotosUseCase
import com.example.photogallery.upload.domain.usecase.UploadPhotoUseCase
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

@HiltViewModel
class UploadViewModel @Inject constructor(
    getUploadedPhotosUseCase: GetUploadedPhotosUseCase,
    private val uploadPhotoUseCase: UploadPhotoUseCase,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = getUploadedPhotosUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        ).let { photosFlow ->
            // Merge the photos list into uiState
            viewModelScope.launch {
                photosFlow.collect { photos ->
                    _uiState.update { it.copy(uploadedPhotos = photos) }
                }
            }
            _uiState
        }

    private val _events = MutableSharedFlow<UploadEvent>()
    val events: SharedFlow<UploadEvent> = _events.asSharedFlow()

    // Holds the URI/name that is waiting for Drive authorization to complete
    private var pendingUri: Uri? = null
    private var pendingFileName: String? = null

    fun onPhotoSelected(uri: Uri) {
        _uiState.update { it.copy(selectedPhotoUri = uri, time = System.currentTimeMillis()) }
    }

    fun clearSelectedPhoto() {
        _uiState.update { it.copy(selectedPhotoUri = null) }
    }

    fun setNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun setTime(time: Long) {
        _uiState.update { it.copy(time = time) }
    }

    /** Entry point: request Drive auth then upload. */
    fun startUpload(uri: Uri, fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }

            val authResult = try {
                requestDriveAuthorization()
            } catch (e: Exception) {
                _events.emit(UploadEvent.ShowError(e.message ?: "Drive authorization failed"))
                _uiState.update { it.copy(isUploading = false) }
                return@launch
            }

            if (authResult.hasResolution()) {
                // User must grant Drive permission via system dialog
                pendingUri = uri
                pendingFileName = fileName
                _events.emit(UploadEvent.RequestDriveAuth(authResult.pendingIntent!!))
                _uiState.update { it.copy(isUploading = false) }
                return@launch
            }

            val accessToken = authResult.accessToken
            if (accessToken == null) {
                _events.emit(UploadEvent.ShowError("Could not obtain Drive access token"))
                _uiState.update { it.copy(isUploading = false) }
                return@launch
            }

            doUpload(uri, fileName, accessToken)
        }
    }

    /** Called from the Screen after the Drive authorization activity returns. */
    fun onDriveAuthResult(data: Intent?) {
        val uri = pendingUri ?: return
        val fileName = pendingFileName ?: return
        pendingUri = null
        pendingFileName = null

        viewModelScope.launch {
            if (data == null) {
                _events.emit(UploadEvent.ShowError("Drive authorization was cancelled"))
                return@launch
            }

            _uiState.update { it.copy(isUploading = true) }

            val authResult = try {
                Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
            } catch (e: Exception) {
                _events.emit(UploadEvent.ShowError("Failed to read auth result: ${e.message}"))
                _uiState.update { it.copy(isUploading = false) }
                return@launch
            }

            val accessToken = authResult.accessToken
            if (accessToken == null) {
                _events.emit(UploadEvent.ShowError("No access token returned after authorization"))
                _uiState.update { it.copy(isUploading = false) }
                return@launch
            }

            doUpload(uri, fileName, accessToken)
        }
    }

    private suspend fun requestDriveAuthorization() = suspendCancellableCoroutine { cont ->
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
            .build()

        Identity.getAuthorizationClient(context)
            .authorize(request)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resumeWithException(it) }
    }

    private fun doUpload(uri: Uri, fileName: String, accessToken: String) {
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val photo = uploadPhotoUseCase(
                    uri = uri,
                    fileName = fileName,
                    accessToken = accessToken,
                    note = state.note.takeIf { it.isNotBlank() },
                    time = state.time,
                )
                _events.emit(UploadEvent.UploadSuccess(photo.driveUrl))
                _uiState.update { it.copy(isUploading = false, selectedPhotoUri = null, note = "", time = System.currentTimeMillis()) }
            } catch (e: IOException) {
                _events.emit(UploadEvent.ShowError(e.message ?: "Upload failed"))
                _uiState.update { it.copy(isUploading = false) }
            }
        }
    }
}
