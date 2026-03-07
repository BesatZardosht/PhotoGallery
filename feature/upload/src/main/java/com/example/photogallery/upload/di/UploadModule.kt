package com.example.photogallery.upload.di

import android.content.Context
import androidx.room.Room
import com.example.photogallery.upload.data.local.MIGRATION_1_2
import com.example.photogallery.upload.data.local.MIGRATION_2_3
import com.example.photogallery.upload.data.local.UploadDatabase
import com.example.photogallery.upload.data.local.dao.UploadedPhotoDao
import com.example.photogallery.upload.data.remote.DriveUploadService
import com.example.photogallery.upload.data.repository.UploadRepositoryImpl
import com.example.photogallery.upload.domain.repository.UploadRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UploadModule {

    @Provides
    @Singleton
    fun provideUploadDatabase(@ApplicationContext context: Context): UploadDatabase =
        Room.databaseBuilder(
            context,
            UploadDatabase::class.java,
            "upload.db",
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()

    @Provides
    fun provideUploadedPhotoDao(db: UploadDatabase): UploadedPhotoDao =
        db.uploadedPhotoDao()

    @Provides
    @Singleton
    fun provideDriveUploadService(okHttpClient: OkHttpClient, json: Json): DriveUploadService =
        DriveUploadService(okHttpClient, json)

    @Provides
    @Singleton
    fun provideUploadRepository(
        dao: UploadedPhotoDao,
        driveUploadService: DriveUploadService,
        @ApplicationContext context: Context,
    ): UploadRepository = UploadRepositoryImpl(dao, driveUploadService, context)
}
