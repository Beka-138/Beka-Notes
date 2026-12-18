package com.beka.notes.notes.store

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

internal data class NotesState(
    val notes: List<Note>? = null,
    val query: String = "",
)

internal enum class Period { Today, Yesterday, Week, Earlier }

internal data class NoteRow(
    val id: String,
    val title: String,
    val preview: String,
    val timestamp: String,
    val completed: Int,
    val total: Int,
)

private val time = DateTimeFormatter.ofPattern("HH:mm")

internal fun NotesState.sections(today: LocalDate, zone: ZoneId, locale: Locale): Map<Period, List<NoteRow>> {
    val date = DateTimeFormatter.ofPattern(if (locale.language == "en") "MMM d" else "dd.MM.yy", locale)
    val term = query.trim()
    val groups = linkedMapOf<Period, MutableList<NoteRow>>()
    for (note in notes.orEmpty()) {
        val lines = note.blocks.filter { it.text.isNotBlank() }
        if (term.isNotEmpty() && lines.none { it.text.contains(term, ignoreCase = true) }) continue
        val edited = Instant.ofEpochMilli(note.updatedAt).atZone(zone)
        val period = when (ChronoUnit.DAYS.between(edited.toLocalDate(), today)) {
            0L -> Period.Today
            1L -> Period.Yesterday
            in 2L..7L -> Period.Week
            else -> Period.Earlier
        }
        val tasks = lines.filter { it.kind == BlockKind.Checklist }
        groups.getOrPut(period) { mutableListOf() }.add(
            NoteRow(
                id = note.id,
                title = lines.firstOrNull()?.text.orEmpty().trim(),
                preview = lines.asSequence().drop(1).take(3).joinToString(" · ") { it.text.trim() },
                timestamp = edited.format(if (period == Period.Today) time else date),
                completed = tasks.count { it.checked },
                total = tasks.size,
            ),
        )
    }
    return groups
}
