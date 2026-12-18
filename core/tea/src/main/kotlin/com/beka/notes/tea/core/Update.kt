package com.beka.notes.tea.core

import kotlinx.coroutines.flow.Flow

fun interface Update<State : Any, in Event : Any, out Command : Any, out Effect : Any> {
    fun update(state: State, event: Event): Next<State, Command, Effect>
}

data class Next<out State : Any, out Command : Any, out Effect : Any>(
    val state: State,
    val commands: List<Command>,
    val effects: List<Effect>,
)

fun interface CommandsFlowHandler<in Command : Any, out Event : Any> {
    fun handle(commands: Flow<Command>): Flow<Event>
}
