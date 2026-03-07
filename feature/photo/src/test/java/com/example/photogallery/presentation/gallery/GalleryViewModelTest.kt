package com.example.photogallery.presentation.gallery

import com.example.photogallery.domain.model.Photo
import com.example.photogallery.domain.usecase.GetPhotosUseCase
import com.example.photogallery.domain.usecase.SyncPhotosUseCase
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GalleryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val getPhotosUseCase = mockk<GetPhotosUseCase>()
    private val syncPhotosUseCase = mockk<SyncPhotosUseCase>()

    private val photos = listOf(
        Photo(id = 1, albumId = 0, title = "Author A", url = "url1", thumbnailUrl = "thumb1"),
        Photo(id = 2, albumId = 0, title = "Author B", url = "url2", thumbnailUrl = "thumb2"),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        GalleryViewModel(getPhotosUseCase, syncPhotosUseCase, mockk())

    // ── uiState ──────────────────────────────────────────────────────────────

    @Test
    fun `uiState initial value is Loading`() {
        every { getPhotosUseCase() } returns flowOf(photos)
        assertEquals(PhotoUiState.Loading, createViewModel().uiState.value)
    }

    @Test
    fun `uiState emits Success when photos are available`() = runTest {
        every { getPhotosUseCase() } returns flowOf(photos)
        val vm = createViewModel()

        val states = mutableListOf<PhotoUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect { states.add(it) }
        }

        assertEquals(PhotoUiState.Loading, states[0])
        assertEquals(PhotoUiState.Success(photos), states[1])
    }

    @Test
    fun `uiState emits Error when upstream flow throws`() = runTest {
        every { getPhotosUseCase() } returns flow { throw RuntimeException("DB error") }
        val vm = createViewModel()

        val states = mutableListOf<PhotoUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect { states.add(it) }
        }

        assertTrue(states.last() is PhotoUiState.Error)
        assertEquals("DB error", (states.last() as PhotoUiState.Error).message)
    }

    @Test
    fun `uiState Error message falls back when exception has no message`() = runTest {
        every { getPhotosUseCase() } returns flow { throw RuntimeException() }
        val vm = createViewModel()

        val states = mutableListOf<PhotoUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect { states.add(it) }
        }

        assertEquals("Unknown error", (states.last() as PhotoUiState.Error).message)
    }

    // ── refresh ───────────────────────────────────────────────────────────────

    @Test
    fun `isRefreshing is false initially`() {
        every { getPhotosUseCase() } returns flowOf(photos)
        assertFalse(createViewModel().isRefreshing.value)
    }

    @Test
    fun `refresh calls syncPhotosUseCase`() = runTest {
        every { getPhotosUseCase() } returns flowOf(photos)
        coJustRun { syncPhotosUseCase() }

        createViewModel().refresh()

        coVerify(exactly = 1) { syncPhotosUseCase() }
    }

    @Test
    fun `isRefreshing is false after refresh completes`() = runTest {
        every { getPhotosUseCase() } returns flowOf(photos)
        coJustRun { syncPhotosUseCase() }

        val vm = createViewModel()
        vm.refresh()

        assertFalse(vm.isRefreshing.value)
    }

    @Test
    fun `isRefreshing is false after refresh fails`() = runTest {
        every { getPhotosUseCase() } returns flowOf(photos)
        coEvery { syncPhotosUseCase() } throws RuntimeException("timeout")

        val vm = createViewModel()
        vm.refresh()

        assertFalse(vm.isRefreshing.value)
    }
}
