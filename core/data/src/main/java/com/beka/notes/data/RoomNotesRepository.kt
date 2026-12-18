package com.beka.notes.data

import com.beka.notes.data.local.room.NoteDao
import com.beka.notes.data.local.room.NoteEntity
import com.beka.notes.data.local.room.toEntity
import com.beka.notes.domain.Note
import com.beka.notes.domain.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class RoomNotesRepository(private val dao: NoteDao) : NotesRepository {
    // Reopening the editor must wait for any queued autosaves.
    private val edits = Mutex()

    override fun observeNotes(): Flow<List<Note>> =
        dao.observeNotes().map { rows -> rows.map(NoteEntity::toNote) }

    override suspend fun getNote(id: String): Note? = edits.withLock {
        dao.getNote(id)?.toNote()
    }

    override suspend fun save(note: Note) = edits.withLock {
        dao.save(note.toEntity())
    }
}
