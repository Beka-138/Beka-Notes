package com.beka.notes.notes.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.beka.notes.notes.presentation.NotesScreen
import kotlinx.serialization.Serializable

@Serializable
data object NotesRoute : NavKey

fun EntryProviderScope<NavKey>.notesScreen(
    onSettings: () -> Unit,
    onOpen: (id: String?, checklist: Boolean) -> Unit,
) {
    entry<NotesRoute> { NotesScreen(onOpen, onSettings) }
}
