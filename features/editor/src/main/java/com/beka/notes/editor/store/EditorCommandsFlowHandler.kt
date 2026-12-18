package com.beka.notes.editor.store

import com.beka.notes.domain.Note
import com.beka.notes.domain.NotesRepository
import com.beka.notes.tea.core.CommandsFlowHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map

internal class EditorCommandsFlowHandler(
    private val id: String,
    private val repository: NotesRepository,
) : CommandsFlowHandler<EditorCommand, EditorEvent.Internal> {
    // Load finishes before editing starts. While Room writes, keep only the latest full snapshot.
    override fun handle(commands: Flow<EditorCommand>): Flow<EditorEvent.Internal> =
        commands.conflate().map { command ->
            when (command) {
                EditorCommand.Load -> EditorEvent.Internal.Loaded(repository.getNote(id))
                is EditorCommand.Save -> {
                    val now = System.currentTimeMillis()
                    repository.save(Note(id, command.blocks, now))
                    EditorEvent.Internal.Saved(command.revision, now)
                }
            }
        }
}
