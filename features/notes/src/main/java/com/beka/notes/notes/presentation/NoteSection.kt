package com.beka.notes.notes.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.notes.R
import com.beka.notes.notes.store.NoteRow
import com.beka.notes.notes.store.Period

internal fun LazyListScope.noteSection(period: Period, rows: List<NoteRow>, onOpen: (String) -> Unit) {
    item(key = period, contentType = "period") {
        val label = when (period) {
            Period.Today -> R.string.notes_today
            Period.Yesterday -> R.string.notes_yesterday
            Period.Week -> R.string.notes_last_week
            Period.Earlier -> R.string.notes_earlier
        }
        Text(
            text = stringResource(label),
            modifier = Modifier.animateItem().padding(top = 22.dp, bottom = 10.dp, start = 2.dp),
            style = NotesTheme.type.titleLarge,
            color = NotesTheme.colors.onBackground,
        )
    }
    itemsIndexed(rows, key = { _, row -> row.id }, contentType = { _, _ -> "note" }) { index, row ->
        val top = if (index == 0) 20.dp else 0.dp
        val bottom = if (index == rows.lastIndex) 20.dp else 0.dp
        Column(
            modifier = Modifier
                .animateItem()
                .clip(RoundedCornerShape(top, top, bottom, bottom))
                .background(NotesTheme.colors.surface)
                .clickable { onOpen(row.id) },
        ) {
            NoteItem(row)
            if (index < rows.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = Keyline.inset),
                    thickness = 0.6.dp,
                    color = NotesTheme.colors.outlineVariant,
                )
            }
        }
    }
}

@Composable
private fun NoteItem(row: NoteRow) {
    val colors = NotesTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Keyline.inset, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = row.title.ifBlank { stringResource(R.string.notes_new) },
                style = NotesTheme.type.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Keyline.gap)) {
                Text(row.timestamp, style = NotesTheme.type.bodyMedium, color = colors.onSurfaceVariant)
                Text(
                    text = row.preview,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = NotesTheme.type.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        if (row.total > 0) {
            val progress by animateFloatAsState(row.completed.toFloat() / row.total, label = "tasks")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(Modifier.size(16.dp)) {
                    val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(colors.surfaceVariant, style = stroke)
                    drawArc(colors.tertiary, -90f, 360f * progress, useCenter = false, style = stroke)
                }
                Text(
                    stringResource(R.string.notes_progress, row.completed, row.total),
                    style = NotesTheme.type.labelMedium,
                    color = colors.primary,
                )
            }
        }
    }
}

@Preview
@Composable
private fun SectionPreview() = BekaNotesTheme {
    LazyColumn(Modifier.background(NotesTheme.colors.background).padding(Keyline.screen)) {
        noteSection(
            Period.Today,
            listOf(
                NoteRow("1", "Поездка на Байкал", "Билеты · Палатка", "15:30", 2, 5),
                NoteRow("2", "Идеи для дома", "Поменять свет в спальне", "11:24", 0, 0),
            ),
        ) {}
    }
}
