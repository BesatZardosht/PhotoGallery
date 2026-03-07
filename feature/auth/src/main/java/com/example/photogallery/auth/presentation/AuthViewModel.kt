package com.example.photogallery.auth.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photogallery.auth.domain.model.AuthUser
import com.example.photogallery.auth.domain.usecase.GetCurrentUserUseCase
import com.example.photogallery.auth.domain.usecase.SignInWithGoogleUseCase
import com.example.photogallery.auth.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Tri-state auth session used to gate navigation. */
sealed interface AuthSession {
    data object Loading : AuthSession
    data object SignedOut : AuthSession
    data class SignedIn(val user: AuthUser) : AuthSession
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    getCurrentUserUseCase: GetCurrentUserUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

    /** Tri-state: Loading (DataStore not yet read) → SignedIn / SignedOut. */
    val session: StateFlow<AuthSession> = getCurrentUserUseCase()
        .map { user -> if (user != null) AuthSession.SignedIn(user) else AuthSession.SignedOut }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthSession.Loading)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            runCatching { signInWithGoogleUseCase(activityContext) }
                .onSuccess { _uiState.value = AuthUiState.Idle }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "Sign-in failed") }
        }
    }

    fun signOut() {
        viewModelScope.launch { signOutUseCase() }
    }

    fun clearError() {
        _uiState.value = AuthUiState.Idle
    }
}
