package com.example.photogallery.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.photogallery.domain.repository.PhotoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: PhotoRepository,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = try {
        repository.syncPhotos()
        Result.success()
    } catch (e: Exception) {
        if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
    }

    companion object {
        const val WORK_NAME = "photo_gallery_sync"
        private const val MAX_RETRIES = 3
    }
}
