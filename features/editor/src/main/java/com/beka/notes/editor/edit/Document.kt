package com.beka.notes.editor.edit

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.TextStyle

internal data class Document(
    val blocks: List<NoteBlock>,
    val cursor: Cursor,
) {
    val activeIndex: Int = blocks.indexOfFirst { it.id == cursor.id }
    val activeBlock: NoteBlock get() = blocks[activeIndex]
}

internal data class Cursor(
    val id: Long,
    val start: Int,
    val end: Int = start,
    // null inherits the surrounding style. An empty set explicitly disables formatting.
    val typingStyles: Set<TextStyle>? = null,
)

internal fun Document.select(id: Long, start: Int, end: Int): Document {
    if (cursor.id == id && cursor.start == start && cursor.end == end) return this
    val block = blocks.firstOrNull { it.id == id } ?: return this
    val range = 0..block.text.length
    return copy(cursor = Cursor(id, start.coerceIn(range), end.coerceIn(range)))
}

internal fun Document.toggleKind(kind: BlockKind): Document {
    val next = if (activeBlock.kind == kind) BlockKind.Text else kind
    val rows = blocks.toMutableList()
    rows[activeIndex] = activeBlock.copy(kind = next, checked = false)
    if (next == BlockKind.Checklist) rows.orderChecklist(activeIndex)
    return copy(blocks = rows)
}

internal fun Document.toggleCheck(id: Long): Document {
    val index = blocks.indexOfFirst { it.id == id }
    val block = blocks.getOrNull(index) ?: return this
    if (block.kind != BlockKind.Checklist) return this

    val rows = blocks.toMutableList()
    rows[index] = block.copy(checked = !block.checked)
    rows.orderChecklist(index, moveLast = !block.checked)
    return copy(blocks = rows)
}

// Only reorder the run containing this block. A heading or paragraph delimits a new list.
internal fun MutableList<NoteBlock>.orderChecklist(index: Int, moveLast: Boolean = false) {
    var first = index
    var last = index
    while (first > 0 && this[first - 1].kind == BlockKind.Checklist) first--
    while (last < lastIndex && this[last + 1].kind == BlockKind.Checklist) last++
    if (moveLast) add(last, removeAt(index))
    subList(first, last + 1).sortBy { it.checked }
}
