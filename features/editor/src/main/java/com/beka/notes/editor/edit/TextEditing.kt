package com.beka.notes.editor.edit

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock

private val listMarker = Regex("""^\s*(?:•\s*|(?:-|\d+\.)(?:\s+|$))""")

internal fun Document.edit(text: String, start: Int, end: Int): Document {
    if (text == activeBlock.text) return select(cursor.id, start, end)
    if (activeBlock.kind == BlockKind.Checklist && activeBlock.text.isEmpty() && text == "\n") {
        return exitChecklist()
    }
    if (activeBlock.kind == BlockKind.Checklist && start == end) {
        val from = minOf(cursor.start, cursor.end)
        val until = maxOf(cursor.start, cursor.end)
        val old = activeBlock.text
        // The field reports the entire new value. Only clean the fragment replacing the selection.
        if (end - from > 1 && text.length - end == old.length - until &&
            text.regionMatches(0, old, 0, from) && text.regionMatches(end, old, until, old.length - until)
        ) {
            val inserted = text.substring(from, end)
            val cleaned = inserted.replace('\u2028', '\n').replace('\u2029', '\n')
                .lineSequence()
                .map { it.replaceFirst(listMarker, "") }
                .filterNot { it.isBlank() }
                .joinToString("\n")
            if (cleaned.isEmpty()) return this
            if (cleaned != inserted) {
                val caret = from + cleaned.length
                return replaceText(old.replaceRange(from, until, cleaned), caret, caret)
            }
        }
    }
    return replaceText(text, start, end)
}

private fun Document.replaceText(text: String, start: Int, end: Int): Document {
    val spans = editedSpans(text, start, end)
    val rows = blocks.toMutableList()
    if ('\n' !in text && '\r' !in text) {
        rows[activeIndex] = activeBlock.copy(text = text, spans = spans)
        return Document(rows, cursor.copy(start = start, end = end))
    }

    // A paste can add multiple lines. Keep field offsets in UTF-16, including CRLF pairs.
    val checklist = activeBlock.kind == BlockKind.Checklist
    val continuation = if (checklist) BlockKind.Checklist else BlockKind.Text
    var nextId = blocks.maxOf { it.id } + 1
    var focus = cursor
    var offset = 0
    val replacements = text.lines().mapIndexed { index, line ->
        val block = if (index == 0) activeBlock else NoteBlock(nextId++, kind = continuation)
        if (end >= offset) {
            focus = Cursor(
                id = block.id,
                start = (start - offset).coerceIn(0, line.length),
                end = (end - offset).coerceAtMost(line.length),
            )
        }
        val limit = offset + line.length
        val row = block.copy(text = line, spans = spans.clip(offset, limit))
        offset = limit + if (text.startsWith("\r\n", limit)) 2 else 1
        row
    }
    rows.removeAt(activeIndex)
    rows.addAll(activeIndex, replacements)
    if (checklist) rows.orderChecklist(activeIndex)
    return Document(rows, focus)
}

// Exiting after the last pending task should not separate the completed tasks from their list.
private fun Document.exitChecklist(): Document {
    val rows = blocks.toMutableList()
    rows.removeAt(activeIndex)
    var index = activeIndex
    if (!activeBlock.checked) {
        while (index < rows.size && rows[index].kind == BlockKind.Checklist && rows[index].checked) index++
    }
    rows.add(index, activeBlock.copy(kind = BlockKind.Text, checked = false))
    return copy(blocks = rows)
}

internal fun Document.backspace(): Document {
    if (cursor.start != 0 || cursor.end != 0) return this
    if (activeBlock.kind == BlockKind.Checklist) return toggleKind(BlockKind.Checklist)
    if (activeIndex == 0) return this

    val rows = blocks.toMutableList()
    val previous = rows[activeIndex - 1]
    val join = previous.text.length
    val appended = activeBlock.spans.clip(0, activeBlock.text.length, join)
    rows[activeIndex - 1] = previous.copy(
        text = previous.text + activeBlock.text,
        spans = (previous.spans + appended).coalesced(),
    )
    rows.removeAt(activeIndex)
    if (previous.kind == BlockKind.Checklist) rows.orderChecklist(activeIndex - 1)
    return Document(rows, Cursor(previous.id, join))
}
