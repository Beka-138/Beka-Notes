package com.beka.notes.tea.core

import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

interface Store<out State, in Event, out Effect> {
    val state: StateFlow<State>
    val effects: Flow<Effect>
    fun dispatch(event: Event)
    fun launchIn(scope: CoroutineScope)
}

fun <State : Any, Event : Any, Command : Any, Effect : Any> Store(
    initialState: State,
    update: Update<State, Event, Command, Effect>,
    initialCommands: List<Command> = emptyList(),
    commandsFlowHandlers: List<CommandsFlowHandler<Command, Event>> = emptyList(),
): Store<State, Event, Effect> = object : Store<State, Event, Effect> {
    private val started = AtomicBoolean()
    private val events = Channel<Event>(Channel.UNLIMITED)
    private val reactions = Channel<Effect>(Channel.UNLIMITED)
    private val currentState = MutableStateFlow(initialState)
    override val state = currentState.asStateFlow()
    override val effects = reactions.receiveAsFlow()

    override fun dispatch(event: Event) {
        events.trySend(event)
    }

    override fun launchIn(scope: CoroutineScope) {
        check(!started.getAndSet(true)) { "Store already launched" }

        // Each handler receives every command, including those queued before launch.
        val queues = commandsFlowHandlers.map { handler ->
            val queue = Channel<Command>(Channel.UNLIMITED)
            scope.launch {
                handler.handle(queue.consumeAsFlow()).collect(events::send)
            }
            queue
        }

        scope.launch {
            initialCommands.forEach { command -> queues.forEach { it.send(command) } }
            for (event in events) {
                val next = update.update(currentState.value, event)
                currentState.value = next.state
                next.commands.forEach { command -> queues.forEach { it.send(command) } }
                next.effects.forEach { reactions.send(it) }
            }
        }
    }
}
