package com.beka.notes.tea.core.dsl

import com.beka.notes.tea.core.Next
import com.beka.notes.tea.core.Update

abstract class DslUpdate<State : Any, Event : Any, Command : Any, Effect : Any> :
    Update<State, Event, Command, Effect> {

    final override fun update(state: State, event: Event): Next<State, Command, Effect> =
        NextBuilder(state).apply { update(event) }.build()

    protected abstract fun NextBuilder.update(event: Event)

    protected inner class NextBuilder internal constructor(initialState: State) {
        var state = initialState
            private set
        private val commands = mutableListOf<Command>()
        private val effects = mutableListOf<Effect>()

        fun state(change: State.() -> State) {
            state = state.change()
        }

        fun commands(vararg values: Command) { commands.addAll(values) }
        fun effects(vararg values: Effect) { effects.addAll(values) }

        internal fun build() = Next(state, commands, effects)
    }
}
