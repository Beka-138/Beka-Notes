package com.beka.notes.editor.store

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.TextStyle

internal sealed interface EditorEvent {
    sealed interface Ui : EditorEvent {
        data class Select(val id: Long, val start: Int, val end: Int) : Ui
        data class Edit(val id: Long, val text: String, val start: Int, val end: Int) : Ui
        data class ChangeKind(val kind: BlockKind) : Ui
        data class Format(val style: TextStyle) : Ui
        data class ToggleCheck(val id: Long) : Ui
        data object Backspace : Ui
        data object Undo : Ui
        data object Redo : Ui
        data object Close : Ui
    }

    sealed interface Internal : EditorEvent {
        data class Loaded(val note: Note?) : Internal
        data class Saved(val revision: Long, val updatedAt: Long) : Internal
    }
}
