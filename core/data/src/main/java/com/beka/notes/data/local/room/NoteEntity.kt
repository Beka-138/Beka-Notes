package com.beka.notes.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock

@Entity(tableName = "notes")
internal data class NoteEntity(
    @PrimaryKey val id: String,
    val blocks: List<NoteBlock>,
    val updatedAt: Long,
) {
    fun toNote() = Note(id, blocks, updatedAt)
}

internal fun Note.toEntity() = NoteEntity(id, blocks, updatedAt)
