package com.beka.notes.notes.store

import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.Note
import com.beka.notes.domain.NoteBlock
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotesStateTest {
    private val zone = ZoneId.of("Asia/Irkutsk")
    private val today = LocalDate.of(2026, 12, 19)
    private val blocks = listOf(
        NoteBlock(0, "На дачу", BlockKind.Title),
        NoteBlock(1, "Термос", BlockKind.Checklist),
        NoteBlock(2, "Хлеб", BlockKind.Checklist, checked = true),
        NoteBlock(3, "", BlockKind.Checklist),
    )

    private fun note(daysAgo: Long) = Note(
        id = daysAgo.toString(),
        blocks = blocks,
        updatedAt = today.minusDays(daysAgo).atStartOfDay(zone).toInstant().toEpochMilli(),
    )

    @Test
    fun matchingAnItemReturnsTheNoteAndCountsOnlyNonEmptyTasks() {
        val state = NotesState(listOf(note(0)), query = " ХЛЕБ ")
        val row = state.sections(today, zone, Locale.ENGLISH).getValue(Period.Today).single()
        assertEquals(NoteRow("0", "На дачу", "Термос · Хлеб", "00:00", 1, 2), row)
        assertTrue(state.copy(query = "вода").sections(today, zone, Locale.ENGLISH).isEmpty())
    }

    @Test
    fun sectionBoundariesFollowCalendarDaysInTheDeviceTimeZone() {
        val state = NotesState(listOf(0L, 1L, 2L, 7L, 8L).map(::note))
        val sections = state.sections(today, zone, Locale.forLanguageTag("ru"))
        assertEquals(Period.entries.toList(), sections.keys.toList())
        assertEquals(listOf("2", "7"), sections.getValue(Period.Week).map { it.id })
        assertEquals("18.12.26", sections.getValue(Period.Yesterday).single().timestamp)
    }
}
