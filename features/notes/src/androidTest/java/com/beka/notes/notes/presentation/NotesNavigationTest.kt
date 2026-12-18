package com.beka.notes.notes.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.NotesRepository
import com.beka.notes.notes.R
import com.beka.notes.notes.store.NotesViewModel
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NotesNavigationTest {
    @get:Rule val compose = createComposeRule()

    private val opened = mutableListOf<Pair<String?, Boolean>>()
    private var settingsOpened = 0
    private val stack = mutableStateListOf("notes")
    private val row get() = compose.onNodeWithText("Байкал")
    private val editor get() = compose.onNodeWithText("Editor")

    @Test
    fun tappingEmptyListHidesKeyboardButKeepsSearchFocusAndText() {
        render()
        val field = compose.onNode(hasSetTextAction())
        val view = (field.fetchSemanticsNode().root as ViewRootForTest).view
        fun waitForKeyboard(visible: Boolean) {
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.runOnUiThread {
                    ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == visible
                }
            }
        }

        field.performTouchInput { click() }
        waitForKeyboard(visible = true)
        field.performTextInput("zzq")
        row.assertDoesNotExist()
        compose.onNode(hasScrollToIndexAction()).performTouchInput { click(percentOffset(0.12f, 0.5f)) }
        waitForKeyboard(visible = false)
        field.assertIsFocused().assertTextEquals("zzq")
    }

    @Test
    fun tappingOutgoingRowDoesNotReopenEditorOnBack() {
        render()
        tapDuringTransition(row)
        backToList()
        compose.runOnIdle { assertEquals(listOf("lake" to false), opened) }
    }

    @Test
    fun sameNoteCanBeOpenedAgainAfterEachBack() {
        render()
        repeat(3) {
            row.performClick()
            backToList()
        }
        compose.runOnIdle { assertEquals(List(3) { "lake" to false }, opened) }
    }

    @Test
    fun doubleTapNewNoteOpensOneDraft() {
        checkNewDraft(R.string.notes_new, checklist = false)
    }

    @Test
    fun doubleTapNewChecklistOpensOneDraft() {
        checkNewDraft(R.string.notes_checklist, checklist = true)
    }

    @Test
    fun doubleTapSettingsDoesNotReopenSettingsOnBack() {
        render()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val button = compose.onNodeWithContentDescription(context.getString(R.string.notes_settings))
        val settings = compose.onNodeWithText("Settings")
        tapDuringTransition(button, settings)
        backToList(settings)
        compose.runOnIdle { assertEquals(1, settingsOpened) }
    }

    private fun checkNewDraft(label: Int, checklist: Boolean) {
        render()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        tapDuringTransition(compose.onNodeWithContentDescription(context.getString(label)))
        backToList()
        compose.runOnIdle { assertEquals(listOf(null to checklist), opened) }
    }

    private fun tapDuringTransition(
        target: SemanticsNodeInteraction,
        destination: SemanticsNodeInteraction = editor,
    ) {
        compose.mainClock.autoAdvance = false
        try {
            target.performTouchInput { click() }
            // NavDisplay keeps the outgoing list composed at STARTED during this transition.
            repeat(4) { compose.mainClock.advanceTimeByFrame() }
            destination.assertExists()
            target.performTouchInput { click() }
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }

    private fun backToList(destination: SemanticsNodeInteraction = editor) {
        destination.assertIsDisplayed()
        Espresso.pressBack()
        row.assertIsDisplayed()
        destination.assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf("notes"), stack.toList()) }
    }

    private fun render() {
        compose.setContent {
            val model = viewModel { NotesViewModel(Repository) }
            BekaNotesTheme {
                NavDisplay(
                    backStack = stack,
                    onBack = { stack.removeAt(stack.lastIndex) },
                    entryProvider = entryProvider {
                        entry("notes") {
                            NotesScreen(
                                onOpen = { id, checklist ->
                                    opened += id to checklist
                                    if (stack.last() == "notes") stack.add("editor")
                                },
                                onSettings = {
                                    settingsOpened++
                                    if (stack.last() == "notes") stack.add("settings")
                                },
                                viewModel = model,
                            )
                        }
                        entry("settings") {
                            Box(Modifier.fillMaxSize()) { BasicText("Settings") }
                        }
                        entry("editor") {
                            Box(Modifier.fillMaxSize()) { BasicText("Editor") }
                        }
                    },
                )
            }
        }
        row.assertIsDisplayed()
    }

    private object Repository : NotesRepository {
        override fun observeNotes() = flowOf(listOf(Note("lake", listOf(NoteBlock(1, "Байкал")), 0)))
        override suspend fun getNote(id: String): Note? = error("Unexpected read")
        override suspend fun save(note: Note) = error("Unexpected write")
    }
}
