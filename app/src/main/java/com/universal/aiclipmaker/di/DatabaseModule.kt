package com.universal.aiclipmaker.di

import android.content.Context
import androidx.room.Room
import com.universal.aiclipmaker.core.utils.Constants
import com.universal.aiclipmaker.data.local.AppDatabase
import com.universal.aiclipmaker.data.local.ProjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideProjectDao(database: AppDatabase): ProjectDao = database.projectDao()
}
