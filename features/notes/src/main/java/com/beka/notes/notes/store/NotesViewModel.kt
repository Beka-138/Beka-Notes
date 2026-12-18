package com.beka.notes.notes.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beka.notes.domain.NotesRepository
import com.beka.notes.tea.core.Store
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
internal class NotesViewModel @Inject constructor(repository: NotesRepository) : ViewModel() {
    val store = Store(initialState = NotesState(), update = NotesUpdate())

    init {
        store.launchIn(viewModelScope)
        repository.observeNotes()
            .onEach { store.dispatch(NotesEvent.Internal.Changed(it)) }
            .launchIn(viewModelScope)
    }
}
