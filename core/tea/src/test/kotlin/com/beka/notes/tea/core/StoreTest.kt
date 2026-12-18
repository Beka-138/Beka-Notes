package com.beka.notes.tea.core

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreTest {
    @Test
    fun initialCommandAndQueuedEventsAreDeliveredToTheSingleReducer() = runTest {
        val update = Update<Int, Int, Int, String> { state, event ->
            val total = state + event
            Next(total, emptyList(), if (total == 7) listOf("done") else emptyList())
        }
        val store = Store(
            initialState = 0,
            update = update,
            initialCommands = listOf(2),
            commandsFlowHandlers = listOf(CommandsFlowHandler<Int, Int> { it.map { n -> n * 2 } }),
        )
        store.dispatch(3)
        store.launchIn(backgroundScope)
        assertEquals("done", store.effects.first())
        assertEquals(7, store.state.value)
    }
}
