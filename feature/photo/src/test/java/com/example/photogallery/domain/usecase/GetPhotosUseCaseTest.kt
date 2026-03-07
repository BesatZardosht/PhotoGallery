package com.example.photogallery.domain.usecase

import app.cash.turbine.test
import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.repository.PhotoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetPhotosUseCaseTest {

    private val repository = mockk<PhotoRepository>()
    private val useCase = GetPhotosUseCase(repository)

    private val photos = listOf(
        Photo(id = 1, albumId = 0, title = "Author A", url = "url1", thumbnailUrl = "thumb1"),
        Photo(id = 2, albumId = 0, title = "Author B", url = "url2", thumbnailUrl = "thumb2"),
    )

    @Test
    fun `invoke delegates to repository getPhotos`() {
        every { repository.getPhotos() } returns flowOf(photos)
        useCase()
        verify(exactly = 1) { repository.getPhotos() }
    }

    @Test
    fun `invoke emits the list returned by the repository`() = runTest {
        every { repository.getPhotos() } returns flowOf(photos)

        useCase().test {
            assertEquals(photos, awaitItem())
            awaitComplete()
        }
    }
}
