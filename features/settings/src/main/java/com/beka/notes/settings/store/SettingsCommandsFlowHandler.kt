package com.beka.notes.settings.store

import com.beka.notes.domain.SettingsRepository
import com.beka.notes.settings.store.SettingsEvent.Internal
import com.beka.notes.tea.core.CommandsFlowHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class SettingsCommandsFlowHandler(
    private val repository: SettingsRepository,
) : CommandsFlowHandler<SettingsCommand, Internal> {
    override fun handle(commands: Flow<SettingsCommand>): Flow<Internal> =
        commands.conflate().map { command ->
            when (command) {
                SettingsCommand.Load -> Internal.Loaded(repository.settings.first())
                is SettingsCommand.Save -> {
                    repository.save(command.settings)
                    Internal.Saved(command.revision)
                }
            }
        }
}
