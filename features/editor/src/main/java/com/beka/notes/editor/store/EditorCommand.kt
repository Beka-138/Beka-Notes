package com.beka.notes.editor.store

import com.beka.notes.domain.NoteBlock

internal sealed interface EditorCommand {
    data object Load : EditorCommand
    data class Save(val revision: Long, val blocks: List<NoteBlock>) : EditorCommand
}
