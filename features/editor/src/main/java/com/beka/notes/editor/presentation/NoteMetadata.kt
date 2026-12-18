package com.beka.notes.editor.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.editor.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal fun LazyListScope.noteMetadata(edited: Long?, blocks: List<NoteBlock>) {
    item(key = "metadata", contentType = "metadata") {
        val locale = LocalConfiguration.current.locales[0]
        val timestamp = remember(locale) {
            DateTimeFormatter.ofPattern(if (locale.language == "en") "MMMM d, HH:mm" else "d MMMM, HH:mm", locale)
        }
        val date = remember(edited, timestamp) {
            Instant.ofEpochMilli(edited ?: System.currentTimeMillis()).atZone(ZoneId.systemDefault()).format(timestamp)
        }
        val tasks = blocks.filter { it.kind == BlockKind.Checklist && it.text.isNotBlank() }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(date, style = NotesTheme.type.bodySmall, color = NotesTheme.colors.onSurfaceVariant)
            AnimatedContent(tasks.count { it.checked } to tasks.size, label = "progress") { (done, total) ->
                if (total > 0) {
                    Text(
                        stringResource(R.string.editor_progress, done, total),
                        style = NotesTheme.type.labelMedium,
                        color = NotesTheme.colors.primary,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MetadataPreview() = BekaNotesTheme {
    LazyColumn { noteMetadata(null, previewDocument.blocks) }
}
