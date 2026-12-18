package com.beka.notes.notes.store

import com.beka.notes.notes.store.NotesEvent.Internal
import com.beka.notes.notes.store.NotesEvent.Ui
import com.beka.notes.tea.core.dsl.DslUpdate

internal class NotesUpdate : DslUpdate<NotesState, NotesEvent, Nothing, NotesEffect>() {
    override fun NextBuilder.update(event: NotesEvent) {
        when (event) {
            is Internal.Changed -> state { copy(notes = event.notes) }
            is Ui.Search -> state { copy(query = event.query) }
            is Ui.Open -> effects(NotesEffect.Editor(id = event.id))
            is Ui.New -> effects(NotesEffect.Editor(checklist = event.checklist))
            Ui.Settings -> effects(NotesEffect.Settings)
        }
    }
}
