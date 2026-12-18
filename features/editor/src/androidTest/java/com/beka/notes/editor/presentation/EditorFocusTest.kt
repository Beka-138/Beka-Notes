package com.beka.notes.editor.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextRange
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import com.beka.notes.editor.R
import kotlin.time.Duration.Companion.milliseconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditorFocusTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val context get() = compose.activity
    private val done get() = context.getString(R.string.editor_done)
    private val current get() = compose.onNode(hasSetTextAction() and isFocused())
    private val list get() = compose.onNode(hasScrollToIndexAction())

    @Test
    fun tappingBlankAreaHidesKeyboardAndRetainsCaretForReopening() {
        open(2)
        tap(1)
        awaitKeyboard(true)
        current.performTextInputSelection(TextRange(2))
        list.performTouchInput { click(Offset(centerX, height * 0.65f)) }
        awaitKeyboard(false)
        assertEquals(TextRange(2), current.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        tap(2)
        awaitKeyboard(true)
        row(2).assertIsFocused()
    }

    @Test
    fun toolAndFieldTapsDoNotDismissKeyboard() {
        open(2)
        tap(1)
        awaitKeyboard(true)
        compose.onNodeWithContentDescription(context.getString(R.string.editor_bold))
            .performTouchInput { click() }
        row(1).assertIsFocused()
        compose.onNodeWithContentDescription(done).assertIsDisplayed()
        tap(2)
        row(2).assertIsFocused()
        compose.onNodeWithContentDescription(done).assertIsDisplayed()
    }

    @Test
    fun switchingVisibleRowsKeepsScrollAndLastTapWins() {
        open(32)
        tap(1)
        awaitKeyboard(true)
        val top = row(1).fetchSemanticsNode().boundsInRoot.top
        compose.mainClock.autoAdvance = false
        for (index in listOf(3, 1, 2, 4, 2, 3, 1, 2)) {
            tap(index)
            compose.mainClock.advanceTimeBy(48)
            row(index).assertIsFocused()
            assertEquals(top, row(1).fetchSemanticsNode().boundsInRoot.top, 1f)
        }
        compose.mainClock.autoAdvance = true
        row(2).assertIsFocused()
        compose.onNodeWithContentDescription(done).assertIsDisplayed()
        current.performTextInput("!")
        compose.onNodeWithText("Task 2!").assertIsFocused()
    }

    @Test
    fun enterInMiddleDoesNotScrollNewRowToTop() {
        open(48)
        tap(1)
        awaitKeyboard(true)
        val anchor = row(1).fetchSemanticsNode().boundsInRoot.top
        val expected = row(3).fetchSemanticsNode().boundsInRoot.top
        tap(2)
        current.performTextInput("\n")
        val next = current.fetchSemanticsNode()
        assertEquals("", next.config[SemanticsProperties.EditableText].text)
        assertEquals(expected, next.boundsInRoot.top, 2f)
        assertEquals(anchor, row(1).fetchSemanticsNode().boundsInRoot.top, 1f)
        current.performTextInput("new")
        compose.onNodeWithText("new").assertIsFocused()
    }

    @Test
    fun rapidTypingAndEnterKeepsEachNewTaskAndMovesOnlyAsFarAsNeeded() {
        open(45)
        tap(2)
        awaitKeyboard(true)
        val rowHeight = row(3).fetchSemanticsNode().boundsInRoot.top - row(2).fetchSemanticsNode().boundsInRoot.top
        var previousY = current.fetchSemanticsNode().boundsInRoot.top
        compose.mainClock.autoAdvance = false
        repeat(10) { step ->
            current.performTextInput("\n")
            compose.mainClock.advanceTimeBy(64)
            current.performTextInput("item $step")
            compose.mainClock.advanceTimeBy(64)
            val item = compose.onNodeWithText("item $step").assertIsFocused().fetchSemanticsNode()
            val y = item.boundsInRoot.top
            assertTrue("Unexpected scroll on Enter $step: $previousY -> $y", y >= previousY - rowHeight)
            previousY = y
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("item 9").assertIsFocused().assertIsDisplayed()
        compose.onNodeWithContentDescription(done).assertIsDisplayed()
    }

    @Test
    fun extraEnterOnEmptyTaskExitsChecklistWithoutOpeningAnotherTask() {
        open(1)
        tap(1)
        awaitKeyboard(true)
        current.performTextInput("\n")
        compose.onAllNodes(isToggleable()).assertCountEquals(2)
        current.performTextInput("\n")
        current.performTextInput("paragraph")
        compose.onAllNodes(isToggleable()).assertCountEquals(1)
        compose.onNodeWithText("paragraph").assertIsFocused()
    }

    @Test
    fun tapJustAfterEnterCancelsPendingFocusTransfer() {
        open(16)
        tap(2)
        awaitKeyboard(true)
        compose.mainClock.autoAdvance = false
        current.performTextInput("\n")
        tap(1)
        compose.mainClock.autoAdvance = true
        row(1).assertIsFocused()
        current.performTextInput("!")
        compose.onNodeWithText("Task 1!").assertIsFocused()
    }

    private fun open(size: Int) {
        compose.runOnUiThread { compose.activity.prepareEditorWindow() }
        val note = Note("list", (1..size).map { NoteBlock(it.toLong(), "Task $it", BlockKind.Checklist) }, 0)
        compose.setContent { TestEditor(note) }
        row(1).assertIsDisplayed()
    }

    private fun row(index: Int) = compose.onNodeWithText("Task $index")

    private fun tap(index: Int) {
        row(index).performTouchInput { click() }
    }

    private fun awaitKeyboard(visible: Boolean) {
        compose.waitUntil(5_000.milliseconds.inWholeMilliseconds) {
            compose.onAllNodesWithContentDescription(done).fetchSemanticsNodes().isNotEmpty() == visible
        }
        compose.waitForIdle()
    }
}
