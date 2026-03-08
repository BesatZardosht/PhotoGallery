package com.example.photogallery.upload.presentation.detail

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.photogallery.upload.domain.model.UploadedPhoto
import com.example.photogallery.upload.domain.usecase.DeleteUploadedPhotoUseCase
import com.example.photogallery.upload.domain.usecase.GetUploadedPhotoByIdUseCase
import com.example.photogallery.upload.domain.usecase.ReplaceUploadedPhotoUseCase
import com.example.photogallery.upload.domain.usecase.UpdateNoteUseCase
import com.example.photogallery.upload.domain.usecase.UpdateTimeUseCase
import com.example.photogallery.upload.presentation.navigation.UploadedPhotoDetailRoute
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

sealed class DetailEvent {
    data class RequestDriveAuth(val pendingIntent: PendingIntent) : DetailEvent()
    data class ShowError(val message: String) : DetailEvent()
    data object PhotoDeleted : DetailEvent()
    data object ReplaceSuccess : DetailEvent()
}

@HiltViewModel
class UploadedPhotoDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getUploadedPhotoByIdUseCase: GetUploadedPhotoByIdUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val updateTimeUseCase: UpdateTimeUseCase,
    private val replaceUploadedPhotoUseCase: ReplaceUploadedPhotoUseCase,
    private val deleteUploadedPhotoUseCase: DeleteUploadedPhotoUseCase,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val uploadId: Long = savedStateHandle.toRoute<UploadedPhotoDetailRoute>().uploadId

    val photo: StateFlow<UploadedPhoto?> = getUploadedPhotoByIdUseCase(uploadId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _events = MutableSharedFlow<DetailEvent>()
    val events: SharedFlow<DetailEvent> = _events.asSharedFlow()

    private val _isReplacing = MutableStateFlow(false)
    val isReplacing: StateFlow<Boolean> = _isReplacing.asStateFlow()

    private var pendingReplaceUri: Uri? = null
    private var pendingDelete = false

    // ── Save changes (note + time together) ───────────────────────────────

    fun saveNote(note: String) {
        viewModelScope.launch {
            updateNoteUseCase(uploadId, note.trimEnd().ifBlank { null })
        }
    }

    fun updateTime(time: Long) {
        viewModelScope.launch {
            updateTimeUseCase(uploadId, time)
        }
    }

    // ── Replace ────────────────────────────────────────────────────────────

    fun startReplace(uri: Uri) {
        viewModelScope.launch {
            val authResult = try {
                requestDriveAuthorization()
            } catch (e: Exception) {
                _events.emit(DetailEvent.ShowError(e.message ?: "Drive authorization failed"))
                return@launch
            }

            if (authResult.hasResolution()) {
                pendingReplaceUri = uri
                _events.emit(DetailEvent.RequestDriveAuth(authResult.pendingIntent!!))
                return@launch
            }

            val accessToken = authResult.accessToken
            if (accessToken == null) {
                _events.emit(DetailEvent.ShowError("Could not obtain Drive access token"))
                return@launch
            }

            doReplace(uri, accessToken)
        }
    }

    // ── Delete ─────────────────────────────────────────────────────────────

    fun deletePhoto() {
        viewModelScope.launch {
            val authResult = try {
                requestDriveAuthorization()
            } catch (e: Exception) {
                _events.emit(DetailEvent.ShowError(e.message ?: "Drive authorization failed"))
                return@launch
            }

            if (authResult.hasResolution()) {
                pendingDelete = true
                _events.emit(DetailEvent.RequestDriveAuth(authResult.pendingIntent!!))
                return@launch
            }

            val accessToken = authResult.accessToken
            if (accessToken == null) {
                _events.emit(DetailEvent.ShowError("Could not obtain Drive access token"))
                return@launch
            }

            doDelete(accessToken)
        }
    }

    // ── Auth result callback ───────────────────────────────────────────────

    fun onDriveAuthResult(data: Intent?) {
        when {
            pendingReplaceUri != null -> {
                val uri = pendingReplaceUri!!
                pendingReplaceUri = null
                viewModelScope.launch {
                    val accessToken = resolveAccessToken(data) ?: return@launch
                    doReplace(uri, accessToken)
                }
            }
            pendingDelete -> {
                pendingDelete = false
                viewModelScope.launch {
                    val accessToken = resolveAccessToken(data) ?: return@launch
                    doDelete(accessToken)
                }
            }
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private suspend fun doReplace(uri: Uri, accessToken: String) {
        val fileId = photo.value?.fileId ?: return
        _isReplacing.value = true
        try {
            replaceUploadedPhotoUseCase(uploadId, fileId, uri, accessToken)
            _events.emit(DetailEvent.ReplaceSuccess)
        } catch (e: Exception) {
            _events.emit(DetailEvent.ShowError(e.message ?: "Replace failed"))
        } finally {
            _isReplacing.value = false
        }
    }

    private suspend fun doDelete(accessToken: String) {
        val fileId = photo.value?.fileId ?: return
        try {
            deleteUploadedPhotoUseCase(uploadId, fileId, accessToken)
            _events.emit(DetailEvent.PhotoDeleted)
        } catch (e: Exception) {
            _events.emit(DetailEvent.ShowError(e.message ?: "Delete failed"))
        }
    }

    private suspend fun resolveAccessToken(data: Intent?): String? {
        if (data == null) {
            _events.emit(DetailEvent.ShowError("Drive authorization was cancelled"))
            return null
        }
        return try {
            Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
                .accessToken
                .also { if (it == null) _events.emit(DetailEvent.ShowError("No access token after authorization")) }
        } catch (e: Exception) {
            _events.emit(DetailEvent.ShowError("Failed to read auth result: ${e.message}"))
            null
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
}
