package com.example.photogallery.data.repository

import app.cash.turbine.test
import com.example.photogallery.data.local.dao.PhotoDao
import com.example.photogallery.data.local.entity.PhotoEntity
import com.example.photogallery.data.remote.api.PhotoApiService
import com.example.photogallery.data.remote.dto.PhotoDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoRepositoryImplTest {

    private val api = mockk<PhotoApiService>()
    private val dao = mockk<PhotoDao>()
    private val repository = PhotoRepositoryImpl(api, dao)

    private val entities = listOf(
        PhotoEntity(
            id = 10,
            albumId = 0,
            title = "Steve McCurry",
            url = "https://picsum.photos/id/10/1080/720",
            thumbnailUrl = "https://picsum.photos/id/10/400/400",
        )
    )

    private val dtos = listOf(
        PhotoDto(
            id = "10",
            author = "Steve McCurry",
            width = 2500,
            height = 1667,
            downloadUrl = "https://picsum.photos/id/10/2500/1667",
        )
    )

    @Test
    fun `getPhotos maps entities from dao to domain models`() = runTest {
        every { dao.getAllPhotos() } returns flowOf(entities)

        repository.getPhotos().test {
            val photos = awaitItem()
            assertEquals(1, photos.size)
            assertEquals(10, photos[0].id)
            assertEquals("Steve McCurry", photos[0].title)
            assertEquals("https://picsum.photos/id/10/1080/720", photos[0].url)
            awaitComplete()
        }
    }

    @Test
    fun `getPhotos emits empty list when dao is empty`() = runTest {
        every { dao.getAllPhotos() } returns flowOf(emptyList())

        repository.getPhotos().test {
            assertEquals(emptyList<Any>(), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `syncPhotos fetches from api and upserts to dao`() = runTest {
        coEvery { api.getPhotos() } returns dtos
        coEvery { dao.upsertPhotos(any()) } returns Unit

        repository.syncPhotos()

        coVerify(exactly = 1) { api.getPhotos() }
        coVerify(exactly = 1) { dao.upsertPhotos(any()) }
    }

    @Test
    fun `syncPhotos propagates api exceptions`() = runTest {
        coEvery { api.getPhotos() } throws RuntimeException("No internet")

        runCatching { repository.syncPhotos() }
            .also { result -> assert(result.isFailure) }
    }
}
