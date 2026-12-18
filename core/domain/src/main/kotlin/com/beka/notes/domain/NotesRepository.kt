package com.beka.notes.domain

import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    /** All notes, most recently edited first. */
    fun observeNotes(): Flow<List<Note>>

    suspend fun getNote(id: String): Note?

    suspend fun save(note: Note)
}
