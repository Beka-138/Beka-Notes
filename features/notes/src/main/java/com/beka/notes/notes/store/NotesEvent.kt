package com.beka.notes.notes.store

import com.beka.notes.domain.Note

internal sealed interface NotesEvent {
    sealed interface Ui : NotesEvent {
        data class Search(val query: String) : Ui
        data class Open(val id: String) : Ui
        data class New(val checklist: Boolean) : Ui
        data object Settings : Ui
    }

    sealed interface Internal : NotesEvent {
        data class Changed(val notes: List<Note>) : Internal
    }
}

internal sealed interface NotesEffect {
    data class Editor(val id: String? = null, val checklist: Boolean = false) : NotesEffect
    data object Settings : NotesEffect
}
