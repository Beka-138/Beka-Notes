package com.beka.notes.editor.edit

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.StyleSpan
import com.beka.notes.domain.TextStyle.Bold
import com.beka.notes.domain.TextStyle.Italic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class DocumentTest {
    @Test
    fun pasteCleansOnlyTheInsertedChecklistItemsAndKeepsCompletedTasksLast() {
        val row = NoteBlock(4, "1. abc!", BlockKind.Checklist, spans = listOf(StyleSpan(6, 7, Bold)))
        val done = task(5, checked = true)
        val document = Document(listOf(row, done), Cursor(4, 6, 3))
        val input = "1. • Хлеб\u2028- Чай\u2029\n\t\n2. Кофе\n!"
        val pasted = document.edit(input, input.length - 1, input.length - 1)

        assertEquals(
            listOf(
                NoteBlock(4, "1. Хлеб", BlockKind.Checklist),
                NoteBlock(6, "Чай", BlockKind.Checklist),
                NoteBlock(7, "Кофе!", BlockKind.Checklist, spans = listOf(StyleSpan(4, 5, Bold))),
                done,
            ),
            pasted.blocks,
        )
        assertEquals(Cursor(7, 4), pasted.cursor)
    }

    @Test
    fun checklistsKeepNegativeNumbersAndDecimalsAndIgnoreBlankPastes() {
        val document = Document(listOf(NoteBlock(1, kind = BlockKind.Checklist)), Cursor(1, 0))
        val input = "-10 °C\n1.5 литра\n  •\tЯблоки\n  - \n"
        val pasted = document.edit(input, input.length, input.length)

        assertEquals(listOf("-10 °C", "1.5 литра", "Яблоки"), pasted.blocks.map { it.text })
        assertSame(document, document.edit("\n  \n", 4, 4))
        assertEquals("Хлеб", document.edit("- Хлеб", 6, 6).activeBlock.text)
    }

    @Test
    fun plainTextKeepsBulletsAndBlankLines() {
        val document = Document(listOf(NoteBlock(1)), Cursor(1, 0))
        val input = "• Хлеб\n\n- Чай\n1. Сыр"
        val pasted = document.edit(input, input.length, input.length)
        assertEquals(input.lines(), pasted.blocks.map { it.text })
        assertEquals(listOf(BlockKind.Text), pasted.blocks.map { it.kind }.distinct())
    }

    @Test
    fun enterSplitsHeadingPreservingFormattingAndGivesFocusToNewParagraph() {
        val heading = NoteBlock(4, "Мой план", BlockKind.Heading, spans = listOf(StyleSpan(1, 8, Bold)))
        val document = Document(listOf(heading, NoteBlock(7, "Завтра")), Cursor(4, 3))

        val edited = document.edit("Мой\n план", 4, 4)

        assertEquals(heading.copy(text = "Мой", spans = listOf(StyleSpan(1, 3, Bold))), edited.blocks[0])
        assertEquals(NoteBlock(8, " план", spans = listOf(StyleSpan(0, 5, Bold))), edited.activeBlock)
        assertEquals(Cursor(8, 0), edited.cursor)
        assertSame(document.blocks.last(), edited.blocks.last())
    }

    @Test
    fun multilinePasteRespectsUtf16CursorAndDifferentLineEndings() {
        val document = Document(listOf(NoteBlock(1, "abc", BlockKind.Title)), Cursor(1, 1, 2))
        val text = "a\r\nПривет\n☀️🍏c"

        val edited = document.edit(text, text.length - 1, text.length - 1)

        assertEquals(listOf("a", "Привет", "☀️🍏c"), edited.blocks.map { it.text })
        assertEquals(listOf(BlockKind.Title, BlockKind.Text, BlockKind.Text), edited.blocks.map { it.kind })
        assertEquals(Cursor(3, "☀️🍏".length), edited.cursor)
    }

    @Test
    fun enterContinuesChecklistAndAnExtraEnterEndsIt() {
        val document = Document(listOf(task(1), task(2, checked = true)), Cursor(1, 1))

        val continued = document.edit("1\n", 2, 2)

        assertEquals(listOf(1L, 3L, 2L), continued.blocks.map { it.id })
        assertEquals(NoteBlock(3, kind = BlockKind.Checklist), continued.activeBlock)
        assertEquals(Cursor(3, 0), continued.cursor)
        val exited = continued.edit("\n", 1, 1)
        assertEquals(NoteBlock(3), exited.activeBlock)
        assertEquals(3, exited.blocks.size)
    }

    @Test
    fun enterOnEmptyPendingTaskExitsBelowCompletedTasksButBeforeTheFollowingSection() {
        val heading = NoteBlock(5, "Позже", BlockKind.Heading)
        val document = Document(
            listOf(task(1), NoteBlock(2, kind = BlockKind.Checklist), task(3, true), task(4, true), heading),
            Cursor(2, 0),
        )

        val exited = document.edit("\n", 1, 1)

        assertEquals(listOf(task(1), task(3, true), task(4, true), NoteBlock(2), heading), exited.blocks)
        assertEquals(3, exited.activeIndex)
        assertEquals(Cursor(2, 0), exited.cursor)
    }

    @Test
    fun enterOnCompletedTaskCreatesUncheckedRowBeforeCompletedGroup() {
        val document = Document(listOf(task(1, checked = true)), Cursor(1, 1))

        val edited = document.edit("1\n", 2, 2)

        assertEquals(listOf(NoteBlock(2, kind = BlockKind.Checklist), task(1, checked = true)), edited.blocks)
        assertEquals(Cursor(2, 0), edited.cursor)
    }

    @Test
    fun checkingMovesRowLastInsideItsListAndUncheckingRestoresItToPending() {
        val heading = NoteBlock(4, "Позже", BlockKind.Heading)
        val document = Document(
            listOf(task(1), task(2), task(3, checked = true), heading, task(5)),
            Cursor(1, 1, typingStyles = setOf(Italic)),
        )

        val checked = document.toggleCheck(1)

        assertEquals(listOf(task(2), task(3, true), task(1, true), heading, task(5)), checked.blocks)
        assertEquals(document.cursor, checked.cursor)
        assertEquals(task(1, true), checked.activeBlock)
        val restored = checked.toggleCheck(1)
        assertEquals(listOf(task(2), task(1), task(3, true), heading, task(5)), restored.blocks)
        assertSame(restored, restored.toggleCheck(4))
        assertSame(restored, restored.toggleCheck(99))
    }

    @Test
    fun changingParagraphToChecklistKeepsAllCompletedItemsLastWhenGroupsJoin() {
        val document = Document(listOf(task(1, true), NoteBlock(2, "2"), task(3)), Cursor(2, 1))

        val joined = document.toggleKind(BlockKind.Checklist)

        assertEquals(listOf(task(2), task(3), task(1, true)), joined.blocks)
        assertEquals(NoteBlock(2, "2"), joined.toggleKind(BlockKind.Checklist).activeBlock)
    }

    @Test
    fun backspaceExitsChecklistThenMergesWithPreviousRowAndCombinesSpans() {
        val document = Document(
            blocks = listOf(
                NoteBlock(6, "abc", spans = listOf(StyleSpan(0, 3, Italic))),
                task(7, checked = true).copy(spans = listOf(StyleSpan(0, 1, Italic))),
            ),
            cursor = Cursor(7, 0),
        )

        val paragraph = document.backspace()
        val merged = paragraph.backspace()

        assertEquals(BlockKind.Text, paragraph.activeBlock.kind)
        assertEquals(false, paragraph.activeBlock.checked)
        assertEquals(NoteBlock(6, "abc7", spans = listOf(StyleSpan(0, 4, Italic))), merged.blocks.single())
        assertEquals(Cursor(6, 3), merged.cursor)
        assertSame(merged, merged.backspace())
    }

    @Test
    fun togglingReverseSelectionRemovesOnlyOneStyleAndPreservesBothSides() {
        val styles = listOf(StyleSpan(0, 6, Bold), StyleSpan(1, 4, Italic))
        val document = Document(listOf(NoteBlock(1, "abcdef", spans = styles)), Cursor(1, 4, 2))

        val edited = document.toggleStyle(Bold)

        assertEquals(setOf(Italic), edited.activeStyles())
        assertEquals(listOf(StyleSpan(0, 2, Bold), StyleSpan(4, 6, Bold), styles.last()), edited.activeBlock.spans)
        assertEquals(document, edited.toggleStyle(Bold))
    }

    @Test
    fun typingModeFollowsCaretAndCanOverrideFormattingInsideARepeatedWord() {
        val document = Document(listOf(NoteBlock(1, "аа", spans = listOf(StyleSpan(0, 2, Bold)))), Cursor(1, 1))

        val typing = document.toggleStyle(Bold).toggleStyle(Italic).select(1, 1, 1)
        val edited = typing.edit("ааа", 2, 2).edit("аааа", 3, 3)

        assertEquals(
            listOf(StyleSpan(0, 1, Bold), StyleSpan(3, 4, Bold), StyleSpan(1, 3, Italic)),
            edited.activeBlock.spans,
        )
        assertEquals(setOf(Italic), edited.activeStyles())
        assertEquals(setOf(Bold), edited.select(1, 4, 4).activeStyles())
        assertEquals(listOf(StyleSpan(0, 2, Bold)), edited.select(1, 1, 3).edit("аа", 1, 1).activeBlock.spans)
    }

    @Test
    fun multilineStylesSurvivePasteAndMerge() {
        val document = Document(listOf(NoteBlock(1)), Cursor(1, 0))
        val pasted = document.toggleStyle(Bold).edit("ab\ncd", 5, 5)

        assertEquals(listOf(StyleSpan(0, 2, Bold)), pasted.blocks.first().spans)
        assertEquals(listOf(StyleSpan(0, 2, Bold)), pasted.blocks.last().spans)
        assertEquals(listOf(StyleSpan(0, 4, Bold)), pasted.select(2, 0, 0).backspace().activeBlock.spans)
    }

    private fun task(id: Long, checked: Boolean = false) =
        NoteBlock(id, id.toString(), BlockKind.Checklist, checked)
}
