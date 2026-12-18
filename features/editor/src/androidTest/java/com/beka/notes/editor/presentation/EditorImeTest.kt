package com.beka.notes.editor.presentation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import com.beka.notes.editor.R
import kotlin.time.Duration.Companion.milliseconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditorImeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var ime: WindowInsets
    private lateinit var target: WindowInsets

    @OptIn(ExperimentalLayoutApi::class)
    @Before
    fun render() {
        compose.runOnUiThread { compose.activity.prepareEditorWindow() }
        val blocks = (1L..40L).map { NoteBlock(it, "Task $it", BlockKind.Checklist) }
        val note = Note("ime", blocks, updatedAt = 1L)
        compose.setContent {
            ime = WindowInsets.ime
            target = WindowInsets.imeAnimationTarget
            TestEditor(note)
        }
        compose.waitForIdle()
    }

    @Test
    fun openingKeyboardLiftsEntireLowerTaskAboveTools() {
        val panel = panelTop()
        val field = fields().last { it.bottom <= panel }
        val previousBottom = field.bottom
        val text = field.text

        tap(text)
        assertTrue("Keyboard must shrink the available area", previousBottom > panelTop())
        assertVisible(text)
    }

    @Test
    fun switchingToPartlyCoveredTaskRevealsDecorationAsWellAsCaret() {
        tap("Task 1")
        val panel = panelTop()
        val row = fields().first { it.centerY >= panel }
        val text = row.text
        // Leave the tap point just above the panel, with the bottom of the field covered.
        val scroll = row.centerY - panel + row.size.height * 0.2f
        compose.onNode(hasScrollToIndexAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, scroll) }
        val partlyHidden = compose.onNodeWithText(text).fetchSemanticsNode()
        assertTrue(partlyHidden.centerY < panel && partlyHidden.bottom > panel)

        tap(text)
        assertVisible(text)
    }

    @Test
    fun typingWithoutWrappingDoesNotMoveTheOtherRows() {
        tap("Task 2")
        val first = compose.onNodeWithText("Task 1")
        val third = compose.onNodeWithText("Task 3")
        val top = first.fetchSemanticsNode().positionInRoot.y
        val below = third.fetchSemanticsNode().positionInRoot.y
        val field = compose.onNode(hasSetTextAction() and isFocused())
        compose.mainClock.autoAdvance = false
        for (char in " купить молоко") {
            field.performTextInput(char.toString())
            repeat(3) {
                compose.mainClock.advanceTimeByFrame()
                assertEquals(top, first.fetchSemanticsNode().positionInRoot.y, 1f)
                assertEquals(below, third.fetchSemanticsNode().positionInRoot.y, 1f)
            }
        }
        compose.mainClock.autoAdvance = true
        assertVisible("Task 2 купить молоко")
    }

    @Test
    fun wrappingTextNearKeyboardOnlyMovesTheListUp() {
        tap("Task 1")
        val panel = panelTop()
        val text = fields().last { it.bottom < panel }.text
        tap(text)
        val field = compose.onNode(hasSetTextAction() and isFocused())
        val initialHeight = field.fetchSemanticsNode().size.height
        var previous = field.fetchSemanticsNode().positionInRoot.y
        val input = " длинный текст ".repeat(6)
        compose.mainClock.autoAdvance = false
        for (fragment in input.chunked(5)) {
            field.performTextInput(fragment)
            repeat(3) {
                compose.mainClock.advanceTimeByFrame()
                val y = field.fetchSemanticsNode().positionInRoot.y
                assertTrue("Reversed while wrapping: $previous -> $y", y <= previous + 1f)
                previous = y
            }
        }
        compose.mainClock.autoAdvance = true
        assertTrue(field.fetchSemanticsNode().size.height > initialHeight)
        assertVisible(text + input)
    }

    @Test
    fun selectingAnAlreadyVisibleTaskKeepsTheListInPlace() {
        tap("Task 1")
        val next = compose.onNodeWithText("Task 2")
        val before = next.fetchSemanticsNode().positionInRoot.y

        tap("Task 2")
        assertVisible("Task 2")
        assertEquals(before, next.fetchSemanticsNode().positionInRoot.y, 1f)
    }

    private fun tap(text: String) {
        compose.onNodeWithText(text).performTouchInput { click() }
        compose.waitUntil(5_000.milliseconds.inWholeMilliseconds) {
            val height = ime.getBottom(compose.density)
            height > 0 && height == target.getBottom(compose.density)
        }
        compose.waitForIdle()
    }

    private fun assertVisible(text: String) {
        val field = compose.onNodeWithText(text).assertIsFocused().fetchSemanticsNode()
        val top = button(R.string.editor_back).centerY + with(compose.density) { Keyline.topBar.toPx() / 2 }
        val bottom = panelTop()
        assertTrue("$text crosses the top bar at $top", field.positionInRoot.y >= top - 1f)
        assertTrue("$text ends at ${field.bottom}, tools start at $bottom", field.bottom <= bottom + 1f)
    }

    private fun fields() = compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().sortedBy { it.centerY }

    private fun panelTop() = button(R.string.editor_checklist).centerY -
        with(compose.density) { Keyline.bottomBar.toPx() / 2 }

    private fun button(label: Int) =
        compose.onNodeWithContentDescription(compose.activity.getString(label)).fetchSemanticsNode()

    // boundsInRoot can be clipped by LazyColumn. Check the original measured height.
    private val SemanticsNode.bottom get() = positionInRoot.y + size.height
    private val SemanticsNode.centerY get() = positionInRoot.y + size.height / 2f
    private val SemanticsNode.text get() = config[SemanticsProperties.EditableText].text
}
