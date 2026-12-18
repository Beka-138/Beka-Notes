package com.beka.notes.editor.store

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.TextStyle
import com.beka.notes.editor.edit.Cursor
import com.beka.notes.editor.edit.Document
import com.beka.notes.editor.store.EditorEvent.Internal
import com.beka.notes.editor.store.EditorEvent.Ui
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorUpdateTest {
    private val reducer = EditorUpdate(checklist = false)

    @Test
    fun pastingAfterChoosingChecklistCreatesOneTaskPerItemAndOneUndoStep() {
        val text = "• Хлеб\r\n\r\n- Молоко\n  \n1. Сыр\n12. Чай\n"
        val tasks = listOf("Хлеб", "Молоко", "Сыр", "Чай").mapIndexed { index, label ->
            NoteBlock(index.toLong(), label, BlockKind.Checklist)
        }
        for (startWithChecklist in listOf(false, true)) {
            val update = EditorUpdate(checklist = startWithChecklist)
            val draft = update.update(EditorState(), Internal.Loaded(null)).state
            val ready = if (startWithChecklist) draft else update.update(draft, Ui.ChangeKind(BlockKind.Checklist)).state
            val pasted = update.update(ready, Ui.Edit(0, text, text.length, text.length))

            assertEquals(Document(tasks, Cursor(3, 3)), pasted.state.document)
            assertEquals(listOf(EditorCommand.Save(1, tasks)), pasted.commands)
            assertEquals(listOf(EditorEffect.Focus(3)), pasted.effects)
            val undone = update.update(pasted.state, Ui.Undo)
            assertEquals(ready.document, undone.state.document)
            assertEquals(pasted.state.document, update.update(undone.state, Ui.Redo).state.document)
        }
    }

    @Test
    fun untouchedDraftsCloseWithoutCreatingANote() {
        for (checklist in listOf(false, true)) {
            val update = EditorUpdate(checklist)
            val loaded = update.update(EditorState(), Internal.Loaded(null))
            val closed = update.update(loaded.state, Ui.Close)

            assertTrue(loaded.commands.isEmpty())
            assertTrue(closed.commands.isEmpty())
            assertEquals(listOf(EditorEffect.Close), closed.effects)
        }
    }

    @Test
    fun changingToolsInAnEmptyDraftDoesNotSaveIt() {
        val draft = reducer.update(EditorState(), Internal.Loaded(null))
        val checklist = reducer.update(draft.state, Ui.ChangeKind(BlockKind.Checklist))
        val bold = reducer.update(checklist.state, Ui.Format(TextStyle.Bold))

        assertTrue(checklist.commands.isEmpty())
        assertTrue(bold.commands.isEmpty())
        assertFalse(bold.state.saving)
        assertEquals(listOf(EditorEffect.Close), reducer.update(bold.state, Ui.Close).effects)
    }

    @Test
    fun completingTasksAndUndoingAndRedoingWritesEachOrderedSnapshot() {
        val first = NoteBlock(1, "Хлеб", BlockKind.Checklist)
        val second = NoteBlock(2, "Молоко", BlockKind.Checklist)
        val third = NoteBlock(3, "Сыр", BlockKind.Checklist)
        val original = listOf(first, second, third)
        val oneDone = listOf(second, third, first.copy(checked = true))
        val bothDone = listOf(third, first.copy(checked = true), second.copy(checked = true))
        val note = Note("shopping", original, updatedAt = 100)
        var state = reducer.update(EditorState(), Internal.Loaded(note)).state

        fun checkEdit(event: Ui, revision: Long, expected: List<NoteBlock>) {
            val next = reducer.update(state, event)
            assertEquals(Document(expected, Cursor(first.id, 0)), next.state.document)
            assertEquals(listOf(EditorCommand.Save(revision, expected)), next.commands)
            state = next.state
        }

        checkEdit(Ui.ToggleCheck(first.id), 1, oneDone)
        checkEdit(Ui.ToggleCheck(second.id), 2, bothDone)
        checkEdit(Ui.Undo, 3, oneDone)
        checkEdit(Ui.Undo, 4, original)
        checkEdit(Ui.Redo, 5, oneDone)
        checkEdit(Ui.Redo, 6, bothDone)
        assertTrue(state.redo.isEmpty())
    }

    @Test
    fun closingImmediatelyAfterTypingWaitsForTheLatestSave() {
        val draft = reducer.update(EditorState(), Internal.Loaded(null))
        val first = reducer.update(draft.state, Ui.Edit(0, "П", 1, 1))
        val second = reducer.update(first.state, Ui.Edit(0, "Пл", 2, 2))
        val latest = reducer.update(second.state, Ui.Edit(0, "План", 4, 4))
        val title = NoteBlock(0, "План", BlockKind.Title)
        assertEquals(listOf(EditorCommand.Save(3, listOf(title))), latest.commands)

        val waiting = reducer.update(latest.state, Ui.Close)
        assertTrue(waiting.state.closing)
        assertTrue(waiting.state.saving)
        assertTrue(waiting.effects.isEmpty())

        // An intermediate save can be conflated while the first write is in flight.
        val stale = reducer.update(waiting.state, Internal.Saved(revision = 1, updatedAt = 100))
        assertEquals(waiting.state, stale.state)
        assertTrue(stale.effects.isEmpty())

        val saved = reducer.update(stale.state, Internal.Saved(revision = 3, updatedAt = 200))
        assertFalse(saved.state.saving)
        assertEquals(200L, saved.state.updatedAt)
        assertEquals(listOf(EditorEffect.Close), saved.effects)
    }
}
