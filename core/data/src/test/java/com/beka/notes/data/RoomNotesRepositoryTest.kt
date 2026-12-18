package com.beka.notes.data

import com.beka.notes.data.local.room.BlockConverters
import com.beka.notes.data.local.room.NoteDao
import com.beka.notes.data.local.room.NoteEntity
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.StyleSpan
import com.beka.notes.domain.TextStyle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RoomNotesRepositoryTest {
    @Test
    fun blockRoundTripPreservesOrderChecksAndOverlappingStyles() {
        val blocks = listOf(
            NoteBlock(id = 1, text = "На выходные", kind = BlockKind.Title),
            NoteBlock(id = 3, text = "Забронировать номер", kind = BlockKind.Checklist),
            NoteBlock(
                id = 2,
                text = "Купить билеты",
                kind = BlockKind.Checklist,
                checked = true,
                spans = listOf(StyleSpan(0, 13, TextStyle.Bold), StyleSpan(7, 13, TextStyle.Italic)),
            ),
            NoteBlock(id = 4),
        )
        val converters = BlockConverters()

        assertEquals(blocks, converters.decode(converters.encode(blocks)))
    }

    @Test
    fun reopeningWaitsForOutstandingAutosaves() = runTest {
        val firstSave = CompletableDeferred<Unit>()
        val rows = MutableStateFlow(emptyList<NoteEntity>())
        val repository = RoomNotesRepository(object : NoteDao {
            override fun observeNotes() = rows
            override suspend fun getNote(id: String) = rows.value.find { it.id == id }

            override suspend fun save(note: NoteEntity) {
                if (note.updatedAt == 1L) firstSave.await()
                rows.value = listOf(note)
            }
        })
        val draft = Note("article", listOf(NoteBlock(1, "Те")), updatedAt = 1)
        val edited = Note("article", listOf(NoteBlock(1, "Текст")), updatedAt = 2)

        launch(start = CoroutineStart.UNDISPATCHED) { repository.save(draft) }
        launch(start = CoroutineStart.UNDISPATCHED) { repository.save(edited) }
        val reopened = async(start = CoroutineStart.UNDISPATCHED) { repository.getNote(edited.id) }

        assertFalse(reopened.isCompleted)
        firstSave.complete(Unit)
        assertEquals(edited, reopened.await())
        assertEquals(listOf(edited), repository.observeNotes().first())
    }
}
