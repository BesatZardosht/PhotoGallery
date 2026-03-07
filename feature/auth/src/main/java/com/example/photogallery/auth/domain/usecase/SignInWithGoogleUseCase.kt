package com.example.photogallery.auth.domain.usecase

import android.content.Context
import com.example.photogallery.auth.domain.model.AuthUser
import com.example.photogallery.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(activityContext: Context): AuthUser =
        repository.signInWithGoogle(activityContext)
}
