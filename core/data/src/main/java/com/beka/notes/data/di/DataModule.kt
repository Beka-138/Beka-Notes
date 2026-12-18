package com.beka.notes.data.di

import android.content.Context
import androidx.room.Room
import com.beka.notes.data.RoomNotesRepository
import com.beka.notes.data.local.room.AppDatabase
import com.beka.notes.domain.NotesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "notes.db").build()

    @Provides
    @Singleton
    fun provideNotesRepository(database: AppDatabase): NotesRepository =
        RoomNotesRepository(database.noteDao())
}
