package com.beka.notes.editor.edit

import com.beka.notes.domain.StyleSpan
import com.beka.notes.domain.TextStyle

internal fun Document.activeStyles(): Set<TextStyle> {
    val left = minOf(cursor.start, cursor.end)
    val right = maxOf(cursor.start, cursor.end)
    if (left == right) cursor.typingStyles?.let { return it }

    // At a caret, inherit from the preceding character, or the first character at line start.
    val from = if (left == right) (left - 1).coerceAtLeast(0) else left
    val until = maxOf(from + 1, right)
    return activeBlock.spans.filter { it.start <= from && it.end >= until }
        .mapTo(mutableSetOf()) { it.style }
}

internal fun Document.toggleStyle(style: TextStyle): Document {
    val active = activeStyles()
    if (cursor.start == cursor.end) {
        val typing = if (style in active) active - style else active + style
        return copy(cursor = cursor.copy(typingStyles = typing))
    }

    val from = minOf(cursor.start, cursor.end)
    val until = maxOf(cursor.start, cursor.end)
    val (same, other) = activeBlock.spans.partition { it.style == style }
    val spans = if (style in active) {
        same.clip(0, from) + same.clip(until, activeBlock.text.length, until)
    } else {
        same + StyleSpan(from, until, style)
    }
    val rows = blocks.toMutableList()
    rows[activeIndex] = activeBlock.copy(spans = (other + spans).coalesced())
    return copy(blocks = rows)
}

// IME values contain the whole field. Constrain the diff by the selection so that an
// insertion between identical characters is formatted at the actual caret position.
internal fun Document.editedSpans(text: String, start: Int, end: Int): List<StyleSpan> {
    val old = activeBlock.text
    val spans = activeBlock.spans
    val styles = activeStyles()
    if (spans.isEmpty() && styles.isEmpty()) return emptyList()

    val prefix = minOf(old.commonPrefixWith(text).length, cursor.start, cursor.end, start, end)
    val suffix = minOf(
        old.commonSuffixWith(text).length,
        old.length - maxOf(cursor.start, cursor.end),
        text.length - maxOf(start, end),
    )
    val insertEnd = text.length - suffix
    return buildList {
        addAll(spans.clip(0, prefix))
        if (prefix < insertEnd) {
            styles.forEach { add(StyleSpan(prefix, insertEnd, it)) }
        }
        addAll(spans.clip(old.length - suffix, old.length, insertEnd))
    }.coalesced()
}

internal fun List<StyleSpan>.clip(from: Int, until: Int, destination: Int = 0): List<StyleSpan> =
    mapNotNull { span ->
        val start = maxOf(span.start, from)
        val end = minOf(span.end, until)
        if (start >= end) null else StyleSpan(start - from + destination, end - from + destination, span.style)
    }

internal fun List<StyleSpan>.coalesced(): List<StyleSpan> {
    if (size < 2) return this
    val sorted = sortedWith(compareBy({ it.style }, { it.start }))
    return buildList {
        for (span in sorted) {
            val previous = lastOrNull()
            if (previous != null && previous.style == span.style && previous.end >= span.start) {
                this[lastIndex] = previous.copy(end = maxOf(previous.end, span.end))
            } else {
                add(span)
            }
        }
    }
}
