package com.beka.notes.editor.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beka.notes.domain.NotesRepository
import com.beka.notes.editor.navigation.EditorRoute
import com.beka.notes.tea.core.Store
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = EditorViewModel.Factory::class)
internal class EditorViewModel @AssistedInject constructor(
    @Assisted route: EditorRoute,
    repository: NotesRepository,
) : ViewModel() {
    val store: Store<EditorState, EditorEvent, EditorEffect> = Store(
        initialState = EditorState(),
        initialCommands = listOf(EditorCommand.Load),
        update = EditorUpdate(route.checklist),
        commandsFlowHandlers = listOf(EditorCommandsFlowHandler(route.id, repository)),
    )

    init {
        store.launchIn(viewModelScope)
    }

    @AssistedFactory
    interface Factory {
        fun create(route: EditorRoute): EditorViewModel
    }
}
