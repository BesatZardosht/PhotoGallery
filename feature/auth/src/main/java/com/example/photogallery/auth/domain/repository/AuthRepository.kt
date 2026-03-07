package com.example.photogallery.auth.domain.repository

import android.content.Context
import com.example.photogallery.auth.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the current user, or null when signed out. Persists across app restarts. */
    val currentUser: Flow<AuthUser?>
    suspend fun signInWithGoogle(activityContext: Context): AuthUser
    suspend fun signOut()
}
