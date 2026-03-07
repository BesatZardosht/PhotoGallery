package com.example.photogallery.auth.domain.usecase

import com.example.photogallery.auth.domain.model.AuthUser
import com.example.photogallery.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke(): Flow<AuthUser?> = repository.currentUser
}
