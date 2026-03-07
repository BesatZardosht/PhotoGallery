package com.example.photogallery.domain.usecase

import com.example.photogallery.domain.repository.PhotoRepository
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SyncPhotosUseCaseTest {

    private val repository = mockk<PhotoRepository>()
    private val useCase = SyncPhotosUseCase(repository)

    @Test
    fun `invoke calls syncPhotos on the repository exactly once`() = runTest {
        coJustRun { repository.syncPhotos() }

        useCase()

        coVerify(exactly = 1) { repository.syncPhotos() }
    }
}
