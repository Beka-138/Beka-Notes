package com.beka.notes.editor.store

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.editor.edit.Cursor
import com.beka.notes.editor.edit.Document
import com.beka.notes.editor.edit.backspace
import com.beka.notes.editor.edit.edit
import com.beka.notes.editor.edit.select
import com.beka.notes.editor.edit.toggleCheck
import com.beka.notes.editor.edit.toggleKind
import com.beka.notes.editor.edit.toggleStyle
import com.beka.notes.editor.store.EditorEvent.Internal
import com.beka.notes.editor.store.EditorEvent.Ui
import com.beka.notes.tea.core.dsl.DslUpdate

private const val HISTORY_SIZE = 80

internal class EditorUpdate(private val checklist: Boolean) :
    DslUpdate<EditorState, EditorEvent, EditorCommand, EditorEffect>() {

    override fun NextBuilder.update(event: EditorEvent) {
        when (event) {
            is Internal.Loaded -> {
                val kind = if (checklist) BlockKind.Checklist else BlockKind.Title
                val blocks = event.note?.blocks.orEmpty().ifEmpty { listOf(NoteBlock(0, kind = kind)) }
                val doc = Document(blocks, Cursor(blocks.first().id, 0))
                state { copy(document = doc, updatedAt = event.note?.updatedAt) }
                if (event.note == null) effects(EditorEffect.Focus(doc.cursor.id))
            }
            is Internal.Saved -> if (state.revision == event.revision) {
                state { copy(saving = false, updatedAt = event.updatedAt) }
                if (state.closing) effects(EditorEffect.Close)
            }
            Ui.Close -> if (state.saving) state { copy(closing = true) } else effects(EditorEffect.Close)
            is Ui -> if (!state.closing) editDocument(event, state.document ?: return)
        }
    }

    private fun NextBuilder.editDocument(event: Ui, old: Document) {
        val next = when (event) {
            is Ui.Select -> old.select(event.id, event.start, event.end)
            is Ui.Edit -> {
                if (event.id != old.cursor.id) return
                old.edit(event.text, event.start, event.end)
            }
            is Ui.ChangeKind -> old.toggleKind(event.kind)
            is Ui.Format -> old.toggleStyle(event.style)
            is Ui.ToggleCheck -> old.toggleCheck(event.id)
            Ui.Backspace -> old.backspace()
            Ui.Undo -> state.undo.lastOrNull() ?: return
            Ui.Redo -> state.redo.lastOrNull() ?: return
            Ui.Close -> return
        }
        if (old == next) return

        if (old.blocks == next.blocks) {
            state { copy(document = next, groupingInput = false) }
            return
        }
        val typing = event is Ui.Edit && old.cursor.id == next.cursor.id
        val continueGroup = typing && state.groupingInput
        state {
            copy(
                document = next,
                undo = when {
                    event == Ui.Undo -> undo.dropLast(1)
                    continueGroup && undo.lastOrNull()?.blocks == next.blocks -> undo.dropLast(1)
                    continueGroup -> undo
                    else -> (undo + old).takeLast(HISTORY_SIZE)
                },
                redo = when (event) {
                    Ui.Undo -> redo + old
                    Ui.Redo -> redo.dropLast(1)
                    else -> emptyList()
                },
                groupingInput = typing && next.activeBlock.text.getOrNull(next.cursor.end - 1)?.isWhitespace() == false &&
                    !(continueGroup && undo.lastOrNull()?.blocks == next.blocks),
            )
        }
        if (event !is Ui.ToggleCheck && (next.cursor.id != old.cursor.id || event is Ui.ChangeKind)) {
            effects(EditorEffect.Focus(next.cursor.id))
        }

        // A new untouched or style-only draft must not appear as an empty note.
        if (state.revision == 0L && state.updatedAt == null && next.blocks.all { it.text.isBlank() }) return
        state { copy(revision = revision + 1, saving = true) }
        commands(EditorCommand.Save(state.revision, next.blocks))
    }
}
