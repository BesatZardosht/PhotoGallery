package com.example.photogallery.data.mapper

import com.example.photogallery.data.local.entity.PhotoEntity
import com.example.photogallery.data.remote.dto.PhotoDto
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoMapperTest {

    private val dto = PhotoDto(
        id = "42",
        author = "Ansel Adams",
        width = 5000,
        height = 3000,
        downloadUrl = "https://picsum.photos/id/42/5000/3000",
    )

    private val entity = PhotoEntity(
        id = 7,
        albumId = 0,
        title = "Henri Cartier-Bresson",
        url = "https://picsum.photos/id/7/1080/720",
        thumbnailUrl = "https://picsum.photos/id/7/400/400",
    )

    // ── PhotoDto.toEntity() ──────────────────────────────────────────────────

    @Test
    fun `toEntity parses string id to int`() {
        assertEquals(42, dto.toEntity().id)
    }

    @Test
    fun `toEntity maps author to title`() {
        assertEquals("Ansel Adams", dto.toEntity().title)
    }

    @Test
    fun `toEntity constructs thumbnail url from id`() {
        assertEquals("https://picsum.photos/id/42/400/400", dto.toEntity().thumbnailUrl)
    }

    @Test
    fun `toEntity constructs medium resolution url from id`() {
        assertEquals("https://picsum.photos/id/42/1080/720", dto.toEntity().url)
    }

    @Test
    fun `toEntity sets albumId to zero`() {
        assertEquals(0, dto.toEntity().albumId)
    }

    // ── PhotoEntity.toDomain() ───────────────────────────────────────────────

    @Test
    fun `toDomain maps all fields correctly`() {
        val photo = entity.toDomain()
        assertEquals(7, photo.id)
        assertEquals(0, photo.albumId)
        assertEquals("Henri Cartier-Bresson", photo.title)
        assertEquals("https://picsum.photos/id/7/1080/720", photo.url)
        assertEquals("https://picsum.photos/id/7/400/400", photo.thumbnailUrl)
    }
}
