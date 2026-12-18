package com.beka.notes.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
@TypeConverters(BlockConverters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
