package com.beka.notes.settings.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beka.notes.domain.SettingsRepository
import com.beka.notes.tea.core.Store
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel @Inject constructor(repository: SettingsRepository) : ViewModel() {
    val store: Store<SettingsState, SettingsEvent, SettingsEffect> = Store(
        initialState = SettingsState(),
        initialCommands = listOf(SettingsCommand.Load),
        update = SettingsUpdate(),
        commandsFlowHandlers = listOf(SettingsCommandsFlowHandler(repository)),
    )

    init {
        store.launchIn(viewModelScope)
    }
}
